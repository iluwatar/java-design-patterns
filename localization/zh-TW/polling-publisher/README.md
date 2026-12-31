---
title: "Java 中的 Polling Publisher-Subscriber 模式：優雅掌握非同步訊息傳遞"
shortTitle: Polling Pub/Sub
description: "學習如何使用 Spring Boot 與 Kafka 在 Java 中實作 Polling Publisher-Subscriber 系統。透過簡潔的程式範例，探索其架構、真實世界類比，以及非同步通訊的優點。"
category: Architectural
language: zh-TW
tag:
  - Spring Boot
  - Kafka
  - Microservices
  - Asynchronous Messaging
  - Decoupling
---

## 別名

* Event-Driven Architecture
* Asynchronous Pub/Sub Pattern
* Message Queue-Based Polling System

## Polling Publisher-Subscriber 模式的意圖

Polling Publisher-Subscriber 模式透過非同步、訊息驅動的通訊，將資料生產者與消費者解耦。一個服務輪詢資料來源，並把訊息發布到訊息代理（例如 Kafka），再由一個或多個訂閱者服務消費這些訊息。

## Polling Publisher-Subscriber 模式的詳細說明與真實世界範例

### 真實世界類比

> 一家新聞社不斷輪詢最新新聞更新。一旦收到新資訊，它就把資訊發布到不同的新聞媒體（電視、報紙、App）。每個媒體各自獨立消費並顯示這些更新。

### 用白話來說

> 一個服務定期檢查更新（輪詢），並把訊息傳送到 Kafka。另一個服務監聽 Kafka，並以非同步方式處理訊息。

### Wikipedia 的說法

> 此模式與 [Publish–subscribe model](https://en.wikipedia.org/wiki/Publish%E2%80%93subscribe_pattern) 非常相似，其中訊息由發布者傳送、由訂閱者接收，彼此互不認識。

### 架構流程

```
+------------+      +--------+      +-------------+
|  Publisher | ---> | Kafka  | ---> | Subscriber  |
+------------+      +--------+      +-------------+
```

## Java 中 Polling Publisher-Subscriber 模式的程式範例（Spring Boot + Kafka）

### Publisher 服務

- 使用 Spring 的 `@Scheduled` 定期輪詢資料。
- 把資料發布到 Kafka topic。
- 可選擇提供 REST API 以手動發布資料。

```java
@Scheduled(fixedRate = 5000)
public void pollAndPublish() {
    String data = pollingService.getLatestData();
    kafkaTemplate.send("updates-topic", data);
}
```

### Subscriber 服務

- 使用 `@KafkaListener` 監聽 Kafka topic。
- 以非同步方式處理訊息。

```java
@KafkaListener(topics = "updates-topic")
public void processUpdate(String message) {
    log.info("Received update: {}", message);
    updateProcessor.handle(message);
}
```

## 何時使用 Polling Publisher-Subscriber 模式

在以下情況使用此模式：

* 生產者無法進行即時推送。
* 希望生產者與消費者之間鬆耦合。
* 你需要非同步、可擴展的事件處理。
* 你正在建構事件驅動的微服務架構。

## Polling Publisher-Subscriber 模式在 Java 中的真實世界應用

* 即時報表儀表板
* 分散式系統的健康檢查彙總器
* IoT 遙測處理
* 通知與警示系統

## Polling Pub/Sub 模式的優點與取捨

### 優點

* 服務之間鬆耦合
* 非同步且可擴展的架構
* 透過 Kafka 中的訊息持久化具備容錯能力
* 容易以新的消費者或發布者擴充

### 取捨

* 輪詢會在資料產生與消費之間引入延遲
* 需要管理與設定 Kafka（或其他代理）
* 部署與基礎設施設定稍微複雜

## 相關 Java 設計模式

* [Observer Pattern](https://java-design-patterns.com/patterns/observer/)
* [Mediator Pattern](https://java-design-patterns.com/patterns/mediator/)
* [Message Queue Pattern](https://java-design-patterns.com/patterns/event-queue/)

## 參考資料與致謝

* [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
* [Spring Kafka Documentation](https://docs.spring.io/spring-kafka)
* [Spring Scheduled Tasks](https://www.baeldung.com/spring-scheduled-tasks)
* [Spring Kafka Tutorial – Baeldung](https://www.baeldung.com/spring-kafka)
* 靈感來自：[iluwatar/java-design-patterns](https://github.com/iluwatar/java-design-patterns)