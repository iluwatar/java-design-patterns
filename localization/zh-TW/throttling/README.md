---
title: "Java Throttling Pattern：在高需求應用程式中最佳化資源使用"
shortTitle: Throttling
description: "探索 Java 中的 Throttling 設計模式，以管理應用程式穩定性並防止系統過載。了解速率限制如何確保一致的效能與系統韌性。適合開發者與軟體架構師。"
category: Resource management
language: zh-TW
tag:
  - API design
  - Fault tolerance
  - Performance
  - Resilience
  - Scalability
---

## 別名

* Rate Limiting

## Throttling 設計模式的意圖

Throttling Pattern，又稱為 Rate Limiting，限制系統在給定時間範圍內能處理的請求數量，以防止過載並確保穩定性。它對於 Java 應用程式中的資源管理至關重要。

## Throttling Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個受歡迎的遊樂園，它限制每小時能入園的遊客數量，以防止過度擁擠。這確保所有遊客都能在沒有漫長等待的情況下享受樂園，並維持愉快的體驗。同樣地，軟體中的 Throttling 設計模式控制對系統的請求速率，防止系統不堪負荷，並確保所有使用者都有一致的效能。

用白話來說

> Throttling pattern 用於限制對資源的存取速率。

[Microsoft 文件](https://docs.microsoft.com/en-us/azure/architecture/patterns/throttling) 說

> 控制應用程式實例、個別租戶或整個服務所使用的資源消耗。即使需求增加對資源造成極端負載，這也能讓系統繼續運作並滿足服務水準協議。

流程圖

![Throttling Pattern 流程圖](./etc/throttling-flowchart.png)

## Java Throttling Pattern 的程式範例

在這個 Java 範例中，我們示範 throttling。一個年輕的人類和一個年老的矮人走進酒吧。他們開始向酒保點啤酒。酒保立刻看出年輕人類不應太快喝太多，若尚未經過足夠時間就拒絕供應。對於年老的矮人，供應速率可以更高。

`BarCustomer` 類別呈現 `Bartender` API 的客戶。`CallsCount` 追蹤每個 `BarCustomer` 的呼叫次數。

```java
@Getter
public class BarCustomer {

    private final String name;
    private final int allowedCallsPerSecond;

    public BarCustomer(String name, int allowedCallsPerSecond, CallsCount callsCount) {
        if (allowedCallsPerSecond < 0) {
            throw new InvalidParameterException("Number of calls less than 0 not allowed");
        }
        this.name = name;
        this.allowedCallsPerSecond = allowedCallsPerSecond;
        callsCount.addTenant(name);
    }
}
```

```java
@Slf4j
public final class CallsCount {
    private final Map<String, AtomicLong> tenantCallsCount = new ConcurrentHashMap<>();

    public void addTenant(String tenantName) {
        tenantCallsCount.putIfAbsent(tenantName, new AtomicLong(0));
    }

    public void incrementCount(String tenantName) {
        tenantCallsCount.get(tenantName).incrementAndGet();
    }

    public long getCount(String tenantName) {
        return tenantCallsCount.get(tenantName).get();
    }

    public void reset() {
        tenantCallsCount.replaceAll((k, v) -> new AtomicLong(0));
        LOGGER.info("reset counters");
    }
}
```

接著，介紹租戶正在呼叫的服務。為了追蹤呼叫次數，使用了一個 throttler 計時器。

```java
public interface Throttler {
    void start();
}
```

```java
public class ThrottleTimerImpl implements Throttler {

    private final int throttlePeriod;
    private final CallsCount callsCount;

    public ThrottleTimerImpl(int throttlePeriod, CallsCount callsCount) {
        this.throttlePeriod = throttlePeriod;
        this.callsCount = callsCount;
    }

    @Override
    public void start() {
        new Timer(true).schedule(new TimerTask() {
            @Override
            public void run() {
                callsCount.reset();
            }
        }, 0, throttlePeriod);
    }
}
```

`Bartender` 向 `BarCustomer` 提供 `orderDrink` 服務。顧客可能不知道啤酒供應速率受到他們外貌的限制。

```java
class Bartender {

    private static final Logger LOGGER = LoggerFactory.getLogger(Bartender.class);
    private final CallsCount callsCount;

    public Bartender(Throttler timer, CallsCount callsCount) {
        this.callsCount = callsCount;
        timer.start();
    }

    public int orderDrink(BarCustomer barCustomer) {
        var tenantName = barCustomer.getName();
        var count = callsCount.getCount(tenantName);
        if (count >= barCustomer.getAllowedCallsPerSecond()) {
            LOGGER.error("I'm sorry {}, you've had enough for today!", tenantName);
            return -1;
        }
        callsCount.incrementCount(tenantName);
        LOGGER.debug("Serving beer to {} : [{} consumed] ", barCustomer.getName(), count + 1);
        return getRandomCustomerId();
    }

    private int getRandomCustomerId() {
        return ThreadLocalRandom.current().nextInt(1, 10000);
    }
}
```

現在可以看完整範例實際運作。`BarCustomer` 年輕人類被限制為每秒 2 次呼叫，年老的矮人則為 4 次。

```java
@Slf4j
public class App {

    public static void main(String[] args) {
        var callsCount = new CallsCount();
        var human = new BarCustomer("young human", 2, callsCount);
        var dwarf = new BarCustomer("dwarf soldier", 4, callsCount);

        var executorService = Executors.newFixedThreadPool(2);

        executorService.execute(() -> makeServiceCalls(human, callsCount));
        executorService.execute(() -> makeServiceCalls(dwarf, callsCount));

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }

    private static void makeServiceCalls(BarCustomer barCustomer, CallsCount callsCount) {
        var timer = new ThrottleTimerImpl(1000, callsCount);
        var service = new Bartender(timer, callsCount);
        // Sleep is introduced to keep the output in check and easy to view and analyze the results.
        IntStream.range(0, 50).forEach(i -> {
            service.orderDrink(barCustomer);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                LOGGER.error("Thread interrupted: {}", e.getMessage());
            }
        });
    }
}
```

範例主控台輸出的節錄：

```
18:46:36.218 [Timer-0] INFO com.iluwatar.throttling.CallsCount - reset counters
18:46:36.218 [Timer-1] INFO com.iluwatar.throttling.CallsCount - reset counters
18:46:36.242 [pool-1-thread-2] DEBUG com.iluwatar.throttling.Bartender - Serving beer to dwarf soldier : [1 consumed] 
18:46:36.242 [pool-1-thread-1] DEBUG com.iluwatar.throttling.Bartender - Serving beer to young human : [1 consumed] 
18:46:36.342 [pool-1-thread-2] DEBUG com.iluwatar.throttling.Bartender - Serving beer to dwarf soldier : [2 consumed] 
18:46:36.342 [pool-1-thread-1] DEBUG com.iluwatar.throttling.Bartender - Serving beer to young human : [2 consumed] 
18:46:36.443 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:36.443 [pool-1-thread-2] DEBUG com.iluwatar.throttling.Bartender - Serving beer to dwarf soldier : [3 consumed] 
18:46:36.544 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:36.544 [pool-1-thread-2] DEBUG com.iluwatar.throttling.Bartender - Serving beer to dwarf soldier : [4 consumed] 
18:46:36.645 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
18:46:36.645 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:36.745 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:36.745 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
18:46:36.846 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:36.846 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
18:46:36.947 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
18:46:36.947 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:37.048 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
18:46:37.048 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:37.148 [pool-1-thread-1] ERROR com.iluwatar.throttling.Bartender - I'm sorry young human, you've had enough for today!
18:46:37.148 [pool-1-thread-2] ERROR com.iluwatar.throttling.Bartender - I'm sorry dwarf soldier, you've had enough for today!
```

## 何時在 Java 中使用 Throttling Pattern

* 你需要保護資源免於被過多請求壓垮。
* 你想確保多個使用者之間公平使用服務。
* 你需要在高負載條件下維持服務品質。

## Java Throttling Pattern 的真實世界應用

* AWS、Google Cloud 與 Azure 等主要雲端供應商的 API 使用 throttling 來管理資源使用。
* 網頁服務透過限制來自單一 IP 位址的請求數量，防止阻斷服務（DoS）攻擊。
* 社群媒體網站與電子商務網站等線上平台，確保伺服器負載均勻分配。

## Throttling Pattern 的效益與取捨

效益：

* 防止資源耗盡，確保系統穩定性。
* 有助於維持一致的效能與服務品質。
* 透過避免高負載下的系統當機，改善容錯。

取捨：

* 可能造成請求處理的延遲增加或延誤。
* 需要仔細調整，以在資源保護與使用者體驗之間取得平衡。
* 若設定不正確，可能導致合法使用者被拒絕服務。

## 相關 Java 設計模式

* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)：與 throttling 搭配運作，防止反覆嘗試存取過載的服務。
* Bulkhead：隔離系統的不同部分，以限制 throttling 對其他元件的影響。

## 參考資料與致謝

* [Throttling pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/patterns/throttling)
* [Cloud Design Patterns: Prescriptive Architecture Guidance for Cloud Applications](https://amzn.to/4dLvowg)
