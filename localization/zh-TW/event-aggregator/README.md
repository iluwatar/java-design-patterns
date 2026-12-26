---
title: "Java 的 Event Aggregator 模式：在大型應用程式中集中管理事件"
shortTitle: Event Aggregator
description: "透過我們的深入指南，探索 Event Aggregator 設計模式。學習如何以範例有效實作它，並改善你的 Java 應用程式。非常適合想提升設計模式知識的開發者。"
category: Messaging
language: zh-TW
tag:
  - Decoupling
  - Event-driven
  - Messaging
  - Publish/subscribe
  - Reactive
head:
  - - meta
    - name: keywords
      content:
---

## 又稱為

* Event Channel（事件通道）
* Event Central（事件中心）
* Message Hub（訊息中樞）

## Event Aggregator 設計模式的意圖

Event Aggregator 是一種用於處理系統中事件的設計模式。它集中事件處理邏輯，讓管理與維護變得更容易。Event Aggregator 設計模式的目標是將事件的產生與事件的處理解耦。這個設計模式會收集來自多個來源的事件，並將它們路由到適當的處理器。

## 以實際範例詳細說明 Event Aggregator 模式

實際範例

> Event Aggregator 模式常被比作輪子的輪轂。在這個比喻中，Event Aggregator 是輪轂，而輻條是事件來源。輪轂收集來自所有輻條的事件，然後將它們分發給適當的處理器。

簡單來說

> Event Aggregator 是一種設計模式，它讓多個事件來源透過一個中央節點與事件處理器溝通，而不是讓每個事件來源直接與每個處理器溝通。

循序圖

![Event Aggregator 循序圖](./etc/event-aggregator-sequence-diagram.png)

## Java 中 Event Aggregator 模式的程式範例

考慮以下範例，我們使用 Event Aggregator 來處理多個事件。

喬佛里國王坐在鐵王座上，統治維斯特洛的七大王國。他大部分的重要資訊都來自國王之手，也就是第二把手。國王之手自己也有許多親近的顧問，為他提供王國中發生事件的相關資訊。

在我們的程式範例中，我們示範事件聚合器模式的實作。有些物件是事件監聽者，有些是事件發送者，而事件聚合器兩者兼具。

```java
public interface EventObserver {
    void onEvent(Event e);
}
```

```java
public abstract class EventEmitter {

    private final Map<Event, List<EventObserver>> observerLists;

    public EventEmitter() {
        observerLists = new HashMap<>();
    }

    public final void registerObserver(EventObserver obs, Event e) {
      // implementation omitted
    }

    protected void notifyObservers(Event e) {
        // implementation omitted
    }
}
```

`KingJoffrey` 正在監聽來自 `KingsHand` 的事件。

```java

@Slf4j
public class KingJoffrey implements EventObserver {
    @Override
    public void onEvent(Event e) {
        LOGGER.info("Received event from the King's Hand: {}", e.toString());
    }
}
```

`KingsHand` 正在監聽來自他的下屬 `LordBaelish`、`LordVarys` 和 `Scout` 的事件。無論他從他們那裡聽到什麼，他都會傳達給 `KingJoffrey`。

```java
public class KingsHand extends EventEmitter implements EventObserver {

    public KingsHand() {
    }

    public KingsHand(EventObserver obs, Event e) {
        super(obs, e);
    }

    @Override
    public void onEvent(Event e) {
        notifyObservers(e);
    }
}
```

舉例來說，`LordVarys` 每個星期天都會發現一名叛徒，並通知 `KingsHand`。

```java

@Slf4j
public class LordVarys extends EventEmitter implements EventObserver {
    @Override
    public void timePasses(Weekday day) {
        if (day == Weekday.SATURDAY) {
            notifyObservers(Event.TRAITOR_DETECTED);
        }
    }
}
```

以下程式片段示範這些物件如何建構並串接在一起。

```java
public static void main(String[] args) {

    var kingJoffrey = new KingJoffrey();

    var kingsHand = new KingsHand();
    kingsHand.registerObserver(kingJoffrey, Event.TRAITOR_DETECTED);
    kingsHand.registerObserver(kingJoffrey, Event.STARK_SIGHTED);
    kingsHand.registerObserver(kingJoffrey, Event.WARSHIPS_APPROACHING);
    kingsHand.registerObserver(kingJoffrey, Event.WHITE_WALKERS_SIGHTED);

    var varys = new LordVarys();
    varys.registerObserver(kingsHand, Event.TRAITOR_DETECTED);
    varys.registerObserver(kingsHand, Event.WHITE_WALKERS_SIGHTED);

    var scout = new Scout();
    scout.registerObserver(kingsHand, Event.WARSHIPS_APPROACHING);
    scout.registerObserver(varys, Event.WHITE_WALKERS_SIGHTED);

    var baelish = new LordBaelish(kingsHand, Event.STARK_SIGHTED);

    var emitters = List.of(
            kingsHand,
            baelish,
            varys,
            scout
    );

    Arrays.stream(Weekday.values())
            .<Consumer<? super EventEmitter>>map(day -> emitter -> emitter.timePasses(day))
            .forEachOrdered(emitters::forEach);
}
```

執行範例後的主控台輸出。

```
21:37:38.737 [main] INFO com.iluwatar.event.aggregator.KingJoffrey -- Received event from the King's Hand: Warships approaching
21:37:38.739 [main] INFO com.iluwatar.event.aggregator.KingJoffrey -- Received event from the King's Hand: White walkers sighted
21:37:38.739 [main] INFO com.iluwatar.event.aggregator.KingJoffrey -- Received event from the King's Hand: Stark sighted
21:37:38.739 [main] INFO com.iluwatar.event.aggregator.KingJoffrey -- Received event from the King's Hand: Traitor detected
```

## 何時在 Java 中使用 Event Aggregator 模式

在以下情況下使用 Event Aggregator 模式：

* 你有多個事件來源與處理器。
* 你想將事件產生與處理邏輯解耦。
* 你需要一個集中式的事件管理系統。

## Java 中 Event Aggregator 模式的實際應用

* 企業應用程式整合，其中系統需要一個中央節點來處理各種子系統產生的事件。
* 複雜的 GUI 應用程式，其中介面某一部分的使用者動作需要影響其他部分，而元件之間不應緊密耦合。

## Event Aggregator 模式的優點與取捨

優點：

* 解耦：透過集中事件處理，Event Aggregator 將元件之間的直接互動降到最低，帶來更模組化、更容易管理的系統。
* 提升靈活性與可擴展性：新增發佈者或訂閱者所需的工作量較少，因為中央聚合器會處理所有路由。
* 簡化元件介面：元件只需要知道 Event Aggregator，不需要知道其他元件。
* 集中事件管理：讓系統更容易維護。

取捨：

* 聚合器的複雜度：如果設計不當，Event Aggregator 本身可能成為一個複雜且維護成本高的元件。
* 潛在的效能瓶頸：如果擴展不當，中央事件處理機制可能成為系統的瓶頸。

## 相關的 Java 設計模式

* [Mediator](https://java-design-patterns.com/patterns/mediator/)：與 Mediator 相似之處在於它抽象化了元件之間的直接溝通，但它專門聚焦於事件訊息。
* [Observer](https://java-design-patterns.com/patterns/observer/)：Event Aggregator 模式通常使用 Observer 模式實作，其中聚合器觀察事件並通知訂閱者。
* Publish-Subscribe：Event Aggregator 可以被視為 Publish-Subscribe 模式的一個特例，其中聚合器扮演代理（broker）的角色。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/44eWKXv)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/440b0CZ)
* [Java Design Pattern Essentials](https://amzn.to/43XHCgM)
* [Event Aggregator (Martin Fowler)](http://martinfowler.com/eaaDev/EventAggregator.html)
