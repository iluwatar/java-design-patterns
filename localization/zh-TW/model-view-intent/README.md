---
title: "Java 中的 Model-View-Intent 模式：用 MVI 打造穩健且可擴展的 Java UI"
shortTitle: Model-View-Intent (MVI)
description: "認識 Java 應用程式的 Model-View-Intent（MVI）模式。了解 MVI 如何透過單向資料流提升 UI 的可預測性、可維護性與狀態管理，並探索真實世界範例與實作細節。"
category: Architectural
language: zh-TW
tags:
  - Abstraction
  - Decoupling
  - Presentation
  - Reactive
  - State tracking
---

## 別名

* MVI

## Model-View-Intent 設計模式的意圖

Java 應用程式的 Model-View-Intent（MVI）模式在 Model、View 與 Intent 元件之間建立單向且循環的資料流，提升 UI 的可預測性與狀態管理。

## Model-View-Intent 模式的詳細說明與真實世界範例

真實世界範例

> 以在速食餐廳點餐的情境，作為 Java 中 Model-View-Intent（MVI）模式的真實世界類比，來理解它如何提升 UI 狀態管理。
>
> 在這個類比中：
> - **Model：** 就像餐廳的廚房，管理你訂單的目前狀態。當你選擇餐點時，廚房會更新訂單狀態與所用的食材。
> - **View：** 代表菜單與數位顯示看板，你在上面看到目前訂單的摘要。它反映訂單的目前狀態，顯示你已加入或移除的餐點。
> - **Intent：** 可以想成你與菜單互動時的決策過程。你做的每個選擇（例如加入漢堡或移除飲料）都會把特定意圖送給系統（廚房）。
>
> 當你決定在訂單中加入餐點（Intent）時，廚房（Model）會處理這個請求、更新訂單狀態，然後顯示看板（View）會更新以顯示訂單的最新狀態。這個循環會持續到你完成訂單為止，展現 MVI 單向且循環的流程特性。這確保訂單的每個變化都能可預測且準確地反映在顧客看到的畫面中，就像使用 MVI 的軟體中，UI 元件會因應狀態變化而更新一樣。

用白話來說

> Model-View-Intent（MVI）模式是一種反應式架構做法：使用者動作（Intent）修改應用程式狀態（Model），更新後的狀態再以單向且循環的資料流反映回使用者介面（View）。

架構圖

![Model-View-Intent 架構圖](./etc/mvi-architecture-diagram.png)


## Java 中 Model-View-Intent 模式的程式範例

Java 的 Model-View-Intent（MVI）模式是組織應用程式邏輯的現代做法，確保資料與事件流暢地單向流動。它是 Model-View-Presenter（MVP）與 Model-View-ViewModel（MVVM）模式的變體，但資料與事件的流程更精簡。

在 MVI 中，View 把使用者事件送給 Intent。Intent 把這些事件轉換成 Model 的狀態變化。Model 再把新狀態推給 View，View 隨之更新自己。這形成單向資料流，讓程式碼更容易理解與除錯。

首先是 `App` 類別，作為應用程式的進入點。它建立 View 與 ViewModel，然後模擬一連串與計算機的使用者互動。

```java
public final class App {
  private static final double RANDOM_VARIABLE = 10.0;

  public static void main(final String[] args) {
    var view = new CalculatorView(new CalculatorViewModel());
    var variable1 = RANDOM_VARIABLE;

    view.setVariable(variable1);
    view.add();
    view.displayTotal();

    variable1 = 2.0;
    view.setVariable(variable1);
    view.subtract();
    view.divide();
    view.multiply();
    view.displayTotal();
  }

  private App() {
  }
}
```

`CalculatorView` 類別代表 MVI 中的 View。它接收使用者事件（在這裡由 `App` 類別模擬），並送給 ViewModel。當它從 ViewModel 收到新狀態時，也會更新顯示。

```java
public class CalculatorView {
  private CalculatorViewModel viewModel;

  public CalculatorView(CalculatorViewModel viewModel) {
    this.viewModel = viewModel;
  }

  public void setVariable(double variable) {
    viewModel.process(new SetVariableEvent(variable));
  }

  public void add() {
    viewModel.process(new AddEvent());
  }

  public void subtract() {
    viewModel.process(new SubtractEvent());
  }

  public void divide() {
    viewModel.process(new DivideEvent());
  }

  public void multiply() {
    viewModel.process(new MultiplyEvent());
  }

  public void displayTotal() {
    System.out.println("Total: " + viewModel.getState().getTotal());
  }
}
```

`CalculatorViewModel` 類別代表 MVI 中的 ViewModel。它從 View 接收事件、相應更新 Model 的狀態，然後把新狀態推給 View。

```java
public class CalculatorViewModel {
  private CalculatorModel model;

  public CalculatorViewModel() {
    this.model = new CalculatorModel();
  }

  public void process(UserEvent event) {
    event.apply(model);
  }

  public CalculatorModel getState() {
    return model;
  }
}
```

`CalculatorModel` 類別代表 MVI 中的 Model。它保存計算機的目前狀態，並提供更新該狀態的方法。

```java
public class CalculatorModel {
  private double total;
  private double variable;

  public void setVariable(double variable) {
    this.variable = variable;
  }

  public void add() {
    total += variable;
  }

  public void subtract() {
    total -= variable;
  }

  public void divide() {
    total /= variable;
  }

  public void multiply() {
    total *= variable;
  }

  public double getTotal() {
    return total;
  }
}
```

最後，`UserEvent` 介面及其實作代表可能發生的不同使用者事件類型。每個事件都知道如何把自己套用到 Model。

```java
public interface UserEvent {
  void apply(CalculatorModel model);
}

public class SetVariableEvent implements UserEvent {
  private double variable;

  public SetVariableEvent(double variable) {
    this.variable = variable;
  }

  @Override
  public void apply(CalculatorModel model) {
    model.setVariable(variable);
  }
}

// Similar classes would be created for AddEvent, SubtractEvent, DivideEvent, and MultiplyEvent ...
```

這個範例展示 MVI 模式的關鍵面向：單向資料流、清楚的關注點分離，以及使用事件來驅動 Model 狀態的變化。

## 何時使用 Model-View-Intent 模式

* MVI 模式適用於具有複雜使用者介面的 Java 應用程式，這類應用程式需要清楚的關注點分離、可預測的狀態管理與更好的可維護性。
* 經常應用於反應式程式設計環境，以確保流暢的資料流與狀態一致性。

## Model-View-Intent 模式 Java 教學

* [Model View Intent：一種新的 Android 架構模式（Apium Academy）](https://apiumacademy.com/blog/model-view-intent-pattern/)
* [Android 的 MVI 架構教學：入門（Kodeco）](https://www.kodeco.com/817602-mvi-architecture-for-android-tutorial-getting-started)

## Model-View-Intent 模式在 Java 中的真實世界應用

* 廣泛採用於反應式與事件驅動的 Java 應用程式，特別是使用 RxJava 或 Project Reactor 等框架的應用程式。
* 用於 Android 開發，尤其是搭配 RxJava 與 LiveData 等支援反應式程式設計的函式庫。

## Model-View-Intent 模式的優點與取捨

優點：

* 建立清楚且循環的資料流，提升 UI 的可預測性。
* 元件之間分工明確，提升可測試性。
* 把狀態集中在 Model 中，支援更好的狀態管理。

取捨：

* 結構化且循環的流程會增加簡單 UI 的複雜度。
* 需要熟悉反應式程式設計典範。
* 若管理不當，可能導致樣板程式碼。

## 相關 Java 設計模式

[Model-View-ViewModel（MVVM）](https://java-design-patterns.com/patterns/model-view-viewmodel/)：同樣以把 view 與 model 分離為目標，但不同之處在於 MVI 引入循環資料流。
[Model-View-Controller（MVC）](https://java-design-patterns.com/patterns/model-view-controller/)：MVI 可視為 MVC 的演進，更著重反應式程式設計與單向資料流。
[Observer](https://java-design-patterns.com/patterns/observer/)：在 MVI 中不可或缺，用來觀察 Model 的變化並相應更新 View。

## 參考資料與致謝

* [Functional and Reactive Domain Modeling](https://amzn.to/4adghJ8)
* [Reactive Programming with RxJava: Creating Asynchronous, Event-Based Applications](https://amzn.to/4dxwawC)
