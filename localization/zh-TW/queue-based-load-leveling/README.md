---
title: "Java Queue-Based Load Leveling Pattern：平衡工作負載以達成可擴充效能"
shortTitle: Queue-Based Load Leveling
description: "透過我們的完整指南，掌握 Java 中的 Queue-Based Load Leveling pattern。了解如何運用有效的非同步緩衝技術，提升系統韌性、高效管理工作負載並防止過載。"
category: Resilience
language: zh-TW
tag:
  - Asynchronous
  - Buffering
  - Decoupling
  - Fault tolerance
  - Messaging
  - Scalability
  - Synchronization
  - Thread management
---

## 別名

* Load Leveling
* Message Queuing

## Queue-Based Load Leveling 設計模式的意圖

Queue-Based Load Leveling pattern 在 Java 中運用佇列，有效地在生產者與消費者之間分配工作負載，熟練地管理系統負載平衡，提升系統效能與可擴充性。

## Queue-Based Load Leveling Pattern 的詳細說明與真實世界範例

真實世界範例

> 在實務情境中，就像一家忙碌的餐廳，Queue-Based Load Leveling 是一種系統最佳化策略，將訂單有系統地排入佇列，以維持高服務品質與效率。在尖峰時段，若立即服務所有顧客，廚房將不堪負荷，導致漫長的等待時間與訂單可能出錯。為了管理這一點，餐廳使用取票機實作以佇列為基礎的負載平衡系統。
>
> 當顧客下單時，他們會收到號碼牌，訂單也被放入佇列。廚房員工接著依照收到訂單的順序，一次處理一筆。這確保廚房能以可管理的節奏處理工作負載，防止過載並維持服務品質。顧客可以舒適地等待，知道他們的訂單正在排隊，即使在最忙碌的時候也會被有效率地處理。

用白話來說

> Queue-Based Load Leveling 是一種設計模式，使用佇列管理並平衡生產者與消費者之間的工作負載，防止系統過載並確保處理順暢。

Wikipedia 說

> 訊息佇列是程序間通訊（IPC）與執行緒間通訊的重要元件，使用佇列管理訊息的傳遞。它們有助於將生產者與消費者解耦，允許非同步處理，這是 Queue-Based Load Leveling pattern 的關鍵面向。

流程圖

![Queue-Based Load Leveling 流程圖](./etc/queue-based-load-leveling-flowchart.png)

## Java Queue-Based Load Leveling Pattern 的程式範例

Queue-Based Load Leveling pattern 有助於管理可能壓垮系統的大量、零星爆發的任務。它使用佇列作為緩衝區來保存任務，將任務產生與任務處理解耦。任務以受控的速率處理，確保最佳的負載管理與容錯，這對於維持穩健的系統架構至關重要。

首先，讓我們看看 `MessageQueue` 與 `Message` 類別。`MessageQueue` 作為緩衝區，儲存訊息，直到它們被 `ServiceExecutor` 取出。`Message` 代表待處理的任務。

```java
public class Message {
  // Message details
}
```

```java
public class MessageQueue {
  private Queue<Message> queue;

  public MessageQueue() {
    queue = new LinkedList<>();
  }

  // Method to add a message to the queue
  public void addMessage(Message message) {
    queue.add(message);
  }

  // Method to retrieve a message from the queue
  public Message getMessage() {
    return queue.poll();
  }
}
```

接著，我們有 `TaskGenerator` 類別。這個類別代表任務生產者。它產生任務並將其提交到 `MessageQueue`。

```java
public class TaskGenerator implements Runnable {
    
  private MessageQueue msgQueue;
  private int taskCount;

  public TaskGenerator(MessageQueue msgQueue, int taskCount) {
    this.msgQueue = msgQueue;
    this.taskCount = taskCount;
  }

  @Override
  public void run() {
    for (int i = 0; i < taskCount; i++) {
      Message message = new Message(); // Create a new message
      msgQueue.addMessage(message); // Add the message to the queue
    }
  }
}
```

`ServiceExecutor` 類別代表任務消費者。它從 `MessageQueue` 取出任務並加以處理。

```java
public class ServiceExecutor implements Runnable {
    
  private MessageQueue msgQueue;

  public ServiceExecutor(MessageQueue msgQueue) {
    this.msgQueue = msgQueue;
  }

  @Override
  public void run() {
    while (true) {
      Message message = msgQueue.getMessage(); // Retrieve a message from the queue
      if (message != null) {
        // Process the message
      } else {
        // No more messages to process
        break;
      }
    }
  }
}
```

最後，我們有 `App` 類別，它設定 `TaskGenerator` 與 `ServiceExecutor` 執行緒，並將它們提交到 `ExecutorService`。

```java
public class App {
  public static void main(String[] args) {
    var msgQueue = new MessageQueue();

    final var taskRunnable1 = new TaskGenerator(msgQueue, 5);
    final var taskRunnable2 = new TaskGenerator(msgQueue, 1);
    final var taskRunnable3 = new TaskGenerator(msgQueue, 2);

    final var srvRunnable = new ServiceExecutor(msgQueue);

    ExecutorService executor = Executors.newFixedThreadPool(2);
    executor.submit(taskRunnable1);
    executor.submit(taskRunnable2);
    executor.submit(taskRunnable3);
    executor.submit(srvRunnable);

    executor.shutdown();
  }
}
```

在這個範例中，`TaskGenerator` 執行緒以可變速率產生任務，並將其提交到 `MessageQueue`。`ServiceExecutor` 從佇列取出任務，並以自己的節奏處理它們，防止系統被尖峰負載壓垮。

執行應用程式會產生以下主控台輸出：

```
[main] INFO App - Submitting TaskGenerators and ServiceExecutor threads.
[main] INFO App - Initiating shutdown. Executor will shutdown only after all the Threads are completed.
[pool-1-thread-2] INFO TaskGenerator - Message-1 submitted by pool-1-thread-2
[pool-1-thread-1] INFO TaskGenerator - Message-5 submitted by pool-1-thread-1
[pool-1-thread-1] INFO TaskGenerator - Message-4 submitted by pool-1-thread-1
[pool-1-thread-2] INFO TaskGenerator - Message-2 submitted by pool-1-thread-2
[pool-1-thread-1] INFO TaskGenerator - Message-3 submitted by pool-1-thread-1
[pool-1-thread-2] INFO TaskGenerator - Message-1 submitted by pool-1-thread-2
[pool-1-thread-1] INFO TaskGenerator - Message-2 submitted by pool-1-thread-1
[pool-1-thread-2] INFO ServiceExecutor - Message-1 submitted by pool-1-thread-2 is served.
[pool-1-thread-1] INFO TaskGenerator - Message-1 submitted by pool-1-thread-1
[pool-1-thread-2] INFO ServiceExecutor - Message-5 submitted by pool-1-thread-1 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-4 submitted by pool-1-thread-1 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-2 submitted by pool-1-thread-2 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-3 submitted by pool-1-thread-1 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-1 submitted by pool-1-thread-2 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-2 submitted by pool-1-thread-1 is served.
[pool-1-thread-2] INFO ServiceExecutor - Message-1 submitted by pool-1-thread-1 is served.
[pool-1-thread-2] INFO ServiceExecutor - Service Executor: Waiting for Messages to serve .. 
[pool-1-thread-2] INFO ServiceExecutor - Service Executor: Waiting for Messages to serve .. 
[pool-1-thread-2] INFO ServiceExecutor - Service Executor: Waiting for Messages to serve .. 
[pool-1-thread-2] INFO ServiceExecutor - Service Executor: Waiting for Messages to serve .. 
[main] INFO App - Executor was shut down and Exiting.
[pool-1-thread-2] ERROR ServiceExecutor - sleep interrupted
```

## 何時在 Java 中使用 Queue-Based Load Leveling Pattern

* 當工作負載可變，且你需要確保尖峰負載不會壓垮系統時
* 在任務產生速率與消費速率不同的分散式系統中
* 用於在非同步訊息系統中將生產者與消費者解耦

## Java Queue-Based Load Leveling Pattern 的真實世界應用

* Amazon Web Services (AWS) Simple Queue Service (SQS)
* RabbitMQ
* 企業 Java 應用程式中的 Java Message Service (JMS)

## Queue-Based Load Leveling Pattern 的效益與取捨

效益：

* 將生產者與消費者解耦，允許各自以自己的節奏運作
* 透過防止過載狀況，提升系統韌性與容錯
* 允許加入更多消費者以處理增加的負載，增強可擴充性

取捨：

* 增加系統架構的複雜度
* 可能引入延遲，因為訊息需要排入與取出佇列
* 需要管理與監控額外的元件（佇列）

## 相關 Java 設計模式

* 非同步訊息傳遞：Queue-Based Load Leveling 使用非同步訊息傳遞將生產者與消費者解耦
* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)：常與 Queue-Based Load Leveling 搭配使用，透過暫時停止訊息處理來防止系統過載
* [Producer-Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：Queue-Based Load Leveling 是 Producer-Consumer pattern 的特定應用，其中佇列作為中介
* [Retry](https://java-design-patterns.com/patterns/retry/)：與 Queue-Based Load Leveling 搭配，透過重試失敗的操作來處理暫時性故障

## 參考資料與致謝

* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/3y6yv1z)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Queue-Based Load Leveling - Microsoft](https://docs.microsoft.com/en-us/azure/architecture/patterns/queue-based-load-leveling)
