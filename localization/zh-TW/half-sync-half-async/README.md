---
title: "Java 中的 Half-Sync/Half-Async 模式：以雙重處理提升系統效能"
shortTitle: Half-Sync/Half-Async
description: "了解 Java 中的 Half-Sync/Half-Async 設計模式如何透過將非同步與同步處理解耦，提升並行處理能力與系統效率。探索實際範例、程式實作與主要使用情境。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Synchronization
  - Thread management
---

## 又稱為

* Async-Sync Bridge
* Half-Synchronous/Half-Asynchronous

## Half-Sync/Half-Async 設計模式的意圖

Java 中的 Half-Sync/Half-Async 模式旨在將並行系統中的非同步處理與同步處理解耦，以提升效率與效能。這個模式特別適合用來管理軟體系統中複雜的並行操作。

## 以實際範例詳細說明 Half-Sync/Half-Async 模式

實際範例

> 想像一間忙碌餐廳的廚房：點餐是非同步的，讓服務生能持續工作，同時廚師以同步方式烹調每一道菜。同樣地，Half-Sync/Half-Async 模式能有效率地處理 Java 應用程式中的多個非同步任務與同步處理。與此同時，烹調（同步部分）遵循特定的順序，必須等每一道菜準備好，才能開始下一道。這樣的安排讓餐廳能有效率地處理多位顧客的訂單，同時確保每一道菜都獲得所需的專注與時間掌控，就如同 Half-Sync/Half-Async 模式在軟體系統中管理非同步任務與同步處理一樣。

簡單來說

> Half-Sync/Half-Async 模式將操作分成兩類：非同步任務負責處理事件而不等待，同步任務則以有序、阻塞的方式處理這些事件。

Wikipedia 的說法

> Half-Sync/Half-Async 設計模式用來解決這樣的情況：應用程式的一部分以同步方式執行，另一部分以非同步方式執行，而這兩個模組需要彼此溝通。

循序圖

![Half-Sync/Half-Async 循序圖](./etc/half-sync-half-async-sequence-diagram.png)

## Java 中 Half-Sync/Half-Async 模式的程式範例

Half-Sync/Half-Async 設計模式是一種並行模式，它將系統中的同步與非同步處理分開，在不影響效能的情況下簡化程式設計模型。當你同時有短、中、長三種不同執行時間的任務時，它特別有用。

在提供的 Java 實作中，我們可以在 `App`、`AsynchronousService` 與 `ArithmeticSumTask` 類別裡看到 Half-Sync/Half-Async 模式的範例。

`App` 類別是應用程式的進入點。它建立一個 `AsynchronousService` 實例，並用它以非同步方式處理各種任務。

```java
public class App {

  public static void main(String[] args) {
    var service = new AsynchronousService(new LinkedBlockingQueue<>());
    service.execute(new ArithmeticSumTask(1000));
    service.execute(new ArithmeticSumTask(500));
    service.execute(new ArithmeticSumTask(2000));
    service.execute(new ArithmeticSumTask(1));
    service.close();
  }
}
```

`AsynchronousService` 類別是系統的非同步部分。它管理一個任務佇列，並在另一個執行緒中處理這些任務。

```java
public class AsynchronousService {
  // Implementation details...
}
```

`ArithmeticSumTask` 類別代表一個可以非同步處理的任務。它實作 `AsyncTask` 介面，該介面定義了前處理、後處理與錯誤處理的方法。

```java
static class ArithmeticSumTask implements AsyncTask<Long> {
  private final long numberOfElements;

  public ArithmeticSumTask(long numberOfElements) {
    this.numberOfElements = numberOfElements;
  }

  @Override
  public Long call() throws Exception {
    return ap(numberOfElements);
  }

  @Override
  public void onPreCall() {
    if (numberOfElements < 0) {
      throw new IllegalArgumentException("n is less than 0");
    }
  }

  @Override
  public void onPostCall(Long result) {
    LOGGER.info(result.toString());
  }

  @Override
  public void onError(Throwable throwable) {
    throw new IllegalStateException("Should not occur");
  }
}
```

這是 `App` 類別中的 `main` 函式。

```java
public static void main(String[] args) {
    
    var service = new AsynchronousService(new LinkedBlockingQueue<>());

    service.execute(new ArithmeticSumTask(1000));

    service.execute(new ArithmeticSumTask(500));
    service.execute(new ArithmeticSumTask(2000));
    service.execute(new ArithmeticSumTask(1));

    service.close();
}
```

在這個範例中，`App` 類別將任務放入 `AsynchronousService` 的佇列，由它以非同步方式處理。`ArithmeticSumTask` 類別定義了要處理的任務，包括前處理、實際處理與後處理步驟。

執行程式會產生：

```
10:56:33.922 [pool-1-thread-4] INFO com.iluwatar.halfsynchalfasync.App -- 1
10:56:34.425 [pool-1-thread-2] INFO com.iluwatar.halfsynchalfasync.App -- 125250
10:56:34.925 [pool-1-thread-1] INFO com.iluwatar.halfsynchalfasync.App -- 500500
10:56:35.925 [pool-1-thread-3] INFO com.iluwatar.halfsynchalfasync.App -- 2001000
```

這是 Half-Sync/Half-Async 模式的一個基本範例：任務被放入佇列並以非同步方式處理，同時主執行緒繼續處理其他任務。

## 何時在 Java 中使用 Half-Sync/Half-Async 模式

在以下情境使用 Half-Sync/Half-Async 模式：

* 高效能與有效率的並行處理至關重要，例如在 Java 標準函式庫，以及管理並行連線的網路伺服器中。
* 系統需要有效運用多核心架構，在非同步與同步處理之間平衡任務。
* 需要將非同步任務與同步處理解耦，以簡化設計與實作。

## Half-Sync/Half-Async 模式在 Java 中的實際應用

* Half-Sync/Half-Async 模式被用於各種框架與系統，包括 BSD Unix 網路、Real-Time CORBA，以及 Android 的 AsyncTask 框架。
* Java 標準函式庫在並行工具（例如 java.util.concurrent）中，以執行緒池與執行佇列運用這個模式。
* 處理並行連線的網路伺服器，其中 IO 操作以非同步方式處理，請求的處理則以同步方式進行。

## Half-Sync/Half-Async 模式的優點與取捨

優點：

* 這個模式透過將阻塞操作與非阻塞操作隔離，提升系統的回應速度與吞吐量，使它成為 Java 並行處理中一個有價值的設計模式。
* 透過隔離非同步與同步處理層，簡化程式設計模型。

取捨：

* 增加了管理兩種不同處理模式的複雜度。
* 需要謹慎設計，避免同步與非同步部分之間出現瓶頸。

## 相關的 Java 設計模式

* [Leader/Followers](https://java-design-patterns.com/patterns/leader-followers/)：兩種模式都管理執行緒指派與並行處理，但 Leader/Followers 使用單一執行緒處理所有 I/O 事件，再將工作分派給其他執行緒。
* [Producer/Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：可以與 Half-Sync/Half-Async 結合，管理非同步與同步部分之間的工作佇列。
* [Reactor](https://java-design-patterns.com/patterns/reactor/)：常與 Half-Sync/Half-Async 一起使用，處理傳送給服務處理器的多個服務請求，且不阻塞該處理器。

## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
* [Half-Sync/Half-Async (Douglas C. Schmidt and Charles D. Cranor)](https://www.dre.vanderbilt.edu/~schmidt/PDF/PLoP-95.pdf)
