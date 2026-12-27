---
title: "Java Fallback Pattern：微服務中的優雅降級"
shortTitle: Fallback
description: "了解 Java 設計中的 Fallback pattern，它能在主要相依服務失效時，確保微服務的韌性與系統的優雅降級。"
category: Resilience
language: zh-TW
tag:
  - Cloud distributed
  - Fault tolerance
  - Microservices
---

## Fallback 設計模式的意圖

Fallback 設計模式是一種用於微服務架構的韌性模式，用來優雅地處理失效。它確保當某個服務無法使用、失效或逾時，系統能透過提供替代回應或執行預先定義的備援機制來繼續運作。這個模式藉由防止連鎖失效並改善整體使用者體驗，強化了系統的穩健性與可靠性。

## Fallback Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個像 Netflix 這樣的電影串流應用程式。首頁會為登入的使用者載入個人化推薦。如果推薦微服務離線或速度太慢，使用者不應該看到損壞的頁面。取而代之，系統會退回到一份快取的全球熱門電影清單。雖然回應已降級（不再個人化），應用程式仍維持正常運作，提供流暢的使用者體驗。

用白話來說

> Fallback 確保如果主要服務呼叫失效，應用程式會退回到備援策略（例如快取的回應、預設值或簡化的服務），而不是拋出錯誤並完全失效。

Wikipedia 說

> 備援（fallback）是在首選選項無法使用時採取的應變選項。在軟體中，備援機制對容錯至關重要，讓系統能優雅降級而不是崩潰。

## Java Fallback Pattern 的程式範例

這個 Java 範例示範 Fallback pattern 如何管理服務失效、與 Circuit Breaker 整合，並套用逾時限制。

1. **定義遠端服務介面**

   `RemoteService` 介面代表任何外部相依服務的呼叫。

```java
public interface RemoteService {
  String execute() throws Exception;
}
```

2. **定義主要服務與備援服務**

   `PrimaryService` 模擬我們的主要外部相依服務，它可能遭遇錯誤或延遲。`FallbackService` 則回傳快取或降級的靜態回應。

```java
// Primary Service simulating latency and errors
var healthyPrimary = new PrimaryService("Healthy data from primary service", 10, false);
var failingPrimary = new PrimaryService("Failing service", 0, true);
var slowPrimary = new PrimaryService("Slow response from primary service", 500, false);

// Fallback Service providing degraded response
var fallback = new FallbackService("Fallback degraded/cached response");
```

3. **以 Circuit Breaker 監控健康狀況**

   `SimpleCircuitBreaker` 會追蹤失效次數，將電路跳脫至 `OPEN` 狀態，立即略過主要服務，以避免等待逾時。

```java
// Trip after 2 failures; retry after 1 second
var circuitBreaker = new SimpleCircuitBreaker(2, 1000);
```

4. **以 FallbackExecutor 執行呼叫**

   `FallbackExecutor` 使用虛擬執行緒執行主要服務呼叫。它會套用逾時、處理例外、將失效記錄至 circuit breaker，並在需要時退回到備援服務。

```java
try (var executor = new FallbackExecutor()) {
  // Scenario 1: Healthy primary service call
  String response1 = executor.execute(healthyPrimary, fallback, circuitBreaker, 100);
  LOGGER.info("Response: {}", response1); // Healthy data from primary service

  // Scenario 2: Failing service call triggers fallback
  String response2 = executor.execute(failingPrimary, fallback, circuitBreaker, 100);
  LOGGER.info("Response: {}", response2); // Fallback degraded/cached response
}
```

## 何時在 Java 中使用 Fallback Pattern

Fallback pattern 適用於：

* 微服務架構中，透過網路呼叫相依服務，而這些服務容易遭遇網路分割、逾時與中斷。
* 當回傳預設值、空值或快取值，比讓整個請求失效更可取時。
* 在面向使用者的系統中，維持可運作的 UI（即使功能降級）對使用者滿意度至關重要。

## Fallback Pattern 在 Java 中的真實世界應用

* [Resilience4j Fallback mechanism](https://resilience4j.readme.io/docs/fallback)
* [Netflix Hystrix Fallback](https://github.com/Netflix/Hystrix/wiki/How-To-Use#Fallback)
* Spring Cloud Circuit Breaker 整合

## Fallback Pattern 的效益與取捨

效益：

* **優雅降級**：透過回傳部分／快取資料而非錯誤，改善使用者體驗。
* **防止連鎖失效**：避免執行緒阻塞等待已當機的服務。
* **容錯**：提升系統的正常運行時間與可靠性。

取捨：

* **資料過時**：備援的快取回應可能向使用者呈現過時的資訊。
* **複雜度增加**：需要撰寫替代的執行流程，並測試備援情境。

## 相關模式

- [Circuit Breaker](https://github.com/iluwatar/java-design-patterns/tree/master/circuit-breaker)：限制對失效服務的呼叫。通常在觸發備援之前包裹主要服務。
- [Retry Pattern](https://github.com/iluwatar/java-design-patterns/tree/master/retry)：在觸發備援之前，重試失效的呼叫。
