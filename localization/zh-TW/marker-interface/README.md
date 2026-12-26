---
title: "Java 中的標記介面模式：透過空介面定義行為"
shortTitle: Marker Interface
description: "探索 Java 中的標記介面（Marker Interface）模式、它的好處、真實世界範例與常見用途。學習如何使用標記介面來表達中繼資料與特殊的類別行為。"
category: Structural
language: zh-TW
tag:
  - Encapsulation
  - Interface
  - Polymorphism
---

## 又稱為

* 標記（Marker）
* 標籤介面（Tagging Interface）

## 標記介面設計模式的意圖

Java 中的標記介面模式用來以型別安全的方式傳達關於一個類別的中繼資料。在 Java 中，沒有任何方法宣告的介面稱為標記介面。它們用來表示實作該介面的類別具有某種特殊的行為或能力。

## 標記介面模式的詳細說明與真實世界範例

真實世界範例

> 想像一個 Java 圖書館系統的情境，其中某些書籍相當稀有，需要特殊的處理程序，例如限制借閱或特定的保存條件。類比到標記介面模式，我們可以有一個名為 `RareBook` 的標記介面。圖書館目錄中實作這個介面的書籍，會被標記為需要特殊對待，但它們不見得與其他書籍有不同的方法。
> 
> 當圖書館員處理交易或保管作業時，系統會檢查一本書是否實作了 `RareBook` 介面。如果有，系統就會自動強制執行諸如「不允許借閱超過三天」或「存放在溫控環境中」之類的規則。這種標記介面的用法能有效傳達特殊需求，同時不改變書籍的一般管理方式，它的作用就只是作為特殊條件的標記。

簡單來說

> Java 中的標記介面設計模式使用空介面，以型別安全的方式標示或定義物件的某些性質與行為，而不需要實作特定的方法。

維基百科的說法

> 標記介面模式是電腦科學中的一種設計模式，用於提供物件執行期型別資訊的語言。它提供了一種將中繼資料與類別關聯起來的方式，適用於語言本身沒有明確支援這類中繼資料的情況。
> 
> 要使用這個模式，一個類別會實作一個標記介面（又稱為標籤介面），也就是一個空介面，而與該類別實例互動的方法會檢查這個介面是否存在。一般的介面會指定實作類別必須支援的功能（以方法宣告的形式），但標記介面不需要這樣做。僅僅是這個介面的存在，就表示實作類別具有特定的行為。同時兼具標記作用與指定必要方法的混合型介面也是可能的，但若使用不當，可能會造成混淆。

流程圖

![標記介面流程圖](./etc/marker-interface-flowchart.png)

## Java 中標記介面模式的程式範例

標記介面設計模式是電腦科學中的一種設計模式，用於提供物件執行期型別資訊的語言。它提供了一種將中繼資料與類別關聯起來的方式，適用於語言本身沒有明確支援這類中繼資料的情況。

在所給的 Java 程式碼範例中，Permission 介面扮演標記介面的角色。實作這個介面的類別會被標記為具有特殊權限。讓我們拆解這段程式碼，了解這個模式是如何實作的。

首先，我們定義 `Permission` 介面。這個介面沒有任何方法，因此它是一個標記介面。

```java
public interface Permission {
  // This is a marker interface and does not contain any methods
}
```

接著，我們有兩個類別 `Guard` 和 `Thief`，代表應用程式中不同類型的角色。`Guard` 類別實作了 `Permission` 介面，表示這個類別的物件具有特殊權限。

```java
public class Guard implements Permission {
  public void enter() {
    // Implementation of enter method
  }
}
```

另一方面，`Thief` 類別沒有實作 `Permission` 介面，表示這個類別的物件不具有特殊權限。

```java
public class Thief {
  public void steal() {
    // Implementation of steal method
  }

  public void doNothing() {
    // Implementation of doNothing method
  }
}
```

在 `App` 類別的 `main` 方法中，我們建立了 `Guard` 和 `Thief` 的實例。接著我們使用 `instanceof` 運算子檢查這些物件是否實作了 `Permission` 介面。如果一個物件實作了 `Permission` 介面，它就被允許執行某些動作；如果沒有，它執行這些動作的權限就會受到限制。

```java
public class App {
  public static void main(String[] args) {
    final var logger = LoggerFactory.getLogger(App.class);
    var guard = new Guard();
    var thief = new Thief();

    if (guard instanceof Permission) {
      guard.enter();
    } else {
      logger.info("You have no permission to enter, please leave this area");
    }

    if (thief instanceof Permission) {
      thief.steal();
    } else {
      thief.doNothing();
    }
  }
}
```

透過這種方式，標記介面模式讓我們能以型別安全的方式，將中繼資料（在這個例子中是特殊權限）與一個類別關聯起來。

## 何時在 Java 中使用標記介面模式

當你想讓一個類別具有某種特殊行為或能力，但又不想強迫該類別定義特定的方法時，標記介面就很適用。這個模式常用來表示一個類別符合某個特定的合約，而不需要實作任何方法。

## Java 中標記介面模式的真實世界應用

* java.io.Serializable：實作這個介面的類別可以被 Java 執行環境序列化。
* java.lang.Cloneable：實作這個介面的類別可以使用 Java 中的 clone 方法進行複製。

## 標記介面模式的好處與取捨

好處：

* 能在編譯期進行型別檢查，讓開發者能利用多型寫出更簡潔、更有彈性的程式碼。
* 能在不改變類別實際行為的情況下，為類別加上中繼資料。

取捨：

* 可能會在程式碼庫中留下空介面，有些人可能會認為這樣的目的不夠乾淨或明確。
* 不會強制實作任何方法，如果處理不當，可能會導致執行期錯誤。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
