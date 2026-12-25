---
title: "Java 的 Service Locator 模式：在複雜系統中簡化服務存取"
shortTitle: Service Locator
description: "透過我們的完整指南掌握 Java 的 Service Locator 模式。了解它如何簡化大型應用程式中的相依性管理，讓程式碼更乾淨並提升可重用性。"
category: Structural
language: zh-TW
tag:
  - Decoupling
  - Dependency management
  - Enterprise patterns
  - Instantiation
---

## 別名

* Service Registry

## Service Locator 設計模式的意圖

Java Service Locator 模式提供一種方法，透過中央服務註冊表，將 Java 用戶端與服務解耦。

## Service Locator 模式的詳細說明與真實世界範例

真實世界範例

> 在一間大型飯店中，禮賓櫃檯扮演著 Service Locator 的角色。當客人需要某項服務，例如預訂餐廳座位、尋找交通方式，或安排城市觀光行程時，他們不會親自去尋找每一項服務。相反地，他們會前往禮賓櫃檯，由櫃檯來定位並安排所需的服務。如此一來，客人便與服務提供者解耦，可以依靠一個中央據點來處理他們的需求，確保便利與效率。

白話來說

> Service Locator 模式將定位服務的邏輯集中起來，從而將用戶端與這些服務的具體實作解耦。

維基百科說

> 服務定位器模式（service locator pattern）是一種用於軟體開發的設計模式，透過強大的抽象層來封裝取得服務所涉及的流程。這個模式使用一個稱為「service locator」的中央註冊表，該註冊表在收到請求時，會回傳執行某項任務所需的資訊。此模式的支持者認為，這種方法簡化了以元件為基礎的應用程式，因為所有相依性在整個應用程式設計的一開始就被清楚列出，進而讓傳統的相依性注入成為一種更複雜的物件連接方式。此模式的批評者則認為，它是一種反模式，會掩蓋相依性，並讓軟體更難測試。

循序圖

![Service Locator 循序圖](./etc/service-locator-sequence-diagram.png)

## Java 中 Service Locator 模式的程式範例

Service Locator 設計模式用於抽象化取得服務所涉及的流程。它使用一個中央註冊表，也就是「service locator」，在收到請求時回傳執行任務所需的資訊。這個 Java 設計模式在需要集中管理服務的企業級 Java 應用程式中特別有用。

在這個範例中，我們有一個 `Service` 介面和一個 `ServiceLocator` 類別。`Service` 介面定義了所有服務都必須實作的方法。`ServiceLocator` 類別負責取得並快取這些服務。

```java
public interface Service {
    String getName();

    int getId();

    void execute();
}
```

`Service` 介面定義了三個方法：`getName()`、`getId()` 和 `execute()`。任何實作此介面的類別都必須提供這些方法的實作。

```java
public class App {

    public static final String JNDI_SERVICE_A = "jndi/serviceA";
    public static final String JNDI_SERVICE_B = "jndi/serviceB";

    public static void main(String[] args) {
        // Get the service from the ServiceLocator
        var service = ServiceLocator.getService(JNDI_SERVICE_A);
        // Execute the service
        service.execute();
        // Get another service from the ServiceLocator
        service = ServiceLocator.getService(JNDI_SERVICE_B);
        // Execute the service
        service.execute();
        // Get the service from the ServiceLocator again
        service = ServiceLocator.getService(JNDI_SERVICE_A);
        // Execute the service
        service.execute();
        // Get the service from the ServiceLocator again
        service = ServiceLocator.getService(JNDI_SERVICE_A);
        // Execute the service
        service.execute();
    }
}
```

在 `App` 類別中，我們使用 `ServiceLocator` 依名稱取得服務，然後執行它們。`ServiceLocator` 處理查找與快取服務的細節。如此一來，`App` 類別便與服務的具體實作解耦。

以下是執行此範例的輸出：

```
15:39:51.417 [main] INFO com.iluwatar.servicelocator.InitContext -- Looking up service A and creating new service for A
15:39:51.419 [main] INFO com.iluwatar.servicelocator.ServiceImpl -- Service jndi/serviceA is now executing with id 56
15:39:51.420 [main] INFO com.iluwatar.servicelocator.InitContext -- Looking up service B and creating new service for B
15:39:51.420 [main] INFO com.iluwatar.servicelocator.ServiceImpl -- Service jndi/serviceB is now executing with id 196
15:39:51.420 [main] INFO com.iluwatar.servicelocator.ServiceCache -- (cache call) Fetched service jndi/serviceA(56) from cache... !
15:39:51.420 [main] INFO com.iluwatar.servicelocator.ServiceImpl -- Service jndi/serviceA is now executing with id 56
15:39:51.420 [main] INFO com.iluwatar.servicelocator.ServiceCache -- (cache call) Fetched service jndi/serviceA(56) from cache... !
15:39:51.420 [main] INFO com.iluwatar.servicelocator.ServiceImpl -- Service jndi/serviceA is now executing with id 56
```

## 何時在 Java 中使用 Service Locator 模式

* 當你想將服務的建立與用戶端類別解耦，以減少相依性並提升程式碼的可維護性時使用。
* 適用於使用多種服務、且相依性需要集中管理的大型企業應用程式。
* 適合服務實例需要在多個用戶端之間重用或共享的情況。

## Java 中 Service Locator 模式的真實世界應用

* 企業級 Java 應用程式經常使用 Service Locator 來管理業務服務。
* Spring Framework 使用類似的概念，透過其 BeanFactory 和 ApplicationContext 進行相依性注入。
* EJB（Enterprise JavaBeans）使用 Service Locator 模式來尋找並存取 EJB 元件。

## Service Locator 模式的優點與取捨

優點：

* 將用戶端與服務類別解耦，減少程式碼相依性。
* 集中管理服務，讓服務的設定與管理更容易。
* 促進服務實例的重用，可提升效能與資源利用率。

取捨：

* 如果 Service Locator 本身發生故障，可能引入單點故障。
* 可能增加程式碼庫的複雜度，尤其是在設定與維護方面。
* 由於查找機制，可能帶來效能負擔。

## 相關的 Java 設計模式

* [Factory](https://java-design-patterns.com/patterns/factory/)：兩種模式都處理物件建立，但 Service Locator 著重於定位服務，而 Factory 著重於建立服務。
* [Dependency Injection](https://java-design-patterns.com/patterns/dependency-injection/)：Service Locator 的替代方案，它將相依性直接注入用戶端，而不是讓用戶端向定位器請求相依性。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：Service Locator 經常使用 Singleton 模式來確保定位器只有單一實例。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Pattern-Oriented Software Architecture Volume 3: Patterns for Resource Management](https://amzn.to/4bnBcKZ)
