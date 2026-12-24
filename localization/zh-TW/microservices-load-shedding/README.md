---
title: "Java Load Shedding Pattern：保護微服務免於過載"
shortTitle: Load Shedding
description: "了解 Java 中的 Load Shedding pattern：在門口拒絕過量請求、讓關鍵流量持續暢通，並阻止過載演變成停機。包含可執行範例、類別圖與取捨。"
category: Resilience
language: zh-TW
tag:
  - Fault tolerance
  - Microservices
  - Performance
  - Resource management
  - Scalability
---

## 別名

* Overload protection
* Admission control
* Graceful degradation under load

## Load Shedding 設計模式的意圖

當服務接收到超出其處理能力的工作時，透過測量自身負載並立即拒絕過量請求——在它們消耗執行緒、記憶體或連線之前——讓服務保持回應能力。被接受的請求以正常延遲獲得服務，其餘則快速失敗，讓呼叫者能重試或優雅降級。

## Load Shedding Pattern 的詳細說明與真實世界範例

真實世界範例

> 一個被要求提供超出其發電能力的電力的電網，不會試著把每個人都服務得差一點。它以受控方式斷開選定的社區，讓醫院與交通號誌保持供電，並在發電趕上後重新連接其餘社區。若沒有這種刻意的「負載卸除（load shedding）」，頻率將下降，整個電網將崩潰。

用白話來說

> 當服務已達容量上限時，立即對新請求說不，而不是讓它們排隊並拖慢一切。先丟棄最不重要的工作。

Google 的 Site Reliability Engineering 書中說

> 過載的伺服器應該優雅降級……快速拒絕一些請求，比接受全部請求卻把每個請求都服務得很慢或完全不服務要好。

流程圖

```mermaid
flowchart TD
    A[Incoming request] --> B{In-flight below limit<br/>for this priority?}
    B -- yes --> C[Admit: in-flight + 1]
    C --> D[Process request]
    D --> E[Release: in-flight - 1]
    E --> F[ACCEPTED response]
    B -- no --> G[Count as shed]
    G --> H[REJECTED response<br/>fail fast, retry later]
```

![Load Shedding 類別圖](./etc/microservices-load-shedding.urm.png)

## Java Load Shedding Pattern 的程式範例

我們的範例是一個能同時處理五個請求的訂單服務。當緩慢的付款供應商使訂單在服務內堆積時，新請求會依其優先級被卸除：盡力而為（best-effort）的工作先被丟棄，一般流量在服務幾乎滿載時被丟棄，而一個名額永遠為結帳等關鍵請求保留。

每個請求都帶有一個 `Priority`。它是卸除器所需的唯一資訊。

```java
public enum Priority {
  CRITICAL,
  NORMAL,
  LOW
}

public record Request(String id, Priority priority, String description) {}
```

`LoadShedder` 是准入控制器。它知道服務的硬容量，以及每個優先級的限制：低優先級請求會被提早卸除，一般請求不得觸及為關鍵請求保留的儲備，而關鍵請求可使用全部容量。准入檢查是無鎖的：進行中（in-flight）計數以原子累加器更新，其函式拒絕遞增超過限制，因此並行呼叫者永遠無法把進行中計數推高於容量。無法被准入的請求會立即得到 `LoadShedException`，而不是佇列中的一個位置。

```java
public class LoadShedder {

  private final int maxInFlight;
  private final Map<Priority, Integer> limits = new EnumMap<>(Priority.class);
  private final AtomicInteger inFlight = new AtomicInteger();
  private final LongAdder accepted = new LongAdder();
  private final Map<Priority, LongAdder> shed = new EnumMap<>(Priority.class);

  public LoadShedder(int maxInFlight, int lowPriorityLimit, int criticalReserve) {
    // validation omitted
    this.maxInFlight = maxInFlight;
    limits.put(Priority.CRITICAL, maxInFlight);
    limits.put(Priority.NORMAL, maxInFlight - criticalReserve);
    limits.put(Priority.LOW, lowPriorityLimit);
    for (var priority : Priority.values()) {
      shed.put(priority, new LongAdder());
    }
  }

  public int acquire(Request request) {
    var priority = request.priority();
    var limit = limits.get(priority);
    // The accumulator is a pure function, so it is safe for the atomic to re-apply it under
    // contention: the count is only incremented while it is below the limit for this priority.
    var previous =
        inFlight.getAndAccumulate(
            1, (current, increment) -> current >= limit ? current : current + increment);
    if (previous >= limit) {
      // Fail fast: the caller gets an immediate rejection instead of waiting in a queue.
      shed.get(priority).increment();
      throw new LoadShedException(request, previous, limit);
    }
    accepted.increment();
    return previous + 1;
  }

  public void release() {
    // Clamped at zero so that an unmatched release cannot hand out capacity the service lacks.
    inFlight.updateAndGet(current -> Math.max(0, current - 1));
  }
}
```

`ShedGuardedService` 把卸除器放在真正的業務邏輯前面，該邏輯是一個單純的 `RequestHandler` 函式。被卸除的請求會立即以 `REJECTED` 回應作答，永遠不會抵達處理器。被准入的請求在完成時總是釋放其名額，即使處理器拋出例外也一樣。

```java
@Slf4j
public class ShedGuardedService {

  private final String name;
  private final LoadShedder shedder;
  private final RequestHandler handler;

  public Response handle(Request request) {
    int inFlight;
    try {
      // The count is taken from the admission itself: reading it back afterwards could report a
      // value that belongs to a concurrent request.
      inFlight = shedder.acquire(request);
    } catch (LoadShedException e) {
      LOGGER.warn("[{}] shed {} ({}): {}", name, request.id(), request.priority(), e.getMessage());
      return Response.rejected(request, e.getMessage());
    }
    LOGGER.info("[{}] admitted {} ({}), {}/{} in flight", name, request.id(), request.priority(),
        inFlight, shedder.getMaxInFlight());
    try {
      return Response.accepted(request, handler.handle(request));
    } finally {
      shedder.release();
    }
  }
}
```

`App` 驅動三個階段。在輕負載下，每個請求都被准入。接著付款供應商變慢，四筆訂單卡在服務內，並送出三個探測請求：低優先級的那個被卸除，因為服務已超過低優先級限制；一般的那個被卸除，因為只剩下關鍵儲備；而關鍵的結帳被准入該儲備。當供應商復原，卡住的訂單完成，新請求再次被准入。

```java
var shedder = new LoadShedder(CAPACITY, LOW_PRIORITY_LIMIT, CRITICAL_RESERVE);
var orderService = new ShedGuardedService("order-service", shedder, paymentProvider);

// Phase 2: four orders are stuck behind a slow payment provider
report(orderService.handle(new Request("p1", Priority.LOW, "prefetch recommendations")));
report(orderService.handle(new Request("p2", Priority.NORMAL, "view cart")));
var checkout = executor.submit(
    () -> orderService.handle(new Request("p3", Priority.CRITICAL, "checkout payment")));
```

執行程式會產生類似以下的輸出：

```
Order service capacity: 5 in flight, low priority shed at 3, 1 slot reserved for critical requests
--- Phase 1: light load, every request is admitted ---
[order-service] admitted r1 (LOW), 1/5 in flight
r1 -> ACCEPTED: processed prefetch recommendations
[order-service] admitted r2 (NORMAL), 1/5 in flight
r2 -> ACCEPTED: processed view cart
--- Phase 2: payment provider slows down, orders pile up ---
[order-service] admitted order-1 (NORMAL), 1/5 in flight
[order-service] admitted order-2 (NORMAL), 2/5 in flight
[order-service] admitted order-3 (NORMAL), 3/5 in flight
[order-service] admitted order-4 (NORMAL), 4/5 in flight
4 of 5 slots busy, probing with every priority
[order-service] shed p1 (LOW): Request p1 shed: 4 requests in flight, limit for LOW priority is 3
p1 -> REJECTED: Request p1 shed: 4 requests in flight, limit for LOW priority is 3
[order-service] shed p2 (NORMAL): Request p2 shed: 4 requests in flight, limit for NORMAL priority is 4
p2 -> REJECTED: Request p2 shed: 4 requests in flight, limit for NORMAL priority is 4
[order-service] admitted p3 (CRITICAL), 5/5 in flight
--- Phase 3: payment provider recovers, load drops ---
order-1 -> ACCEPTED: processed place order
order-2 -> ACCEPTED: processed place order
order-3 -> ACCEPTED: processed place order
order-4 -> ACCEPTED: processed place order
p3 -> ACCEPTED: processed checkout payment
[order-service] admitted r3 (LOW), 1/5 in flight
r3 -> ACCEPTED: processed prefetch recommendations
Summary: accepted=8, shed 2 requests in total: low=1, normal=1, critical=0
```

## 何時在 Java 中使用 Load Shedding Pattern

* 服務有已知容量（執行緒、連線、CPU），且流量可能超出它，例如在行銷活動、重試風暴期間，或當下游依賴變慢時。
* 延遲比吞吐量更重要：快速以錯誤回覆一些呼叫者，比遲遲回覆所有人要好。
* 請求的重要性不同，你想以犧牲盡力而為的工作為代價，保護關鍵流程（結帳、健康檢查、控制平面流量）。
* 呼叫者能在收到拒絕時以退避（backoff）方式重試，或優雅降級。

## Java Load Shedding Pattern 的真實世界應用

* Google 的前端依每個請求的關鍵程度與測得的 CPU 使用率卸除負載，如 Site Reliability Engineering 書中所述。
* Netflix 的 [concurrency-limits](https://github.com/Netflix/concurrency-limits) 函式庫在達到 Java 服務測得的並行限制後拒絕請求。
* Envoy 與 Istio 提供准入控制過濾器，在成功率或並行門檻被超出時拒絕請求。
* Resilience4j 的 `Bulkhead` 與 Hystrix 的 semaphore 隔離，在已設定數量的並行呼叫進行中時拒絕呼叫。
* Netty 與 Tomcat 在其 accept 佇列滿時拒絕連線，而不是無上限成長。

## Load Shedding Pattern 的效益與取捨

效益：

* 讓被准入請求的延遲保持可預測，而不是讓每個請求都劣化。
* 防止過載的服務耗盡記憶體、執行緒或連線池並崩潰。
* 阻止過載連鎖擴散：呼叫者立即得到答覆，並能故障轉移、降級或退避。
* 具優先級意識的卸除優先保護業務關鍵流程。

取捨：

* 一些請求被刻意拒絕，因此呼叫者必須準備好處理拒絕。
* 選擇容量限制與優先級門檻需要測量；限制太低浪費容量，限制太高則無法保護服務。
* 靜態的進行中限制不跟隨硬體或個別請求成本的變化。適應性變體改為測量延遲或 CPU。
* 立即重試的被拒呼叫者可能把卸除變成重試風暴，因此卸除通常與用戶端指數退避結合。

## 相關 Java 設計模式

* [Rate Limiting](../rate-limiting-pattern)：限制用戶端在時間窗內可傳送多少請求；load shedding 則反應伺服器的實際負載，不論用戶端是誰。
* [Throttling](../throttling)：把呼叫者減速到設定的速率；load shedding 在達到容量後直接拒絕過量工作。
* [Backpressure](../backpressure)：要求生產者減速；load shedding 是當生產者不能或不減速時的最後一道防線。
* [Queue-Based Load Leveling](../queue-based-load-leveling)：把爆發流量緩衝在佇列中；load shedding 為該佇列設界，並丟棄放不下的部分，讓延遲保持低。
* [Circuit Breaker](../circuit-breaker)：保護呼叫者免於故障的依賴；load shedding 保護服務免於其呼叫者。
* [Fallback](../fallback)：自然的搭配，呼叫者能以快取或簡化的回應答覆被卸除的請求。

## 參考資料與致謝

* [Load Shedding pattern (microservices.io)](https://microservices.io/patterns/reliability/load-shedding.html)
* [Site Reliability Engineering, chapter Handling Overload (Google)](https://sre.google/sre-book/handling-overload/)
* [Release It! Design and Deploy Production-Ready Software (Michael T. Nygard)](https://www.amazon.com/gp/product/1680502395)
* [Using load shedding to avoid overload (Amazon Builders' Library)](https://aws.amazon.com/builders-library/using-load-shedding-to-avoid-overload/)
* [Netflix concurrency-limits](https://github.com/Netflix/concurrency-limits)
