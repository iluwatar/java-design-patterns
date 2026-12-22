---
title: "Java 的 Transactional Outbox 模式：確保可靠的事件發布"
shortTitle: Transactional Outbox
description: "學習如何使用 Spring Boot 與 H2 在 Java 中實作 Transactional Outbox 模式。掌握可靠的事件發布，消除微服務中的雙重寫入不一致問題。"
category: Architectural
language: zh-TW
tag:
  - Spring Boot
  - Microservices
  - Event-Driven
  - Messaging
  - Persistence
---

## 又稱為

* Outbox Pattern
* Application Event Outbox
* Transactional Event Outbox

## Transactional Outbox 模式的意圖

Transactional Outbox 模式能在微服務架構中可靠地發布事件，而不需要分散式交易（XA/2PC）。透過在同一個資料庫交易中持久化業務資料與事件通知，它保證訊息發布始終與資料庫變更保持一致。

## 以真實世界範例詳細說明此模式

### 真實世界類比

> 想像你撰寫一份重要合約，並在單一動作中將要寄出的通知放進桌邊的郵件寄件匣托盤。即使郵差稍後才到，文件也已安全地暫存在寄件匣托盤中，不會遺失。一位專責的郵務人員會定期檢查寄件匣托盤，並將信件送到郵局。

### 白話說明

> 服務不是以兩個分開的網路呼叫來更新資料庫並直接向訊息代理（message broker）發布訊息，而是在單一資料庫交易中同時寫入業務實體與一筆 outbox 事件。一個分開的背景程序會定期讀取待處理的 outbox 事件，並將它們發布到訊息代理。

### 架構流程

```
+-------------------------------------------------------------+
|                      Service Boundary                       |
|                                                             |
|  +--------------------+         +------------------------+  |
|  |   Order Service    |         |   Outbox Publisher     |  |
|  +--------------------+         +------------------------+  |
|            |                                | (Polls)       |
|  (Atomic Transaction)                       v               |
|            |                    +------------------------+  |
|            +------------------> | Outbox Table (Pending) |  |
|            |                    +------------------------+  |
|            v                                | (Publishes)   |
|  +--------------------+                     v               |
|  |    Orders Table    |         +------------------------+  |
|  +--------------------+         |     Message Broker     |  |
|                                 +------------------------+  |
+-------------------------------------------------------------+
```

## 程式範例（Spring Boot）

### Order 與 Outbox 實體

`Order` 實體代表業務資料，而 `OutboxEvent` 代表暫存以供非同步發布的事件酬載（payload）。

```java
@Entity
@Table(name = "orders")
@Data
@Builder
public class Order {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String customerName;
  private String productName;
  private double amount;
  @Enumerated(EnumType.STRING)
  private OrderStatus status;
}

@Entity
@Table(name = "outbox_events")
@Data
@Builder
public class OutboxEvent {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String aggregateType;
  private String aggregateId;
  private String eventType;
  private String payload;
  @Enumerated(EnumType.STRING)
  private EventStatus status;
  private LocalDateTime createdAt;
  private LocalDateTime processedAt;
}
```

### 原子性交易寫入（`OrderService`）

此服務使用 Spring 的 `@Transactional`，在同一個交易情境中儲存訂單實體並建立一筆 outbox 事件。

```java
@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orderRepository;
  private final OutboxRepository outboxRepository;

  @Transactional
  public Order createOrder(String customerName, String productName, double amount) {
    var order = Order.builder()
        .customerName(customerName)
        .productName(productName)
        .amount(amount)
        .status(OrderStatus.CREATED)
        .createdAt(LocalDateTime.now())
        .build();

    var savedOrder = orderRepository.save(order);

    var outboxEvent = OutboxEvent.builder()
        .aggregateType("Order")
        .aggregateId(String.valueOf(savedOrder.getId()))
        .eventType("ORDER_CREATED")
        .payload(String.format("{\"orderId\":%d,\"amount\":%.2f}", savedOrder.getId(), amount))
        .status(EventStatus.PENDING)
        .createdAt(LocalDateTime.now())
        .build();

    outboxRepository.save(outboxEvent);
    return savedOrder;
  }
}
```

### 背景輪詢發布者（`OutboxPublisher`）

一個排程的背景程序會輪詢 `PENDING` 狀態的 outbox 事件，將它們發布到訊息代理，並將其狀態標記為 `PROCESSED`。

```java
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

  private final OutboxRepository outboxRepository;
  private final MessageBroker messageBroker;

  @Scheduled(fixedDelay = 5000)
  @Transactional
  public void processOutboxEvents() {
    List<OutboxEvent> pendingEvents = outboxRepository.findByStatus(EventStatus.PENDING);
    for (OutboxEvent event : pendingEvents) {
      messageBroker.publish("order-events", event.getPayload());
      event.setStatus(EventStatus.PROCESSED);
      event.setProcessedAt(LocalDateTime.now());
      outboxRepository.save(event);
    }
  }
}
```

## 類別圖

```mermaid
classDiagram
    class Order {
        +Long id
        +String customerName
        +String productName
        +double amount
        +OrderStatus status
    }
    class OutboxEvent {
        +Long id
        +String aggregateType
        +String aggregateId
        +String eventType
        +String payload
        +EventStatus status
        +LocalDateTime createdAt
        +LocalDateTime processedAt
    }
    class OrderService {
        +createOrder(customerName, productName, amount) Order
    }
    class OutboxPublisher {
        +processOutboxEvents() List~OutboxEvent~
    }
    class MessageBroker {
        <<interface>>
        +publish(topic, payload)
    }

    OrderService ..> Order : creates
    OrderService ..> OutboxEvent : creates
    OutboxPublisher ..> OutboxEvent : polls & updates
    OutboxPublisher --> MessageBroker : dispatches
```

## 何時使用 Transactional Outbox 模式

在以下情況使用此模式：

* 你需要更新資料庫並向事件代理發布訊息，且不能有資料遺失或不一致的雙重寫入。
* 分散式交易（XA 兩階段提交）不受支援、效能不佳，或會增加不必要的複雜度。
* 你正在建構需要**至少一次（at-least-once）**事件傳遞保證的事件驅動微服務。

## 真實世界應用

* 電子商務結帳系統，為帳務與訂單履行服務發出訂單建立事件。
* 金融交易處理服務，在資料庫更新的同時發出稽核日誌事件。
* 使用 Debezium 等 Change Data Capture（CDC）進行資料庫日誌探勘 outbox 模式的微服務。

## 效益與取捨

### 效益

* **無雙重寫入不一致**：防止因網路／代理中斷造成的訊息遺失或幻影事件。
* **至少一次傳遞**：保證事件傳遞到訊息消費者。
* **無分散式交易**：避免跨服務昂貴且脆弱的 XA/2PC 交易。

### 取捨

* **近即時延遲**：輪詢間隔會在事件派送前增加些許延遲。
* **重複訊息處理**：消費者必須實作冪等處理，以應對可能的訊息重新傳遞。
* **Outbox 資料表清理**：必須定期封存或清除 outbox 項目，以防止資料表不受控制地增長。

## 相關 Java 設計模式

* [Polling Publisher](https://java-design-patterns.com/patterns/polling-publisher/)
* [Saga Pattern](https://java-design-patterns.com/patterns/saga/)
* [Idempotent Consumer](https://java-design-patterns.com/patterns/microservices-idempotent-consumer/)
* [Event-Driven Architecture](https://java-design-patterns.com/patterns/event-driven-architecture/)

## 參考資料與致謝

* [Microservices.io - Pattern: Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html)
* [Debezium - Reliable Microservices Data Exchange With the Outbox Pattern](https://debezium.io/blog/2019/02/19/reliable-microservices-data-exchange-with-outbox-pattern/)
* [Designing Data-Intensive Applications - Martin Kleppmann](https://dataintensive.net/)
