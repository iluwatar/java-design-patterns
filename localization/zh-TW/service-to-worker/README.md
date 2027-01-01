---
title: "Java 中的 Service to Worker 模式：強化 UI 與商業邏輯的整合"
shortTitle: Service to Worker
description: "探索 Java 中的 Service to Worker 設計模式：一種分離控制流程與檢視管理的重要策略，可提升 Web 應用程式的可維護性與可擴展性。"
category: Architectural
language: zh-TW
tag:
  - Business
  - Decoupling
  - Layered architecture
  - Presentation
  - Web development
---

## Service to Worker 設計模式的意圖

Java 中的 Service to Worker 設計模式結合了 Dispatcher View 與 Service Locator 模式，以利在 Web 應用程式中分離處理、控制流程與檢視管理。

## Service to Worker 模式的詳細說明與真實世界範例

真實世界範例

> 想像一家擁有中央廚房與多名服務人員的大型連鎖餐廳。當顧客點餐時，服務人員（Controller）接下訂單並交給廚房（Service）。廚房接著處理訂單、準備餐點，再交回給服務人員。服務人員最後把餐點送給顧客（View）。這個情境呼應了使用 Service to Worker 模式的 Java Web 應用程式，其中後端邏輯（像廚房）與前端互動（像服務人員）分離，提升了設計模式實作時的專注度與效率。

白話來說

> 在 Web 應用程式中將處理邏輯與檢視分離，以提升可維護性與可擴展性。

循序圖

![Service to Worker 循序圖](./etc/service-to-worker-sequence-diagram.png)

## Java 中 Service to Worker 模式的程式範例

Service to Worker 設計模式在 Web 應用程式中將處理邏輯與檢視分離，以提升可維護性與可擴展性。它結合了 Dispatcher View 與 Service Locator 模式，以利在 Web 應用程式中分離處理、控制流程與檢視管理。

在我們的範例中，我們有一個 `GiantController` 類別，扮演 Service to Worker 模式中的控制器。它接收命令並更新檢視。`Dispatcher` 類別負責執行操作並更新檢視。

以下是 `GiantController` 類別：

```java
public class GiantController {

  public Dispatcher dispatcher;

  public GiantController(Dispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }

  public void setCommand(Command s, int index) {
    dispatcher.performAction(s, index);
  }

  public void updateView(GiantModel giantModel) {
    dispatcher.updateView(giantModel);
  }
}
```

在 `GiantController` 類別中，我們有一個 `setCommand` 方法，接收一個 `Command` 與一個索引。這個方法用來控制 dispatcher。`updateView` 方法則用來以提供的 `GiantModel` 更新檢視。

`App` 類別是我們應用程式的進入點：

```java
public class App {

  public static void main(String[] args) {
    var giant1 = new GiantModel("giant1", Health.HEALTHY, Fatigue.ALERT, Nourishment.SATURATED);
    var giant2 = new GiantModel("giant2", Health.DEAD, Fatigue.SLEEPING, Nourishment.STARVING);
    var action1 = new Action(giant1);
    var action2 = new Action(giant2);
    var view = new GiantView();
    var dispatcher = new Dispatcher(view);
    dispatcher.addAction(action1);
    dispatcher.addAction(action2);
    var controller = new GiantController(dispatcher);

    controller.updateView(giant1);
    controller.updateView(giant2);

    controller.setCommand(new Command(Fatigue.SLEEPING, Health.HEALTHY, Nourishment.STARVING), 0);
    controller.setCommand(new Command(Fatigue.ALERT, Health.HEALTHY, Nourishment.HUNGRY), 1);

    controller.updateView(giant1);
    controller.updateView(giant2);
  }
}
```

在 `main` 方法中，我們建立兩個 `GiantModel` 實例 `giant1` 與 `giant2`，以及兩個 `Action` 實例 `action1` 與 `action2`。接著我們建立一個 `GiantView` 實例與一個 `Dispatcher` 實例。我們把 `action1` 與 `action2` 加入 `Dispatcher`，並以該 `Dispatcher` 建立一個 `GiantController`。然後我們以 `giant1` 與 `giant2` 更新檢視、設定一些命令，再次更新檢視。

主控台輸出：

```
12:23:10.895 [main] INFO com.iluwatar.servicetoworker.GiantView -- Giant giant1, The giant looks healthy, alert and saturated.
12:23:10.897 [main] INFO com.iluwatar.servicetoworker.GiantView -- Giant giant2, The giant looks dead, sleeping and starving.
12:23:10.897 [main] INFO com.iluwatar.servicetoworker.GiantView -- Giant giant1, The giant looks healthy, sleeping and starving.
12:23:10.897 [main] INFO com.iluwatar.servicetoworker.GiantView -- Giant giant2, The giant looks healthy, alert and hungry.
```

這是一個 Service to Worker 模式如何在 Java 應用程式中實作的簡單範例。

## 何時在 Java 中使用 Service to Worker 模式

* 當你需要將控制器邏輯與檢視分離，以提升程式碼可維護性，並讓團隊成員能獨立處理應用程式的不同部分時使用。
* 適合使用 MVC 架構的 Java Web 應用程式。
* 適合在顯示檢視前需要複雜請求處理的情境。

## Java 中 Service to Worker 模式的真實世界應用

* Struts 與 Spring MVC 等以 Java 為基礎的 Web 框架。
* 需要在呈現邏輯與商業邏輯之間清楚分離的企業 Web 應用程式。

## Service to Worker 模式的優點與取捨

優點：

* 透過關注點分離，提升程式碼可維護性。
* 透過解耦控制器與檢視元件，促進團隊協作。
* 簡化新增檢視與修改既有檢視的工作。

取捨：

* 增加應用程式結構的複雜度。
* 分層架構可能帶來額外的負擔。

## 相關的 Java 設計模式

* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：Service to Worker 是 MVC 的一種專門形式，著重於分離請求處理與檢視管理。
* [Front Controller](https://java-design-patterns.com/patterns/front-controller/)：常與 Service to Worker 搭配使用，以集中處理請求與路由。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
