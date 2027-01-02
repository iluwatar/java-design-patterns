---
title: "Java 中的 Thread-Pool Executor 模式：高效管理並行任務"
shortTitle: Thread-Pool Executor
description: "透過實用範例、類別圖與實作細節，學習 Java 中的 Thread-Pool Executor 模式。了解如何
高效管理並行任務，
提升資源利用率與應用程式效能。"
category: Concurrency
language: zh-TW
tag:

- Performance
- Resource Management
- Concurrency
- Multithreading
- Scalability

---

## Thread-Pool Executor 設計模式的意圖

Thread-Pool Executor 模式維護一個工作執行緒池，以並行執行任務，
透過重複使用現有執行緒而非為每個任務建立新執行緒，來最佳化資源使用。

## Thread-Pool Executor 模式的詳細說明與真實世界範例

### 真實世界範例

> 想像一個繁忙的機場安檢站，與其為每位旅客新開一條通道，
> 不如開放固定數量的安檢通道（執行緒）來處理所有乘客。每位安檢
> 人員（執行緒）一次處理一位乘客（任務），完成後立即呼叫
> 排隊中的下一位乘客。在旅遊尖峰時段，乘客會在佇列中等待，但這個系統遠比試圖為每位
> 旅客新開一條安檢通道更有效率。機場能以一致的人力配置，
> 處理一天中起伏的旅客流量，同時最佳化
> 資源利用率與乘客吞吐量。

### 簡單來說

> Thread-Pool Executor 維護一組可重複使用的執行緒，在其生命週期中處理多個任務，
> 而不是為每個任務建立新執行緒。

### 維基百科說

> 執行緒池是一種軟體設計模式，用於在電腦程式中實現
> 並行執行。它也常被稱為複製工作者或工作團隊模型，執行緒池維護
> 多個執行緒，等待監督程式分配任務以
> 並行執行。

### 類別圖

![Thread-pool-executor 類別圖](./etc/thread-pool-executor.urm.png)

## Java 中 Thread-Pool Executor 模式的程式範例

想像一間飯店的櫃檯。

員工（執行緒池）的數量有限，但客人（任務）不斷到來。

Thread-Pool Executor 模式透過重複使用一小組執行緒，
高效處理大量請求。

```java
@Slf4j
public class HotelFrontDesk {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // Hire 3 front desk employees (threads)
        ExecutorService frontDesk = Executors.newFixedThreadPool(3);

        LOGGER.info("Hotel front desk operation started!");

        // 7 regular guests checking in (Runnable)
        for (int i = 1; i <= 7; i++) {
            String guestName = "Guest-" + i;
            frontDesk.submit(() -> {
                String employeeName = Thread.currentThread().getName();
                LOGGER.info("{} is checking in {}...", employeeName, guestName);
                try {
                    Thread.sleep(2000); // Simulate check-in time
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                LOGGER.info("{} has been successfully checked in!", guestName);
            });
        }

        // 3 VIP guests checking in (Callable with result)
        Callable<String> vipGuest1 = createVipGuest("VIP-Guest-1");
        Callable<String> vipGuest2 = createVipGuest("VIP-Guest-2");
        Callable<String> vipGuest3 = createVipGuest("VIP-Guest-3");

        Future<String> vipResult1 = frontDesk.submit(vipGuest1);
        Future<String> vipResult2 = frontDesk.submit(vipGuest2);
        Future<String> vipResult3 = frontDesk.submit(vipGuest3);

        // Shutdown after submitting all tasks
        frontDesk.shutdown();

        if (frontDesk.awaitTermination(1, TimeUnit.HOURS)) {
            // Print VIP guests' check-in results
            LOGGER.info("VIP Check-in Results:");
            LOGGER.info(vipResult1.get());
            LOGGER.info(vipResult2.get());
            LOGGER.info(vipResult3.get());
            LOGGER.info("All guests have been successfully checked in. Front desk is now closed.");
        } else {
            LOGGER.info("Check-in timeout. Forcefully shutting down the front desk.");
        }
    }

    private static Callable<String> createVipGuest(String vipGuestName) {
        return () -> {
            String employeeName = Thread.currentThread().getName();
            LOGGER.info("{} is checking in VIP guest {}...", employeeName, vipGuestName);
            Thread.sleep(1000); // VIPs are faster to check in
            return vipGuestName + " has been successfully checked in!";
        };
    }
}
```

主控台輸出如下：

```markdown
Hotel front desk operation started!
pool-1-thread-3 is checking in Guest-3...
pool-1-thread-2 is checking in Guest-2...
pool-1-thread-1 is checking in Guest-1...
Guest-2 has been successfully checked in!
Guest-1 has been successfully checked in!
Guest-3 has been successfully checked in!
pool-1-thread-2 is checking in Guest-5...
pool-1-thread-3 is checking in Guest-4...
pool-1-thread-1 is checking in Guest-6...
Guest-5 has been successfully checked in!
pool-1-thread-2 is checking in Guest-7...
Guest-4 has been successfully checked in!
pool-1-thread-3 is checking in VIP guest VIP-Guest-1...
Guest-6 has been successfully checked in!
pool-1-thread-1 is checking in VIP guest VIP-Guest-2...
pool-1-thread-3 is checking in VIP guest VIP-Guest-3...
Guest-7 has been successfully checked in!
VIP Check-in Results:
VIP-Guest-1 has been successfully checked in!
VIP-Guest-2 has been successfully checked in!
VIP-Guest-3 has been successfully checked in!
All guests have been successfully checked in. Front desk is now closed.
```

**注意：** 由於此範例展示非同步執行緒執行，**實際輸出可能因每次執行而有所不同**。執行順序與時機可能因執行緒排程、系統負載，以及其他影響並行處理的因素而有所差異。執行緒池的核心行為（將並行任務限制在執行緒數量內並重複使用執行緒）將保持一致，但日誌訊息的確切順序可能在每次執行時改變。

## 何時在 Java 中使用 Thread-Pool Executor 模式

* 當你需要限制同時執行的執行緒數量，以避免資源耗盡時
* 適用於處理大量短命獨立任務的應用程式
* 透過減少執行緒建立／銷毀的額外負擔來提升效能
* 當實作需並行處理多個客戶端請求的伺服器應用程式時
* 以固定速率或固定延遲執行週期性任務

## Thread-Pool Executor 模式 Java 教學

* [Thread-Pool Executor 模式教學（Baeldung）](https://www.baeldung.com/thread-pool-java-and-guava)

## Thread-Pool Executor 模式在 Java 中的真實世界應用

* Tomcat 與 Jetty 等應用程式伺服器使用執行緒池處理 HTTP 請求
* JDBC 實作中的資料庫連線池
* Spring Batch 等背景工作處理框架
* Quartz Scheduler 等任務排程系統
* Java EE 的 Managed Executor Service，用於企業應用程式

## Thread-Pool Executor 模式的優點與取捨

### 優點

* 透過重複使用現有執行緒而非建立新執行緒來提升效能
* 透過限制作用中執行緒的數量，提供更好的資源管理
* 簡化執行緒生命週期管理與清理
* 有助於輕鬆實作任務優先順序與排程
* 透過防止資源耗盡，提升應用程式穩定性

### 取捨

* 若設定不當（執行緒太少），可能導致執行緒飢餓
* 若大小設定不當（執行緒太多），可能造成資源利用不足
* 需要謹慎處理關閉，以防止任務遺失或資源洩漏

## 相關 Java 設計模式

* [Master-Worker Pattern](https://java-design-patterns.com/patterns/master-worker/)：主控者與多個
  工作者之間的任務。
* [Producer-Consumer Pattern](https://java-design-patterns.com/patterns/producer-consumer/)：
  分離任務的生產與消費，通常使用阻塞佇列。
* [Object Pool Pattern](https://java-design-patterns.com/patterns/object-pool/)：重複使用一組
  物件（例如執行緒），而不是反覆建立／銷毀它們。

## 參考資料與致謝

* [ThreadPoolExecutor 的 Java 文件](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)
* [Java Concurrency in Practice](https://jcip.net/)，作者 Brian Goetz
* [Effective Java](https://www.oreilly.com/library/view/effective-java-3rd/9780134686097/)，作者 Joshua
  Bloch
