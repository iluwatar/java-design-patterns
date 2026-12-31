---
title: "Java 中的 Resource Acquisition Is Initialization：確保安全的資源管理"
shortTitle: Resource Acquisition Is Initialization (RAII)
description: "了解 RAII（Resource Acquisition Is Initialization）模式如何簡化 Java 中的資源管理。學習以實際範例實作 RAII，並提升程式碼可靠性與可維護性。"
category: Resource management
language: zh-TW
tag:
  - Encapsulation
  - Memory management
  - Resource management
---

## 別名

* RAII
* Scope-based Resource Management

## Resource Acquisition Is Initialization 設計模式的意圖

透過把資源生命週期與物件存活期綁定，利用 RAII 模式確保有效率的 Java 資源管理。

## Resource Acquisition Is Initialization 模式的詳細說明與真實世界範例

真實世界範例

> 在租車服務中，每輛車代表一項資源。使用 RAII 模式時，當顧客租車（取得資源），該車被標記為已出租。當顧客還車（物件離開作用域），該車自動可供下一位顧客使用。這確保車輛得到妥善管理與可用，而不需要手動介入檢查可用性或歸還。

用白話來說

> Java 中的 RAII 模式允許具例外安全性的資源管理，確保關鍵資源得到穩健處理。

Wikipedia 的說法

> Resource acquisition is initialization（RAII）是一種程式慣用法，用於數種物件導向、靜態型別的程式語言，用來描述特定的語言行為。資源配置（或取得）在物件建立（特別是初始化）時由建構子完成，而資源釋放則在物件銷毀（特別是終結）時由解構子完成。

序列圖

![Resource Acquisition Is Initialization 序列圖](./etc/raii-sequence-diagram.png)

## Java 中 RAII 模式的程式範例

RAII 模式是軟體設計中常見的慣用法，其中資源的取得在物件建立（初始化）時完成，而資源的釋放則在物件銷毀時完成。此模式特別有助於處理資源洩漏，且在 C++ 中對撰寫具例外安全性的程式碼至關重要。在 Java 中，RAII 是透過 try-with-resources 陳述式，以及 `java.io.Closeable` 與 `AutoCloseable` 介面達成。

```java
// This is an example of a resource class that implements the AutoCloseable interface.
// The resource is acquired in the constructor and released in the close method.

@Slf4j
public class SlidingDoor implements AutoCloseable {

  public SlidingDoor() {
    LOGGER.info("Sliding door opens."); // Resource acquisition is done here
  }

  @Override
  public void close() {
    LOGGER.info("Sliding door closes."); // Resource release is done here
  }
}
```

在上述程式碼中，`SlidingDoor` 是一個實作 `AutoCloseable` 介面的資源。資源（在此案例中是一扇門）在建構子中被「取得」（門被打開），並在 `close` 方法中被「釋放」（門被關上）。

```java
// This is another example of a resource class that implements the Closeable interface.
// The resource is acquired in the constructor and released in the close method.

@Slf4j
public class TreasureChest implements Closeable {

  public TreasureChest() {
    LOGGER.info("Treasure chest opens."); // Resource acquisition is done here
  }

  @Override
  public void close() {
    LOGGER.info("Treasure chest closes."); // Resource release is done here
  }
}
```

同樣地，`TreasureChest` 是另一個實作 `Closeable` 介面的資源。資源（一個寶箱）在建構子中被「取得」（箱子被打開），並在 `close` 方法中被「釋放」（箱子被關上）。

```java
// This is an example of how to use the RAII pattern in Java using the try-with-resources statement.

@Slf4j
public class App {

  public static void main(String[] args) {

    try (var ignored = new SlidingDoor()) {
      LOGGER.info("Walking in.");
    }

    try (var ignored = new TreasureChest()) {
      LOGGER.info("Looting contents.");
    }
  }
}
```

在 `App` 類別的 `main` 方法中，我們看到 RAII 模式實際運作。`try-with-resources` 陳述式用來確保每個資源在陳述式結束時被關閉。這正是 `AutoCloseable` 或 `Closeable` 介面發揮作用之處。當離開 `try` 區塊時（無論是正常離開或透過例外），資源的 `close` 方法會自動被呼叫，藉此確保資源被妥善釋放。

主控台輸出：

```
10:07:14.833 [main] INFO com.iluwatar.resource.acquisition.is.initialization.SlidingDoor -- Sliding door opens.
10:07:14.835 [main] INFO com.iluwatar.resource.acquisition.is.initialization.App -- Walking in.
10:07:14.835 [main] INFO com.iluwatar.resource.acquisition.is.initialization.SlidingDoor -- Sliding door closes.
10:07:14.835 [main] INFO com.iluwatar.resource.acquisition.is.initialization.TreasureChest -- Treasure chest opens.
10:07:14.835 [main] INFO com.iluwatar.resource.acquisition.is.initialization.App -- Looting contents.
10:07:14.835 [main] INFO com.iluwatar.resource.acquisition.is.initialization.TreasureChest -- Treasure chest closes.
```

## 何時使用 Resource Acquisition Is Initialization 模式

* 在 Java 應用程式中實作 RAII，以無縫管理檔案控制代碼、網路連線與記憶體等重要資源。
* 適合確定性資源管理至關重要的環境，例如即時系統或具嚴格資源限制的應用程式。

## RAII 模式在 Java 中的真實世界應用

* Java `try-with-resources` 陳述式：確保資源在陳述式結束時自動關閉。
* 資料庫連線：使用連線池，在作用域開始時取得連線，並在結束時釋放。
* 檔案 I/O：使用 `try-with-resources` 自動關閉檔案。

## Resource Acquisition Is Initialization 模式的優點與取捨

優點：

* 自動且確定性的資源管理。
* 降低資源洩漏的可能性。
* 透過清楚定義資源使用的作用域，提升程式碼可讀性與可維護性。

取捨：

* 可能增加理解物件存活期的複雜度。
* 需要謹慎設計，以確保所有資源都被正確封裝。

## 相關 Java 設計模式

* [Object Pool](https://java-design-patterns.com/patterns/object-pool/)：管理一池可重複使用的物件，以優化資源配置與效能，常用於建立與管理成本高昂的資源。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Resource acquisition is initialization](https://en.wikipedia.org/wiki/Resource_acquisition_is_initialization)
