---
title: "Java 的 Front Controller 模式：集中處理 Web 請求"
shortTitle: Front Controller
description: "探索 Java 的 Front Controller 設計模式，集中處理請求。了解如何運用這種架構模式，提升 Web 應用程式的效率與一致性。"
category: Architectural
language: zh-TW
tag:
  - Architecture
  - Decoupling
  - Enterprise patterns
  - Layered architecture
  - Web development
---

## 別名

* 集中式請求處理

## Front Controller 設計模式的意圖

Front Controller 設計模式旨在為所有傳入的 Web 請求提供一個集中式入口點。此模式確保 Java Web 應用程式中請求的路由與管理一致且高效。

## Front Controller 模式的詳細說明與真實世界範例

真實世界範例

> 在真實世界的情境中，飯店的櫃檯是集中處理請求的地方，就像 Front Controller 設計模式在 Web 應用程式架構中的運作方式一樣。櫃檯扮演飯店的「front controller」，負責接收所有詢問，從客房服務訂單到維修請求。櫃檯人員會評估每個請求，並將其路由到適當的部門——房務部、廚房或維修部。這套系統集中處理請求，確保賓客的需求能有效且一致地得到滿足，就像軟體應用程式中的 Front Controller 管理所有傳入的請求，並將它們委派給特定的處理器一樣。

白話來說

> Front Controller 設計模式將傳入的 Web 請求集中到單一處理點，讓整個應用程式能一致地處理並委派請求。

維基百科說

> front controller 軟體設計模式被列在多個模式目錄中，與 Web 應用程式的設計有關。它是「一個處理網站所有請求的 controller」，這是一種有用的結構，讓 Web 應用程式開發者能達成靈活性與重用，同時避免程式碼重複。

架構圖

![Front Controller 架構圖](./etc/front-controller-architecture-diagram.png)

## Java 中 Front Controller 模式的程式範例

Front Controller 設計模式是一種為 Web 應用程式中所有請求提供集中式入口點的模式。它確保整個應用程式的請求處理一致且高效地受到管理。

在提供的程式碼中，我們可以在 `App`、`FrontController` 與 `Dispatcher` 類別中看到 Front Controller 模式的範例。

`App` 類別是應用程式的進入點。它建立一個 `FrontController` 實例，並用它來處理各種請求。

```java
public class App {

  public static void main(String[] args) {
    var controller = new FrontController();
    controller.handleRequest("Archer");
    controller.handleRequest("Catapult");
    controller.handleRequest("foobar");
  }
}
```

`FrontController` 類別是此範例中的 front controller。它處理所有請求，並將它們委派給 `Dispatcher`。

```java
public class FrontController {

    private final Dispatcher dispatcher;

    public FrontController() {
        this.dispatcher = new Dispatcher();
    }

    public void handleRequest(String request) {
        dispatcher.dispatch(request);
    }
}
```

`Dispatcher` 類別負責將請求分派給適當的 command。它根據請求取得對應的 command，並呼叫該 command 的 process 方法來處理商業邏輯。

```java
public class Dispatcher {
    
  public void dispatch(String request) {
    var command = getCommand(request);
    command.process();
  }

  Command getCommand(String request) {
    var commandClass = getCommandClass(request);
    try {
      return (Command) commandClass.getDeclaredConstructor().newInstance();
    } catch (Exception e) {
      throw new ApplicationException(e);
    }
  }

  static Class<?> getCommandClass(String request) {
    try {
      return Class.forName("com.iluwatar.front.controller." + request + "Command");
    } catch (ClassNotFoundException e) {
      return UnknownCommand.class;
    }
  }
}
```

在此範例中，當收到請求時，`FrontController` 會將請求委派給 `Dispatcher`，後者根據請求建立一個 command 物件，並呼叫其 `process` 方法。command 物件負責處理請求並呈現適當的 view。

這是 Front Controller 模式的基本範例，其中所有請求都由單一 controller 與 dispatcher 處理，確保請求處理一致且高效。

## 何時在 Java 中使用 Front Controller 模式

* Front Controller 設計模式特別適用於需要集中式請求處理機制的 Java Web 應用程式。
* 需要一個共同處理點來處理所有請求，以執行驗證、記錄日誌與路由等任務的系統。

## Java 中 Front Controller 模式的真實世界應用

* [Apache Struts](https://struts.apache.org/)
* Spring MVC 與 JavaServer Faces (JSF) 等 Java Web 框架透過其中央 dispatcher servlet 實作 Front Controller 模式，管理 Web 請求並委派職責。

## Front Controller 模式的優點與取捨

優點：

* Front Controller 設計模式的主要優點是集中處理請求，這簡化了維護，並確保整個應用程式行為一致。
* 便於整合安全性與使用者 session 管理等服務。
* 有助於跨請求的共同行為，如路由、記錄日誌與驗證。

取捨：

* 若管理不當，可能成為瓶頸。
* 增加 dispatcher controller 的複雜度，需要謹慎設計以避免緊密耦合。

## 相關的 Java 設計模式

* [Page Controller](https://java-design-patterns.com/patterns/page-controller/)：Front Controller 可以將請求委派給 Page Controller，由後者處理特定的頁面請求。這種分工支持單一職責原則。
* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：Front Controller 扮演 controller 的角色，管理 model 與 view 之間的流程。
* [Command](https://java-design-patterns.com/patterns/command/)：可用來將請求封裝成物件，讓 Front Controller 可以操作並委派它。

## 參考資料與致謝

* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
