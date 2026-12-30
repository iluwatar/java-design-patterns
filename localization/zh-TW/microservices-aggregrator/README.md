---
title: "Java 中的 Microservices Aggregator 模式：在 Java 中打造高效的複合服務"
shortTitle: Microservices Aggregator
description: "透過 Java 範例了解 Microservices Aggregator 設計模式。理解其意圖、真實世界應用、優點與取捨，以打造可擴展的系統設計。"
category: Architectural
language: zh-TW
tag:
  - API design
  - Client-server
  - Data processing
  - Decoupling
  - Integration
  - Microservices
  - Scalability
---

## 別名

* API Composition

## Microservices Aggregator 設計模式的意圖

Microservices Aggregator 模式有助於將多個微服務的回應彙整成單一統一的回應，藉此最佳化可擴展系統中的用戶端與伺服器互動。

## Microservices Aggregator 模式的詳細說明與真實世界範例

真實世界範例

> 在一個旅遊預訂平台中，Aggregator 微服務會整合來自航班、飯店與租車微服務的資料，提供無縫的使用者體驗並提升可擴展性。平台不讓使用者分別向每個服務發出請求，而是採用一個 Aggregator 微服務。這個微服務會呼叫上述每個服務、收集它們的回應，再將資訊整合為單一統一的回應傳回給使用者。這樣能在一處提供所有必要的旅遊細節，簡化使用者體驗，並減少使用者與底層服務之間所需的直接互動次數。

用白話來說

> Microservices Aggregator 會從各個微服務收集一塊塊資料，並回傳彙整後的結果供後續處理。

Stack Overflow 的說法

> Microservices Aggregator 會呼叫多個服務，以實現應用程式所需的功能。

架構圖

![Microservices Aggregator 架構圖](./etc/microservices-aggregator-architecture-diagram.png)

## Java 中 Microservices Aggregator 模式的程式範例

我們的網路市集利用一個 Aggregator 微服務，從各自獨立的微服務取得合併後的商品與庫存資訊，確保高效的資料處理並改善系統效能。

先從資料模型開始。以下是我們的 `Product`。

```java
public class Product {
    private String title;
    private int productInventories;
    // Other properties and methods...
}
```

接著我們可以引入 `Aggregator` 微服務。它包含用來呼叫各個微服務的用戶端 `ProductInformationClient` 與 `ProductInventoryClient`。

```java

@RestController
public class Aggregator {

    @Resource
    private ProductInformationClient informationClient;

    @Resource
    private ProductInventoryClient inventoryClient;

    @RequestMapping(path = "/product", method = RequestMethod.GET)
    public Product getProduct() {

        var product = new Product();
        var productTitle = informationClient.getProductTitle();
        var productInventory = inventoryClient.getProductInventories();

        //Fallback to error message
        product.setTitle(requireNonNullElse(productTitle, "Error: Fetching Product Title Failed"));

        //Fallback to default error inventory
        product.setProductInventories(requireNonNullElse(productInventory, -1));

        return product;
    }
}
```

以下是資訊微服務實作的核心。庫存微服務與之類似，只是回傳庫存數量。

```java

@RestController
public class InformationController {
    @RequestMapping(value = "/information", method = RequestMethod.GET)
    public String getProductTitle() {
        return "The Product Title.";
    }
}
```

現在呼叫我們的 `Aggregator` REST API 就會回傳商品資訊。

```bash
# Example bash call
curl http://localhost:50004/product

# Example output
{"title":"The Product Title.","productInventories":5}
```

## 何時在 Java 中使用 Microservices Aggregator 模式

Microservices Aggregator 模式非常適合需要來自多個微服務的複合回應的情境，例如電子商務與儀表板應用程式，在這些情境中，彙整後的資料能提升使用者體驗與系統效率。

## Microservices Aggregator 模式的優點與取捨

優點：

* 簡化用戶端：用戶端只與單一服務互動，不必管理對多個微服務的呼叫，藉此簡化用戶端邏輯。
* 降低延遲：透過彙整回應，網路呼叫的次數得以減少，進而改善應用程式的整體延遲。
* 解耦：用戶端與各個微服務解耦，讓微服務版圖的變更更具彈性，且不會影響用戶端。
* 集中式邏輯：彙整讓我們能集中對從各個服務收集到的資料進行轉換與邏輯套用，這比在用戶端處理、或分散到多個服務中更有效率。

取捨：

* 單點故障：如果設計時沒有考量高可用性與可擴展性，aggregator 服務可能成為瓶頸或單點故障。
* 複雜度：實作 aggregator 可能會引入複雜度，特別是在處理多個服務時的資料彙整邏輯與錯誤處理方面。

## 相關的 Java 設計模式

* [API Gateway](https://java-design-patterns.com/patterns/microservices-api-gateway/)：Microservices Aggregator 模式經常與 API Gateway 搭配使用，API Gateway 為用戶端存取多個微服務提供單一進入點。
* [Composite](https://java-design-patterns.com/patterns/composite/)：Microservices Aggregator 模式可以視為 Composite 模式的一種形式，其中複合物就是來自多個微服務的彙整回應。
* [Facade](https://java-design-patterns.com/patterns/facade/)：Microservices Aggregator 模式可以視為 Facade 模式的一種形式，其中外觀就是為用戶端提供簡化介面的 aggregator 服務。

## 參考資料與致謝

* [Building Microservices: Designing Fine-Grained Systems](https://amzn.to/43aGpSR)
* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/3y6yv1z)
* [Designing Distributed Systems: Patterns and Paradigms for Scalable, Reliable Services](https://amzn.to/3T9g9Uj)
* [Microservice Architecture: Aligning Principles, Practices, and Culture](https://amzn.to/3T9jZNi)
* [Microservices Patterns: With examples in Java](https://amzn.to/4a5LHkP)
* [Pattern: API Composition](https://microservices.io/patterns/data/api-composition.html)
* [Production-Ready Microservices: Building Standardized Systems Across an Engineering Organization](https://amzn.to/4a0Vk4c)
* [Microservice Design Patterns (Arun Gupta)](http://web.archive.org/web/20190705163602/http://blog.arungupta.me/microservice-design-patterns/)
