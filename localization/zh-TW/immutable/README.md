---
title: "Java 的 Immutable 模式：建立執行緒安全的物件"
shortTitle: Immutable
description: "透過實際範例、類別圖與教學，學習 Java 的 Immutable 模式。了解如何建立在建構後無法修改的物件。"
category: Idiom
language: zh-TW
tag:
  - Immutability
  - Thread safety
  - Concurrency
  - Object composition
---

## 又稱為

Value Object（值物件，當嚴格套用於小型領域值時）

## Immutable 設計模式的意圖

確保物件的狀態在建構後無法被改變，使其天生具備執行緒安全性，也更容易推理。

## 以實際範例詳細說明 Immutable 模式

實際範例

> 出生證明是 Immutable 模式的絕佳實際比喻。出生證明一旦核發，便永久記錄一個人的姓名、出生日期與出生地點。你無法更改證明本身；如果需要依法更正，會核發一張新的證明。原始文件保持不變，保證交給銀行、學校或政府機關的每一份副本都反映完全相同的事實。

簡單來說

> 不可變物件是指其狀態在建構時就已固定、永遠不會改變的物件。你不會修改既有的物件，而是建立一個具有所需狀態的新物件。

Wikipedia 的說法

> 在物件導向與函數式程式設計中，不可變物件（unchangeable object）是指其狀態在建立後無法修改的物件。這與可變物件（changeable object）形成對比，後者在建立後可以被修改。

## Java 中 Immutable 模式的程式範例

這個模式的核心是 `ImmutableUser`。所有欄位都是 `final`，可變的 `roles` 清單透過 `List.copyOf` 進行防禦性複製，而「修改」則以回傳一個新實例來表達。

```java
public final class ImmutableUser {

  private final String name;
  private final int age;
  private final List<String> roles;

  public ImmutableUser(String name, int age, List<String> roles) {
    this.name = name;
    this.age = age;
    this.roles = List.copyOf(roles);
  }

  public String getName() { return name; }
  public int getAge()     { return age; }
  public List<String> getRoles() { return roles; }

  public ImmutableUser withAge(int newAge) {
    return new ImmutableUser(this.name, newAge, this.roles);
  }
}
```

`App` 示範了這個模式的實際運作：

```java
var alice = new ImmutableUser("Alice", 30, List.of("admin", "user"));
LOGGER.info("Original user: {}", alice);

var olderAlice = alice.withAge(31);
LOGGER.info("Updated user (new object): {}", olderAlice);
LOGGER.info("Original is unchanged: {}", alice);

var mutableRoles = new ArrayList<>(List.of("viewer"));
var bob = new ImmutableUser("Bob", 25, mutableRoles);
mutableRoles.add("editor");
LOGGER.info("Bob's roles (unchanged despite external list mutation): {}", bob.getRoles());
```

執行這個範例會產生類似以下的輸出：

```
INFO  com.iluwatar.immutable.App - Original user: ImmutableUser{name='Alice', age=30, roles=[admin, user]}
INFO  com.iluwatar.immutable.App - Updated user (new object): ImmutableUser{name='Alice', age=31, roles=[admin, user]}
INFO  com.iluwatar.immutable.App - Original is unchanged: ImmutableUser{name='Alice', age=30, roles=[admin, user]}
INFO  com.iluwatar.immutable.App - Bob's roles (unchanged despite external list mutation): [viewer]
```

## 何時在 Java 中使用 Immutable 模式

* 當物件在多個執行緒之間共用，且不希望有同步的額外負擔時。
* 當你需要安全地將物件用作 map 的鍵或放入 set 中時（一致的 `hashCode`）。
* 當你想建立金錢、日期或座標等值型別的模型時。
* 當防禦性程式設計至關重要，且必須防止狀態被意外破壞時。

## Java 中 Immutable 模式的實際應用

* `java.lang.String`——JDK 中最具代表性的不可變類別。
* `java.time.LocalDate`、`LocalDateTime`——不可變的日期／時間表示方式。
* `java.math.BigDecimal`、`BigInteger`——不可變的數值型別。
* Java 16 引入的 record 類別——由編譯器產生的不可變資料載體。

## Immutable 模式的優點與取捨

優點：

* **執行緒安全（Thread safety）**：不需要同步；不可變物件可以在執行緒之間自由共用。
* **簡單性（Simplicity）**：沒有狀態變化，消除了整整一類的 bug。
* **安全共用（Safe sharing）**：可以自由傳遞給不受信任的程式碼，呼叫端無需進行防禦性複製。
* **對快取友善（Cache-friendly）**：不可變物件可以被快取、駐留（interned）或預先計算，而沒有風險。

取捨：

* **物件建立的額外負擔（Object creation overhead）**：每一次邏輯上的「更新」都會配置一個新物件，在熱路徑上可能對垃圾回收器造成壓力。
* **建構方式冗長（Verbose construction）**：複雜的物件通常需要 Builder，以避免難以使用的建構子。
* **並非總是適用（Not always applicable）**：建立本質上具有狀態的實體模型（例如網路連線）的物件，無法合理地變成不可變。

## 相關的 Java 設計模式

* [Value Object](https://java-design-patterns.com/patterns/value-object/)：概念重疊；值物件通常是不可變的，並以值而非身分來比較。
* [Builder](https://java-design-patterns.com/patterns/builder/)：常與 Immutable 搭配使用，在凍結複雜物件之前逐步建構它們。
* [Prototype](https://java-design-patterns.com/patterns/prototype/)：當共用狀態偶爾必須改變時，複製一個可變物件是不可變性的替代方案。
* [Flyweight](https://java-design-patterns.com/patterns/flyweight/)：利用不可變性，安全地在許多情境之間共用細粒度物件。

## 參考資料與致謝

* [Effective Java, 3rd Edition — Item 17: Minimize Mutability](https://amzn.to/3JIYJoL)
* [Java Concurrency in Practice](https://amzn.to/3vXyUEh)
* [Clean Code: A Handbook of Agile Software Craftsmanship](https://amzn.to/3JIYJoL)
* [Wikipedia — Immutable object](https://en.wikipedia.org/wiki/Immutable_object)
