---
title: "Java Event-Driven Architecture Pattern：建構具回應性與可擴展性的 Java 系統"
shortTitle: Event-Driven Architecture
description: "探索 Event-Driven Architecture pattern 的全面指南與實用的 Java 範例。了解如何在你的專案中實作有效的事件驅動系統。"
category: Architectural
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Enterprise patterns
  - Event-driven
  - Messaging
  - Publish/subscribe
  - Reactive
  - Scalability
---

## 別名

* Event-Driven System
* Event-Based Architecture

## Event-Driven Architecture 設計模式的意圖

Event-Driven Architecture（EDA）旨在圍繞事件的產生、偵測、消費與反應來編排行為。這種架構實現事件生產者與消費者之間高度解耦、可擴展且動態的互連。

## Event-Driven Architecture Pattern 的詳細說明與真實世界範例

真實世界範例

> Event-Driven Architecture（EDA）pattern 的真實世界範例是空中交通管制系統的運作。在這個系統中，諸如飛機進入空域、天氣狀況變化與地面車輛移動等事件，會觸發特定回應，例如改變飛行路徑、排程登機門指派，以及更新跑道使用情況。這種設置實現機場營運高度高效、具回應性且安全的管理，反映 EDA 非同步通訊與動態事件處理的核心原則。

用白話來說

> Event-Driven Architecture 是一種設計模式，其中系統行為由特定事件的發生所決定，實現動態、高效且解耦的回應。

維基百科說

> 事件驅動架構（EDA）是一種關於事件產生與偵測的軟體架構範式。

架構圖

![EDA 架構圖](./etc/eda-architecture-diagram.png)

## Java Event-Driven Architecture 的程式範例

本模組中的 Event-Driven Architecture（EDA）pattern 使用數個關鍵類別與概念實作：

* Event：這是一個代表事件的抽象類別。它是系統中所有可能發生事件類型的基礎類別。
* UserCreatedEvent 與 UserUpdatedEvent：這些是擴展 Event 類別的具體類別。它們代表系統中可能發生的特定事件類型，也就是使用者的建立與更新。
* EventDispatcher：這個類別負責把事件分派給各自的處理器。它維護事件類型到處理器的對應。
* UserCreatedEventHandler 與 UserUpdatedEventHandler：這些分別是 UserCreatedEvent 與 UserUpdatedEvent 的處理器類別。它們包含這些事件發生時要執行的邏輯。

首先，我們定義 `Event` 抽象類別，以及具體事件類別 `UserCreatedEvent` 與 `UserUpdatedEvent`。

```java
public abstract class Event {
  // Event related properties and methods
}
```

```java
public class UserCreatedEvent extends Event {
  private User user;

  public UserCreatedEvent(User user) {
    this.user = user;
  }

  public User getUser() {
    return user;
  }
}
```

```java
public class UserUpdatedEvent extends Event {
  private User user;

  public UserUpdatedEvent(User user) {
    this.user = user;
  }

  public User getUser() {
    return user;
  }
}
```

接著，我們定義事件處理器 `UserCreatedEventHandler` 與 `UserUpdatedEventHandler`。

```java
public class UserCreatedEventHandler {
  public void onUserCreated(UserCreatedEvent event) {
    // Logic to execute when a UserCreatedEvent occurs
  }
}
```

```java
public class UserUpdatedEventHandler {
  public void onUserUpdated(UserUpdatedEvent event) {
    // Logic to execute when a UserUpdatedEvent occurs
  }
}
```

然後，我們定義負責把事件分派給各自處理器的 `EventDispatcher` 類別。

```java
public class EventDispatcher {
  private Map<Class<? extends Event>, List<Consumer<Event>>> handlers = new HashMap<>();

  public <E extends Event> void registerHandler(Class<E> eventType, Consumer<E> handler) {
    handlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler::accept);
  }

  public void dispatch(Event event) {
    List<Consumer<Event>> eventHandlers = handlers.get(event.getClass());
    if (eventHandlers != null) {
      eventHandlers.forEach(handler -> handler.accept(event));
    }
  }
}
```

最後，我們在主應用程式中示範如何使用這些類別。

```java
public class App {
  public static void main(String[] args) {
    // Create an EventDispatcher
    EventDispatcher dispatcher = new EventDispatcher();

    // Register handlers for UserCreatedEvent and UserUpdatedEvent
    dispatcher.registerHandler(UserCreatedEvent.class, new UserCreatedEventHandler()::onUserCreated);
    dispatcher.registerHandler(UserUpdatedEvent.class, new UserUpdatedEventHandler()::onUserUpdated);

    // Create a User
    User user = new User("iluwatar");

    // Dispatch UserCreatedEvent
    dispatcher.dispatch(new UserCreatedEvent(user));

    // Dispatch UserUpdatedEvent
    dispatcher.dispatch(new UserUpdatedEvent(user));
  }
}
```

執行範例會產生以下主控台輸出：

```
22:15:19.997 [main] INFO com.iluwatar.eda.handler.UserCreatedEventHandler -- User 'iluwatar' has been Created!
22:15:20.000 [main] INFO com.iluwatar.eda.handler.UserUpdatedEventHandler -- User 'iluwatar' has been Updated!
```

這個範例示範 Event-Driven Architecture pattern，其中事件的發生驅動程式的流程。系統被設計為在事件發生時作出回應，這實現元件之間高度的靈活性與解耦。

## 何時在 Java 中使用 Event-Driven Architecture Pattern

在以下情況使用事件驅動架構

* 變更偵測至關重要的系統。
* 需要即時功能與反應式系統的應用程式。
* 需要高效處理高吞吐量與零星負載的系統。
* 當與微服務整合以強化敏捷性與可擴展性時。

## Java Event-Driven Architecture Pattern 的真實世界應用

* 即時資料處理應用程式。
* 金融領域的複雜事件處理系統，例如股票交易平台。
* 用於動態裝置與資訊管理的 IoT 系統。
* Chargify，一個計費 API，透過各種事件公開付款活動(https://docs.chargify.com/api-events)
* Amazon 的 AWS Lambda，讓你能回應事件執行程式碼，例如 Amazon S3 bucket 的變更、Amazon DynamoDB 資料表的更新，或你的應用程式或裝置產生的自訂事件。(https://aws.amazon.com/lambda)
* MySQL 依事件執行觸發器，例如資料庫資料表上的插入與更新事件。

## Event-Driven Architecture Pattern 的效益與取捨

效益：

* 可擴展性：以非同步處理高效處理波動的負載。
* 靈活性與敏捷性：新的事件類型與事件消費者能以對既有元件最小的影響加入。
* 回應性：透過解耦事件處理與狀態管理，提升回應性。

取捨：

* 追蹤複雜度：因鬆散耦合與非同步行為，除錯與追蹤可能具挑戰性。
* 對訊息系統的依賴：高度依賴健全的訊息基礎設施。
* 事件一致性：需要謹慎設計來處理事件順序與一致性。

## 相關 Java 設計模式

* Microservices Architecture：常與 EDA 一起使用，以強化敏捷性與可擴展性。
* Publish/Subscribe：EDA 內用於事件生產者與消費者之間訊息傳遞的常見模式。

## 參考資料與致謝

* [Patterns of Enterprise Application Architecture](https://amzn.to/3Q3vBki)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/49Aljz0)
* [Reactive Messaging Patterns With the Actor Model: Applications and Integration in Scala and Akka](https://amzn.to/3UeoBUa)
* [What is an Event-Driven Architecture (Amazon)](https://aws.amazon.com/event-driven-architecture/)
