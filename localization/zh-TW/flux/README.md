---
title: "Java 中的 Flux 模式：以單向資料流簡化複雜的 UI"
shortTitle: Flux
description: "了解 Flux 設計模式如何透過單向架構簡化 Java 應用程式中的資料流。探索範例、優點與實際應用。"
category: Architectural
language: zh-TW
tag:
  - Client-server
  - Decoupling
  - Event-driven
  - Publish/subscribe
  - Reactive
---

## Flux 設計模式的意圖

Flux 設計模式旨在管理 Java 應用程式中的資料流，特別是用戶端 Web 應用程式，方法是強制採用單向資料流。它旨在簡化複雜資料互動的管理，並促進各元件之間更可預測的狀態行為。

## Flux 模式的詳細說明與實際範例

實際範例

> 把忙碌的餐廳廚房想像成 Flux 設計模式的比喻。在這個情境中，廚房根據收到的顧客訂單（actions）運作，並透過單一控制點（dispatcher）處理，這個控制點可以由主廚代表。當訂單進來時，主廚會把特定任務指派給廚房的不同區塊（stores），例如烤架區、沙拉站或甜點團隊。每個區塊會把各自任務的進度（狀態變化）回報給主廚，主廚確保訂單的所有部分都協調一致並同步完成，然後才把菜餚送到顧客面前（view）。

用簡單的話說

> Flux 設計模式透過單向架構管理應用程式中的資料流，協調 actions、dispatchers、stores 與 views，以確保穩定且可預測的狀態管理。這個模式在 Java 設計模式中特別適合用來開發反應靈敏的用戶端 Web 應用程式。

Wikipedia 說

> 為了支援 React 的單向資料流概念（這可以與 AngularJS 的雙向資料流對比），Flux 架構被開發出來，作為廣受歡迎的 model–view–controller 架構的替代方案。Flux 的特色是 actions 會透過中央 dispatcher 送到 store，而 store 的變化會傳播回 view。

架構圖

![Flux 架構圖](./etc/flux-architecture-diagram.png)

## Java 中 Flux 模式的程式範例

Flux 設計模式用於建構用戶端 Web 應用程式。它提倡單向資料流。當使用者與 view 互動時，view 會透過中央 dispatcher 把 action 傳播到持有應用程式資料與業務邏輯的各個 stores，進而更新所有受影響的 views。

在提供的程式碼中，我們可以在 `App` 與 `MenuStore` 類別中看到 Flux 模式的範例。

`App` 類別是應用程式的進入點。它初始化並串接整個系統、把 stores 註冊到 dispatcher、把 views 註冊到 stores，並觸發 views 的初始渲染。當選單項目被點擊時，它會透過 dispatcher 觸發事件。

```java
public class App {

  public static void main(String[] args) {

    var menuStore = new MenuStore();
    Dispatcher.getInstance().registerStore(menuStore);
    var contentStore = new ContentStore();
    Dispatcher.getInstance().registerStore(contentStore);
    var menuView = new MenuView();
    menuStore.registerView(menuView);
    var contentView = new ContentView();
    contentStore.registerView(contentView);

    menuView.render();
    contentView.render();

    menuView.itemClicked(MenuItem.COMPANY);
  }
}
```

`MenuStore` 類別是一個具體的 store，持有選單的狀態。當它從 dispatcher 收到 action 時，會更新自己的狀態並通知 views。

```java
public class MenuStore extends Store {

  @Getter
  private MenuItem selected = MenuItem.HOME;

  @Override
  public void onAction(Action action) {
    if (action.getType().equals(ActionType.MENU_ITEM_SELECTED)) {
      var menuAction = (MenuAction) action;
      selected = menuAction.getMenuItem();
      notifyChange();
    }
  }
}
```

在這個範例中，當選單項目被點擊時，`MenuView` 會觸發一個 `MENU_ITEM_SELECTED` action。`Dispatcher` 會把這個 action 轉送給所有已註冊的 stores。`MenuStore` 處理這個 action 的方式是更新自己的狀態並通知它的 views，使它們以新狀態重新渲染。

這是 Flux 模式的一個基本範例，其中 actions 由 views 發出、由 stores 處理，並促使 views 更新。

## 何時在 Java 中使用 Flux 模式

Flux 適用於開發用戶端 Java 應用程式，其中維持各元件之間資料一致、以及管理複雜的狀態互動至關重要。它特別適合具有動態使用者介面、需要回應頻繁資料更新的應用程式。

## Flux 模式在 Java 中的實際應用

* Facebook 大量使用 Flux 設計模式並搭配 React，來建構穩健、可擴展的使用者介面，能有效率地處理複雜的資料更新。
* 許多現代 Web 應用程式採用 Flux 或其變體（如 Redux），在要求高反應速度與可預測性的環境中管理狀態。

## Flux 模式的優點與取捨

優點：

* 確保單向資料流，簡化除錯與測試。
* 透過集中管理應用程式狀態，提升整個應用程式的一致性。
* 改善大型應用程式中資料流與互動的可預測性。

取捨：

* 在較小的應用程式中，可能引入樣板程式碼與複雜度。
* 可能需要一段學習曲線，才能理解這個模式的架構及其實作細節。

## 相關的 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：Flux 的 dispatcher 元件作用類似 observer，管理資料變化對各個 stores 的通知。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：通常 Flux 中的 dispatcher 會實作為 singleton。
* [Mediator](https://java-design-patterns.com/patterns/mediator/)：Flux 可以視為 mediator 模式的一種變體，其中 dispatcher 居中協調資料流，並確保元件不會直接更新狀態。

## 參考資料與致謝

* [Learning React: Modern Patterns for Developing React Apps](https://amzn.to/3Qdn9Pg)
* [Pro React](https://amzn.to/3xNRttK)
