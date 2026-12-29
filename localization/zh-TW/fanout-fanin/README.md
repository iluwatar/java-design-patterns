---
title: "Java 中的 Fan-Out Fan-In 模式：最大化並行度以高效處理資料"
shortTitle: Fan-Out/Fan-In
description: "了解 Java 中的 Fan-Out/Fan-In 設計模式如何最佳化並行度與處理效率。探索真實世界的範例、詳細說明與程式實作。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Data processing
  - Decoupling
  - Scalability
---

## 別名

* Scatter-Gather

## Fan-Out/Fan-In 設計模式的意圖

Java 中的 Fan-Out/Fan-In 設計模式旨在提升並行度並最佳化處理時間，方法是將一項任務拆分為多個可平行處理的子任務（fan-out），然後將這些子任務的結果合併為單一成果（fan-in）。

## Fan-Out/Fan-In 模式的詳細說明與真實世界範例

真實世界範例

> Java 中 Fan-Out/Fan-In 模式的一個真實世界範例是 UberEats 或 DoorDash 這類食物外送服務。當顧客下單時，服務（fan-out）會將個別任務發送給不同的餐廳，以準備各種餐點。每家餐廳獨立作業，準備訂單中屬於自己的部分。當所有餐廳都完成任務後，外送服務（fan-in）會將不同餐廳的餐點彙總成單一訂單，確保所有物品一起送達顧客手中。這種平行處理提升了效率，並確保及時送達。

簡單來說

> Fan-Out/Fan-In 模式將任務分散到多個並行程序或執行緒，然後彙總結果。

Wikipedia 的說法

> 在訊息導向中介軟體中，fan-out 模式透過平行地將訊息傳送到一個或多個目的地、而不等待回應，來建立資訊交換的模型。這讓一個程序能同時將任務分散給多個接收者。
>
> 另一方面，fan-in 的概念通常是指多個輸入的彙總。在數位電子學中，它描述一個邏輯閘能處理的輸入數量。將這些概念結合，軟體工程中的 Fan-Out/Fan-In 模式涉及分散任務（fan-out），然後彙總結果（fan-in）。

序列圖

![Fan-Out/Fan-In 流程圖](./etc/fan-out-fan-in-flowchart.png)

## Java 中 Fan-Out/Fan-In 模式的程式範例

所提供的實作涉及一個數字清單，目標是將它們平方並彙總結果。`FanOutFanIn` 類別接收以 `SquareNumberRequest` 物件表示的數字清單，以及一個 `Consumer` 實例，該實例會在請求完成時收集平方後的結果。每個 `SquareNumberRequest` 都會以隨機延遲將其數字平方，模擬一個在不可預測時間完成的長時間執行程序。`Consumer` 實例會在不同時間、隨著各種 `SquareNumberRequest` 物件的結果變得可用時，收集這些結果。

以下是 Java 中的 `FanOutFanIn` 類別，它透過非同步分散請求來示範 Fan-Out/Fan-In 模式。

```java
public class FanOutFanIn {
    public static Long fanOutFanIn(final List<SquareNumberRequest> requests, final Consumer consumer) {

        ExecutorService service = Executors.newFixedThreadPool(requests.size());

        // fanning out
        List<CompletableFuture<Void>> futures = requests
                .stream()
                .map(request -> CompletableFuture.runAsync(() -> request.delayedSquaring(consumer), service))
                .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return consumer.getSumOfSquaredNumbers().get();
    }
}
```

`Consumer` 用作一個 callback 類別，會在請求完成時被呼叫。它會彙總所有請求的結果。

```java
public class Consumer {

    private final AtomicLong sumOfSquaredNumbers;

    Consumer(Long init) {
        sumOfSquaredNumbers = new AtomicLong(init);
    }

    public Long add(final Long num) {
        return sumOfSquaredNumbers.addAndGet(num);
    }
}
```

請求以 `SquareNumberRequest` 表示，它會以隨機延遲將數字平方，並在平方完成後呼叫 `Consumer`。

```java
public class SquareNumberRequest {

    private final Long number;

    public void delayedSquaring(final Consumer consumer) {

        var minTimeOut = 5000L;

        SecureRandom secureRandom = new SecureRandom();
        var randomTimeOut = secureRandom.nextInt(2000);

        try {
            // this will make the thread sleep from 5-7s.
            Thread.sleep(minTimeOut + randomTimeOut);
        } catch (InterruptedException e) {
            LOGGER.error("Exception while sleep ", e);
            Thread.currentThread().interrupt();
        } finally {
            consumer.add(number * number);
        }
    }
}
```

以下是包含 main 方法、用來驅動範例的 App 類別。

```java
public static void main(String[] args) {
    final List<Long> numbers = Arrays.asList(1L, 3L, 4L, 7L, 8L);

    LOGGER.info("Numbers to be squared and get sum --> {}", numbers);

    final List<SquareNumberRequest> requests =
        numbers.stream().map(SquareNumberRequest::new).toList();

    var consumer = new Consumer(0L);

    // Pass the request and the consumer to fanOutFanIn or sometimes referred as Orchestrator
    // function
    final Long sumOfSquaredNumbers = FanOutFanIn.fanOutFanIn(requests, consumer);

    LOGGER.info("Sum of all squared numbers --> {}", sumOfSquaredNumbers);
}
```

執行範例會產生以下主控台輸出。

```
06:52:04.622 [main] INFO com.iluwatar.fanout.fanin.App -- Numbers to be squared and get sum --> [1, 3, 4, 7, 8]
06:52:11.465 [main] INFO com.iluwatar.fanout.fanin.App -- Sum of all squared numbers --> 139
```

## 何時在 Java 中使用 Fan-Out/Fan-In 模式

Java 中的 Fan-Out/Fan-In 設計模式適用於任務可拆分並平行執行的情境，特別適合資料處理、批次處理，以及需要彙總來自不同來源之結果的情況。

## Fan-Out/Fan-In 模式 Java 教學

* [Fan-out/fan-in scenario in Durable Functions - Cloud backup example (Microsoft)](https://docs.microsoft.com/en-us/azure/azure-functions/durable/durable-functions-cloud-backup)
* [Understanding Azure Durable Functions - Part 8: The Fan Out/Fan In Pattern (Don't Code Tired)](http://dontcodetired.com/blog/post/Understanding-Azure-Durable-Functions-Part-8-The-Fan-OutFan-In-Pattern)
* [Understanding the Fan-Out/Fan-In API Integration Pattern (DZone)](https://dzone.com/articles/understanding-the-fan-out-fan-in-api-integration-p)

## Java 中 Fan-Out/Fan-In 模式的真實世界應用

* Java 中的 Fan-Out/Fan-In 模式廣泛用於大規模資料處理應用程式。
* 需要在傳回回應前彙總多個來源的服務，例如分散式快取或負載平衡系統。

## Fan-Out/Fan-In 模式的優點與取捨

優點：

* 透過平行處理提升效能。
* 提高系統的回應速度。
* 高效利用多核心處理器架構。

取捨：

* 錯誤處理的複雜度增加。
* 任務同步與結果彙總可能帶來額外開銷。
* 依賴底層基礎設施支援並行執行的能力。

## 相關的 Java 設計模式

* MapReduce：與 Fan-Out/Fan-In 類似，MapReduce 也涉及將任務分散給多個 worker（map）並彙總結果（reduce），這在處理大型資料集時特別有用。
* [Command](https://java-design-patterns.com/patterns/command/)：Command 模式促進 sender 與 receiver 的解耦，類似 Fan-Out/Fan-In 將任務提交與任務處理解耦的方式。
* [Producer-Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：與 Fan-Out/Fan-In 協同運作，方法是組織任務執行，讓 producer 分散任務、由多個 consumer 處理，然後合併結果，提升資料處理的吞吐量與效率。

## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/3vXytsb)
* [Patterns of Enterprise Application Architecture](https://amzn.to/49QQcPD)
