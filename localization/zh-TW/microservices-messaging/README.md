---
title: "Java Microservices Messaging Pattern：實現服務間的非同步通訊"
shortTitle: Microservices Messaging
description: "了解 Microservices Messaging pattern，這是一種透過訊息代理實現服務間非同步通訊的方法，可強化分散式系統中的解耦、可擴展性與容錯能力。"
category: Integration
language: zh-TW
tag:
  - API design
  - Asynchronous
  - Cloud distributed
  - Decoupling
  - Enterprise patterns
  - Event-driven
  - Messaging
  - Microservices
  - Scalability
---
## 別名

* Asynchronous Messaging
* Event-Driven Communication
* Message-Oriented Middleware (MOM)

## Microservices Messaging 設計模式的意圖

Microservices Messaging pattern 透過訊息傳遞實現微服務間的非同步通訊，帶來更好的解耦、可擴展性與容錯能力。服務透過由訊息代理管理的訊息通道交換訊息來通訊。

## Microservices Messaging Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個電子商務平台，顧客下了一筆訂單。Order Service 把一則「Order Created」訊息發布到訊息代理。多個服務聆聽這則訊息：Inventory Service 更新庫存水準，Payment Service 處理付款，Notification Service 寄送確認電子郵件。每個服務獨立運作，以自己的步調處理訊息，不阻塞其他服務。若 Payment Service 暫時停機，訊息代理會保留訊息直到它復原，確保沒有資料遺失。

用白話來說

> Microservices Messaging pattern 讓服務透過訊息代理非同步通訊，使它們能獨立工作，不必互相等待。

維基百科說

> 以訊息為導向的中介軟體（message-oriented middleware）是支援分散式系統間傳送與接收訊息的軟體或硬體基礎設施。MOM 讓應用程式模組能分散在異質平台上，並降低開發跨多個作業系統與網路協定的應用程式的複雜度。

流程圖

![Microservices Messaging 流程圖](./etc/microservices-messaging-flowchart.png)



## Java Microservices Messaging Pattern 的程式範例


Microservices Messaging pattern 示範服務如何透過訊息代理通訊，而不直接耦合。在這個範例中，我們展示一個訂單處理系統，其中服務非同步交換訊息。

`Message` 類別代表服務間交換的資料。

```java
public class Message {
  private final String id;
  private final String content;
  private final LocalDateTime timestamp;

  public Message(String content) {
    this.id = UUID.randomUUID().toString();
    this.content = content;
    this.timestamp = LocalDateTime.now();
  }

  // Getters
}
```

`MessageBroker` 扮演中介者，在生產者與消費者之間路由訊息。

```java
public class MessageBroker {
  private final Map subscribers = new ConcurrentHashMap<>();

  public void subscribe(String topic, Consumer handler) {
    subscribers.computeIfAbsent(topic, k -> new ArrayList<>()).add(handler);
  }

  public void publish(String topic, Message message) {
    List<Consumer> handlers = subscribers.get(topic);
    if (handlers != null) {
      handlers.forEach(handler -> handler.accept(message));
    }
  }
}
```

`OrderService` 是發布訂單訊息的訊息生產者。

```java
public class OrderService {
  private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);
  private final MessageBroker broker;

  public OrderService(MessageBroker broker) {
    this.broker = broker;
  }

  public void createOrder(String orderId) {
    Message message = new Message("Order Created: " + orderId);
    broker.publish("order-topic", message);
    LOGGER.info("Published order message: {}", orderId);
  }
}
```

`InventoryService` 是處理庫存更新的訊息消費者。

```java
public class InventoryService {
  private static final Logger LOGGER = LoggerFactory.getLogger(InventoryService.class);

  public void handleMessage(Message message) {
    LOGGER.info("Inventory Service received: {}", message.getContent());
    LOGGER.info("Updating inventory...");
  }
}
```

`PaymentService` 處理付款處理訊息。

```java
public class PaymentService {
  private static final Logger LOGGER = LoggerFactory.getLogger(PaymentService.class);

  public void handleMessage(Message message) {
    LOGGER.info("Payment Service received: {}", message.getContent());
    LOGGER.info("Processing payment...");
  }
}
```

`main` 應用程式示範 messaging pattern 的實際運作。

```java
public class App {
  private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) throws InterruptedException {
    final MessageBroker broker = new MessageBroker();

    final InventoryService inventoryService = new InventoryService();
    final PaymentService paymentService = new PaymentService();

    broker.subscribe("order-topic", inventoryService::handleMessage);
    broker.subscribe("order-topic", paymentService::handleMessage);

    final OrderService orderService = new OrderService(broker);

    orderService.createOrder("ORDER-123");

    Thread.sleep(1000);
  }
}
```

主控台輸出：

```
Published order message: ORDER-123
Inventory Service received: Order Created: ORDER-123
Updating inventory...
Payment Service received: Order Created: ORDER-123
Processing payment...
```

循序圖

![Microservices Messaging 循序圖](./etc/microservices-messaging-sequence-diagram.png)

## 如何執行應用程式

### 選項 1：自動化腳本（推薦）

從模組目錄執行輔助腳本，它會自動經由 Docker Compose 啟動 Kafka（若已安裝 Docker 且 Kafka 尚未運行）並啟動應用程式：

* **Windows (PowerShell)**:
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\run-app.ps1
  ```
* **Linux / macOS**:
  ```bash
  ./run-app.sh
  ```

### 選項 2：Docker Compose

經由 Docker Compose 手動啟動 Kafka 容器並執行應用程式：

```bash
# Start Kafka container on port 9092
docker compose up -d

# Run the application
../mvnw compile exec:java -Dexec.mainClass="com.iluwatar.messaging.App"

# Stop Kafka container when finished
docker compose down
```

## 何時在 Java 中使用 Microservices Messaging Pattern

* 當服務需要通訊而不互相阻塞時。
* 在元件間需要鬆散耦合的系統中。
* 用於多個服務對事件作出反應的事件驅動架構。
* 當你需要透過緩衝訊息來處理流量尖峰時。
* 在服務可能暫時無法使用的分散式系統中。

## Java Microservices Messaging Pattern 的真實世界應用

* 使用 Apache Kafka、RabbitMQ 或 ActiveMQ 進行服務通訊的 Java 應用程式。
* 用於訂單處理與庫存管理的電子商務平台。
* 用於交易處理與通知的金融服務。
* 用於感測器資料處理與事件處理的 IoT 系統。

## Microservices Messaging Pattern 的效益與取捨

* 服務鬆散耦合，可獨立開發與部署。
* 訊息緩衝在服務暫時無法使用時提升系統韌性。
* 支援多種通訊模式，例如 publish/subscribe 與 request/reply。
* 透過允許平行訊息處理，強化可擴展性。
* 天然支援事件驅動架構。

取捨：

* 訊息代理基礎設施引入額外複雜度。
* 訊息代理需要高可用性設置。
* 是最終一致性，而非立即一致性。
* 除錯非同步流程比同步呼叫更複雜。
* 需要處理訊息重複，並確保消費者具冪等性。

## 相關 Java 設計模式

* [Saga Pattern](https://java-design-patterns.com/patterns/saga/)：使用 messaging 協調分散式交易。
* [CQRS Pattern](https://java-design-patterns.com/patterns/cqrs/)：常使用 messaging 分離讀取與寫入操作。
* [Event Sourcing](https://java-design-patterns.com/patterns/event-sourcing/)：把狀態變更儲存為訊息。
* [API Gateway](https://java-design-patterns.com/patterns/microservices-api-gateway/)：為同步請求補足 messaging。

## 參考資料與致謝

* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3vLKqET)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [Building Event-Driven Microservices: Leveraging Organizational Data at Scale](https://amzn.to/3PihS9R)
* [Pattern: Messaging (microservices.io)](https://microservices.io/patterns/communication-style/messaging.html)
* [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
