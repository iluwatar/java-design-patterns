---
title: "Java Microservices Idempotent Consumer Pattern：確保可靠的訊息處理"
shortTitle: Microservices Idempotent Consumer
description: "了解 Java 中的 Idempotent Consumer pattern。探索它如何即使在訊息重複的情況下，也確保可靠且一致的訊息處理。"
category: Messaging
language: zh-TW
tag:
    - Asynchronous
    - Decoupling
    - Event-driven
    - Messaging
    - Microservices
    - Resilience
    - Retry
---

## 別名

* Idempotent Subscriber
* Repeatable Message Consumer
* Safe Consumer

## Idempotent Consumer Pattern 的意圖

確保在以微服務為基礎的架構中，多次消費同一則訊息不會造成非預期的副作用。

## Idempotent Consumer Pattern 的詳細說明與真實世界範例

真實世界範例

> 在付款處理系統中，確保付款訊息具備冪等性可以防止重複交易。例如，若使用者的付款訊息不小心被處理兩次，系統應將第二則訊息辨識為重複，並防止它第二次執行。透過儲存每則已處理訊息的唯一識別碼，例如交易 ID，系統可以跳過任何重複訊息。這確保使用者不會因同一筆交易被收取兩次費用，維護系統完整性與客戶滿意度。

用白話來說

> Idempotent Consumer pattern 透過確保多次處理同一則訊息會得到相同結果，防止重複訊息造成非預期的副作用。這讓訊息處理在可能出現重複的分散式系統中保持安全。


Wikipedia 說

> 在計算領域，冪等性是數學與電腦科學中某些運算的性質，藉此它們可以被多次套用，而不會改變初次套用之外的結果。

流程圖

![Microservices Idempotent Consumer 流程圖](./etc/microservices-idempotent-consumer-flowchart.png)

## Idempotent Consumer Pattern 的程式範例

在這個 Java 範例中，我們有一個建立與更新訂單的冪等服務。`create` 方法是冪等的，意思是使用相同訂單 ID 多次呼叫會回傳相同結果，不會產生重複。對於狀態變更（例如開始或完成訂單），服務會檢查該轉換是否有效，若不允許就拋出例外。`RequestStateMachine` 確保訂單狀態以有效順序向前推進（例如 PENDING → STARTED → COMPLETED）。

### RequestService - 管理冪等的訂單操作

`RequestService` 類別提供建立與轉換訂單的方法。若訂單已存在，`create` 方法會回傳既有訂單，使其具備冪等性。

```java
public class RequestService {
    // Idempotent: ensures that the same request is returned if it already exists
    public Request create(UUID uuid) {
        Optional<Request> optReq = requestRepository.findById(uuid);
        if (!optReq.isEmpty()) {
            return optReq.get();  // Return existing request
        }
        return requestRepository.save(new Request(uuid));  // Save and return new request
    }

    public Request start(UUID uuid) {
        Optional<Request> optReq = requestRepository.findById(uuid);
        if (optReq.isEmpty()) {
            throw new RequestNotFoundException(uuid);
        }
        return requestRepository.save(requestStateMachine.next(optReq.get(), Request.Status.STARTED));
    }

    public Request complete(UUID uuid) {
        Optional<Request> optReq = requestRepository.findById(uuid);
        if (optReq.isEmpty()) {
            throw new RequestNotFoundException(uuid);
        }
        return requestRepository.save(requestStateMachine.next(optReq.get(), Request.Status.COMPLETED));
    }
}
```

### RequestStateMachine - 管理訂單轉換

`RequestStateMachine` 強制執行有效的狀態變更。若根據目前狀態，所要求的轉換不被允許，就會拋出例外。

```java
public class RequestStateMachine {

  public Request next(Request req, Request.Status nextStatus) {
    String transitionStr = String.format("Transition: %s -> %s", req.getStatus(), nextStatus);
    switch (nextStatus) {
      case PENDING -> throw new InvalidNextStateException(transitionStr);
      case STARTED -> {
        if (Request.Status.PENDING.equals(req.getStatus())) {
          return new Request(req.getUuid(), Request.Status.STARTED);  // Valid transition
        }
        throw new InvalidNextStateException(transitionStr);  // Invalid transition
      }
      case COMPLETED -> {
        if (Request.Status.STARTED.equals(req.getStatus())) {
          return new Request(req.getUuid(), Request.Status.COMPLETED);  // Valid transition
        }
        throw new InvalidNextStateException(transitionStr);  // Invalid transition
      }
      default -> throw new InvalidNextStateException(transitionStr);  // Invalid status
    }
  }
}
```

### 主要應用程式 - 執行 Idempotent Consumer 範例

在這裡，我們示範如何多次呼叫 `RequestService` 而不建立重複訂單。我們也展示無效轉換（例如嘗試開始訂單兩次）如何導致例外，而有效轉換則正常進行。

```java
Request req = requestService.create(UUID.randomUUID());
// Try creating the same Request again with the same UUID (idempotent operation)
requestService.create(req.getUuid());
// Again, try creating the same Request (idempotent operation, no new Request should be created)
requestService.create(req.getUuid());
LOGGER.info("Nb of requests : {}", requestRepository.count()); // 1, processRequest is idempotent
// Attempt to start the Request (the first valid transition)
req = requestService.start(req.getUuid());
// Try to start the Request again, which should throw an exception since it's already started
try {
  req = requestService.start(req.getUuid());
} catch (InvalidNextStateException ex) {
  // Log an error message when trying to start a request twice
  LOGGER.error("Cannot start request twice!");
}
// Complete the Request (valid transition from STARTED to COMPLETED)
req = requestService.complete(req.getUuid());
// Log the final status of the Request to confirm it's been completed
LOGGER.info("Request: {}", req);
```

程式輸出：

```
19:01:54.382  INFO [main] com.iluwatar.idempotentconsumer.App      : Nb of requests : 1
19:01:54.395 ERROR [main] com.iluwatar.idempotentconsumer.App      : Cannot start request twice!
19:01:54.399  INFO [main] com.iluwatar.idempotentconsumer.App      : Request: Request(uuid=2d5521ef-6b6b-4003-9ade-81e381fe9a63, status=COMPLETED)
```

## 何時使用 Idempotent Consumer Pattern

* 當訊息可能因網路異常或重試而抵達多次時
* 當微服務必須保證無論重複與否，狀態變更都保持一致時
* 當容錯的事件驅動通訊對系統可靠性至關重要時
* 當水平擴充需要無狀態的消費者操作時

## Idempotent Consumer Pattern 的真實世界應用

* 接收重複扣款事件的付款處理系統
* 處理重複購買請求的電子商務訂單服務
* 重試失敗訊息傳遞的通知服務
* 重複事件常見的分散式交易系統

## Idempotent Consumer Pattern 的效益與取捨

效益

* 防止重複的副作用
* 在訊息重複或延遲時提升可靠性
* 簡化錯誤處理與重試邏輯

取捨

* 需要仔細設計以追蹤已處理的訊息
* 可能增加維護冪等 token 或狀態的負擔
* 可能需要額外的儲存或資料庫交易

## Java 中的相關模式

* Outbox Pattern：使用專用資料表或儲存來可靠地發布事件，並在來源端處理去重。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/4dznP2Y)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
