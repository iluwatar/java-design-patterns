---
title: "Java 發布-訂閱模式：以非同步溝通解耦元件"
shortTitle: 發布-訂閱
description: "透過詳細範例探索 Java 中的發布-訂閱設計模式。了解它如何讓元件在不直接認識彼此的情況下非同步溝通，幫助建立鬆耦合、可擴展且彈性的系統。"
category: Messaging
language: zh-TW
tag:
    - Architecture
    - Asynchronous
    - Decoupling
    - Event-driven
    - Messaging
    - Microservices
    - Publish/subscribe
    - Scalability
---

## 發布-訂閱設計模式的目的

定義物件之間一對多的相依關係，讓發布者狀態改變或事件發生時，能自動通知多個訂閱者。

## 發布-訂閱模式的詳細說明與真實世界範例

真實世界範例

> 發布-訂閱模式的真實世界類比範例是新聞播送系統。新聞通訊社（發布者）播送突發新聞，卻不知道具體由誰接收。訂閱者，例如電視台、新聞網站或手機新聞 App，各自決定想接收哪類新聞（例如體育、政治、天氣），並在相關事件發生時自動收到通知。這種方式讓新聞通訊社無需知道訂閱者的細節，使資訊分發彈性且可擴展。

簡單來說

> 發布-訂閱設計模式讓發送者（發布者）能在不知道接收者是誰的情況下，將訊息廣播給多個接收者（訂閱者），使系統具備鬆耦合與非同步溝通。

維基百科指出

> 在軟體架構中，發布-訂閱（publish–subscribe 或 pub/sub）是一種訊息模式，發布者將訊息分類，訂閱者接收這些類別的訊息。
這與發布者直接將訊息傳送給訂閱者的典型訊息模式形成對比。同樣地，訂閱者對一個或多個類別表示興趣，只接收感興趣的訊息，而不知道有哪些發布者（如果有的話）。發布-訂閱是訊息佇列範式的兄弟，通常是較大型訊息導向中介軟體系統的一部分。
大多數訊息系統的 API 都同時支援 pub/sub 與訊息佇列模型；例如 Java Message Service（JMS）。

循序圖

![發布-訂閱循序圖](./etc/publish-subscribe-sequence-diagram.png)

## Java 發布-訂閱模式的程式範例

首先，我們找出觸發發布者-訂閱者互動的事件。常見範例包括：

* 根據天氣事件（例如地震、洪水與龍捲風）發送警報。
* 根據溫度變化發送通知。
* 支援工單建立時，寄送電子郵件給客戶支援。

### 定義訊息

我們從一個簡單的訊息類別開始，它封裝從發布者傳送給訂閱者的資訊。

```java
public record Message(Object content) {
}
```

### 定義主題

主題（Topic）代表一個事件類別，訂閱者可以向它註冊，發布者可以向它發布訊息。每個主題都有：

* 唯一識別碼或名稱（例如 WEATHER、TEMPERATURE、CUSTOMER_SUPPORT）。
* 監聽此主題的訂閱者集合。

訂閱者可以動態訂閱或取消訂閱。

```java
@Getter
@Setter
@RequiredArgsConstructor
public class Topic {

  private final String topicName;
  private final Set<Subscriber> subscribers = new CopyOnWriteArraySet<>();

  public void addSubscriber(Subscriber subscriber) {
    subscribers.add(subscriber);
  }

  public void removeSubscriber(Subscriber subscriber) {
    subscribers.remove(subscriber);
  }

  public void publish(Message message) {
    for (Subscriber subscriber : subscribers) {
      CompletableFuture.runAsync(() -> subscriber.onMessage(message));
    }
  }
}
```

### 發布者實作

發布者維護它可以發布的主題集合。

* 發布之前，主題必須先註冊。
* 發布時，它將訊息轉發給對應主題的訂閱者。

```java
public class PublisherImpl implements Publisher {

    private static final Logger logger = LoggerFactory.getLogger(PublisherImpl.class);
    private final Set<Topic> topics = new HashSet<>();

    @Override
    public void registerTopic(Topic topic) {
        topics.add(topic);
    }

    @Override
    public void publish(Topic topic, Message message) {
        if (!topics.contains(topic)) {
            logger.error("This topic is not registered: {}", topic.getName());
            return;
        }
        topic.publish(message);
    }
}
```

### 定義訂閱者

訂閱者實作一個處理傳入訊息的介面。

* 每個訂閱者依特定邏輯處理訊息。
* 訂閱者可以註冊到多個主題。

```java
public interface Subscriber {
    void onMessage(Message message);
}
```

訂閱者範例：

* WeatherSubscriber：處理天氣事件或溫度變化的警報。
* CustomerSupportSubscriber：透過寄送電子郵件處理支援工單。
* DelayedWeatherSubscriber：模擬延遲處理，以示範非同步行為。

### 使用範例（呼叫方式）

以下是所有元件如何連接：

1. 建立發布者
2. 向發布者註冊主題
3. 建立訂閱者並訂閱相關主題
4. 發布訊息
5. 動態管理訂閱

```java
public static void main(String[] args) throws InterruptedException {

    final String topicWeather = "WEATHER";
    final String topicTemperature = "TEMPERATURE";
    final String topicCustomerSupport = "CUSTOMER_SUPPORT";

    // 1. create the publisher.
    Publisher publisher = new PublisherImpl();

    // 2. define the topics and register on publisher
    Topic weatherTopic = new Topic(topicWeather);
    publisher.registerTopic(weatherTopic);

    Topic temperatureTopic = new Topic(topicTemperature);
    publisher.registerTopic(temperatureTopic);

    Topic supportTopic = new Topic(topicCustomerSupport);
    publisher.registerTopic(supportTopic);

    // 3. Create the subscribers and subscribe to the relevant topics
    // weatherSub1 will subscribe to two topics WEATHER and TEMPERATURE.
    Subscriber weatherSub1 = new WeatherSubscriber();
    weatherTopic.addSubscriber(weatherSub1);
    temperatureTopic.addSubscriber(weatherSub1);

    // weatherSub2 will subscribe to WEATHER topic
    Subscriber weatherSub2 = new WeatherSubscriber();
    weatherTopic.addSubscriber(weatherSub2);

    // delayedWeatherSub will subscribe to WEATHER topic
    // NOTE :: DelayedWeatherSubscriber has a 0.2 sec delay of processing message.
    Subscriber delayedWeatherSub = new DelayedWeatherSubscriber();
    weatherTopic.addSubscriber(delayedWeatherSub);

    // subscribe the customer support subscribers to the CUSTOMER_SUPPORT topic.
    Subscriber supportSub1 = new CustomerSupportSubscriber();
    supportTopic.addSubscriber(supportSub1);
    Subscriber supportSub2 = new CustomerSupportSubscriber();
    supportTopic.addSubscriber(supportSub2);

    // 4. publish message from each topic
    publisher.publish(weatherTopic, new Message("earthquake"));
    publisher.publish(temperatureTopic, new Message("23C"));
    publisher.publish(supportTopic, new Message("support@test.de"));

    // 5. unregister subscriber from TEMPERATURE topic
    temperatureTopic.removeSubscriber(weatherSub1);

    // 6. publish message under TEMPERATURE topic
    publisher.publish(temperatureTopic, new Message("0C"));

    /*
     * Finally, we wait for the subscribers to consume messages to check the output.
     * The output can change on each run, depending on how long the execution on each
     * subscriber would take
     * Expected behavior:
     * - weatherSub1 will consume earthquake and 23C
     * - weatherSub2 will consume earthquake
     * - delayedWeatherSub will take longer and consume earthquake
     * - supportSub1, supportSub2 will consume support@test.de
     * - the message 0C will not be consumed because weatherSub1 unsubscribed from TEMPERATURE topic
     */
    TimeUnit.SECONDS.sleep(2);
}
```

### 程式輸出

由於訂閱者非同步處理，輸出可能有所不同：

```
14:01:45.599 [ForkJoinPool.commonPool-worker-6] INFO com.iluwatar.publish.subscribe.subscriber.CustomerSupportSubscriber -- Customer Support Subscriber: 1416331388 sent the email to: support@test.de
14:01:45.599 [ForkJoinPool.commonPool-worker-4] INFO com.iluwatar.publish.subscribe.subscriber.WeatherSubscriber -- Weather Subscriber: 1949521124 issued message: 23C
14:01:45.599 [ForkJoinPool.commonPool-worker-2] INFO com.iluwatar.publish.subscribe.subscriber.WeatherSubscriber -- Weather Subscriber: 60629172 issued message: earthquake
14:01:45.599 [ForkJoinPool.commonPool-worker-5] INFO com.iluwatar.publish.subscribe.subscriber.CustomerSupportSubscriber -- Customer Support Subscriber: 1807508804 sent the email to: support@test.de
14:01:45.599 [ForkJoinPool.commonPool-worker-1] INFO com.iluwatar.publish.subscribe.subscriber.WeatherSubscriber -- Weather Subscriber: 1949521124 issued message: earthquake
14:01:47.600 [ForkJoinPool.commonPool-worker-3] INFO com.iluwatar.publish.subscribe.subscriber.DelayedWeatherSubscriber -- Delayed Weather Subscriber: 2085808749 issued message: earthquake
```

這展示了：

* 訂閱者各自獨立對發布到所訂閱主題的訊息作出反應。
* 動態訂閱管理讓我們能改變哪些訂閱者監聽特定主題。
* Java 應用程式中發布-訂閱模式的非同步與鬆耦合特性。

## 何時使用發布-訂閱模式

* 當應用程式需要在事件生產者與消費者之間鬆耦合時。
* 在多個訂閱者各自獨立對同一事件作出反應的情境中。
* 開發可擴展的非同步訊息系統時，特別是在微服務架構中。

## 發布-訂閱模式的實際應用

* Java Message Service（JMS）實作（ActiveMQ、RabbitMQ）
* Apache Kafka（廣泛用於以 Java 為基礎的微服務）
* Spring Framework 的事件發布與監聽機制
* Java 應用程式中的 Google Cloud Pub/Sub
* 搭配 Java SDK 的 AWS Simple Notification Service（SNS）

## 發布-訂閱模式的優點與取捨

優點：

* 發布者與訂閱者之間的鬆耦合促進彈性。
* 新訂閱者容易加入，提升可擴展性與可維護性。
* 支援非同步溝通，提升系統回應能力。

取捨：

* 非同步訊息處理與除錯困難使複雜度增加。
* 若基礎設施不可靠，可能有訊息傳遞延遲與不一致。
* 有訊息洪泛的風險，需要適當的基礎設施與消費者管理。

## 相關 Java 設計模式

* [觀察者模式](https://java-design-patterns.com/patterns/observer/)：兩種模式都建立發布者-訂閱者關係；然而，觀察者通常在單一應用程式邊界內同步運作，發布-訂閱則常是分散式且非同步的。
* [中介者模式](https://java-design-patterns.com/patterns/mediator/)：中介者以集中方式封裝物件之間的互動，發布-訂閱則提供去中心化、鬆耦合的互動。

## 參考資料與致謝

* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
* [Publisher-Subscriber Pattern (Microsoft)](https://learn.microsoft.com/en-us/azure/architecture/patterns/publisher-subscriber)
