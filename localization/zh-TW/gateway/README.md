---
title: "Java Gateway Pattern：簡化外部系統整合"
shortTitle: Gateway
description: "探索 Java 中的 Gateway 設計模式，這是整合遠端服務與 API 的強大技術。透過實務範例與真實世界使用情境，了解如何封裝互動並簡化應用程式架構。"
category: Integration
language: zh-TW
tag:
  - API design
  - Data access
  - Decoupling
  - Enterprise patterns
---

## 別名

* Service Gateway

## Gateway 設計模式的意圖

Gateway 設計模式是 Java 設計模式中簡化 API 整合與遠端服務互動的重要概念。它為外部系統提供統一且簡化的介面，提升應用程式的可維護性與架構。透過封裝這些互動，Gateway pattern 確保鬆散耦合，並促進更模組化、可擴充的軟體設計，使其成為穩健且高效應用程式開發不可或缺的一環。

## Gateway Pattern 的詳細說明與真實世界範例

真實世界範例

> 在真實世界的應用程式中，公司經常需要與多個外部系統互動。Gateway 設計模式為這類互動提供統一介面，處理協定轉換與資料轉換，藉此確保內部與外部元件之間的鬆散耦合。'
> 
> 想像一家物流公司使用多個第三方服務來處理各種營運，例如出貨、庫存管理與客戶通知。這些服務各自有自己的 API，使用不同的協定與資料格式。為了簡化互動，該公司實作了 Gateway 設計模式。這個 gateway 作為所有第三方服務互動的統一介面，讓公司的內部系統能與這些服務無縫溝通。gateway 處理協定轉換、資料轉換與請求路由，確保內部系統與每個外部服務的細節保持解耦。這種設置改善了可維護性與可擴充性，同時為外部通訊提供單一控制點。

用白話來說

> Gateway 可以提供一個介面，讓內部系統能利用外部服務。

Wikipedia 說

> 一台作為 API 前端的伺服器，接收 API 請求、執行節流與安全政策、將請求傳給後端服務，再將回應傳回給請求者。

循序圖

![Gateway 循序圖](./etc/gateway-sequence-diagram.png)

## Java Gateway Pattern 的程式範例

首先，我們定義一個 `Gateway` 介面。這個介面代表我們外部服務的契約。每個我們想互動的服務都會實作這個介面。

```java
public interface Gateway {
  void execute();
}
```

接著，我們建立外部服務。這些是我們的應用程式需要互動的服務。每個服務都實作 `Gateway` 介面，並提供自己對 `execute` 方法的實作。

```java
public class ExternalServiceA implements Gateway {
  @Override
  public void execute() {
    // Implementation for ExternalServiceA
  }
}
```

```java
public class ExternalServiceB implements Gateway {
  @Override
  public void execute() {
    // Implementation for ExternalServiceB
  }
}
```

```java
public class ExternalServiceC implements Gateway {
  @Override
  public void execute() {
    // Implementation for ExternalServiceC
  }
}
```

然後我們建立一個 `GatewayFactory` 類別。這個類別維護所有可用 gateway 的註冊表。它提供註冊新 gateway 以及依鍵值取得 gateway 的方法。

```java
public class GatewayFactory {
  private Map<String, Gateway> gateways = new HashMap<>();

  public void registerGateway(String key, Gateway gateway) {
    gateways.put(key, gateway);
  }

  public Gateway getGateway(String key) {
    return gateways.get(key);
  }
}
```

最後，我們有主要應用程式。應用程式使用 `GatewayFactory` 註冊並取得 gateway。接著它使用這些 gateway 與外部服務互動。

```java
public class App {
  public static void main(String[] args) throws Exception {
    GatewayFactory gatewayFactory = new GatewayFactory();

    // Register different gateways
    gatewayFactory.registerGateway("ServiceA", new ExternalServiceA());
    gatewayFactory.registerGateway("ServiceB", new ExternalServiceB());
    gatewayFactory.registerGateway("ServiceC", new ExternalServiceC());

    // Use an executor service for execution
    Gateway serviceA = gatewayFactory.getGateway("ServiceA");
    Gateway serviceB = gatewayFactory.getGateway("ServiceB");
    Gateway serviceC = gatewayFactory.getGateway("ServiceC");

    // Execute external services
    try {
      serviceA.execute();
      serviceB.execute();
      serviceC.execute();
    } catch (ThreadDeath e) {
      LOGGER.info("Interrupted!" + e);
      throw e;
    }
  }
}
```

執行範例會產生以下輸出。

```
09:24:44.030 [main] INFO com.iluwatar.gateway.ExternalServiceA -- Executing Service A
09:24:45.038 [main] INFO com.iluwatar.gateway.ExternalServiceB -- Executing Service B
09:24:46.043 [main] INFO com.iluwatar.gateway.ExternalServiceC -- Executing Service C
```

這個範例示範如何使用 Gateway 設計模式簡化與多個外部服務的互動。每個服務都被封裝在一個共用介面之後，應用程式與這個介面互動，而不是直接與服務互動。這降低了耦合，讓應用程式更容易維護與擴充。

## 何時在 Java 中使用 Gateway Pattern

在與遠端服務或 API 整合時使用 Gateway pattern。它在微服務架構中特別有益，可透過定義明確的介面管理通訊。

## Java Gateway Pattern 的真實世界應用

* 微服務中的 API Gateway：作為中介，處理來自用戶端的傳入請求，將其導向微服務架構中適當的服務。
* 資料庫 Gateway：提供統一介面來存取各種資料庫系統的資料，隱藏資料庫查詢與資料擷取的細節。

## Gateway Pattern 的效益與取捨

效益：

* Gateway 設計模式透過將外部 API 與服務的細節抽象化在更簡單的介面之後，降低複雜度。
* 促進應用程式與其對外部系統相依性之間的鬆散耦合。
* 讓系統更容易測試與維護。

取捨：

* 引入額外一層，可能影響效能。
* 需要仔細設計，避免建立出成為瓶頸的單體 gateway。

## 相關 Java 設計模式

* [Facade](https://java-design-patterns.com/patterns/facade/)：與 Gateway 相似，都是抽象化複雜子系統，但 Gateway 特別針對外部或遠端介面。
* [Adapter](https://java-design-patterns.com/patterns/adapter/)：雖然兩種模式都為子系統提供不同的介面，Gateway 更聚焦於網路化的資料來源與服務。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：常一起使用，因為兩者都能控制與管理對另一個物件的存取，但 Gateway 特別處理外部服務。
* [API Gateway](https://java-design-patterns.com/patterns/microservices-api-gateway/)：常被視為 Gateway pattern 的特化，它特別管理 API 請求，並將其路由到後端系統中適當的服務。

## 參考資料與致謝

* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Gateway (Martin Fowler)](https://martinfowler.com/articles/gateway-pattern.html)
