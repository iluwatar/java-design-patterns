---
title: "Java 中的 Filterer 模式：以動態篩選器簡化資料處理"
shortTitle: Filterer
description: "了解 Java 中的 Filterer 設計模式，它透過對資料物件套用一系列篩選器來提升資料處理的彈性。非常適合動態且可擴展的篩選解決方案。"
language: zh-TW
category: Behavioral
tag:
  - Data processing
  - Data transformation
  - Decoupling
  - Functional decomposition
  - Object composition
  - Performance
  - Runtime
---

## 別名

* Filters
* Pipes and Filters

## Filterer 設計模式的意圖

Java 中的 Filterer 設計模式對於建立動態且可擴展的篩選解決方案至關重要。此模式允許對資料物件套用一系列篩選器，提升資料處理的彈性與可擴展性。

## Filterer 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個圖書館系統採用 Filterer 模式，動態結合類型、作者與可借閱狀態等篩選條件。這種 Java 模式讓系統更易於維護與擴展。圖書館系統不為每種可能的條件組合撰寫獨立方法，而是採用 Filterer 設計模式。每個篩選條件都被封裝為一個物件，這些篩選器物件可以在執行時期動態結合，建立複雜的篩選邏輯。例如，使用者可以結合可借閱狀態篩選器與出版年份篩選器，搜尋既可借閱、又在 2010 年之後出版的書籍。這種方法讓系統更具彈性、更易於維護，因為可以在不修改既有程式碼的情況下新增篩選條件。

簡單來說

> Filterer 模式是一種設計模式，幫助類似容器的物件傳回它們自身的篩選後版本。

流程圖

![Filterer 流程圖](./etc/filterer-flowchart.png)

## Java 中 Filterer 模式的程式範例

為了說明，我們將 Filterer 設計模式用於 Java 中的惡意軟體偵測系統。這個系統可以根據各種條件篩選威脅，展現此模式的彈性與動態特性。在設計中，我們必須考慮日後可能新增新的 Threat 類型。此外，還有一項需求：威脅偵測系統能根據不同條件篩選偵測到的威脅（目標系統扮演威脅的類似容器物件）。

為了建立威脅偵測系統的模型，我們引入 `Threat` 與 `ThreatAwareSystem` 介面。

```java
public interface Threat {
    String name();
    int id();
    ThreatType type();
}
```

```java
public interface ThreatAwareSystem {
    String systemId();
    List<? extends Threat> threats();
    Filterer<? extends ThreatAwareSystem, ? extends Threat> filtered();
}
```

請注意 `filtered` 方法，它傳回 `Filterer` 介面的實例，該介面定義如下：

```java
@FunctionalInterface
public interface Filterer<G, E> {
    G by(Predicate<? super E> predicate);
}
```

`ThreatAwareSystem` 的簡單實作：

```java
public class SimpleThreatAwareSystem implements ThreatAwareSystem {

    private final String systemId;
    private final ImmutableList<Threat> issues;

    public SimpleThreatAwareSystem(final String systemId, final List<Threat> issues) {
        this.systemId = systemId;
        this.issues = ImmutableList.copyOf(issues);
    }

    @Override
    public String systemId() {
        return systemId;
    }

    @Override
    public List<? extends Threat> threats() {
        return new ArrayList<>(issues);
    }

    @Override
    public Filterer<? extends ThreatAwareSystem, ? extends Threat> filtered() {
        return this::filteredGroup;
    }

    private ThreatAwareSystem filteredGroup(Predicate<? super Threat> predicate) {
        return new SimpleThreatAwareSystem(this.systemId, filteredItems(predicate));
    }

    private List<Threat> filteredItems(Predicate<? super Threat> predicate) {
        return this.issues.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
}
```

現在，如果我們引入 `Threat` 介面的新子類型，它加入了給定威脅可能出現的機率：

```java
public interface ProbableThreat extends Threat {
    double probability();
}
```

我們也可以引入一個新介面，代表一個能感知威脅及其機率的系統：

```java
public interface ProbabilisticThreatAwareSystem extends ThreatAwareSystem {
    @Override
    List<? extends ProbableThreat> threats();
    @Override
    Filterer<? extends ProbabilisticThreatAwareSystem, ? extends ProbableThreat> filtered();
}
```

我們將能根據 `ProbableThreat` 的屬性來篩選 `ProbabilisticThreatAwareSystem`：

```java
public class SimpleProbabilisticThreatAwareSystem implements ProbabilisticThreatAwareSystem {

    private final String systemId;
    private final ImmutableList<ProbableThreat> threats;

    public SimpleProbabilisticThreatAwareSystem(final String systemId, final List<ProbableThreat> threats) {
        this.systemId = systemId;
        this.threats = ImmutableList.copyOf(threats);
    }

    @Override
    public String systemId() {
        return systemId;
    }

    @Override
    public List<? extends ProbableThreat> threats() {
        return threats;
    }

    @Override
    public Filterer<? extends ProbabilisticThreatAwareSystem, ? extends ProbableThreat> filtered() {
        return this::filteredGroup;
    }

    private ProbabilisticThreatAwareSystem filteredGroup(final Predicate<? super ProbableThreat> predicate) {
        return new SimpleProbabilisticThreatAwareSystem(this.systemId, filteredItems(predicate));
    }

    private List<ProbableThreat> filteredItems(final Predicate<? super ProbableThreat> predicate) {
        return this.threats.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
}
```

現在讓我們看看完整範例的實際運作，展示 filterer 模式在實務中如何運作。

```java
@Slf4j
public class App {

  public static void main(String[] args) {
    filteringSimpleThreats();
    filteringSimpleProbableThreats();
  }

  private static void filteringSimpleProbableThreats() {
    LOGGER.info("### Filtering ProbabilisticThreatAwareSystem by probability ###");

    var trojanArcBomb = new SimpleProbableThreat("Trojan-ArcBomb", 1, ThreatType.TROJAN, 0.99);
    var rootkit = new SimpleProbableThreat("Rootkit-Kernel", 2, ThreatType.ROOTKIT, 0.8);

    List<ProbableThreat> probableThreats = List.of(trojanArcBomb, rootkit);

    var probabilisticThreatAwareSystem =
        new SimpleProbabilisticThreatAwareSystem("Sys-1", probableThreats);

    LOGGER.info("Filtering ProbabilisticThreatAwareSystem. Initial : "
        + probabilisticThreatAwareSystem);

    //Filtering using filterer
    var filteredThreatAwareSystem = probabilisticThreatAwareSystem.filtered()
        .by(probableThreat -> Double.compare(probableThreat.probability(), 0.99) == 0);

    LOGGER.info("Filtered by probability = 0.99 : " + filteredThreatAwareSystem);
  }

  private static void filteringSimpleThreats() {
    LOGGER.info("### Filtering ThreatAwareSystem by ThreatType ###");

    var rootkit = new SimpleThreat(ThreatType.ROOTKIT, 1, "Simple-Rootkit");
    var trojan = new SimpleThreat(ThreatType.TROJAN, 2, "Simple-Trojan");
    List<Threat> threats = List.of(rootkit, trojan);

    var threatAwareSystem = new SimpleThreatAwareSystem("Sys-1", threats);

    LOGGER.info("Filtering ThreatAwareSystem. Initial : " + threatAwareSystem);

    //Filtering using Filterer
    var rootkitThreatAwareSystem = threatAwareSystem.filtered()
        .by(threat -> threat.type() == ThreatType.ROOTKIT);

    LOGGER.info("Filtered by threatType = ROOTKIT : " + rootkitThreatAwareSystem);
  }
}
```

執行範例會產生以下主控台輸出。

```
08:33:23.568 [main] INFO com.iluwatar.filterer.App -- ### Filtering ThreatAwareSystem by ThreatType ###
08:33:23.574 [main] INFO com.iluwatar.filterer.App -- Filtering ThreatAwareSystem. Initial : SimpleThreatAwareSystem(systemId=Sys-1, issues=[SimpleThreat(threatType=ROOTKIT, id=1, name=Simple-Rootkit), SimpleThreat(threatType=TROJAN, id=2, name=Simple-Trojan)])
08:33:23.576 [main] INFO com.iluwatar.filterer.App -- Filtered by threatType = ROOTKIT : SimpleThreatAwareSystem(systemId=Sys-1, issues=[SimpleThreat(threatType=ROOTKIT, id=1, name=Simple-Rootkit)])
08:33:23.576 [main] INFO com.iluwatar.filterer.App -- ### Filtering ProbabilisticThreatAwareSystem by probability ###
08:33:23.581 [main] INFO com.iluwatar.filterer.App -- Filtering ProbabilisticThreatAwareSystem. Initial : SimpleProbabilisticThreatAwareSystem(systemId=Sys-1, threats=[SimpleProbableThreat{probability=0.99} SimpleThreat(threatType=TROJAN, id=1, name=Trojan-ArcBomb), SimpleProbableThreat{probability=0.8} SimpleThreat(threatType=ROOTKIT, id=2, name=Rootkit-Kernel)])
08:33:23.581 [main] INFO com.iluwatar.filterer.App -- Filtered by probability = 0.99 : SimpleProbabilisticThreatAwareSystem(systemId=Sys-1, threats=[SimpleProbableThreat{probability=0.99} SimpleThreat(threatType=TROJAN, id=1, name=Trojan-ArcBomb)])
```

## 何時在 Java 中使用 Filterer 模式

* 當需要動態且彈性地篩選物件集合時，使用 Filterer 模式。
* 這種 Java 設計模式非常適合篩選邏輯經常變更或需要以各種方式結合的應用程式。
* 非常適合需要將篩選邏輯與核心業務邏輯分離的情境。

## Filterer 模式 Java 教學

* [Filterer Pattern (Tomasz Linkowski)](https://blog.tlinkowski.pl/2018/filterer-pattern/)
* [Filterer Pattern in 10 Steps (Java Code Geeks)](https://www.javacodegeeks.com/2019/02/filterer-pattern-10-steps.html)

## Java 中 Filterer 模式的真實世界應用

* Java 中的串流處理函式庫，例如 Apache Kafka Streams，利用此模式建立複雜的資料處理 pipeline。
* 影像處理軟體經常使用篩選器，依序對影像套用效果或轉換。

## Filterer 模式的優點與取捨

優點：

* 透過允許新增或重新組織不同的篩選器、而不影響系統其他部分，提升彈性。
* 提升可測試性，因為篩選器可以獨立測試。
* 促進資料處理各階段之間的鬆耦合。

取捨：

* 篩選器之間持續傳遞資料可能帶來效能開銷。
* 複雜度可能隨著篩選器數量增加，進而影響可維護性。

## 相關的 Java 設計模式

* [Chain of Responsibility](https://java-design-patterns.com/patterns/chain-of-responsibility/)：篩選器可視為 Chain of Responsibility 的專門形式，其中每個篩選器決定是否以及如何處理輸入資料，以及是否沿著鏈傳遞下去。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：與 Decorator 類似，兩者都動態修改行為；然而，篩選器更專注於資料轉換，而非新增責任。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3W8sn2W)
* [Kafka: The Definitive Guide: Real-Time Data and Stream Processing at Scale](https://amzn.to/49N3nRU)
* [Java Performance: The Definitive Guide](https://amzn.to/3vRW3qj)
