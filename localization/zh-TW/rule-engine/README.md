---
title: "Java 中的 Rule Engine 模式：以可組合的規則取代糾纏的條件判斷"
shortTitle: Rule Engine
description: "學習 Java 中的 Rule Engine 設計模式。把每條商業規則封裝成獨立物件，讓引擎針對共享情境評估並執行它們，以小型、可測試、可組合的規則取代大型巢狀 if/else 區塊。"
category: Behavioral
language: zh-TW
tag:
  - Business
  - Decoupling
  - Domain
  - Encapsulation
  - Extensibility
---

## Rule Engine 設計模式的意圖

把每條商業規則封裝成獨立、自包含的物件，讓引擎針對共享情境評估並執行一組這樣的規則，使決策邏輯能夠成長與改變，而不必重寫大型巢狀條件區塊。

## Rule Engine 模式的詳細說明與真實世界範例

真實世界範例

> 銀行透過檢查數個獨立標準來決定是否核准貸款：申請人必須年齡足夠、收入足夠，且信用分數夠好。銀行不把一個龐大的條件寫死，而是把每個標準保留為檢查清單上的一項獨立政策。職員對每份申請走完整份檢查清單，勾選通過的標準，並記下未通過的標準。新增一個標準意味著在檢查清單上新增一行，而不是重寫整個核准程序。

用白話來說

> Rule Engine 模式把巨大 `if/else` 的每個分支變成它自己的物件，並把一組這樣的物件交給引擎，讓引擎針對相同輸入執行全部規則，收集哪些通過、哪些未通過。

## Java 中 Rule Engine 模式的程式範例

每條規則把**決策**（`evaluate`）與**動作**（`execute`）分開。`evaluate` 回報規則的條件是否成立；`execute` 執行與已滿足規則相關的副作用。

```java
public interface Rule<T> {

  String name();

  boolean evaluate(T context);

  void execute(T context);
}
```

情境是一個不可變的值物件，攜帶規則所檢查的資料。

```java
public record LoanApplication(
    int age, double monthlyIncome, double loanAmount, int creditScore) {}
```

具體規則各自封裝一個標準。新增標準是透過撰寫新類別完成——引擎永遠不改變。

```java
public class MinimumAgeRule implements Rule<LoanApplication> {

  private final int minimumAge;

  public MinimumAgeRule(int minimumAge) {
    this.minimumAge = minimumAge;
  }

  @Override
  public String name() {
    return "MinimumAgeRule";
  }

  @Override
  public boolean evaluate(LoanApplication context) {
    return context.age() >= minimumAge;
  }

  @Override
  public void execute(LoanApplication context) {
    LOGGER.info("Applicant age {} meets the minimum age of {}.", context.age(), minimumAge);
  }
}
```

引擎持有防禦性複製、不可變的規則清單。它依插入順序評估每條規則，執行通過的規則，並回報合併結果。它永遠不在第一個失敗時停止，因此單次執行會回報申請被拒絕的*所有*原因。

```java
public class RuleEngine<T> {

  private final List<Rule<T>> rules;

  public RuleEngine(List<Rule<T>> rules) {
    this.rules = List.copyOf(rules);
  }

  public RuleEngineResult run(T context) {
    Objects.requireNonNull(context, "context must not be null");
    List<String> passed = new ArrayList<>();
    List<String> failed = new ArrayList<>();
    for (Rule<T> rule : rules) {
      if (rule.evaluate(context)) {
        rule.execute(context);
        passed.add(rule.name());
      } else {
        failed.add(rule.name());
      }
    }
    return new RuleEngineResult(failed.isEmpty(), passed, failed);
  }
}
```

結果是一個描述本次執行的不可變值物件。

```java
public record RuleEngineResult(
    boolean approved, List<String> passedRules, List<String> failedRules) {

  public RuleEngineResult {
    passedRules = List.copyOf(passedRules);
    failedRules = List.copyOf(failedRules);
  }
}
```

組合起來，`App` 建立一個引擎，並讓兩份申請通過它。

```java
var engine =
    new RuleEngine<>(
        List.of(
            new MinimumAgeRule(18),
            new MinimumIncomeRule(2000.0),
            new CreditScoreRule(650)));

engine.run(new LoanApplication(30, 3500.0, 15000.0, 720)); // approved
engine.run(new LoanApplication(17, 1500.0, 15000.0, 720)); // rejected: age and income
```

程式輸出：

```
Applicant age 30 meets the minimum age of 18.
Applicant income 3500.0 meets the minimum income of 2000.0.
Applicant credit score 720 meets the minimum score of 650.
Loan approved. Passed rules: [MinimumAgeRule, MinimumIncomeRule, CreditScoreRule]
Applicant credit score 720 meets the minimum score of 650.
Loan rejected. Failed rules: [MinimumAgeRule, MinimumIncomeRule]
```

### 行為決策

此範例承諾以下語意，每項都有測試涵蓋：

* `evaluate` 回傳 `true` 表示規則**通過**（其條件已滿足）；通過的規則接著執行其 `execute` 動作。
* 引擎評估**每條**規則；它不會在第一個失敗後停止，因此所有拒絕原因都會被回報。
* 結果以不可變的 `RuleEngineResult` 回報，攜帶整體 `approved` 旗標，以及通過與未通過規則的名稱。
* 規則依**插入順序**執行。
* 傳給 `run` 的 `null` 情境會拋出 `NullPointerException`；`null` 規則集合或 `null` 規則元素會在建構時被拒絕。
* **沒有規則**的引擎會空洞地核准（沒有任何規則失敗）。

## 類別圖

PlantUML 類別圖請見 [rule-engine.urm.puml](./etc/rule-engine.urm.puml)。

## 何時使用 Rule Engine 模式

* 決策邏輯是一組不斷成長的獨立條件，否則會變成大型、難以閱讀的巢狀 `if/else`。
* 規則必須能在不觸碰協調它們的程式碼的情況下新增、移除或重新排序。
* 你需要回報*所有*未通過的條件，而不只是第一個。
* 商業規則值得被獨立進行單元測試。

## Rule Engine 模式在 Java 中的真實世界應用

* 貸款、保險與信用核准工作流程。
* Bean Validation 等驗證框架，其中每個約束都是一條獨立規則。
* 詐欺偵測與風險評分，其中許多獨立檢查共同促成一個決策。
* 定價、折扣與促銷資格引擎。

## Rule Engine 模式的優點與取捨

優點

* 封裝：每條規則擁有一項標準。
* 擴充性：新規則是新類別；引擎對修改封閉。
* 可測試性：規則與引擎可以獨立測試。
* 透明度：結果列出每條通過與未通過的規則。

取捨

* 除錯一個決策意味著追蹤數個小物件，而不是閱讀一個區塊。
* 當規則並非獨立時，規則排序與衝突必須刻意管理。
* 把瑣碎邏輯過度抽象成規則引擎，會增加簡單 `if` 不會有的間接層。

## 相關 Java 設計模式

* [Specification](../specification)：組合物件必須滿足的布林標準；Rule Engine 則編排並執行這類標準。
* [Chain of Responsibility](../chain-of-responsibility)：沿著處理者傳遞請求；Rule Engine 則針對一個情境執行每條規則。
* [Strategy](../strategy)：每條規則實際上都是針對一項決策的可插拔策略。
* [Command](../command)：規則的 `execute` 動作類似一個封裝的命令。

## 參考資料與致謝

* [Patterns of Enterprise Application Architecture](https://www.amazon.com/gp/product/0321127420) (Martin Fowler)
* [Should I use a Rules Engine? (Martin Fowler)](https://martinfowler.com/bliki/RulesEngine.html)
