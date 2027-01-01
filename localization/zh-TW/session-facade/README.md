---
title: "Java 中的 Session Facade 模式：簡化複雜的系統介面"
shortTitle: Session Facade
description: "學習如何在 Java 中實作 Session Facade 設計模式，為複雜的子系統建立統一介面。透過實際範例與使用情境，簡化程式碼並提升可維護性。"
category: Structural
language: zh-TW
tag:
    - API design
    - Abstraction
    - Architecture
    - Business
    - Decoupling
    - Enterprise patterns
    - Facade
    - Layered architecture
    - Session management
---

## 別名

* Remote Facade

## Session Facade 設計模式的意圖

提供複雜子系統的簡化介面，降低企業級 Java 應用程式中用戶端與商業邏輯之間的複雜度與耦合。

## Session Facade 模式的詳細說明與真實世界範例

真實世界範例

> Session Facade 模式的真實世界類比是飯店禮賓服務。住客（用戶端）不直接與房務、廚房、交通服務或維修等各部門互動。相反地，他們與禮賓人員（facade）互動，由禮賓人員簡化這些互動。當住客要求客房清潔、晚餐訂位或計程車預約等服務時，禮賓人員會在幕後處理與多個飯店部門的溝通，為住客提供簡化且統一的介面，降低複雜度並提升住客滿意度。

簡單來說

> Session Facade 為 Java 應用程式中複雜的商業邏輯提供簡化介面，將互動封裝在單一 session 元件內，降低用戶端複雜度並減少網路負擔。

循序圖

![Session Facade 循序圖](./etc/session-facade-sequence-diagram.png)

## Java 中 Session Facade 模式的程式範例

Session Facade 模式是一種結構型設計模式，為複雜的子系統提供簡化介面，讓系統更容易與用戶端互動。當用戶端需要存取多個底層服務、又不需要了解其內部複雜性時，它尤其有用。

以電子商務網站為例，想像使用者瀏覽商品、管理購物車、下訂單並處理付款的情境。用戶端不必直接逐一與每個子系統互動（例如購物車、訂單與付款系統），而是透過單一統一的 Session Facade 介面溝通。

### 範例情境：

在這個範例中，`ShoppingFacade` 類別簡化了用戶端與三個服務的互動：`CartService`、`OrderService` 與 `PaymentService`。用戶端使用 facade 執行高層次操作，例如將商品加入購物車、下訂單與選擇付款方式，而不需要知道底層細節。

以下是一個示範此模式的簡化 Java 程式：

```java
public class App {
    public static void main(String[] args) {
        ShoppingFacade shoppingFacade = new ShoppingFacade();
        shoppingFacade.addToCart(1);
        shoppingFacade.order();
        shoppingFacade.selectPaymentMethod("cash");
    }
}
```

`ShoppingFacade` 是各種購物相關操作的集中互動點，藉此降低用戶端程式碼與個別子系統服務之間的直接耦合：

```java
public class ShoppingFacade {

    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentService paymentService;

    public ShoppingFacade() {
        Map<Integer, Product> productCatalog = new HashMap<>();
        productCatalog.put(1, new Product(1, "Wireless Mouse", 25.99, "Ergonomic wireless mouse with USB receiver."));
        productCatalog.put(2, new Product(2, "Gaming Keyboard", 79.99, "RGB mechanical gaming keyboard with programmable keys."));
        Map<Integer, Product> cart = new HashMap<>();
        cartService = new CartService(cart, productCatalog);
        orderService = new OrderService(cart);
        paymentService = new PaymentService();
    }

    public Map<Integer, Product> getCart() {
        return this.cartService.getCart();
    }

    public void addToCart(int productId) {
        this.cartService.addToCart(productId);
    }


    public void removeFromCart(int productId) {
        this.cartService.removeFromCart(productId);
    }

    public void order() {
        this.orderService.order();
    }

    public Boolean isPaymentRequired() {
        double total = this.orderService.getTotal();
        if (total==0.0) {
            LOGGER.info("No payment required");
            return false;
        }
        return true;
    }

    public void processPayment(String method) {
        Boolean isPaymentRequired = isPaymentRequired();
        if (Boolean.TRUE.equals(isPaymentRequired)) {
            paymentService.selectPaymentMethod(method);
        }
    }
}
```

### 主控台輸出

執行所提供的範例（App.main()）時，輸出可能類似如下：

```
19:43:17.883 [main] INFO com.iluwatar.sessionfacade.CartService -- ID: 1
Name: Wireless Mouse
Price: $25.99
Description: Ergonomic wireless mouse with USB receiver. successfully added to the cart
19:43:17.910 [main] INFO com.iluwatar.sessionfacade.OrderService -- Client has chosen to order [ID: 1
```

這個簡化的範例展示了 Session Facade 模式的精髓。你的實際實作可能依應用程式的特定需求而有所不同。

## 何時在 Java 中使用 Session Facade 模式

* 處理包含多個商業物件的複雜企業應用程式時。
* 為用戶端提供簡化的 API 呼叫，隱藏底層複雜性時。
* 追求更好的效能，並減少用戶端與伺服器之間的網路呼叫時。

## Java 中 Server Session 模式的真實世界應用

* 使用 Enterprise JavaBeans（EJB）作為 session facade 來封裝商業邏輯的 Java EE 應用程式。
* 使用服務作為 session facade，簡化控制器與 repository 之間互動的 Spring 應用程式。

## Server Session 模式的優點與取捨

優點：

* 透過為子系統提供更簡單的介面，降低複雜度。
* 透過減少網路流量與遠端呼叫，提升效能。
* 透過明確區分商業邏輯與用戶端互動，提升模組化程度與可維護性。

取捨：

* 可能引入額外的層次，增加初期的複雜度。
* 有建立過於龐大的 facade、違反單一職責原則的風險。

## 相關的 Java 設計模式

* [Data Transfer Object (DTO)](https://java-design-patterns.com/patterns/data-transfer-object/)：兩者常一起使用，Session Facade 透過 DTO 封裝用戶端與伺服器之間傳遞的資料，簡化資料傳輸。
* [Facade](https://java-design-patterns.com/patterns/facade/)：Session Facade 是 Facade 模式的專門版本，特別應用於企業系統中，用來管理商業邏輯與遠端互動。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Real World Java EE Patterns-Rethinking Best Practices](https://amzn.to/3EvkzS8)
* [Remote Facade (Martin Fowler)](https://martinfowler.com/eaaCatalog/remoteFacade.html)
