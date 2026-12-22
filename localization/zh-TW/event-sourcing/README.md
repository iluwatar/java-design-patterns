---
title: "Java 的 Event Sourcing 模式：為穩健系統建立不可變的歷史紀錄"
shortTitle: Event Sourcing
description: "探索 Java 中的 Event Sourcing 設計模式。了解它如何將狀態變更儲存為事件，並為複雜應用程式帶來效益。查看 Java Design Patterns 上的範例與說明。"
category: Architectural
language: zh-TW
tag:
  - Decoupling
  - Event-driven
  - Fault tolerance
  - Messaging
  - Persistence
  - Scalability
  - Transactions
head:
  - - meta
    - name: keywords
      content:
---

## 又稱為

* Event Logging
* Event Streaming

## Event Sourcing 設計模式的意圖

Event Sourcing 是一種設計模式，主張將狀態變更儲存為一連串事件。與其更新資料庫中的一筆紀錄，不如將所有變更都儲存為個別事件；重播這些事件時，就能重建應用程式在任一時間點的狀態。

## 以真實世界範例詳細說明 Event Sourcing 模式

真實世界範例

> 想像一個追蹤使用者帳戶所有交易的銀行應用程式。在這個系統中，每一筆存款、提款與轉帳都會作為個別事件記錄在事件日誌中。與其只是更新目前的帳戶餘額，每一筆交易都會儲存為一個獨立事件。這種做法讓銀行能保存所有帳戶活動的完整且不可變的歷史紀錄。若出現差異，銀行可以重播事件序列，重建帳戶在任一時間點的狀態。這提供了穩健的稽核軌跡，有助於除錯，並支援交易回滾與歷史資料分析等功能。

白話說明

> Event Sourcing 將所有狀態變更記錄為一連串不可變事件，以確保可靠的狀態重建與可稽核性。

[Microsoft 的文件](https://learn.microsoft.com/en-us/azure/architecture/patterns/event-sourcing) 指出

> Event Sourcing 模式定義了一種處理資料操作的方式，其驅動力是一連串事件，每個事件都記錄在一個僅可附加（append-only）的儲存中。應用程式程式碼會將一連串事件傳送到事件儲存區（event store）並加以持久化，這些事件以命令式描述資料上已發生的每個動作。每個事件代表資料的一組變更（例如 AddedItemToOrder）。

架構圖

![Event Sourcing 架構圖](./etc/event-sourcing-architecture-diagram.png)

## Java 中 Event Sourcing 模式的程式範例

在這個程式範例中，我們在銀行帳戶之間轉移一些金額。

`Event` 類別管理一個事件佇列，並控制執行緒操作以進行非同步處理。每個事件都可以視為一項會影響系統狀態的狀態變更。

```java
public class Event {
    private static final Event INSTANCE = new Event();

    private static final int MAX_PENDING = 16;

    private int headIndex;

    private int tailIndex;

    private volatile Thread updateThread = null;

    private final EventMessage[] pendingEvents = new EventMessage[MAX_PENDING];

    Event() {}

    public static Event getInstance() {
        return INSTANCE;
    }
}
```

`triggerEvent` 方法是建立事件的地方。每當觸發一個事件時，就會建立該事件並將其加入佇列。這個事件包含狀態變更的詳細資訊。

```java
public void triggerEvent(EventMessage eventMessage) {
    init();
    for(var i = headIndex; i != tailIndex; i = (i + 1) % MAX_PENDING) {
        var pendingEvent = getPendingEvents()[i];
        if(pendingEvent.equals(eventMessage)) {
            return;
        }
    }
    getPendingEvents()[tailIndex] = eventMessage;
    tailIndex = (tailIndex + 1) % MAX_PENDING;
}
```

`init` 與 `startThread` 方法確保執行緒正確初始化並執行。`stopService` 方法用於在不再需要執行緒時將其停止。這些方法管理用來處理事件的執行緒的生命週期。

```java
public synchronized void stopService() throws InterruptedException {
    if(updateThread != null) {
        updateThread.interrupt();
        updateThread.join();
        updateThread = null;
    }
}

public synchronized boolean isServiceRunning() {
    return updateThread != null && updateThread.isAlive();
}

public void init() {
    if(updateThread == null) {
        updateThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                update();
            }
        });
        startThread();
    }
}

private synchronized void startThread() {
    if (!updateThread.isAlive()) {
        updateThread.start();
        headIndex = 0;
        tailIndex = 0;
    }
}
```

這個範例由 `App` 類別及其 `main` 方法驅動。

```java
@Slf4j
public class App {

  public static final int ACCOUNT_OF_DAENERYS = 1;

  public static final int ACCOUNT_OF_JON = 2;

  public static void main(String[] args) {

    var eventProcessor = new DomainEventProcessor(new JsonFileJournal());

    LOGGER.info("Running the system first time............");
    eventProcessor.reset();

    LOGGER.info("Creating the accounts............");

    eventProcessor.process(new AccountCreateEvent(
        0, new Date().getTime(), ACCOUNT_OF_DAENERYS, "Daenerys Targaryen"));

    eventProcessor.process(new AccountCreateEvent(
        1, new Date().getTime(), ACCOUNT_OF_JON, "Jon Snow"));

    LOGGER.info("Do some money operations............");

    eventProcessor.process(new MoneyDepositEvent(
        2, new Date().getTime(), ACCOUNT_OF_DAENERYS, new BigDecimal("100000")));

    eventProcessor.process(new MoneyDepositEvent(
        3, new Date().getTime(), ACCOUNT_OF_JON, new BigDecimal("100")));

    eventProcessor.process(new MoneyTransferEvent(
        4, new Date().getTime(), new BigDecimal("10000"), ACCOUNT_OF_DAENERYS,
        ACCOUNT_OF_JON));

    LOGGER.info("...............State:............");
    LOGGER.info(AccountAggregate.getAccount(ACCOUNT_OF_DAENERYS).toString());
    LOGGER.info(AccountAggregate.getAccount(ACCOUNT_OF_JON).toString());

    LOGGER.info("At that point system had a shut down, state in memory is cleared............");
    AccountAggregate.resetState();

    LOGGER.info("Recover the system by the events in journal file............");

    eventProcessor = new DomainEventProcessor(new JsonFileJournal());
    eventProcessor.recover();

    LOGGER.info("...............Recovered State:............");
    LOGGER.info(AccountAggregate.getAccount(ACCOUNT_OF_DAENERYS).toString());
    LOGGER.info(AccountAggregate.getAccount(ACCOUNT_OF_JON).toString());
  }
}
```

執行範例會產生以下主控台輸出。

```
22:40:47.982 [main] INFO com.iluwatar.event.sourcing.app.App -- Running the system first time............
22:40:47.984 [main] INFO com.iluwatar.event.sourcing.app.App -- Creating the accounts............
22:40:47.985 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.089 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.090 [main] INFO com.iluwatar.event.sourcing.app.App -- Do some money operations............
22:40:48.090 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.095 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.099 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.099 [main] INFO com.iluwatar.event.sourcing.domain.Account -- Some external api for only realtime execution could be called here.
22:40:48.101 [main] INFO com.iluwatar.event.sourcing.app.App -- ...............State:............
22:40:48.104 [main] INFO com.iluwatar.event.sourcing.app.App -- Account{accountNo=1, owner='Daenerys Targaryen', money=90000}
22:40:48.104 [main] INFO com.iluwatar.event.sourcing.app.App -- Account{accountNo=2, owner='Jon Snow', money=10100}
22:40:48.104 [main] INFO com.iluwatar.event.sourcing.app.App -- At that point system had a shut down, state in memory is cleared............
22:40:48.104 [main] INFO com.iluwatar.event.sourcing.app.App -- Recover the system by the events in journal file............
22:40:48.124 [main] INFO com.iluwatar.event.sourcing.app.App -- ...............Recovered State:............
22:40:48.124 [main] INFO com.iluwatar.event.sourcing.app.App -- Account{accountNo=1, owner='Daenerys Targaryen', money=90000}
22:40:48.124 [main] INFO com.iluwatar.event.sourcing.app.App -- Account{accountNo=2, owner='Jon Snow', money=10100}
```

在這個範例中，系統狀態可以在任一時間點透過重播佇列中的事件來重建。這是 Event Sourcing 模式的一項關鍵特性。

## 何時在 Java 中使用 Event Sourcing 模式

* 在完整稽核軌跡與歷史變更至關重要的系統中。
* 在應用程式狀態由一連串變更推導而出的複雜領域中。
* 對於受益於高可用性與可擴展性的系統，因為 Event Sourcing 本身就很適合分散式系統。

## Java 中 Event Sourcing 模式的真實世界應用

* 金融系統，用於追蹤隨時間變化的交易與帳戶餘額。
* 電子商務應用程式，用於訂單與庫存管理。
* 即時資料處理系統，其中事件一致性與可重播性至關重要。
* [The LMAX Architecture](https://martinfowler.com/articles/lmax.html)

## Event Sourcing 模式的效益與取捨

效益：

* 可稽核性：狀態的每一項變更都會被記錄，允許全面稽核。
* 可重播性：事件可以重新處理，以重建歷史狀態或移至新狀態。
* 可擴展性：事件可以非同步且平行地處理。

取捨

* 複雜度：實作與維護一個採用事件溯源的系統可能會引入額外的複雜度。
* 事件儲存大小：儲存每一項狀態變更可能導致龐大的資料量。
* 事件版本控制：事件結構隨時間的變化需要謹慎處理，以確保系統完整性。

## 相關 Java 設計模式

* [Command Query Responsibility Segregation (CQRS)](https://java-design-patterns.com/patterns/cqrs/)：常與 Event Sourcing 一起使用，以分離讀寫職責，提升效能與可擴展性。
* Snapshot：用於最佳化 Event Sourcing 系統，定期儲存目前狀態，以避免重播一長串事件。

## 參考資料與致謝

* [Building Microservices: Designing Fine-Grained Systems](https://amzn.to/443WfiS)
* [Implementing Domain-Driven Design](https://amzn.to/3JgvA8V)
* [Patterns, Principles, and Practices of Domain-Driven Design](https://amzn.to/3VVhfWX)
* [Event Sourcing (Martin Fowler)](https://martinfowler.com/eaaDev/EventSourcing.html)
* [Event Sourcing pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/patterns/event-sourcing)
