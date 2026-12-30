---
title: "Java 中的 Microservices API Gateway 模式：以統一端點簡化服務存取"
shortTitle: Microservices API Gateway
description: "了解 API Gateway 模式如何簡化用戶端開發、強化安全性，並最佳化微服務架構中的通訊。探索範例、優點與最佳實務。"
category: Integration
language: zh-TW
tag:
  - API design
  - Cloud distributed
  - Decoupling
  - Enterprise patterns
  - Integration
  - Microservices
  - Scalability
  - Security
---

## Microservices API Gateway 設計模式的意圖

API Gateway 設計模式旨在為微服務架構中的一組微服務提供統一介面。它作為用戶端的單一進入點，將請求路由到適當的微服務並彙整結果，藉此簡化用戶端程式碼。

## 別名

* API Facade
* Backend for Frontends (BFF)

## Microservices API Gateway 模式的詳細說明與真實世界範例

真實世界範例

> 在一個大型電子商務平台中，API Gateway 被用作所有用戶端請求的單一進入點，藉此簡化用戶端開發。當使用者造訪網站或使用行動應用程式時，他們對商品資訊、使用者驗證、訂單處理與付款的請求全都會經由 API Gateway 路由。API Gateway 會處理使用者驗證、防止濫用的速率限制，以及用於監控的日誌記錄等工作，藉此提升整體的安全最佳化。這樣的設置簡化了用戶端介面，並確保所有後端微服務都能獨立演進，不會直接影響用戶端，從而強化微服務之間的通訊。這也透過提供一個集中式據點來執行政策與監控流量，進一步提升安全性。

用白話來說

> 對於以微服務架構實作的系統而言，API Gateway 是彙整對各個微服務呼叫的單一進入點。

Wikipedia 的說法

> API Gateway 是一台作為 API 前端的伺服器，它接收 API 請求、執行節流與安全政策、將請求傳遞給後端服務，再將回應傳回給請求者。閘道通常包含一個轉換引擎，用來即時編排並修改請求與回應。閘道也可以提供收集分析資料與快取等功能。閘道可以提供支援驗證、授權、安全性、稽核與法規遵循的功能。

循序圖

![Microservices API Gateway 循序圖](./etc/microservices-api-gateway-sequence-diagram.png)

## Java 中 Microservice API Gateway 的程式範例

這個實作展示了 API Gateway 模式在電子商務網站上可能的樣貌。`ApiGateway` 分別使用 `ImageClientImpl` 與 `PriceClientImpl` 呼叫 Image 與 Price 微服務。在桌上型裝置上瀏覽網站的顧客可以看到商品的價格資訊與圖片，因此 `ApiGateway` 會呼叫這兩個微服務，並將資料彙整到 `DesktopProduct` 模型中。然而，行動裝置使用者只會看到價格資訊，不會看到商品圖片。對於行動裝置使用者，`ApiGateway` 只會取得價格資訊，並用它來填入 `MobileProduct`。

以下是 Image 微服務的實作。

```java
public interface ImageClient {
    String getImagePath();
}

public class ImageClientImpl implements ImageClient {
    @Override
    public String getImagePath() {
        var httpClient = HttpClient.newHttpClient();
        var httpGet = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create("http://localhost:50005/image-path"))
                .build();

        try {
            var httpResponse = httpClient.send(httpGet, BodyHandlers.ofString());
            return httpResponse.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        return null;
    }
}
```

以下是 Price 微服務的實作。

```java
public interface PriceClient {
    String getPrice();
}

public class PriceClientImpl implements PriceClient {

    @Override
    public String getPrice() {
        var httpClient = HttpClient.newHttpClient();
        var httpGet = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create("http://localhost:50006/price"))
                .build();

        try {
            var httpResponse = httpClient.send(httpGet, BodyHandlers.ofString());
            return httpResponse.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        return null;
    }
}
```

在這裡我們可以看到 API Gateway 如何將請求對應到各個微服務。

```java
public class ApiGateway {

    @Resource
    private ImageClient imageClient;

    @Resource
    private PriceClient priceClient;

    @RequestMapping(path = "/desktop", method = RequestMethod.GET)
    public DesktopProduct getProductDesktop() {
        var desktopProduct = new DesktopProduct();
        desktopProduct.setImagePath(imageClient.getImagePath());
        desktopProduct.setPrice(priceClient.getPrice());
        return desktopProduct;
    }

    @RequestMapping(path = "/mobile", method = RequestMethod.GET)
    public MobileProduct getProductMobile() {
        var mobileProduct = new MobileProduct();
        mobileProduct.setPrice(priceClient.getPrice());
        return mobileProduct;
    }
}
```

## 何時在 Java 中使用 Microservices API Gateway 模式

* 在建構微服務架構，且需要向用戶端抽象化微服務的複雜度時。
* 在需要在單一請求中取用多個微服務時。
* 為了在單一據點進行驗證、授權與安全執行。
* 為了最佳化用戶端與服務之間的通訊，特別是在雲端環境中。

## Microservices API Gateway 模式的 Java 教學

* [Exploring the New Spring Cloud Gateway (Baeldung)](https://www.baeldung.com/spring-cloud-gateway)
* [Spring Cloud - Gateway(tutorialspoint)](https://www.tutorialspoint.com/spring_cloud/spring_cloud_gateway.htm)
* [Getting Started With Spring Cloud Gateway (DZone)](https://dzone.com/articles/getting-started-with-spring-cloud-gateway)

## Microservices API Gateway 模式的優點與取捨

優點：

* 將用戶端與微服務解耦，讓服務能獨立演進。
* 透過彙整對多個服務的請求，簡化用戶端。
* 為安全性、日誌記錄與速率限制等橫切關注點提供集中式位置。
* 有機會進行快取與請求壓縮等效能最佳化。

取捨：

* 引入單點故障，不過這可以透過高可用性設置來緩解。
* 如果沒有妥善擴展，可能成為瓶頸。
* 在部署與管理方面增加了複雜度。

## Java 中 Microservices API Gateway 模式的真實世界應用

* 電子商務平台，其中多個服務（商品資訊、定價、庫存）被彙整成單一檢視畫面。
* 取用各種後端服務，但需要簡化介面以便使用的行動應用程式。
* 運用多種微服務架構的雲端原生應用程式。

## 相關的 Java 設計模式

* [Aggregator Microservice](https://java-design-patterns.com/patterns/microservices-aggregator/) - API Gateway 模式經常與 Aggregator Microservice 模式搭配使用，為一組微服務提供統一介面。
* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/) - API Gateway 可以使用 Circuit Breaker 模式，在呼叫多個微服務時防止連鎖故障。
* [Proxy](https://java-design-patterns.com/patterns/proxy/) - API Gateway 模式是 Proxy 模式的一種專門形式，其中閘道作為用戶端的單一進入點，將請求路由到適當的微服務並彙整結果。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Cloud Native Patterns: Designing change-tolerant software](https://amzn.to/3uV12WN)
* [Designing Data-Intensive Applications](https://amzn.to/3PfRk7Y)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [API Gateway (microservices.io)](http://microservices.io/patterns/apigateway.html)
* [Building Microservices: Using an API Gateway (nginx)](https://www.nginx.com/blog/building-microservices-using-an-api-gateway/)
