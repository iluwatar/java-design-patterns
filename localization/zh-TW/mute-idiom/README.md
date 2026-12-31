---
title: "Java 中的 Mute Idiom 模式：實作不張揚的例外抑制"
shortTitle: Mute Idiom
description: "認識 Java 的 Mute Idiom 設計模式，它透過靜音非關鍵例外來簡化錯誤處理。了解如何有效地在多執行緒環境中套用它。"
category: Behavioral
language: zh-TW
tag:
  - Context
  - Decoupling
  - Idiom
  - Error handling
  - Synchronization
  - Thread management
---

## 別名

* 例外抑制（Exception Suppression）
* 安靜例外（Quiet Exception）

## Mute Idiom 設計模式的意圖

Java 的 Mute Idiom 是一種設計模式，透過抑制非關鍵例外來簡化錯誤處理。這種做法在多執行緒應用程式與複雜控制流程情境中特別有用。

## Mute Idiom 模式的詳細說明與真實世界範例

真實世界範例

> Mute Idiom 的真實世界類比可在車門上鎖機制中找到：非關鍵例外（例如車門已經上鎖）會被忽略，簡化系統邏輯。同樣地，在 Java 中，Mute Idiom 著重於核心操作，避免不必要的例外處理。
>
> 想像一輛配備自動上鎖系統的汽車，當車速達到某個程度時，它會嘗試鎖上所有車門。在這個系統中，如果其中一扇門已經上鎖，系統不需要提醒駕駛或做任何特殊處理；它只是跳過鎖那扇門，繼續處理其他門。上鎖系統「靜音」了對已上鎖車門的處理，只專注於需要上鎖的門。這種做法簡化邏輯並避免不必要的檢查，就像軟體開發中的 Mute Idiom 抑制處理瑣碎的例外一樣。

用白話來說

> Mute Idiom 設計模式抑制處理瑣碎或非關鍵的例外，以簡化程式碼。

流程圖

![Mute Idiom 流程圖](./etc/mute-idiom-flowchart.png)

## Java 中 Mute Idiom 模式的程式範例

在下面的 Java 程式碼範例中，我們透過在資源管理過程中靜音非關鍵例外，展示 Mute Idiom。這種做法確保錯誤處理不會打斷主要邏輯。

Mute Idiom 是一種設計模式，用來透過靜音被視為非關鍵或在特定情境下可預期的例外，簡化錯誤處理。這個模式在多執行緒或複雜控制流程環境中特別有用。

我們有一個 `Resource` 介面，它有一個會拋出 `IOException` 的 `close` 方法。

```java
public interface Resource extends AutoCloseable {
  @Override
  void close() throws IOException;
}
```

我們也有一個使用這個 `Resource` 的 `App` 類別。在 `App` 類別中，我們有一個 `useOfLoggedMute` 方法展示 Mute Idiom 的使用。在這裡，我們取得一個 `Resource`、使用它，然後嘗試關閉它。關閉資源的動作放在 `finally` 區塊中，確保無論是否拋出例外都會執行。

```java
public class App {
  // ...

  private static void useOfLoggedMute() {
    Optional<Resource> resource = Optional.empty();
    try {
      resource = Optional.of(acquireResource());
      utilizeResource(resource.get());
    } finally {
      resource.ifPresent(App::closeResource);
    }
  }

  // ...
}
```

`closeResource` 方法是套用 Mute Idiom 的地方。我們使用 `Mute.loggedMute` 方法來抑制關閉資源時可能拋出的任何 `IOException`。這樣做是因為關閉資源失敗被視為非關鍵問題，不影響程式的整體邏輯或結果。

```java
public class App {
  // ...

  private static void closeResource(Resource resource) {
    Mute.loggedMute(resource::close);
  }

  // ...
}
```

如此一來，Mute Idiom 讓我們能透過減少預期例外的樣板程式碼來簡化錯誤處理，提升程式碼可讀性與可維護性，並讓非關鍵例外不打斷執行。

## 何時使用 Mute Idiom 模式

Mute Idiom 適用於

* 某些例外可以預測、且不影響整體邏輯或結果的情境。
* 在 Java 中常用於記錄日誌、清理操作，或與第三方 API 互動時。

## Mute Idiom 模式 Java 教學

* [The Mute 設計模式（JOOQ）](http://blog.jooq.org/2016/02/18/the-mute-design-pattern/)

## Mute Idiom 模式在 Java 中的真實世界應用

* 在預期會被中斷的背景任務或執行緒中靜音例外。
* 處理第三方函式庫中可以安全忽略的已知問題。

## Mute Idiom 模式的優點與取捨

優點：

使用 Mute Idiom

* 透過減少預期例外的樣板程式碼，簡化錯誤處理。
* 提升程式碼可讀性與可維護性。
* 讓非關鍵例外不打斷執行。

取捨：

* 若過度使用或誤用，可能漏掉關鍵問題。
* 若不加區別地靜音例外，會讓除錯更困難。

## 相關 Java 設計模式

* [Null Object](https://java-design-patterns.com/patterns/null-object/)：兩者都以簡化錯誤處理為目標；Null Object 避免 null 檢查，Mute Idiom 則避免例外處理的複雜性。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：可用來包裝功能，加入額外的錯誤處理或靜音行為。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
