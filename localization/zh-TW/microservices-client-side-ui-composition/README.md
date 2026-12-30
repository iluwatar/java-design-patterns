---
title: "Java 微服務客戶端 UI 組合模式：在微服務架構中組裝模組化使用者介面"
shortTitle: Microservices Client-Side UI Composition
description: "了解客戶端 UI 組合模式如何讓模組化使用者介面在客戶端組裝，使獨立團隊能在微服務架構中開發、部署與擴展 UI 元件。探索其優點、實作範例與最佳實務。"
category: Architectural
language: zh-TW
tag:
    - Client-server
    - Cloud distributed
    - Composition
    - Decoupling
    - Integration
    - Microservices
    - Modularity
    - Scalability
    - Web development
---

## 客戶端 UI 組合設計模式的意圖

在客戶端由可獨立部署的微服務組成使用者介面，以獲得更高的彈性與解耦。

## 別名

* UI 聚合器
* 前端驅動組合

## 客戶端 UI 組合模式的詳細說明與真實世界範例

真實世界範例

> 在 SaaS 儀表板中，客戶端組合模式讓「計費」、「報表」與「帳號設定」等各種獨立模組能由不同團隊開發與部署。這些模組被組合成統一的使用者介面，每個模組各自從對應的微服務取得資料。

白話來說

> 客戶端 UI 組合模式將使用者介面拆解成較小、獨立的部分，可由不同團隊分別開發、維護與擴展。

維基百科的說法

> UI 組合是指由模組化元件建構使用者介面的做法，每個元件負責取得自己的資料並渲染自己的內容。這種方法能在大型系統中帶來更快的開發週期、更容易的維護與更好的可擴展性。

循序圖

![客戶端 UI 組合循序圖](./etc/microservices-client-side-ui-composition-sequence-diagram.png)

## Java 客戶端 UI 組合的程式範例

此範例透過整合三個獨立模組來組成電子商務前端。每個模組由一個微服務提供，並在客戶端透過 API Gateway 取得。

### `ApiGateway` 實作

```java
public class ApiGateway {

    private final Map<String, FrontendComponent> routes = new HashMap<>();

    public void registerRoute(String path, FrontendComponent component) {
        routes.put(path, component);
    }

    public String handleRequest(String path, Map<String, String> params) {
        if (routes.containsKey(path)) {
            return routes.get(path).fetchData(params);
        } else {
            return "404 Not Found";
        }
    }
}

```

### `FrontendComponent` 介面

```java
public interface FrontendComponent {
    String fetchData(Map<String, String> params);
}
```

### 元件範例

```java
public class ProductComponent implements FrontendComponent {
    @Override
    public String fetchData(Map<String, String> params) {
        return "Displaying Products: " + params.getOrDefault("category", "all");
    }
}

public class CartComponent implements FrontendComponent {
    @Override
    public String fetchData(Map<String, String> params) {
        return "Displaying Cart for User: " + params.getOrDefault("userId", "unknown");
    }
}
```

這種方法會根據客戶端請求中的路由，動態組裝 UI 元件。每個元件非同步取得其資料，並在主介面內渲染。

## 何時使用客戶端 UI 組合模式

* 當每個微服務都必須呈現自己的 UI 元件時
* 當需要頻繁獨立部署 UI 功能時
* 當團隊擁有包含前端模組在內的端到端功能時
* 當以 Java 為基礎的後端提供獨立 API 供 UI 直接使用時

## 客戶端 UI 組合模式教學

- [Micro Frontends in Action (O'Reilly)](https://www.oreilly.com/library/view/micro-frontends-in/9781617296873/)
- [Micro Frontends with React (ThoughtWorks)](https://www.thoughtworks.com/insights/articles/building-micro-frontends-using-react)
- [API Gateway in Microservices (Spring Cloud)](https://spring.io/guides/gs/gateway/)

## Java 客戶端 UI 組合模式的真實世界應用

* 以微服務驅動模組化頁面的大型電子商務入口網站
* 需要快速迭代前端功能的 SaaS 平台
* 使用 Spring Boot 等框架打造模組化 UI 元件的 Java 微服務架構

## 客戶端 UI 組合模式的優點與取捨

優點：

* 促進 UI 功能的獨立部署週期
* 降低整體耦合，並培養團隊自主性
* 支援多語言前端開發

取捨：

* 增加客戶端在渲染與資料聚合上的複雜度
* 多次服務呼叫可能造成效能挑戰
* 要求不同微服務之間有一致的 UX 準則

## 相關設計模式

* Backend for Frontend (BFF)：為特定 UI 提供客製化端點
* Micro Frontends：將前端拆成較小、可個別部署的片段
* [微服務 API Gateway 模式](https://java-design-patterns.com/patterns/microservices-api-gateway/)：API Gateway 作為客戶端 UI 請求的路由機制。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Building Microservices with Micro Frontends (Martin Fowler)](https://martinfowler.com/articles/micro-frontends.html)
* [Client-Side UI Composition (Microservices.io)](https://microservices.io/patterns/client-side-ui-composition.html)
* [Cloud Native Java: Designing Resilient Systems with Spring Boot, Spring Cloud, and Cloud Foundry](https://amzn.to/44vDTat)
* [Micro Frontends Architecture (Microfrontends.org)](https://micro-frontends.org/)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
