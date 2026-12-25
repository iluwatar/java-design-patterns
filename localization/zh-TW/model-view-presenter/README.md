---
title: "Java 的 Model-View-Presenter 模式：強化 UI 邏輯分離，讓程式碼更乾淨"
shortTitle: Model-View-Presenter (MVP)
description: "探索 Java 的 Model-View-Presenter（MVP）模式。了解它如何分離使用者介面、業務邏輯與資料互動，以提升可測試性與可維護性。"
category: Architectural
language: zh-TW
tag:
  - Architecture
  - Client-server
  - Decoupling
  - Enterprise patterns
  - Interface
  - Presentation
---

## 又稱為

* MVP

## Model-View-Presenter 設計模式的意圖

MVP 旨在將軟體應用程式中的使用者介面（UI）邏輯與業務邏輯及模型分離，讓測試與維護更容易。

## Model-View-Presenter 模式的詳細說明與真實範例

真實範例

> 用餐廳的場景來類比 Model-View-Presenter（MVP）模式：
>
> - **Model（模型）：** 這是餐廳的廚房，所有菜餚的烹調與準備都在這裡進行。它負責管理食材、烹調過程，並確保食譜被正確遵循。
>
> - **View（檢視）：** 這代表用餐區，以及呈現給顧客的菜單。它顯示可供選擇的菜餚、接受點餐，並呈現食物的最終樣貌。然而，它不決定要烹調什麼，也不決定如何準備。
>
> - **Presenter（呈現者）：** 扮演服務生的角色，呈現者接收顧客的點餐（輸入），並將其傳達給廚房（模型）。接著，服務生將準備好的食物（輸出）帶回用餐區的顧客（檢視）面前。服務生確保顧客所看到的（菜單與食物呈現）與廚房能提供的內容一致，也會根據廚房的供應能力更新檢視（例如售完的品項）。
>
> 在這個類比中，角色的清楚分工讓餐廳能有效率地運作：廚房專注於食物準備，用餐區專注於與顧客互動，而服務生則在兩者之間搭起橋樑，確保運作順暢與顧客滿意。

白話來說

> Model-View-Presenter（MVP）模式分離了應用程式中的使用者介面、業務邏輯與資料互動，由呈現者在檢視與模型之間居中協調，以促進清楚的溝通與更新。Java 開發者使用 MVP 來改善應用程式的結構。

維基百科說

> Model–view–presenter（MVP）是 model–view–controller（MVC）架構模式的衍生，主要用於建構使用者介面。在 MVP 中，呈現者承擔了「中間人」的功能。在 MVP 中，所有的呈現邏輯都被推到呈現者身上。

架構圖

![Model-View-Presenter 架構圖](./etc/mvp-architecture-diagram.png)


## Java 的 Model-View-Presenter 模式程式範例

Model-View-Presenter（MVP）設計模式是知名的 Model-View-Controller（MVC）模式的衍生。它旨在分離應用程式的邏輯（Model）、圖形使用者介面（View），以及使用者的動作更新應用程式邏輯的方式（Presenter）。這種關注點分離讓應用程式更容易管理、擴充與測試。

讓我們用所提供的程式碼來拆解 MVP 模式：

1. **Model（模型）**：Model 代表應用程式的邏輯。在我們的例子中，`FileLoader` 類別就是 Model。它負責處理檔案載入的過程。

```java
@Getter
public class FileLoader implements Serializable {
  //...
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }
  
  public boolean fileExists() {
    //...
  }

  public String loadData() {
    //...
  }
}
```

2. **View（檢視）**：View 負責顯示 Model 所提供的資料。在這裡，`FileSelectorView` 介面及其實作 `FileSelectorJFrame` 代表 View。它們定義了如何向使用者顯示資料與訊息。

```java
public interface FileSelectorView {
  //...
  void setPresenter(FileSelectorPresenter presenter);
  void open();
  void close();
  void showMessage(String message);
  void displayData(String data);
  String getFileName();
}

public class FileSelectorJFrame implements FileSelectorView {
  //...
  @Override
  public void displayData(String data) {
    this.dataDisplayed = true;
  }
}
```

3. **Presenter（呈現者）**：Presenter 在 Model 與 View 之間扮演橋樑的角色。它回應使用者的動作，並據此更新 View。在我們的範例中，`FileSelectorPresenter` 類別就是 Presenter。

```java
public class FileSelectorPresenter implements Serializable {
  //...
  public void setLoader(FileLoader loader) {
    this.loader = loader;
  }

  public void start() {
    view.setPresenter(this);
    view.open();
  }

  public void fileNameChanged() {
    loader.setFileName(view.getFileName());
  }

  public void confirmed() {
    //...
  }

  public void cancelled() {
    view.close();
  }
}
```

最後，我們在 `App` 類別中將 Presenter、View 與 Model 連接起來：

```java
public class App {
  public static void main(String[] args) {
    var loader = new FileLoader();
    var frame = new FileSelectorJFrame();
    var presenter = new FileSelectorPresenter(frame);
    presenter.setLoader(loader);
    presenter.start();
  }
}
```

在這個設定中，`App` 類別建立了 Model、View 與 Presenter 的實例。接著它將這些實例連接起來，形成 MVP 三元組。Presenter 取得對 View 的參照，Model 則被設定到 Presenter 上。最後啟動 Presenter，它進而開啟 View。

## 何時在 Java 中使用 Model-View-Presenter 模式

在呈現層與底層業務邏輯之間需要清楚的[關注點分離](https://java-design-patterns.com/principles/#separation-of-concerns)的應用程式中使用 MVP。它特別適用於主從式應用程式與企業級應用程式。

## Model-View-Presenter 模式在 Java 中的真實應用

* 使用 Java Swing 或 JavaFX 等工具建構的桌面應用程式。
* 具有複雜使用者介面與業務邏輯的網頁應用程式。

## Model-View-Presenter 模式的優點與取捨

優點：

* 讓呈現者能與檢視分開測試，藉此提升 UI 邏輯的可測試性。
* 促進乾淨的關注點分離，讓應用程式更容易管理與擴充。
* 讓 UI 更新更容易，且不影響業務邏輯。

取捨：

* 類別與介面變多，增加了複雜度。
* 需要仔細設計，以避免呈現者與檢視之間過度耦合。

## 相關的 Java 設計模式

* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：MVP 常被視為 MVC 的變體，其中呈現者接手了控制器的角色，負責管理使用者輸入並更新模型。
* [Model-View-ViewModel (MVVM)](https://java-design-patterns.com/patterns/model-view-viewmodel/)：與 MVP 類似，但適用於 WPF 等框架，或支援資料繫結的框架，讓檢視在模型變更時自動更新。

## 參考資料與致謝

* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Pro JavaFX 8: A Definitive Guide to Building Desktop, Mobile, and Embedded Java Clients](https://amzn.to/4a8qcQ1)
