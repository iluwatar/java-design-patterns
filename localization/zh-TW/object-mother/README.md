---
title: "Java 中的 Object Mother 模式：簡化測試物件的建立"
shortTitle: Object Mother
description: "探索 Java 中的 Object Mother 模式如何簡化測試物件的建立。透過深入的指南與範例，了解如何有效率地產生測試資料、減少樣板程式碼，並提升測試的可維護性。"
category: Testing
language: zh-TW
tag:
  - Code simplification
  - Instantiation
  - Isolation
  - Testing
---

## 別名

* Object Builder
* Test Data Builder

## Object Mother 設計模式的意圖

Object Mother 模式簡化了 Java 中為測試目的建立物件的過程，透過集中管理以一致狀態實例化物件所需的邏輯，確保測試案例清晰且易於維護。

## Object Mother 模式的詳細說明與真實世界範例

真實世界範例

> 想像你正在為一家旅行社開發 Java 應用程式。在你的系統中，有不同類型的旅客，例如觀光客、商務旅客與旅行社專員，每種都有特定的屬性與行為。為了進行徹底的測試，你需要在各種情境中建立與操作這些旅客物件。Object Mother 模式可以幫助你為測試目的產生一致且預先定義好的旅客物件，確保你的測試是基於已知、可靠的資料。

白話來說

> Object Mother 模式是一種用於 Java 的設計模式，用來簡化具有特定設定的物件建立，特別是為了測試。與其為每個測試案例手動建構屬性各異的物件，不如建立一個專門的「Object Mother」類別或方法，以預先定義好的設定產生這些物件。這能確保你有一致且可預測的測試資料，使測試更可靠、更容易管理。

wiki.c2.com 說

> Object Mother 從工廠模式出發，透過簡單的方法呼叫交付預製、可用於測試的物件。它超越了工廠的範疇，藉由
> 1. 方便自訂所建立的物件，
> 2. 提供在測試期間更新物件的方法，以及
> 3. 必要時，在測試完成後將物件從資料庫中刪除。

心智圖

![Object Mother 心智圖](./etc/object-mother-mind-map.png)

流程圖

![Object Mother 流程圖](./etc/object-mother-flowchart.png)

## Java 中 Object Mother 模式的程式範例

Object Mother 是一種設計模式，旨在提供一種簡單的方式來建立測試用的物件。它將建構複雜物件實例的邏輯封裝在一個地方，使其更容易維護，並能在多個測試之間重複使用。

首先，我們有 `King` 類別。這個類別代表一位具有某些行為與狀態的國王。國王可以是喝醉或清醒、快樂或不快樂。國王也可以向皇后調情，這可能會影響他的快樂程度。

```java
public class King implements Royalty {
  boolean isDrunk = false;
  boolean isHappy = false;

  @Override
  public void makeDrunk() {
    isDrunk = true;
  }

  @Override
  public void makeSober() {
    isDrunk = false;
  }

  @Override
  public void makeHappy() {
    isHappy = true;
  }

  @Override
  public void makeUnhappy() {
    isHappy = false;
  }

  public boolean isHappy() {
    return isHappy;
  }

  public void flirt(Queen queen) {
    var flirtStatus = queen.getFlirted(this);
    if (!flirtStatus) {
      this.makeUnhappy();
    } else {
      this.makeHappy();
    }
  }
}
```

`RoyaltyObjectMother` 類別是實作 Object Mother 模式的地方。這個類別提供靜態方法來建立不同類型的 `King` 與 `Queen` 物件。這些方法封裝了建立這些物件的邏輯，使其更容易在多個測試之間以一致的方式建立。

```java
class RoyaltyObjectMother {

  static King createDrunkKing() {
    var king = new King();
    king.makeDrunk();
    return king;
  }

  static King createHappyKing() {
    var king = new King();
    king.makeHappy();
    return king;
  }

  // Other methods to create different types of King and Queen objects...
}
```

在 `RoyaltyObjectMotherTest` 類別中，我們可以看到如何使用 Object Mother 模式來建立測試用的物件。`RoyaltyObjectMother` 類別用來建立不同狀態的 `King` 與 `Queen` 物件，然後在測試中使用它們。

```java
class RoyaltyObjectMotherTest {

  @Test
  void unsuccessfulKingFlirt() {
    var soberUnhappyKing = RoyaltyObjectMother.createSoberUnhappyKing();
    var flirtyQueen = RoyaltyObjectMother.createFlirtyQueen();
    soberUnhappyKing.flirt(flirtyQueen);
    assertFalse(soberUnhappyKing.isHappy());
  }

  // Other tests...
}
```

以這種方式，Object Mother 模式簡化了測試物件的建立，使測試更容易閱讀與維護。

## 何時在 Java 中使用 Object Mother 模式

在以下情況使用 Object Mother 模式

* 為單元測試建立具有眾多欄位的複雜物件。
* 你需要在多個測試之間重複使用一組標準物件。
* 測試設定變得繁瑣且重複。

## Object Mother 模式 Java 教學

* [What is an ObjectMother? (Stack Overflow)](http://stackoverflow.com/questions/923319/what-is-an-objectmother)
* [Object Mother (c2wiki)](http://c2.com/cgi/wiki?ObjectMother)
* [Test Data Builders: an alternative to the Object Mother pattern (Nat Pryce)](http://www.natpryce.com/articles/000714.html)

## Java 中 Object Mother 模式的真實世界應用

* 在單元測試框架中建立測試固定裝置（test fixtures）。
* 在企業應用程式中，產生多個測試案例所需的標準領域物件。
* 在 Apache Commons 與 Spring Framework 等開源專案中，用於建立測試物件。

## Object Mother 模式的優點與取捨

優點：

* 程式碼簡化：減少測試中的樣板程式碼，使測試更易讀、更容易維護。
* 隔離：確保測試資料設定與測試邏輯隔離，提升清晰度。
* 一致性：提供一致的物件建立方式，降低測試設定出錯的可能性。

取捨：

* 維護：需要維護 Object Mother 類別本身，隨著時間推移它可能變得複雜。
* 額外負擔：可能引入額外的抽象層，使新開發人員更難理解。

## 相關的 Java 設計模式

* [Builder](https://java-design-patterns.com/patterns/builder/)：兩種模式都處理物件建立。Object Mother 通常較簡單，專門用於測試情境，而 Builder 模式則更為通用。
* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：在集中管理物件建立邏輯這一點上相似。Object Mother 專門針對測試，而 Factory Method 則更廣泛地用於應用程式程式碼。

## 參考資料與致謝

* [Growing Object-Oriented Software, Guided by Tests](https://amzn.to/4dGfIuk)
* [xUnit Test Patterns: Refactoring Test Code](https://amzn.to/4dHGDpm)
