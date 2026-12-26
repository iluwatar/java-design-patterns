---
title: "Java 保護性暫停模式：確保關鍵區段中的安全並行"
shortTitle: 保護性暫停
description: "了解 Java 中的保護性暫停設計模式。理解它如何實作高效的並行控制，並附有真實世界範例與程式碼片段。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Resource management
  - Synchronization
  - Thread management
---

## 又稱為

* 條件式阻擋
* 暫停執行

## 保護性暫停設計模式的目的

保護性暫停模式在 Java 設計模式中，對於管理同時需要鎖與條件才能繼續進行的操作至關重要。它透過讓執行緒有效率地等待適當條件，來最佳化並行控制。

## 保護性暫停模式的詳細說明與真實世界範例

真實世界範例

> 保護性暫停模式的實際範例可以在共乘服務中看到。在這個系統中，乘客等待車輛變得可用，確保資源有效利用而無需持續檢查。當乘客請求搭乘時，該請求會被暫停，直到有駕駛變得可用。系統監控駕駛的可用狀態，一旦有駕駛準備好載送新乘客，系統便通知等待中的乘客，並恢復搭乘請求的處理。這確保乘客不會持續檢查是否有可用駕駛，且駕駛能依其可用狀態有效率地與乘客配對。

簡單來說

> 當一個執行緒等待另一個執行緒的執行結果時，會使用保護性暫停模式。

維基百科指出

> 在並行程式設計中，保護性暫停管理需要鎖與前置條件的操作，延遲執行直到前置條件滿足為止。

循序圖

![保護性暫停循序圖](./etc/guarded-suspension-sequence-diagram.png)

## Java 保護性暫停模式的程式範例

Java 中的 `GuardedQueue` 類別展示了使用保護性暫停模式的並行程式設計。它包含管理執行緒管理與同步的同步方法，示範執行緒如何等待適當條件才執行。

`GuardedQueue` 類別透過封裝一個佇列，並提供兩個同步方法 `get` 與 `put`，來示範保護性暫停模式。`get` 方法在佇列為空時等待，而 `put` 方法則將項目加入佇列，並通知任何等待中的執行緒。

```java
@Slf4j
public class GuardedQueue {
    private final Queue<Integer> sourceList = new LinkedList<>();

    // Synchronized get method waits until the queue is not empty
    public synchronized Integer get() {
        while (sourceList.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                LOGGER.error("Error occurred: ", e);
            }
        }
        return sourceList.poll();
    }

    // Synchronized put method adds an item to the queue and notifies waiting threads
    public synchronized void put(Integer e) {
        sourceList.add(e);
        notify();
    }
}
```

* `get`：此方法在 `sourceList` 為空時等待。當項目被加入且呼叫 `notify` 時，等待中的執行緒會被喚醒，繼續執行並取得項目。
* `put`：此方法將項目加入佇列，並呼叫 `notify` 喚醒任何在 `get` 方法中暫停的等待執行緒。

以下是驅動此範例的 `App` 類別：

```java
public class App {
    public static void main(String[] args) {
        GuardedQueue guardedQueue = new GuardedQueue();
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        // Thread to get from the guardedQueue
        executorService.execute(() -> {
            Integer item = guardedQueue.get();
            LOGGER.info("Retrieved: " + item);
        });

        // Simulating some delay before putting an item
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            LOGGER.error("Error occurred: ", e);
        }

        // Thread to put an item into the guardedQueue
        executorService.execute(() -> {
            guardedQueue.put(20);
            LOGGER.info("Item added to queue");
        });

        executorService.shutdown();
        try {
            executorService.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            LOGGER.error("Error occurred: ", e);
        }
    }
}
```

* `ExecutorService` 用來管理執行緒池。
* 第一個執行緒嘗試從 `GuardedQueue` 取得項目，並因佇列一開始為空而等待。
* 經過 2 秒延遲後，第二個執行緒將項目加入佇列，喚醒第一個執行緒。
* 接著第一個執行緒取得項目並記錄下來。

執行結果：

```
19:22:58.984 [pool-1-thread-1] INFO com.iluwatar.guarded.suspension.GuardedQueue -- waiting
19:23:00.993 [pool-1-thread-2] INFO com.iluwatar.guarded.suspension.GuardedQueue -- putting
19:23:00.994 [pool-1-thread-2] INFO com.iluwatar.guarded.suspension.GuardedQueue -- notifying
19:23:00.994 [pool-1-thread-1] INFO com.iluwatar.guarded.suspension.GuardedQueue -- getting
19:23:00.994 [pool-1-thread-1] INFO com.iluwatar.guarded.suspension.GuardedQueue -- Retrieved: 20
```

* 日誌輸出顯示事件的順序：第一個執行緒等待，第二個執行緒放入項目，接著第一個執行緒取得項目。這示範了保護性暫停模式的實際運作。

## 何時在 Java 中使用保護性暫停模式

此模式非常適合需要執行緒等待特定條件的情境，能促進高效的並行控制，並減少忙碌等待的額外負擔。

## Java 保護性暫停模式的真實世界應用

* 等待用戶端請求的網路伺服器。
* 生產者—消費者情境，其中消費者必須等待生產者提供資料。
* 事件驅動應用程式，其中動作只在特定事件發生後才觸發。

## 保護性暫停模式的優點與取捨

優點：

* 透過避免忙碌等待來減少 CPU 消耗。
* 透過讓動作與必要條件或資源的可用性同步，來提升系統回應性。

取捨：

* 實作複雜，特別是當需要管理多個條件時。
* 若未謹慎管理，可能發生死結。

## 相關的 Java 設計模式

* [監視器](https://java-design-patterns.com/patterns/monitor/)：兩種模式都依條件管理執行緒的同步。保護性暫停專門處理將執行緒暫停直到條件滿足為止，而監視器物件則封裝條件與互斥處理。
* [生產者—消費者](https://java-design-patterns.com/patterns/producer-consumer/)：通常使用保護性暫停來有效率地處理等待中的消費者與生產者。
* [迴避](https://java-design-patterns.com/patterns/balking/)：與保護性暫停類似，迴避模式用於執行緒檢查條件、且僅在條件有利時才繼續的情況；若條件不利，它會立即回傳或退出。此模式透過管理基於立即條件檢查、無需等待的動作，來與保護性暫停互補。

## 參考資料與致謝

* [Concurrent Programming in Java : Design Principles and Patterns](https://amzn.to/4dIBqxL)
* [Java Concurrency in Practice](https://amzn.to/3JxnXek)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/49Ke1c9)
