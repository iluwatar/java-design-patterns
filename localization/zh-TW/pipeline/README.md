---
title: "Java Pipeline Pattern：以模組化元件簡化資料處理"
shortTitle: Pipeline
description: "透過我們的完整指南，掌握 Java 中的 Pipeline 設計模式。了解如何以離散的階段實作資料處理，提升程式碼的可擴展性與彈性。適合想提升軟體工程技能的開發者。"
category: Behavioral
language: zh-TW
tag:
  - API design
  - Data processing
  - Decoupling
  - Extensibility
  - Functional decomposition
  - Scalability
---

## 別名

* Chain of Operations
* Processing Pipeline

## Pipeline 設計模式的意圖

Java 中的 Pipeline 設計模式旨在促進跨離散階段的資料處理，強化模組化開發與運作效率。

## Pipeline Pattern 的詳細說明與真實世界範例

真實世界範例

> Java Pipeline 設計模式的實際範例可見於組裝線，例如汽車製造的組裝線，展現了它的效率與可擴展性。
>
> 在這個類比中，汽車製造過程被劃分為數個離散的階段，每個階段負責汽車組裝的特定部分。例如：
>
> 1. **底盤組裝：** 組裝汽車的基本車架。
> 2. **引擎安裝：** 將引擎安裝到底盤上。
> 3. **烤漆：** 為汽車上漆。
> 4. **內裝組裝：** 安裝包括座椅與儀表板在內的內裝。
> 5. **品質管制：** 檢查完成品是否有缺陷。
>
> 在 Java Pipeline pattern 中，每個階段獨立且依序運作，確保資料流暢流動且易於修改。一個階段的輸出（例如部分組裝完成的汽車）會成為下一個階段的輸入。這種模組化方法讓維護更容易、可擴展性更高（例如為某個階段增加更多工人），也更具彈性（例如將某個階段換成更先進的版本）。就如同在軟體管線中一樣，某個階段的變更不會影響其他階段，有助於持續改進與高效生產。

用白話來說

> Pipeline pattern 就像一條組裝線，部分結果會從一個階段傳遞到下一個階段。

Wikipedia 說

> 在軟體工程中，管線由一連串處理元件（程序、執行緒、協程、函數等）組成，安排方式是讓每個元件的輸出成為下一個元件的輸入；這個名稱是類比自實體管線。

流程圖

![Pipeline 流程圖](./etc/pipeline-flowchart.png)

## Java Pipeline Pattern 的程式範例

讓我們建立一個字串處理管線範例。我們管線中的各個階段稱為 `Handler`。

```java
interface Handler<I, O> {
    O process(I input);
}
```

在我們的字串處理範例中，我們有 3 個不同的具體 `Handler`。

```java
class RemoveAlphabetsHandler implements Handler<String, String> {
  // ...
}

class RemoveDigitsHandler implements Handler<String, String> {
  // ...
}

class ConvertToCharArrayHandler implements Handler<String, char[]> {
  // ...
}
```

以下是 `Pipeline`，它會彙集這些處理器並逐一執行。

```java
class Pipeline<I, O> {

    private final Handler<I, O> currentHandler;

    Pipeline(Handler<I, O> currentHandler) {
        this.currentHandler = currentHandler;
    }

    <K> Pipeline<I, K> addHandler(Handler<O, K> newHandler) {
        return new Pipeline<>(input -> newHandler.process(currentHandler.process(input)));
    }

    O execute(I input) {
        return currentHandler.process(input);
    }
}
```

以下是 `Pipeline` 實際處理字串的樣子。

```java
public static void main(String[] args) {
    LOGGER.info("Creating pipeline");
    var filters = new Pipeline<>(new RemoveAlphabetsHandler())
            .addHandler(new RemoveDigitsHandler())
            .addHandler(new ConvertToCharArrayHandler());
    var input = "GoYankees123!";
    LOGGER.info("Executing pipeline with input: {}", input);
    var output = filters.execute(input);
    LOGGER.info("Pipeline output: {}", output);
}
```

主控台輸出：

```
07:34:27.069 [main] INFO com.iluwatar.pipeline.App -- Creating pipeline
07:34:27.072 [main] INFO com.iluwatar.pipeline.App -- Executing pipeline with input: GoYankees123!
07:34:27.074 [main] INFO com.iluwatar.pipeline.RemoveAlphabetsHandler -- Current handler: class com.iluwatar.pipeline.RemoveAlphabetsHandler, input is GoYankees123! of type class java.lang.String, output is 123!, of type class java.lang.String
07:34:27.075 [main] INFO com.iluwatar.pipeline.RemoveDigitsHandler -- Current handler: class com.iluwatar.pipeline.RemoveDigitsHandler, input is 123! of type class java.lang.String, output is !, of type class java.lang.String
07:34:27.075 [main] INFO com.iluwatar.pipeline.ConvertToCharArrayHandler -- Current handler: class com.iluwatar.pipeline.ConvertToCharArrayHandler, input is ! of type class java.lang.String, output is [!], of type class [Ljava.lang.Character;
07:34:27.075 [main] INFO com.iluwatar.pipeline.App -- Pipeline output: [!]
```

## 何時在 Java 中使用 Pipeline Pattern

在以下情況使用 Pipeline pattern：

* 當你需要以一連串階段處理資料時。
* 當每個處理階段彼此獨立，且可輕鬆替換或重新排序時。
* 當你想提升資料處理程式碼的可擴展性與可維護性時。

## Pipeline Pattern Java 教學

* [The Pipeline design pattern (in Java) (Medium)](https://medium.com/@deepakbapat/the-pipeline-design-pattern-in-java-831d9ce2fe21)
* [The Pipeline Pattern — for fun and profit (Aaron Weatherall)](https://medium.com/@aaronweatherall/the-pipeline-pattern-for-fun-and-profit-9b5f43a98130)
* [Pipelines (Microsoft)](https://docs.microsoft.com/en-us/previous-versions/msp-n-p/ff963548(v=pandp.10))

## Pipeline Pattern 在 Java 中的真實世界應用

* 資料轉換與 ETL（Extract, Transform, Load，擷取、轉換、載入）流程。
* 編譯器，透過詞彙分析、語法分析、語意分析與程式碼產生等不同階段處理原始碼。
* 影像處理應用程式，依序套用多個濾鏡。
* 日誌框架，訊息會經過多個處理器進行格式化、篩選與輸出。

## Pipeline Pattern 的效益與取捨

效益：

* 解耦合：管線的每個階段都是獨立元件，使系統更模組化且更容易維護。
* 可重用性：個別階段可在不同的管線中重用。
* 可擴充性：可新增階段，而無需修改既有階段。
* 可擴展性：管線可透過在不同處理器或執行緒上執行不同階段來平行化。

取捨：

* 複雜度：管理資料流經多個階段可能會帶來複雜度。
* 效能負擔：每個階段都會因情境切換與階段間的資料傳輸而帶來一些效能負擔。
* 除錯困難：除錯管線可能更具挑戰性，因為資料會流經多個元件。

## 相關的 Java 設計模式

* [Chain of Responsibility](https://java-design-patterns.com/patterns/chain-of-responsibility/)：兩種模式都涉及將資料傳經一連串處理器，但在 Chain of Responsibility 中，處理器可以決定不將資料繼續往下傳。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：兩種模式都涉及動態新增行為，但 Decorator 是在物件周圍包裹額外行為，而 Pipeline 則以離散的步驟處理資料。
* [Composite](https://java-design-patterns.com/patterns/composite/)：與 Pipeline 一樣，Composite 也涉及階層式處理，但 Composite 更著重於部分—整體的階層關係。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
