---
title: "Java 中的 Presentation Model 模式：以穩健的資料管理強化 UI 設計"
shortTitle: Presentation Model
description: "在 Java Design Patterns 探索 Presentation Model 模式。了解它如何將 UI 與商業邏輯分離，以提升彈性、可維護性與可測試性。適合對穩健設計方案有興趣的 Java 開發者。"
category: Architectural
language: zh-TW
tag:
  - Decoupling
  - Encapsulation
  - Presentation
  - Testing
---

## 別名

* Application Model

## Presentation Model 設計模式的意圖

Presentation Model 模式透過建立一個獨立代表 UI 資料與行為的模型，將使用者介面（UI）的邏輯與商業邏輯分離。

## Presentation Model 模式的詳細說明與真實世界範例

真實世界範例

> Presentation Model 設計模式的一個真實世界類比，是劇場製作中編劇、演員與導演之間的關係。編劇創作劇本（類比商業邏輯），演員接著詮釋劇本並在舞台上演出（類比使用者介面）。導演扮演中介者，確保演員的演出與劇本及戲劇的願景一致（類似 Presentation Model 協調 UI 與商業邏輯）。這種分離讓劇本可以重寫，而不必改變演員的技巧或導演的詮釋，確保彈性與可維護性。

用白話來說

> Presentation Model 設計模式透過建立一個獨立代表 UI 資料與行為的中介模型，將 UI 邏輯與商業邏輯分離，藉此提升可測試性、可維護性與彈性。

架構圖

![Presentation Model 架構圖](./etc/presentation-model-architecture-diagram.png)

## Java 中 Presentation Model 模式的程式範例

Presentation Model 設計模式是一種把管理 GUI 狀態與行為的責任，分離到一個獨立模型類別的模式。此模型類別不與檢視綁定，可用來獨立於 GUI 本身測試 GUI 行為。

讓我們看看所提供的程式碼，了解它如何實作 Presentation Model 模式。

首先，我們有 `Album` 類別。此類別代表我們應用程式中的資料模型。它包含 `title`、`artist`、`isClassical` 與 `composer` 等屬性。

```java
@Setter
@Getter
@AllArgsConstructor
public class Album {
    private String title;
    private String artist;
    private boolean isClassical;
    private String composer;
}
```

接著，我們有 `DisplayedAlbums` 類別。此類別負責管理一組 `Album` 物件。

```java
@Slf4j
@Getter
public class DisplayedAlbums {
    private final List<Album> albums;

    public DisplayedAlbums() {
        this.albums = new ArrayList<>();
    }

    public void addAlbums(final String title,
                          final String artist, final boolean isClassical,
                          final String composer) {
        if (isClassical) {
            this.albums.add(new Album(title, artist, true, composer));
        } else {
            this.albums.add(new Album(title, artist, false, ""));
        }
    }
}
```

`PresentationModel` 類別是 Presentation Model 模式實作之處。此類別負責管理 GUI 的狀態與行為。它包含對 `DisplayedAlbums` 物件的參照，並提供與所選專輯互動的方法。

```java
public class PresentationModel {
    
    private final DisplayedAlbums data;
    private int selectedAlbumNumber;
    private Album selectedAlbum;

    public PresentationModel(final DisplayedAlbums dataOfAlbums) {
        this.data = dataOfAlbums;
        this.selectedAlbumNumber = 1;
        this.selectedAlbum = this.data.getAlbums().get(0);
    }

    // other methods...
}
```

`App` 類別是應用程式的進入點。它建立一個 `View` 物件，並呼叫其 `createView` 方法來啟動 GUI。

```java
public final class App {
    public static void main(final String[] args) {
        var view = new View();
        view.createView();
    }
}
```

在此範例中，`PresentationModel` 類別就是 Presentation Model。它把 GUI 的狀態與行為從 `View` 類別分離出來，讓 GUI 可以獨立於實際 GUI 元件進行測試。

## 何時使用 Presentation Model 模式

在以下情況使用 Presentation Model 模式

* 當你想把 UI 與底層商業邏輯解耦，以便更容易測試、維護，並能支援多個檢視或平台時使用。
* 適合 UI 經常變更，或需要在不同平台上有所不同、同時保持核心邏輯完整的應用程式。

## Presentation Model 模式在 Java 中的真實世界應用

Presentation Model 模式用於：

* JavaFX 應用程式：利用 JavaFX 屬性與綁定，在 UI 與商業邏輯之間建立清楚的分離。
* Swing 應用程式：採用 Presentation Model 將 Swing 元件與應用程式邏輯解耦，提升可測試性與彈性。
* Android App：使用 ViewModel 類別管理與 UI 相關的資料及具生命週期感知能力的元件，實作 MVVM 架構。

## Presentation Model 模式的優點與取捨

優點：

* 解耦：強化[關注點分離](https://java-design-patterns.com/principles/#separation-of-concerns)，讓系統更模組化且更可測試。
* 可測試性：方便在不需要實際 UI 元件的情況下，對 UI 邏輯進行單元測試。
* 可維護性：透過隔離 UI 或商業邏輯的變更，簡化維護。
* 彈性：支援同一模型的多個檢視，讓 UI 更容易適應不同平台。

取捨：

* 複雜度：可能在應用程式架構中引入額外的層次與複雜度。
* 學習曲線：可能需要更深入理解綁定機制與狀態管理。

## 相關 Java 設計模式

* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：相似之處在於它分離關注點，但 Presentation Model 封裝了更多檢視邏輯。
* [Model-View-Presenter (MVP)](https://java-design-patterns.com/patterns/model-view-presenter/)：另一種著重關注點分離的 UI 模式，但互動模型不同。
* [Observer](https://java-design-patterns.com/patterns/observer/)：常用於 Presentation Model 中，在模型變更時更新 UI。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Presentation Model (Martin Fowler)](https://martinfowler.com/eaaDev/PresentationModel.html)
