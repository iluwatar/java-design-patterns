---
title: "Java Lazy Loading Pattern：以依需求初始化物件提升效能"
shortTitle: Lazy Loading
description: "了解如何在 Java 中實作 Lazy Loading 設計模式，以最佳化記憶體使用並改善應用程式啟動時間。探索實務範例、效益與有效資源管理的最佳實務。"
category: Performance optimization
language: zh-TW
tag:
  - Instantiation
  - Memory management
  - Optimization
  - Performance
  - Persistence
  - Resource management
---

## 別名

* Lazy Initialization

## Lazy Loading 設計模式的意圖

Java 中的 Lazy Loading 設計模式將物件初始化延遲到真正需要物件時，藉此最小化記憶體使用並縮短啟動時間。此技術對於最佳化 Java 應用程式效能至關重要。

## Lazy Loading Pattern 的詳細說明與真實世界範例

真實世界範例

> Java 中 Lazy Loading pattern 的真實世界比喻是智慧家庭的燈光。不是在有人進入房子時一次開啟所有燈，而是動作感測器偵測並只開啟正在使用的房間的燈。這反映了 Java 開發者如何透過延遲物件建立來最佳化效能。

用白話來說

> Lazy Loading pattern 將物件或資源的建立延遲到真正需要時，最佳化記憶體使用並提升效能。

維基百科說

> 延遲載入（又稱非同步載入）是一種用於電腦程式設計，尤其 Web 設計與 Web 開發的技術，將物件初始化延遲到需要時。若正確且適當使用，它能提升程式運作效率。這使它非常適合存取網路內容且初始化時間需保持最小的使用情境，例如 Web 頁面。例如，將 Web 頁面上的圖片載入延遲到需要檢視時，能讓 Web 頁面的初始顯示更快。延遲載入的相反是急切載入。

循序圖

![Lazy Loading 循序圖](./etc/lazy-loading-sequence-diagram.png)

## Java Lazy Loading Pattern 的程式範例

Lazy Loading 設計模式是一種效能最佳化技術，將物件初始化或昂貴計算延遲到絕對必要時。此模式能透過避免不必要的計算與減少記憶體使用，大幅提升應用程式效能。

在提供的程式碼中，我們可以在 `App`、`HolderNaive`、`HolderThreadSafe` 與 `Java8Holder` 類別中看到 Lazy Loading pattern 的範例。

`App` 類別是應用程式的進入點。它建立 `HolderNaive`、`HolderThreadSafe` 與 `Java8Holder` 的實例，並從中取得 `Heavy` 物件。

```java
@Slf4j
public class App {

  public static void main(String[] args) {

    var holderNaive = new HolderNaive();
    var heavy = holderNaive.getHeavy();
    LOGGER.info("heavy={}", heavy);

    var holderThreadSafe = new HolderThreadSafe();
    var another = holderThreadSafe.getHeavy();
    LOGGER.info("another={}", another);

    var java8Holder = new Java8Holder();
    var next = java8Holder.getHeavy();
    LOGGER.info("next={}", next);
  }
}
```

`HolderNaive`、`HolderThreadSafe` 與 `Java8Holder` 類別是 Lazy Loading pattern 逐漸精巧的實作。

`HolderNaive` 類別是此模式簡單、非執行緒安全的實作。

```java
public class HolderNaive {
  private Heavy heavy;

  public HolderNaive() {
      LOGGER.info("HolderNaive created");
  }

  public Heavy getHeavy() {
    if (heavy == null) {
      heavy = new Heavy();
    }
    return heavy;
  }
}
```

`HolderThreadSafe` 類別是此模式執行緒安全的實作，但每次存取都有沉重的同步。

```java
public class HolderThreadSafe {
  private Heavy heavy;

  public synchronized Heavy getHeavy() {
    if (heavy == null) {
      heavy = new Heavy();
    }
    return heavy;
  }
}
```

`Java8Holder` 類別是此模式最有效率的實作，利用 Java 8 功能。

```java
public class Java8Holder {

  private Supplier<Heavy> heavy = this::createAndCacheHeavy;

  public Java8Holder() {
      LOGGER.info("Java8Holder created");
  }

  public Heavy getHeavy() {
    return heavy.get();
  }

  private synchronized Heavy createAndCacheHeavy() {
    class HeavyFactory implements Supplier<Heavy> {
      private final Heavy heavyInstance = new Heavy();

      public Heavy get() {
        return heavyInstance;
      }
    }

    if (!(heavy instanceof HeavyFactory)) {
      heavy = new HeavyFactory();
    }

    return heavy.get();
  }
}
```

在此範例中，`App` 類別從 `HolderNaive`、`HolderThreadSafe` 與 `Java8Holder` 取得 `Heavy` 物件。這些類別將 `Heavy` 物件的建立延遲到真正需要時，展現 Lazy Loading pattern。

## 何時在 Java 中使用 Lazy Loading Pattern

在以下情況使用 Lazy Loading：

* 物件建立耗費大量資源，且可能不總是會用到。
* 你需要延遲物件建立，以最佳化記憶體使用或改善啟動時間。
* 資料或資源載入應即時發生，而非在應用程式啟動時。

## Java Lazy Loading Pattern 的真實世界應用

* Hibernate（Java ORM 框架）：將相關物件的載入延遲到存取時，利用 Lazy Loading pattern 最佳化 Java 應用程式效能。
* JPA 註解 @OneToOne、@OneToMany、@ManyToOne、@ManyToMany 與 fetch = FetchType.LAZY
* Spring Framework（相依注入）：只在需要時載入 bean，縮短應用程式啟動時間。

## Lazy Loading Pattern 的效益與取捨

效益：

* 透過只在需要時初始化物件，減少記憶體使用。
* 透過延後昂貴的物件建立，提升應用程式啟動效能。

取捨：

* 若物件彼此相依，實作複雜。
* 若初始化發生在未預期的時點，有延遲尖峰的風險。

## 相關 Java 設計模式

* [Proxy](https://java-design-patterns.com/patterns/proxy/)：可作為延遲載入物件的佔位符，將其實際載入延遲到必要時。
* Virtual Proxy：處理依需求建立物件的特定 Proxy 類型。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：常與 Lazy Loading 搭配，確保只建立一個物件實例並延遲載入。

## 參考資料與致謝

* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Java Performance: The Definitive Guide: Getting the Most Out of Your Code](https://amzn.to/3Wu5neF)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
