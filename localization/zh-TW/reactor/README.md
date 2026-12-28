---
title: "Java 的 Reactor 模式：掌握非阻塞事件驅動架構"
shortTitle: Reactor
description: "探索 Java 的 Reactor 模式：了解這種並行模型如何用單一執行緒處理多個同時進行的 I/O 操作，藉此提升效能與可擴展性。非常適合正在打造高效能網路應用程式的開發者。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Event-driven
  - Fault tolerance
  - Messaging
  - Reactive
  - Scalability
  - Synchronization
  - Thread management
---

## 又稱為

* Dispatcher
* Notifier

## Reactor 設計模式的意圖

Reactor 模式旨在使用單一或有限數量的執行緒，高效率地處理並行的服務請求，是非同步、事件驅動系統的基石。

## Reactor 模式的詳細說明與真實世界範例

真實世界範例

> 這個設計模式就像忙碌廚房裡的主廚，展現它管理高可擴展性需求、並在多執行緒環境中維持高效率任務分配的能力。不是每位廚師一次只處理一張訂單，而是由一位主廚擔任派發者。主廚接收所有訂單，並決定哪位廚師負責每張訂單的哪一部分，確保所有廚師都被有效運用。這樣一來，廚房就能同時處理許多訂單，確保餐點快速且有效率地備好，不會有任何一位廚師成為瓶頸。這種安排就像 Reactor 模式，主廚將任務（事件）派發給各個廚師（事件處理器），以並行處理多個任務。

用白話來說

> Reactor 模式使用單一或有限數量的執行緒，將多個並行的服務請求派發給適當的事件處理器，藉此高效率地處理這些請求。

Wikipedia 說

> reactor 軟體設計模式是一種事件處理策略，能並行回應許多潛在的服務請求。這個模式的核心元件是事件迴圈，它在單一執行緒或程序中運行，負責解多工（demultiplex）傳入的請求，並將它們派發給正確的請求處理器。

循序圖

![Reactor 循序圖](./etc/reactor-sequence-diagram.png)

## Java Reactor 模式的程式範例

Reactor 設計模式是一種並行模型，使用單一或有限數量的執行緒，高效率地處理多個同時進行的 I/O 操作。當應用程式需要處理多個用戶端同時傳送的服務請求時，它特別有用。

在給定的程式碼中，Reactor 模式是使用 Java 的 NIO（Non-blocking I/O，非阻塞 I/O）框架實作的。程式碼中這個模式的關鍵元件包括：

1. **Reactor**：這是事件迴圈，負責解多工傳入的請求，並將它們派發給適當的處理器。在我們的範例中，`NioReactor` 就是 reactor。

2. **Dispatcher**：負責管理由事件觸發的任務的執行。在我們的範例中，`Dispatcher` 是派發者，而 `ThreadPoolDispatcher` 是它的一個具體實作。

3. **Handles**：這些是 reactor 管理的資源。它們與特定事件相關聯，reactor 用它們來辨識事件應該派發給哪些事件處理器。在我們的範例中，`AbstractNioChannel` 代表一個 handle。

4. **Event Handlers**：這些與特定 handle 相關聯，負責處理發生在那些 handle 上的事件。在我們的範例中，`ChannelHandler` 是事件處理器，而 `LoggingHandler` 是它的一個具體實作。

5. **Synchronous Event Demultiplexer**：這是一個系統層級的元件（未顯示在程式碼中），提供一個阻塞呼叫，等待任何 handle 上發生事件。在我們的範例中，這是 Java NIO 框架的一部分。

6. **Concrete Event Handlers**：這些是事件處理器的應用程式專屬實作。在我們的範例中，`LoggingHandler` 是一個具體事件處理器。

7. **Initiation Dispatcher**：這是一個元件，負責初始化事件處理器與 handle 之間的關聯。在我們的範例中，這是由 `NioReactor` 類別中的 `registerChannel` 方法完成的。

**第 1 部分：建立 Dispatcher**

我們範例的第一部分是建立一個派發者。派發者負責管理由事件觸發的任務的執行。

```java
// Create a dispatcher
Dispatcher dispatcher = new ThreadPoolDispatcher(2);
```

在這段程式碼中，我們建立了一個有 2 個執行緒的 `ThreadPoolDispatcher`。這個派發者會使用執行緒池來執行任務。

**第 2 部分：建立 Reactor**

接著，我們用派發者建立一個 reactor。reactor 是 Reactor 模式的核心元件。它在事件迴圈中等待註冊到它身上的多個通道發生事件，並將它們派發給適當的處理器。

```java
// Create a reactor with the dispatcher
NioReactor reactor = new NioReactor(dispatcher);
```

在這裡，我們建立了一個 `NioReactor`，並將先前建立的派發者傳入它的建構子。

**第 3 部分：建立 Handler**

現在，我們建立一個用來處理事件的處理器。處理器負責處理發生在通道上的事件。

```java
// Create a handler for handling events
ChannelHandler loggingHandler = new LoggingHandler();
```

在這段程式碼中，我們建立了一個 `LoggingHandler`。這個處理器會記錄發生在通道上的事件。

**第 4 部分：將通道註冊到 Reactor**

接著，我們將通道註冊到 reactor。這些通道是 reactor 將要處理的事件的來源。

```java
// Register channels with the reactor
reactor.registerChannel(new NioServerSocketChannel(16666, loggingHandler));
reactor.registerChannel(new NioDatagramChannel(16668, loggingHandler));
```

在這裡，我們將一個 `NioServerSocketChannel` 和一個 `NioDatagramChannel` 註冊到 reactor。這些通道與我們先前建立的 `LoggingHandler` 相關聯。

**第 5 部分：啟動 Reactor**

最後，我們啟動 reactor。啟動之後，reactor 就開始監聽已註冊通道上的事件。

```java
// Start the reactor
reactor.start();
```

在這段程式碼中，我們啟動了 reactor。從這一刻起，reactor 將開始處理來自已註冊通道的事件。

**第 6 部分：建立 App 類別**

`App` 類別是我們應用程式的進入點。它建立 reactor、註冊通道，並啟動 reactor。

```java
public class App {

    public static void main(String[] args) {
        // Create a dispatcher
        Dispatcher dispatcher = new ThreadPoolDispatcher(2);

        // Create a reactor with the dispatcher
        NioReactor reactor = new NioReactor(dispatcher);

        // Create a handler for handling events
        ChannelHandler loggingHandler = new LoggingHandler();

        // Register channels with the reactor
        reactor.registerChannel(new NioServerSocketChannel(16666, loggingHandler));
        reactor.registerChannel(new NioDatagramChannel(16668, loggingHandler));

        // Start the reactor
        reactor.start();
    }
}
```

在這段程式碼中，我們建立了一個 `App` 類別的實例。在 `main` 方法裡，我們遵循與先前相同的步驟：建立派發者、用派發者建立 reactor、建立處理器、將通道註冊到 reactor，最後啟動 reactor。

這個 `App` 類別示範了應用程式如何與 reactor 互動。它設定必要的元件（派發者、reactor、處理器、通道）並啟動 reactor。reactor 啟動之後，它會使用指定的處理器來處理來自已註冊通道的事件。

執行程式碼會產生以下輸出：

```
09:50:08.317 [main] INFO com.iluwatar.reactor.framework.NioServerSocketChannel -- Bound TCP socket at port: 16666
09:50:08.320 [main] INFO com.iluwatar.reactor.framework.NioServerSocketChannel -- Bound TCP socket at port: 16667
09:50:08.323 [main] INFO com.iluwatar.reactor.framework.NioDatagramChannel -- Bound UDP socket at port: 16668
09:50:08.324 [main] INFO com.iluwatar.reactor.framework.NioDatagramChannel -- Bound UDP socket at port: 16669
09:50:08.324 [pool-2-thread-1] INFO com.iluwatar.reactor.framework.NioReactor -- Reactor started, waiting for events...
```

以上就是我們對 Reactor 設計模式的詳細說明。Reactor 模式讓我們能使用單一或有限數量的執行緒，高效率地處理多個同時進行的 I/O 操作。

## 何時在 Java 中使用 Reactor 模式

在伺服器端應用程式需要低延遲與高吞吐量的情境中採用 Reactor 模式，它是現代網路框架與網頁伺服器不可或缺的策略。

## Reactor 模式在 Java 中的真實世界應用

* Netty：一個非同步事件驅動的網路應用程式框架，用於快速開發可維護、高效能的協定伺服器與用戶端。
* Akka：一個在 JVM 上打造並行、分散式且具容錯能力應用程式的工具組與執行環境。
* Java NIO（New I/O）：提供非阻塞 I/O 操作，讓單一執行緒能管理多個通道。

## Reactor 模式的優點與取捨

優點：

* 透過高效率地處理多個同時進行的連線，提升應用程式效能。
* 使用少量執行緒處理許多 I/O 操作，減少資源消耗。
* 讓應用程式能以最少的執行緒服務許多用戶端，強化可擴展性。

取捨：

* 管理狀態與事件處理的複雜度增加。
* 除錯與維護非同步程式碼可能很有挑戰性。
* 在確保執行緒安全與避免競爭條件（race condition）方面可能有困難。

## 相關的 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：Reactor 使用 Observer 模式來處理事件，當事件處理器收到變更通知時便會處理。
* Proactor：與 Reactor 類似，但它處理的是非同步 I/O 完成事件，而不是就緒（readiness）事件。
* [Command](https://java-design-patterns.com/patterns/command/)：將請求封裝成物件，讓請求可以被參數化與排入佇列。
  
## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
* [Reactive Programming with RxJava: Creating Asynchronous, Event-Based Applications](https://amzn.to/4dNTLJC)
* [Scalable IO in Java - Doug Lea](http://gee.cs.oswego.edu/dl/cpjslides/nio.pdf)
* [Reactor - An Object Behavioral Pattern for Demultiplexing and Dispatching Handles for Synchronous Events (Douglas C. Schmidt)](https://www.dre.vanderbilt.edu/~schmidt/PDF/Reactor.pdf)
