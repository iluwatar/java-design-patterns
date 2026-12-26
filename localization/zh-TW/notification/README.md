---
title: "Java 中的 Notification 模式：以事件警示強化系統溝通"
shortTitle: Notification
description: "透過詳細說明、程式碼範例與使用情境，學習如何在 Java 中實作 Notification 設計模式。提升你的設計模式知識與程式碼品質。"
category: Behavioral
language: zh-TW
tags:
  - Asynchronous
  - Decoupling
  - Event-driven
  - Messaging
  - Publish/subscribe
---

## 別名

* Event Listener

## Notification 設計模式的意圖

Java 中的 Notification 設計模式旨在促進系統不同部分之間的非同步溝通，讓物件可以訂閱特定事件，並在那些事件發生時非同步地收到更新。

## Notification 模式的詳細說明與真實世界範例

真實世界範例

> 以天氣警示系統作為 Notification 設計模式的真實世界類比範例。在這個系統中，氣象站收集溫度、濕度與暴風警示等天氣狀況的資料。多個訂閱者，例如新聞機構、智慧型手機天氣 App 與緊急服務單位，都有興趣接收關於特定天氣事件的更新，例如強烈暴風或極端溫度。
>
> 當氣象站偵測到重大事件時，它會發布這項資訊。所有訂閱的實體都會自動收到這些更新，而氣象站不需要知道這些訂閱者的細節。舉例來說，新聞機構可能用這項資訊來更新其天氣報導，而緊急服務單位則可能用它來為潛在災害做準備。這個系統體現了 Notification 模式將發布者（氣象站）與其訂閱者解耦、並有效率地即時傳遞更新的能力。

用白話來說

> Notification 設計模式讓一個物件能在不知道訂閱者細節的情況下，自動通知一組感興趣的觀察者有關變更或事件的資訊。

循序圖

![Notification 循序圖](./etc/notification-sequence-diagram.png)

## Java 中 Notification 模式的程式範例

Java 的 Notification 模式用來擷取在各層之間傳遞的資訊、驗證這些資訊，並在需要時將任何錯誤回傳給呈現層。它降低了事件生產者與消費者之間的耦合、提升元件的彈性與可重用性，並允許動態訂閱與取消訂閱事件。

在這個範例中，我們將使用表單送出的情境來展示 Notification 模式。該表單用來以姓名、職業與出生日期註冊一名工作者。表單資料被傳遞到領域層進行驗證，任何錯誤都會回傳給呈現層。

以下是 `RegisterWorkerForm` 類別，它扮演我們的呈現層。它接收工作者的詳細資料作為輸入並送出表單。

```java
class RegisterWorkerForm {

    private RegisterWorkerForm registerWorkerForm;

    RegisterWorkerForm(String name, String occupation, LocalDate dateOfBirth) {
        // Initialize the form with the worker's details
    }

    void submit() {
        // Submit the form
        // If there are any errors, they will be captured in the worker's notification
    }
}
```

`RegisterWorker` 類別扮演我們的領域層。它驗證工作者的詳細資料，並透過 `RegisterWorkerDto` 回傳任何錯誤。

```java
class RegisterWorker {

    RegisterWorker(String name, String occupation, LocalDate dateOfBirth) {
        // Validate the worker's details
        // If there are any errors, add them to the notification
    }
}
```

最後，`App` 類別是建立並送出表單的地方。

```java
public class App {

  public static void main(String[] args) {
    var form = new RegisterWorkerForm("John Doe", "Engineer", LocalDate.of(1990, 1, 1));
    form.submit();
  }
}
```

在這個範例中，如果工作者的詳細資料無效（例如姓名為空），`RegisterWorker` 類別會將一個錯誤加入 notification。`RegisterWorkerForm` 類別接著可以在送出後檢查 notification 中是否有任何錯誤。這展示了 Notification 模式：資訊在各層之間傳遞，任何錯誤都會回傳給呈現層。

表單接著處理送出並將這些錯誤訊息回傳給使用者，顯示我們的 notification 發揮了作用。

範例輸出：

```java
18:10:00.075 [main] INFO com.iluwatar.RegisterWorkerForm - Error 1: Name is missing: ""
18:10:00.079 [main] INFO com.iluwatar.RegisterWorkerForm - Error 2: Occupation is missing: ""
18:10:00.079 [main] INFO com.iluwatar.RegisterWorkerForm - Error 4: Worker registered must be over 18: "2016-07-13"
18:10:00.080 [main] INFO com.iluwatar.RegisterWorkerForm - Not registered, see errors
```

## 何時在 Java 中使用 Notification 模式

* 當一個物件的變更需要變更其他物件，而你不知道有多少物件需要被變更時。
* 當一個抽象有兩個面向，其中一個相依於另一個時。將這些面向封裝在分開的物件中，讓你可以獨立地變化與重用它們。
* 當系統元件必須被通知事件、而不對系統的其他元件做任何假設時。

## Java 中 Notification 模式的真實世界應用

* 使用者操作會觸發應用程式回應的 GUI 框架。
* 大型分散式系統中的通知系統。
* 微服務架構中的事件管理。

## Notification 模式的優點與取捨

優點：

* 降低事件生產者與消費者之間的耦合。
* 提升元件的彈性與可重用性。
* 允許動態訂閱與取消訂閱事件。

取捨：

* 若管理不善，可能因訂閱的動態特性而導致系統複雜。
* 由於事件的非同步與解耦特性，除錯可能具有挑戰性。

## 相關的 Java 設計模式

* [Command](https://java-design-patterns.com/patterns/command/)：可用來將請求封裝成物件，常與 notification 搭配使用，以解耦傳送者與接收者。
* [Mediator](https://java-design-patterns.com/patterns/mediator/)：促進物件之間集中式的溝通，而 Notification 模式則較為去中心化。
* [Observer](https://java-design-patterns.com/patterns/observer/)：Notification 模式的基礎模式，專注於一對多的相依關係。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Notification Pattern (Martin Fowler)](https://martinfowler.com/eaaDev/Notification.html)
