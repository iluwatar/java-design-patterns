---
title: "Java Saga 模式：掌握分散式系統中的長交易"
shortTitle: Saga
description: "探索 Java 中的 Saga 模式，以韌性與容錯方式管理跨微服務的分散式交易。了解 Saga 模式如何在不鎖定資源的情況下確保資料一致性。"
category: Resilience
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Fault tolerance
  - Integration
  - Microservices
  - Transactions
---

## Saga 設計模式的目的

以容錯且可靠的方式，管理並協調跨多個服務的分散式交易。

## Saga 模式的詳細說明與真實世界範例

真實世界範例

> 想像旅行社為顧客協調假期套裝行程。套裝行程包括預訂航班、預訂飯店房間與租車。每項預訂都由不同的服務提供者管理。如果航班預訂成功但飯店已客滿，旅行社需要取消航班並通知顧客。這確保顧客不會只得到部分的假期套裝行程。在 Saga 模式中，這個情境由一系列協調好的交易管理，並以補償動作（例如取消航班）維持一致性。

簡單來說

> Java 中的 Saga 模式使用一連串事件與補償動作，協調跨微服務的分散式交易，以確保資料一致性與容錯。

維基百科指出

> 長交易（又稱為 saga 互動模式）是電腦資料庫交易，避免鎖定非本地資源，使用補償處理失敗，可能彙總較小的 ACID 交易（也稱為原子交易），並通常使用協調者來完成或中止交易。與 ACID 交易中的回復不同，補償是還原原始狀態或等效狀態，且依業務而定。例如，預訂飯店的補償動作就是取消該預訂。

流程圖

![Saga 流程圖](./etc/saga-flowchart.png)

## Java Saga 模式的程式範例

Saga 設計模式是一連串本地交易，每筆交易更新單一服務內的資料。它在每個服務都有自己資料庫的微服務架構中特別有用。Saga 模式確保跨服務的資料一致性與容錯。以下是 Saga 模式的關鍵元件：

1. **Saga**：Saga 是一連串本地交易，每筆交易稱為一個章節（chapter）。Saga 管理這些交易的順序，確保每筆交易以正確順序執行，且交易失敗時 Saga 會回復。

2. **Chapter**：Saga 中的每個章節代表一筆本地交易。章節有名稱、結果（可以是 `INIT`、`SUCCESS` 或 `ROLLBACK`）與輸入值。`Chapter` 類別提供取得與設定這些屬性的方法。

3. **Service**：服務執行一筆本地交易。它處理章節的輸入值並回傳 `ChapterResult`。如果交易失敗，它會將章節狀態設為 `ROLLBACK`。

4. **Service Discovery**：此元件負責探索可用服務並執行 Saga。它依序處理 Saga 中的每個章節。如果某個章節失敗，Saga 將回復。

5. **Saga Result**：Saga 的結果可以是 `PROGRESS`、`FINISHED` 或 `ROLLBACKED`。這由 `Saga` 類別的 `getResult` 方法決定。

在真實應用程式中，`Service` 類別會包含執行本地交易與處理失敗的邏輯。`Saga` 類別會管理本地交易的順序，確保每筆交易以正確順序執行，且交易失敗時 Saga 會回復。

**片段 1：建立 Saga**

使用 Saga 模式的第一步是建立 Saga。Saga 是一連串章節，每個章節代表一筆本地交易。`Saga` 類別提供加入章節與檢查章節是否存在的方法。

```java
// 建立新的 Saga
Saga saga = Saga.create();
```

**片段 2：將章節加入 Saga**

Saga 中的每個章節代表一筆本地交易。我們可以使用 `chapter` 方法將章節加入 Saga。

```java
// 將章節加入 Saga
saga.chapter("init an order");
saga.chapter("booking a Fly");
saga.chapter("booking a Hotel");
saga.chapter("withdrawing Money");
```

**片段 3：設定章節的輸入值**

Saga 中的每個章節可以有輸入值。我們可以使用 `setInValue` 方法設定最後加入章節的輸入值。

```java
// 設定章節的輸入值
saga.chapter("init an order").setInValue("good_order");
```

**片段 4：執行 Saga**

我們可以使用服務執行 Saga。服務會依序處理 Saga 中的每個章節。如果某個章節失敗，Saga 將回復。

```java
// 執行 Saga
var service = sd.findAny();
var goodOrderSaga = service.execute(saga);
```

**片段 5：檢查 Saga 的結果**

我們可以使用 `getResult` 方法檢查 Saga 的結果。此方法回傳 Saga 的結果，可以是 `PROGRESS`、`FINISHED` 或 `ROLLBACKED`。

```java
// 檢查 Saga 的結果
SagaResult result = goodOrderSaga.getResult();
```

`SagaApplication` 類別有一個 `main` 方法用來執行範例。

```java
@Slf4j
public class SagaApplication {

  public static void main(String[] args) {
    var sd = serviceDiscovery();
    var service = sd.findAny();
    var goodOrderSaga = service.execute(newSaga("good_order"));
    var badOrderSaga = service.execute(newSaga("bad_order"));
    LOGGER.info("orders: goodOrder is {}, badOrder is {}",
        goodOrderSaga.getResult(), badOrderSaga.getResult());
  }

  private static Saga newSaga(Object value) {
    return Saga
        .create()
        .chapter("init an order").setInValue(value)
        .chapter("booking a Fly")
        .chapter("booking a Hotel")
        .chapter("withdrawing Money");
  }

  private static ServiceDiscoveryService serviceDiscovery() {
    var sd = new ServiceDiscoveryService();
    return sd
        .discover(new OrderService(sd))
        .discover(new FlyBookingService(sd))
        .discover(new HotelBookingService(sd))
        .discover(new WithdrawMoneyService(sd));
  }
}
```

1. **Saga**：`SagaApplication` 使用 `Saga.create()` 方法建立新的 Saga。接著使用 `chapter` 方法將章節加入 Saga，並使用 `setInValue` 方法設定每個章節的輸入值。
2. **Service**：`SagaApplication` 使用服務執行 Saga 中的章節。每個服務代表一筆本地交易。`SagaApplication` 使用 `ServiceDiscoveryService` 探索可用服務並執行 Saga。
3. **Service Discovery**：`ServiceDiscoveryService` 用來探索可用服務。`SagaApplication` 使用它來尋找服務並執行 Saga。
4. **Saga Execution**：`SagaApplication` 使用服務的 `execute` 方法執行 Saga。它建立兩個 Saga，一個是好訂單、一個是壞訂單，並執行它們。
5. **Saga Result**：`SagaApplication` 使用 `getResult` 方法檢查 Saga 的結果。它記錄好訂單 Saga 與壞訂單 Saga 的結果。

總之，`SagaApplication` 建立 Saga、將章節加入其中、設定每個章節的輸入值、探索服務、使用服務執行 Saga，並檢查 Saga 的結果。

執行範例會產生以下主控台輸出：

```
11:32:17.779 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'init an order' has been started. The data good_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'booking a Fly' has been started. The data good_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'booking a Hotel' has been started. The data good_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'withdrawing Money' has been started. The data good_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service --  the saga has been finished with FINISHED status
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'init an order' has been started. The data bad_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'booking a Fly' has been started. The data bad_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'booking a Hotel' has been started. The data bad_order has been stored or calculated successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The chapter 'withdrawing Money' has been started. But the exception has been raised.The rollback is about to start
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The Rollback for a chapter 'booking a Hotel' has been started. The data bad_order has been rollbacked successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The Rollback for a chapter 'booking a Fly' has been started. The data bad_order has been rollbacked successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service -- The Rollback for a chapter 'init an order' has been started. The data bad_order has been rollbacked successfully
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.Service --  the saga has been finished with ROLLBACKED status
11:32:17.782 [main] INFO com.iluwatar.saga.choreography.SagaApplication -- orders: goodOrder is FINISHED, badOrder is ROLLBACKED
```

這是如何使用 Saga 設計模式的基本範例。在真實應用程式中，`Saga` 類別會管理本地交易的順序，確保每筆交易以正確順序執行，且交易失敗時 Saga 會回復。

## 何時在 Java 中使用 Saga 模式

* 當你有跨多個微服務的複雜交易時。
* 當你需要確保跨服務的資料一致性，又不使用傳統的兩階段提交時。
* 當你需要以非同步方式處理長交易時。

## Saga 模式的實際應用

* 管理訂單、庫存與付款服務的電子商務平台。
* 在多個服務之間協調帳戶借記與貸記的銀行系統。
* 協調航班、飯店與租車的旅遊預訂系統。

## Saga 模式的優點與取捨

優點：

* 提升容錯與可靠性。
* 因服務解耦而具備可擴展性。
* 處理長交易時具備彈性。

取捨：

* 處理補償交易的複雜度增加。
* 需要謹慎設計以處理部分失敗與回復情境。
* 非同步特性可能造成延遲。

## 相關 Java 設計模式

* [事件溯源](https://java-design-patterns.com/patterns/event-sourcing/)：用來將狀態變更擷取為一連串事件，可透過提供狀態變更歷史來補足 Saga 模式。
* [命令查詢責任分離（CQRS）](https://java-design-patterns.com/patterns/command-query-responsibility-segregation/)：可與 Saga 模式結合使用，分離命令與查詢責任，提升可擴展性與容錯。

## 參考資料與致謝

* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/3y6yv1z)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [Pattern: Saga (microservices.io)](https://microservices.io/patterns/data/saga.html)
* [Saga distributed transactions pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/reference-architectures/saga/saga)
