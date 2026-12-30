---
title: "Java 中的 Event-Based Asynchronous 模式：掌握非阻塞系統設計"
shortTitle: Event-Based Asynchronous
description: "探索 Java 中事件導向非同步模式的最佳實務與實作方式。透過我們完整的指南與真實世界範例，提升你的程式設計技能。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Event-driven
  - Fault tolerance
  - Messaging
  - Reactive
  - Scalability
---

## 別名

* 非同步事件處理（Asynchronous Event Handling）

## Event-Based Asynchronous 設計模式的意圖

Event-Based Asynchronous 模式讓系統能處理可能需要一段時間才能完成的任務，同時不阻塞程式的執行。它透過釋放原本會被阻塞、等待任務完成的執行緒，實現更好的資源利用率。

## Event-Based Asynchronous 模式的詳細說明與真實世界範例

真實世界範例

> Event-Based Asynchronous 設計模式的一個真實世界類比是餐廳的運作方式。當顧客點餐時，服務生記下訂單並傳給廚房。服務生不會在廚房等待餐點準備好，而是繼續服務其他桌的客人。一旦廚房完成訂單，他們會發出訊號（事件）通知服務生，服務生再將餐點送給顧客。這讓服務生能有效率地處理多項任務，不必閒置等待，就像非同步程式設計平行處理任務一樣，提升整體效率與回應速度。

用白話來說

> Event-Based Asynchronous 設計模式讓任務能在背景執行，完成時透過事件通知主程式，從而在不阻塞進行中操作的情況下，提升系統效率與回應速度。

循序圖

![Event-Based Asynchronous 循序圖](./etc/event-based-asynchronous-sequence-diagram.png)

## Java 中 Event-Based Asynchronous 模式的程式範例

Event-Based Asynchronous 設計模式讓任務能在背景執行，完成時透過事件通知主程式，從而在不阻塞進行中操作的情況下，提升系統效率與回應速度。

在提供的程式碼中，我們有幾個實作此模式的關鍵類別：

- `App`：執行應用程式的主類別。它與 `EventManager` 互動，以建立、啟動、停止事件並檢查其狀態。
- `EventManager`：管理事件的生命週期，包括建立、啟動、停止事件並檢查其狀態。它維護一個從事件 ID 到 `Event` 物件的對應表。
- `Event`：代表一個事件的抽象類別。它有兩個具體子類別：`AsyncEvent` 與 `SyncEvent`。
- `AsyncEvent` 與 `SyncEvent`：分別代表非同步事件與同步事件。
- 自訂例外：當某些條件未滿足時，由 `EventManager` 拋出。

以下是這些類別如何互動的簡化程式碼範例：

```java
// Create an EventManager
EventManager eventManager = new EventManager();

// Create an asynchronous event that runs for 60 seconds
int asyncEventId = eventManager.createAsync(Duration.ofSeconds(60));

// Start the asynchronous event
eventManager.start(asyncEventId);

// Check the status of the asynchronous event
eventManager.status(asyncEventId);

// Stop the asynchronous event
eventManager.cancel(asyncEventId);
```

在此範例中，`App` 類別建立一個 `EventManager`，接著用它來建立、啟動、檢查狀態並停止一個非同步事件。`EventManager` 會建立一個 `AsyncEvent` 物件、在獨立的執行緒中啟動它、檢查其狀態，並在收到請求時停止它。

`EventManager` 類別是 Event-Based Asynchronous 模式實作的核心。它管理事件的生命週期，包括建立、啟動、停止事件並檢查其狀態。它維護一個從事件 ID 到 `Event` 物件的對應表。以下是它如何建立非同步事件的程式碼片段：

```java
public int createAsync(Duration runtime) throws MaxNumOfEventsAllowedException, LongRunningEventException {
  int id = counter.incrementAndGet();
  events.put(id, new AsyncEvent(id, runtime));
  return id;
}
```

`Event` 類別是代表一個事件的抽象類別。它有兩個具體子類別：`AsyncEvent` 與 `SyncEvent`。一個 `Event` 有一個 ID、一段執行時間（它應該執行多久）以及一個狀態（它正在執行、已完成，還是已準備好啟動）。它也有啟動與停止事件的方法。以下是 `AsyncEvent` 如何啟動的程式碼片段：

```java
@Override
public void start() {
  Thread thread = new Thread(() -> {
    try {
      handleRunStart();
      Thread.sleep(getRuntime().toMillis());
      handleRunComplete();
    } catch (InterruptedException e) {
      handleRunFailure(e.getMessage());
    }
  });
  thread.start();
}
```

在此片段中，當一個 `AsyncEvent` 被啟動時，它會在獨立的執行緒中執行，不會阻塞主執行緒。

同步事件的建立與管理方式與非同步事件類似。以下是它如何建立並管理同步事件的程式碼片段：

```java
// Create an EventManager
EventManager eventManager = new EventManager();

// Create a synchronous event that runs for 60 seconds
int syncEventId = eventManager.create(Duration.ofSeconds(60));

// Start the synchronous event
eventManager.start(syncEventId);

// Check the status of the synchronous event
eventManager.status(syncEventId);

// Stop the synchronous event
eventManager.cancel(syncEventId);
```

在 `EventManager` 類別中，同步事件是使用 `create` 方法建立的：

```java
public int create(Duration runtime) throws MaxNumOfEventsAllowedException, LongRunningEventException {
  int id = counter.incrementAndGet();
  events.put(id, new SyncEvent(id, runtime));
  return id;
}
```

`SyncEvent` 類別是 `Event` 的子類別，代表一個同步事件。當一個 `SyncEvent` 被啟動時，它會在主執行緒上執行，並阻塞主執行緒直到事件完成。以下是 `SyncEvent` 如何啟動的程式碼片段：

```java
@Override
public void start() {
  try {
    handleRunStart();
    Thread.sleep(getRuntime().toMillis());
    handleRunComplete();
  } catch (InterruptedException e) {
    handleRunFailure(e.getMessage());
  }
}
```

在此片段中，當一個 `SyncEvent` 被啟動時，它會在主執行緒上執行，阻塞主執行緒直到事件完成。這與 `AsyncEvent` 形成對比，後者會在獨立的執行緒中執行，不會阻塞主執行緒。

這些就是在此程式碼中實作的 Event-Based Asynchronous 設計模式的關鍵部分。此模式讓任務能在背景執行，完成時透過事件通知主程式，從而在不阻塞進行中操作的情況下，提升系統效率與回應速度。

## 何時在 Java 中使用 Event-Based Asynchronous 模式

* 當多個任務可以平行且獨立地處理時。
* 需要回應速度、無法承受執行緒被阻塞等待操作完成的系統。
* 使用者介面回應速度至關重要的 GUI 應用程式。
* 涉及長時間網路操作的分散式系統。

## Event-Based Asynchronous 模式在 Java 中的真實世界應用

* Java 的 GUI 函式庫（例如 JavaFX、搭配 SwingWorker 的 Swing）。
* 用於處理非同步訊息傳遞的 Java Message Service（JMS）。
* Java 的 CompletableFuture 與各種事件導向框架。

## Event-Based Asynchronous 模式的優點與取捨

優點：

* 提升應用程式的可擴展性與回應速度。
* 減少浪費在只會等待 I/O 操作的執行緒上的資源。
* 透過隔離程序執行來增強容錯能力。

取捨：

* 增加了錯誤處理的複雜度，因為錯誤可能發生在不同的執行緒或不同的時間點。
* 由於非同步程式碼執行的非線性特性，可能導致程式碼更難追蹤，並帶來除錯上的挑戰。

## 相關的 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：經常搭配使用，觀察者會在事件發生時做出反應。
* Publish/Subscribe：在事件處理機制方面相關，特別是用於元件之間的訊息傳遞與事件分發。
* [Command](https://java-design-patterns.com/patterns/command/)：可用於封裝執行一個動作或觸發一個事件所需的所有資訊。

## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/4cYY4kU)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3Uh7rW1)
* [Pro JavaFX 8: A Definitive Guide to Building Desktop, Mobile, and Embedded Java Clients](https://amzn.to/3vHUqLL)
* [Event-based Asynchronous Pattern Overview (Microsoft)](https://msdn.microsoft.com/en-us/library/wewwczdw%28v=vs.110%29.aspx?f=255&MSPPError=-2147217396)
