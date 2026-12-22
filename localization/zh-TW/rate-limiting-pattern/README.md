---
title: "Java Rate Limiting Pattern：優雅地控制系統過載"
shortTitle: Rate Limiting
description: "探索 Java 中多種限流策略——Token Bucket、Fixed Window 與 Adaptive Limiting。透過圖表、程式範例與真實世界模擬來學習。"
category: Behavioral
language: zh-TW
tag:
  - Resilience
  - System Overload Protection
  - API Throttling
  - Concurrency
  - Cloud Patterns
---

## 別名

- Throttling
- Request Limiting
- API Rate Limiting

---

## Rate Limiting 設計模式的意圖

調節在特定時間窗口內送往服務的請求數量，避免資源耗盡並確保系統穩定。這在分散式與雲端原生架構中特別有用。

---

## Rate Limiting 的詳細說明與真實世界範例

### 真實世界範例

想像你正要進入一座每分鐘只允許 50 人入場的音樂廳。如果太多歌迷同時抵達，門口的工作人員會放慢入場速度，一次只放少數人進去。這能避免過度擁擠並確保安全。同樣地，rate limiter 會控制處理的請求數量，以免伺服器過載。

### 用白話來說

調節系統在一段時間內處理的請求數量，以保護可用性與效能。


### AWS 說

> "API Gateway limits the steady-state rate and burst rate of requests that it allows for each method in your REST APIs. When request rates exceed these limits, API Gateway begins to throttle requests."

— [API Gateway quotas and important notes - AWS Documentation](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-request-throttling.html)

---

## 架構圖

![UML Class Diagram](etc/UMLClassDiagram.png)

這張 UML 顯示了關鍵元件：
- `RateLimiter` 介面
- `TokenBucketRateLimiter`、`FixedWindowRateLimiter`、`AdaptiveRateLimiter`
- 輔助的例外類別
- 作為受限流操作之 `FindCustomerRequest`

---

## 流程圖

### 1. Token Bucket 策略

![Token Bucket Rate Limiter](etc/TokenBucketRateLimiter.png)

### 2. Fixed Window 策略

![Fixed Window Rate Limiter](etc/FixedWindowRateLimiter.png)

### 3. Adaptive Rate Limiting 策略

![Adaptive Rate Limiter](etc/AdaptiveRateLimiter.png)

---

### Java Rate Limiter Pattern 的程式範例

**Rate Limiter** 設計模式透過限制在給定時間窗口內能執行的操作數量，幫助保護系統免於過載。當存取共享資源、API，或對流量尖峰敏感的服務時，它特別有用。

這個實作展示了三種限流策略：

- **Token Bucket Rate Limiter**
- **Fixed Window Rate Limiter**
- **Adaptive Rate Limiter**

讓我們逐一走過關鍵元件。

---

#### 1. Token Bucket Rate Limiter

Token bucket 允許短暫的突發流量，之後維持穩定的速率。Token 會定期加入，只有在有 token 可用時才允許請求通過。

```java
public class TokenBucketRateLimiter implements RateLimiter {
  private final int capacity;
  private final int refillRate;
  private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();
  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

  public TokenBucketRateLimiter(int capacity, int refillRate) {
    this.capacity = capacity;
    this.refillRate = refillRate;
    scheduler.scheduleAtFixedRate(this::refillBuckets, 1, 1, TimeUnit.SECONDS);
  }

  @Override
  public void check(String serviceName, String operationName) throws RateLimitException {
    String key = serviceName + ":" + operationName;
    TokenBucket bucket = buckets.computeIfAbsent(key, k -> new TokenBucket(capacity));
    if (!bucket.tryConsume()) {
      throw new ThrottlingException(serviceName, operationName, 1000);
    }
  }

  private void refillBuckets() {
    buckets.forEach((k, b) -> b.refill(refillRate));
  }

  private static class TokenBucket {
    private final int capacity;
    private final AtomicInteger tokens;

    TokenBucket(int capacity) {
      this.capacity = capacity;
      this.tokens = new AtomicInteger(capacity);
    }

    boolean tryConsume() {
      while (true) {
        int current = tokens.get();
        if (current <= 0) return false;
        if (tokens.compareAndSet(current, current - 1)) return true;
      }
    }

    void refill(int amount) {
      tokens.getAndUpdate(current -> Math.min(current + amount, capacity));
    }
  }
}
```

---

#### 2. Fixed Window Rate Limiter

這個策略在固定的時間窗口內使用一個簡單的計數器。

```java
public class FixedWindowRateLimiter implements RateLimiter {
  private final int limit;
  private final long windowMillis;
  private final ConcurrentHashMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

  public FixedWindowRateLimiter(int limit, long windowSeconds) {
    this.limit = limit;
    this.windowMillis = TimeUnit.SECONDS.toMillis(windowSeconds);
  }

  @Override
  public synchronized void check(String serviceName, String operationName) throws RateLimitException {
    String key = serviceName + ":" + operationName;
    WindowCounter counter = counters.computeIfAbsent(key, k -> new WindowCounter());

    if (!counter.tryIncrement()) {
      throw new RateLimitException("Rate limit exceeded for " + key, windowMillis);
    }
  }

  private class WindowCounter {
    private AtomicInteger count = new AtomicInteger(0);
    private volatile long windowStart = System.currentTimeMillis();

    synchronized boolean tryIncrement() {
      long now = System.currentTimeMillis();
      if (now - windowStart > windowMillis) {
        count.set(0);
        windowStart = now;
      }
      return count.incrementAndGet() <= limit;
    }
  }
}
```

---

#### 3. Adaptive Rate Limiter

這個版本會根據系統健康狀況調整速率，在發生限流時降低速率，並定期復原。

```java
public class AdaptiveRateLimiter implements RateLimiter {
  private final int initialLimit;
  private final int maxLimit;
  private final AtomicInteger currentLimit;
  private final ConcurrentHashMap<String, RateLimiter> limiters = new ConcurrentHashMap<>();
  private final ScheduledExecutorService healthChecker = Executors.newScheduledThreadPool(1);

  public AdaptiveRateLimiter(int initialLimit, int maxLimit) {
    this.initialLimit = initialLimit;
    this.maxLimit = maxLimit;
    this.currentLimit = new AtomicInteger(initialLimit);
    healthChecker.scheduleAtFixedRate(this::adjustLimits, 10, 10, TimeUnit.SECONDS);
  }

  @Override
  public void check(String serviceName, String operationName) throws RateLimitException {
    String key = serviceName + ":" + operationName;
    int current = currentLimit.get();
    RateLimiter limiter = limiters.computeIfAbsent(key, k -> new TokenBucketRateLimiter(current, current));

    try {
      limiter.check(serviceName, operationName);
    } catch (RateLimitException e) {
      currentLimit.updateAndGet(curr -> Math.max(initialLimit, curr / 2));
      throw e;
    }
  }

  private void adjustLimits() {
    currentLimit.updateAndGet(curr -> Math.min(maxLimit, curr + (initialLimit / 2)));
  }
}
```

---

#### 4. 使用所有 Limiter 的模擬示範

```java
public final class App {
  public static void main(String[] args) {
    TokenBucketRateLimiter tb = new TokenBucketRateLimiter(2, 1);
    FixedWindowRateLimiter fw = new FixedWindowRateLimiter(3, 1);
    AdaptiveRateLimiter ar = new AdaptiveRateLimiter(2, 6);

    ExecutorService executor = Executors.newFixedThreadPool(3);
    for (int i = 1; i <= 3; i++) {
      executor.submit(createClientTask(i, tb, fw, ar));
    }
  }

  private static Runnable createClientTask(int clientId, RateLimiter tb, RateLimiter fw, RateLimiter ar) {
    return () -> {
      String[] services = {"s3", "dynamodb", "lambda"};
      String[] operations = {"GetObject", "PutObject", "Query", "Scan", "PutItem", "Invoke", "ListFunctions"};
      Random random = new Random();

      while (true) {
        String service = services[random.nextInt(services.length)];
        String operation = operations[random.nextInt(operations.length)];
        try {
          switch (service) {
            case "s3" -> tb.check(service, operation);
            case "dynamodb" -> fw.check(service, operation);
            case "lambda" -> ar.check(service, operation);
          }
          System.out.printf("Client %d: %s.%s - ALLOWED%n", clientId, service, operation);
        } catch (RateLimitException e) {
          System.out.printf("Client %d: %s.%s - THROTTLED%n", clientId, service, operation);
        }

        try {
          Thread.sleep(30 + random.nextInt(50));
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    };
  }
}
```

---

這個範例凸顯了 Rate Limiter pattern 如何支援各種限流技術，以及它們在模擬流量壓力下如何反應，使它成為打造可擴展、具韌性系統時不可或缺的工具。

## 何時使用 Rate Limiting

- 接收不可預測流量的 API
- 共享的雲端資源（例如資料庫、運算）
- 需要公平使用客戶端資源的服務
- 防止 DoS 或濫用

---

## 真實世界應用

- **AWS API Gateway**
- **Google Cloud Functions**
- **Netflix Zuul API Gateway**
- **Stripe API Throttling**

---

## 優點與取捨

### 優點

- 保護後端免於過載
- 公平分配資源
- 在負載下提供更好的使用者體驗

### 取捨

- 可能延遲合法的請求
- 需要調校限制值
- 若使用不當，可能造成瓶頸

---

## 相關的 Java 設計模式

- [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)
- [Retry](https://java-design-patterns.com/patterns/retry/)
- [Throttling Queue](https://java-design-patterns.com/patterns/throttling/)

---

## 參考資料與致謝

- [Microsoft Cloud Design Patterns](https://learn.microsoft.com/en-us/azure/architecture/patterns/throttling)
- [AWS API Gateway Throttling](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-request-throttling.html)
- *Designing Data-Intensive Applications*，作者 Martin Kleppmann
- [Resilience4j](https://resilience4j.readme.io/)
- Java Design Patterns 專案：[java-design-patterns](https://github.com/iluwatar/java-design-patterns)
