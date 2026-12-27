---
title: "Java 中的 Promise 模式：簡化非同步任務以提升效能"
shortTitle: Promise
description: "探索 Java 中的 Promise 設計模式，它非常適合有效率地管理非同步操作。透過實用範例與詳細說明，了解它如何提升程式碼的可讀性與可維護性。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Messaging
  - Synchronization
  - Thread management
---

## 別名

* Deferred
* Future

## Promise 設計模式的意圖

Promise 設計模式用於處理非同步操作，它為一個起初未知、但將在未來被解析的結果提供一個佔位物件。

## Promise 模式的詳細說明與真實世界範例

真實世界範例

> 在一個線上披薩訂購系統中，當顧客下訂單時，系統會立即確認訂單並提供一個追蹤編號（即 promise）。披薩的製作與外送流程會在背景非同步進行。顧客可以隨時使用追蹤編號查看訂單狀態。一旦披薩製作完成並送出外送，顧客會收到關於外送狀態的通知（promise 已解析）。如果出現任何問題，例如某種配料缺貨或外送延遲，顧客會收到錯誤通知（promise 被拒絕）。
> 
> 這個類比說明了 Promise 設計模式如何管理非同步任務，將最初的請求與最終結果解耦，並有效率地處理結果與錯誤。

白話說明

> Promise 是正在進行中的非同步操作的佔位物件。

維基百科的說法

> 在電腦科學中，future、promise、delay 與 deferred 指的是在某些並行程式語言中用於同步程式執行的構造。它們描述一個物件，該物件作為一個起初未知的結果的代理，通常是因為其值的計算尚未完成。

序列圖

![Promise 序列圖](./etc/promise-sequence-diagram.png)

## Java 中 Promise 模式的程式範例

Promise 設計模式是一種軟體設計模式，常用於並行程式設計中處理非同步操作。它代表一個在建立 promise 時不一定已知的值的代理。它讓你能將處理器與非同步動作最終的成功值或失敗原因關聯起來。

在所提供的範例中，Promise 被用來非同步下載檔案，並執行行數計算與字元頻率分析等操作，展示了此模式在實際應用中的用途。

```java
@Slf4j
public class App {

  private static final String DEFAULT_URL =
      "https://raw.githubusercontent.com/iluwatar/java-design-patterns/master/promise/README.md";
  private final ExecutorService executor;

  private App() {
    // Create a thread pool with 2 threads
    executor = Executors.newFixedThreadPool(2);
  }

  public static void main(String[] args) {
    var app = new App();
    app.promiseUsage();
  }

  private void promiseUsage() {
    calculateLineCount();
    calculateLowestFrequencyChar();
  }

  private void calculateLowestFrequencyChar() {
    // Create a promise to calculate the lowest frequency character
    lowestFrequencyChar().thenAccept(
        charFrequency -> {
          LOGGER.info("Char with lowest frequency is: {}", charFrequency);
        }
    );
  }

  private void calculateLineCount() {
    // Create a promise to calculate the line count
    countLines().thenAccept(
        count -> {
          LOGGER.info("Line count is: {}", count);
        }
    );
  }

  private Promise<Character> lowestFrequencyChar() {
    // Create a promise to calculate the character frequency and then find the lowest frequency character
    return characterFrequency().thenApply(Utility::lowestFrequencyChar);
  }

  private Promise<Map<Character, Long>> characterFrequency() {
    // Create a promise to download a file and then calculate the character frequency
    return download(DEFAULT_URL).thenApply(Utility::characterFrequency);
  }

  private Promise<Integer> countLines() {
    // Create a promise to download a file and then count the lines
    return download(DEFAULT_URL).thenApply(Utility::countLines);
  }

  private Promise<String> download(String urlString) {
    // Create a promise to download a file
    return new Promise<String>()
        .fulfillInAsync(
            () -> Utility.downloadFile(urlString), executor)
        .onError(
            throwable -> {
              LOGGER.error("An error occurred: ", throwable);
            }
        );
  }
}
```

在這段程式碼中，`Promise` 類別被用來為各種操作建立 promise。`thenApply` 方法用於串連 promise，也就是將一個 promise 的結果用作下一個 promise 的輸入。`thenAccept` 方法用於處理 promise 的結果。`fulfillInAsync` 方法用於非同步履行 promise，而 `onError` 方法用於處理履行 promise 時發生的任何錯誤。

程式輸出：

```
08:19:33.036 [pool-1-thread-2] INFO com.iluwatar.promise.Utility -- Downloading contents from url: https://raw.githubusercontent.com/iluwatar/java-design-patterns/master/promise/README.md
08:19:33.036 [pool-1-thread-1] INFO com.iluwatar.promise.Utility -- Downloading contents from url: https://raw.githubusercontent.com/iluwatar/java-design-patterns/master/promise/README.md
08:19:33.419 [pool-1-thread-2] INFO com.iluwatar.promise.Utility -- File downloaded at: /var/folders/sg/9_st37nn5hq_bfhp8hw2dcrw0000gp/T/promise_pattern12403918065536844551.tmp
08:19:33.419 [pool-1-thread-1] INFO com.iluwatar.promise.Utility -- File downloaded at: /var/folders/sg/9_st37nn5hq_bfhp8hw2dcrw0000gp/T/promise_pattern11215446820862558571.tmp
08:19:33.419 [pool-1-thread-1] INFO com.iluwatar.promise.App -- Line count is: 164
08:19:33.426 [pool-1-thread-2] INFO com.iluwatar.promise.App -- Char with lowest frequency is: ’
```

## 何時在 Java 中使用 Promise 模式

* 當你需要執行非同步任務，並在之後某個時間點處理其結果或錯誤時。
* 在任務可以平行執行，且需要在完成後處理其結果的情境中。
* 適合用來提升非同步程式碼的可讀性與可維護性。

## Promise 模式 Java 教學

* [Functional-Style Callbacks Using Java 8's CompletableFuture (InfoQ)](https://www.infoq.com/articles/Functional-Style-Callbacks-Using-CompletableFuture)
* [Guide To CompletableFuture (Baeldung)](https://www.baeldung.com/java-completablefuture)
* [You are missing the point to Promises (Domenic Denicola)](https://gist.github.com/domenic/3889970)

## Promise 模式在 Java 中的真實世界應用

* Java 的 CompletableFuture 與 Future 類別。
* JavaScript 的 Promise 物件，用於管理非同步操作。
* 許多非同步框架與函式庫，例如 RxJava 與 Vert.x。
* [Guava ListenableFuture](https://github.com/google/guava/wiki/ListenableFutureExplained)

## Promise 模式的優點與取捨

優點：

* 提升可讀性：簡化複雜的非同步程式碼，使其更容易理解與維護。
* 解耦：將啟動非同步操作的程式碼與處理結果的程式碼解耦。
* 錯誤處理：提供統一的方式來處理非同步操作的結果與錯誤。

取捨：

* 複雜度：如果過度使用或誤用，可能會增加程式碼庫的複雜度。
* 除錯：由於執行流程非線性，非同步程式碼可能比同步程式碼更難除錯。

## 相關的 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：Promise 可與 Observer 模式結合使用，在非同步操作完成時通知訂閱者。
* [Callback](https://java-design-patterns.com/patterns/callback/)：Promise 通常取代回呼機制，提供更結構化、更易讀的方式來處理非同步結果。
* [Async Method Invocation](https://java-design-patterns.com/patterns/async-method-invocation/)：Promise 常用於處理非同步方法呼叫的結果，讓執行與結果處理都能以非阻塞方式進行。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java 8 in Action: Lambdas, Streams, and functional-style programming](https://amzn.to/3QCmGXs)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Modern Java in Action: Lambdas, streams, functional and reactive programming](https://amzn.to/3VhwetF)
