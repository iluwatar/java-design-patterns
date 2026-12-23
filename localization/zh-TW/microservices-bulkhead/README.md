---
title: "Java Bulkhead Pattern：隔離微服務中的故障"
shortTitle: Bulkhead
description: "了解 Java 中的 Bulkhead pattern。將每個下游相依性隔離在其自己的執行緒池中，讓緩慢或故障的服務無法耗盡整個應用程式的資源。包含可運作的範例、類別圖與取捨。"
category: Resilience
language: zh-TW
tag:
  - Concurrency
  - Fault tolerance
  - Isolation
  - Microservices
  - Resource management
---

## 別名

* Compartmentalization
* Resource isolation

## Bulkhead 設計模式的意圖

將服務的資源（通常是其執行緒與連線）分割成隔離的艙室，讓一個下游相依性的故障或過載無法消耗其他相依性所需的資源。已滿的艙室會立即拒絕新的呼叫，而不是讓它們堆積。

## Bulkhead Pattern 的詳細說明與真實世界範例

真實世界範例

> 船體被分成稱為 bulkhead 的水密艙室。若船體破裂，只有進水的艙室會充滿水，船仍能保持漂浮。在訂單服務中，對付款供應商的呼叫與對庫存系統的呼叫被放在分開的艙室中。當付款供應商變慢且其艙室填滿時，額外的付款請求會立刻被拒絕，而庫存查詢則繼續透過自己的艙室流動，彷彿什麼事都沒發生。

用白話來說

> 給每個下游相依性它自己的有界執行緒池，讓一個行為不良的相依性只能耗盡它自己的池。

Microservices.io 說

> Bulkhead 是一種隔離服務所使用資源的 pattern，讓系統某一部分的故障不會擴散到其他部分。

循序圖

```mermaid
sequenceDiagram
    participant Caller as Order service
    participant PB as Bulkhead payment (2 threads, queue 2)
    participant IB as Bulkhead inventory (2 threads, queue 2)
    participant Pay as Payment provider (slow)
    participant Inv as Inventory system (healthy)

    Caller->>PB: submit payment call 1..4
    PB->>Pay: run 2 calls, queue 2 calls
    Caller->>PB: submit payment call 5
    PB-->>Caller: BulkheadFullException (fail fast)
    Caller->>IB: submit inventory call
    IB->>Inv: run call on a free thread
    Inv-->>IB: Inventory reserved
    IB-->>Caller: response without waiting for payment
```

![Bulkhead 類別圖](./etc/microservices-bulkhead.urm.png)

## Java Bulkhead Pattern 的程式範例

我們的訂單服務相依於兩個遠端系統。兩者都實作相同的 `RemoteService` 契約。

```java
@FunctionalInterface
public interface RemoteService {
  String call(String request);
}
```

付款供應商已變慢：每次呼叫都需要所設定的延遲。庫存系統健康且立即回應。

```java
@Slf4j
public class PaymentService implements RemoteService {

  private final Duration latency;

  public PaymentService(Duration latency) {
    this.latency = latency;
  }

  @Override
  public String call(String request) {
    LOGGER.info("Payment provider received '{}', it will take {} ms", request, latency.toMillis());
    try {
      Thread.sleep(latency);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Payment for '" + request + "' was interrupted", e);
    }
    return "Payment approved for " + request;
  }
}

@Slf4j
public class InventoryService implements RemoteService {

  @Override
  public String call(String request) {
    LOGGER.info("Inventory system received '{}'", request);
    return "Inventory reserved for " + request;
  }
}
```

`Bulkhead` 是艙室。它擁有一個具有固定數量工作執行緒與有界佇列的 `ThreadPoolExecutor`。`AbortPolicy` 讓 executor 在兩者都滿時拋出例外，而 bulkhead 將其轉換為 `BulkheadFullException`，讓呼叫者快速失敗。它也保留一個被拒絕呼叫的計數器供監控使用，並且在關閉時取消仍在排隊呼叫的 future，讓其呼叫者被釋放，而不是永遠等待。

```java
@Slf4j
public class Bulkhead implements AutoCloseable {

  @Getter private final String name;
  @Getter private final int maxConcurrentCalls;
  @Getter private final int maxQueueSize;
  private final ThreadPoolExecutor executor;
  private final AtomicLong rejectedCalls = new AtomicLong();

  public Bulkhead(String name, int maxConcurrentCalls, int maxQueueSize) {
    // argument validation omitted
    this.name = name;
    this.maxConcurrentCalls = maxConcurrentCalls;
    this.maxQueueSize = maxQueueSize;
    BlockingQueue<Runnable> queue =
        maxQueueSize == 0 ? new SynchronousQueue<>() : new ArrayBlockingQueue<>(maxQueueSize);
    var threadCounter = new AtomicInteger();
    this.executor =
        new ThreadPoolExecutor(
            maxConcurrentCalls,
            maxConcurrentCalls,
            0L,
            TimeUnit.MILLISECONDS,
            queue,
            runnable ->
                new Thread(runnable, "bulkhead-" + name + "-" + threadCounter.incrementAndGet()),
            new ThreadPoolExecutor.AbortPolicy());
  }

  public <T> Future<T> submit(Callable<T> task) {
    if (executor.isShutdown()) {
      throw new IllegalStateException("Bulkhead '" + name + "' is shut down");
    }
    try {
      return executor.submit(task);
    } catch (RejectedExecutionException e) {
      if (executor.isShutdown()) {
        throw new IllegalStateException("Bulkhead '" + name + "' is shut down");
      }
      rejectedCalls.incrementAndGet();
      LOGGER.warn(
          "Bulkhead '{}' is full ({} active, {} queued), rejecting call",
          name,
          executor.getActiveCount(),
          executor.getQueue().size());
      throw new BulkheadFullException(name);
    }
  }

  public int getActiveCalls() {
    return executor.getActiveCount();
  }

  public int getQueuedCalls() {
    return executor.getQueue().size();
  }

  public long getRejectedCalls() {
    return rejectedCalls.get();
  }

  public void shutdown() {
    for (var pending : executor.shutdownNow()) {
      if (pending instanceof Future<?> future) {
        future.cancel(false);
      }
    }
  }

  @Override
  public void close() {
    shutdown();
  }
}
```

`BulkheadFullException` 攜帶拒絕該呼叫的艙室名稱。

```java
public class BulkheadFullException extends RuntimeException {

  private final String bulkheadName;

  public BulkheadFullException(String bulkheadName) {
    super("Bulkhead '" + bulkheadName + "' is full, call rejected");
    this.bulkheadName = bulkheadName;
  }

  public String getBulkheadName() {
    return bulkheadName;
  }
}
```

應用程式執行兩個情境。在第一個情境中，每個下游呼叫都透過一個有兩個執行緒與佇列大小為二的共用池。四個緩慢的付款呼叫填滿了池，下一個庫存呼叫被拒絕，儘管庫存系統是健康的。在第二個情境中，每個相依性都有自己的 bulkhead。付款艙室仍然飽和並立即拒絕多餘的呼叫，但庫存艙室持續回應，因為付款呼叫再也無法占用它的執行緒。

```java
public static void main(String[] args) {
  var payment = new PaymentService(PAYMENT_LATENCY);
  var inventory = new InventoryService();

  LOGGER.info("--- Scenario 1: one shared thread pool for every downstream call ---");
  try (var sharedPool = new Bulkhead("shared-pool", 2, 2)) {
    var paymentFutures = flood(sharedPool, payment, "order", 4);
    callInventory(sharedPool, inventory, "order-5");
    awaitAll(paymentFutures);
  }

  LOGGER.info("--- Scenario 2: a dedicated bulkhead for each downstream dependency ---");
  try (var paymentBulkhead = new Bulkhead("payment", 2, 2);
      var inventoryBulkhead = new Bulkhead("inventory", 2, 2)) {
    var paymentFutures = flood(paymentBulkhead, payment, "order", 10);
    for (var i = 1; i <= 3; i++) {
      callInventory(inventoryBulkhead, inventory, "order-" + i);
    }
    awaitAll(paymentFutures);
    LOGGER.info(
        "Bulkhead '{}' rejected {} of 10 calls, bulkhead '{}' rejected {} of 3 calls",
        paymentBulkhead.getName(),
        paymentBulkhead.getRejectedCalls(),
        inventoryBulkhead.getName(),
        inventoryBulkhead.getRejectedCalls());
  }
}
```

`flood` 提交一批呼叫並記錄被拒絕的呼叫，`callInventory` 提交一個庫存呼叫並回報它被服務還是被拒絕，而 `awaitAll` 等待被接受的付款呼叫。

```java
private static List<Future<String>> flood(
    Bulkhead bulkhead, RemoteService service, String requestPrefix, int calls) {
  var accepted = new ArrayList<Future<String>>();
  for (var i = 1; i <= calls; i++) {
    var request = requestPrefix + "-" + i;
    try {
      accepted.add(bulkhead.submit(() -> service.call(request)));
    } catch (BulkheadFullException e) {
      LOGGER.info("Request '{}' rejected immediately: {}", request, e.getMessage());
    }
  }
  return accepted;
}
```

執行應用程式會產生類似以下的輸出。

```
--- Scenario 1: one shared thread pool for every downstream call ---
Payment provider received 'order-1', it will take 300 ms
Payment provider received 'order-2', it will take 300 ms
Bulkhead 'shared-pool' is full (2 active, 2 queued), rejecting call
Inventory check for 'order-5' rejected although the inventory system is healthy: Bulkhead 'shared-pool' is full, call rejected
Payment response: Payment approved for order-1
...
--- Scenario 2: a dedicated bulkhead for each downstream dependency ---
Payment provider received 'order-1', it will take 300 ms
Payment provider received 'order-2', it will take 300 ms
Bulkhead 'payment' is full (2 active, 2 queued), rejecting call
Request 'order-5' rejected immediately: Bulkhead 'payment' is full, call rejected
...
Inventory system received 'order-1'
Inventory response: Inventory reserved for order-1
Inventory system received 'order-2'
Inventory response: Inventory reserved for order-2
Inventory system received 'order-3'
Inventory response: Inventory reserved for order-3
Payment response: Payment approved for order-1
...
Bulkhead 'payment' rejected 6 of 10 calls, bulkhead 'inventory' rejected 0 of 3 calls
```

## 何時在 Java 中使用 Bulkhead Pattern

* 一個服務呼叫數個下游相依性，其中一個的變慢不得降低其他相依性的效能。
* 請求的重要性不同，關鍵請求需要保證的容量。
* 執行緒、連線或記憶體是共用的，過載的消費者可能使應用程式的其餘部分挨餓。
* 你偏好快速拒絕多餘負載，而不是無限期排隊並在稍後逾時。

## Java Bulkhead Pattern 的真實世界應用

* [Resilience4j Bulkhead](https://resilience4j.readme.io/docs/bulkhead) 提供以 semaphore 為基礎與以執行緒池為基礎的 bulkhead。
* [Netflix Hystrix](https://github.com/Netflix/Hystrix/wiki/How-it-Works#isolation) 將每個命令隔離在其自己的執行緒池中。
* JDBC 與 HTTP 用戶端設定中，每個資料庫或每個租戶分開的連線池。
* Kubernetes 資源限制與分開的節點池，讓吵雜的工作負載彼此分開。

## Bulkhead Pattern 的效益與取捨

效益：

* 圍堵故障：過載的相依性只能耗盡它自己的艙室。
* 快速失敗：呼叫者立即得知艙室已滿，並能優雅地降級。
* 可預測的容量：每個相依性都有已知、有界的資源份額。
* 容易觀察：每個艙室的進行中、排隊中與被拒絕呼叫是自然的指標。

取捨：

* 資源在一個艙室中閒置，而另一個艙室飽和，因此整體利用率可能下降。
* 每個艙室都需要調整大小與調校，這增加了設定與維運負擔。
* 執行緒池 bulkhead 為每次呼叫增加一次執行緒跳轉與小額延遲成本。
* 被拒絕的呼叫仍需要策略，例如 fallback 或 retry，以給使用者合理的結果。

## 相關 Java 設計模式

* [Circuit Breaker](../circuit-breaker)：停止呼叫持續故障的相依性，而 bulkhead 限制相依性能占用呼叫者的程度。
* [Fallback](../fallback)：當 bulkhead 拒絕呼叫時，提供降級的回應。
* [Retry](../retry)：在艙室再次有可用容量時，重試被拒絕的呼叫。
* [Throttling](../throttling) 與 [Rate Limiting](../rate-limiting-pattern)：限制用戶端在一段時間內能進行多少次呼叫，而 bulkhead 限制能同時執行多少次呼叫。
* [Health Check](../health-check)：回報 bulkhead 所保護相依性的狀態。

## 參考資料與致謝

* [Release It!: Design and Deploy Production-Ready Software](https://amzn.to/3Uul4kF)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [Bulkhead pattern (microservices.io)](https://microservices.io/patterns/reliability/bulkhead.html)
* [Bulkhead pattern (Azure Architecture Center)](https://learn.microsoft.com/en-us/azure/architecture/patterns/bulkhead)
* [Resilience4j Bulkhead](https://resilience4j.readme.io/docs/bulkhead)
