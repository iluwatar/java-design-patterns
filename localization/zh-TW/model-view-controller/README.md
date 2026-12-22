---
title: "Java Model-View-Controller 模式：簡化 Java Web 開發"
shortTitle: Model-View-Controller (MVC)
description: "了解 Java 中的 Model-View-Controller (MVC) 設計模式，包括它的優點、真實世界範例、使用情境，以及如何在你的應用程式中有效地實作它。"
category: Architectural
language: zh-TW
tag:
  - Architecture
  - Client-server
  - Decoupling
  - Layered architecture
  - Presentation
---

## 又稱為

* MVC

## Model-View-Controller 設計模式的目的

將應用程式分離成三個互相連接的元件（Model、View、Controller），讓每個部分都能獨立進行模組化開發，進而提升可維護性與可擴充性。Model-View-Controller (MVC) 設計模式廣泛用於 Java 應用程式的 Web 開發與使用者介面分離。

## Model-View-Controller 模式的詳細說明與真實世界範例

真實世界範例

> 想像醫院的加護病房（ICU）房間，在裝置上顯示病患的健康資訊，而這些裝置接收來自感測器的輸入。顯示器呈現從 Controller 接收到的資料，而 Controller 則根據感測器 Model 更新。這在真實世界的 Java 應用程式中體現了 MVC 設計模式。

簡單來說

> MVC 透過在 Model 與 View 之間由 Controller 居中協調，將商業邏輯與使用者介面分離。

維基百科指出

> Model–view–controller (MVC) 常用於開發使用者介面，將相關的程式邏輯分成三個互相連接的元素。這麼做是為了將資訊的內部表示，與資訊呈現給使用者以及接受使用者輸入的方式分開。

架構圖

![Model-View-Controller 架構圖](./etc/mvc-architecture-diagram.png)


## Java Model-View-Controller 模式的程式範例

考慮以下 `GiantModel` model 類別，它提供健康、疲勞與營養資訊。

```java
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GiantModel {

  private Health health;
  private Fatigue fatigue;
  private Nourishment nourishment;

  @Override
  public String toString() {
    return String.format("The giant looks %s, %s and %s.", health, fatigue, nourishment);
  }
}
```

`GiantView` 類別用來顯示接收到的病患資料。

```java
public class GiantView {

  public void displayGiant(GiantModel giant) {
    LOGGER.info(giant.toString());
  }
}
```

`GiantController` 類別從 `GiantModel` 取得更新，並傳送給 `GiantView` 顯示。

```java
public class GiantController {

  private final GiantModel giant;
  private final GiantView view;

  public GiantController(GiantModel giant, GiantView view) {
    this.giant = giant;
    this.view = view;
  }

  @SuppressWarnings("UnusedReturnValue")
  public Health getHealth() {
    return giant.getHealth();
  }

  public void setHealth(Health health) {
    this.giant.setHealth(health);
  }

  @SuppressWarnings("UnusedReturnValue")
  public Fatigue getFatigue() {
    return giant.getFatigue();
  }

  public void setFatigue(Fatigue fatigue) {
    this.giant.setFatigue(fatigue);
  }

  @SuppressWarnings("UnusedReturnValue")
  public Nourishment getNourishment() {
    return giant.getNourishment();
  }

  public void setNourishment(Nourishment nourishment) {
    this.giant.setNourishment(nourishment);
  }

  public void updateView() {
    this.view.displayGiant(giant);
  }
}
```

本範例示範 MVC 模式如何在 Java 應用程式中分離關注點，使元件更容易獨立管理與更新。

## 何時在 Java 中使用 Model-View-Controller 模式

* 用於 Web 應用程式，以分離資料 model、使用者介面與使用者輸入處理。
* 適合需要清楚分離關注點的應用程式，確保商業邏輯、使用者介面與使用者輸入鬆散耦合且能獨立管理，遵循 MVC 模式。

## Model-View-Controller 模式 Java 教學

* [Spring Boot Model (ZetCode)](https://zetcode.com/springboot/model/)
* [Spring MVC Tutorial (Baeldung)](https://www.baeldung.com/spring-mvc-tutorial)

## Java Model-View-Controller 模式的真實世界應用

* Java Web 應用程式中的 Spring MVC 等框架。
* Java 桌面應用程式，例如使用 Swing 或 JavaFX 的應用程式。

## Model-View-Controller 模式的優點與取捨

優點：

* 透過分離關注點，促進有條理的程式碼結構。
* 方便元件平行開發。
* 因解耦的特性而提升可測試性。
* 更容易管理與更新個別部分，而不影響其他部分。

取捨：

* 初期建立架構時複雜度較高。
* 若實作不正確，或用於非常小的專案，可能導致過多的樣板程式碼。

## 相關的 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：常用於 MVC，其中 view 觀察 model 的變更；這是 model 狀態變更時更新 UI 的基本關係。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：Controller 可能使用不同的策略處理使用者輸入，其關聯在於能在 Java MVC 應用程式中切換使用者輸入處理策略。
* [Composite](https://java-design-patterns.com/patterns/composite/)：View 可以使用 Composite 模式來組織結構，以管理使用者介面元件的階層。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Pro Spring 5: An In-Depth Guide to the Spring Framework and Its Tools](https://amzn.to/3y9Rrwp)
* [Model-view-controller (Wikipedia)](http://en.wikipedia.org/wiki/Model%E2%80%93view%E2%80%93controller)
