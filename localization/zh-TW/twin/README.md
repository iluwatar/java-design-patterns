---
title: "Java 的 Twin 模式：以同步的雙生類別加倍功能"
shortTitle: Twin
description: "透過範例探索 Java 的 Twin 設計模式。學習如何在不使用多重繼承的情況下實作靈活、低耦合的系統，以提升模組化與系統韌性。非常適合想精進程式寫作實務的軟體開發者。"
category: Structural
language: zh-TW
tag:
  - Decoupling
  - Object composition
  - Performance
  - Resilience
---

## Twin 設計模式的意圖

Java 的 Twin 設計模式提供一種處理多個相關類別的方式，讓它們能一起運作，而不必繼承自一個共同的基礎類別。

## Twin 模式的詳細說明與真實世界範例

真實世界範例

> Twin 設計模式的一個類比真實範例，可以從駕駛者與駕駛模擬器之間的關係看出。想像一位駕駛者（第一個類別）和一台駕駛模擬器（第二個類別），兩者都需要與同一組車輛控制介面互動（轉向、加速、煞車），並接收相同的回饋（速度、引擎狀態）。
>
> 儘管功能相似，駕駛者與模擬器無法共用一個共同的基礎類別，因為它們運作的環境根本不同——一個在現實世界，另一個在虛擬環境中。取而代之的是，它們被「雙生配對（twinned）」，以確保與車輛控制介面及回饋機制的一致互動。這種安排讓模擬器的改進或變更不會影響駕駛者，反之亦然，從而維持系統整體的靈活性與韌性。

用白話來說

> 它提供一種方式，形成兩個緊密耦合的子類別，使它們能像一個具有兩端的雙生類別一樣運作。

Wikipedia 的說法

> Twin 模式是一種軟體設計模式，讓開發者能在不支援多重繼承的語言中模擬多重繼承。它不是建立一個繼承自多個父類別的單一類別，而是建立兩個緊密連結的子類別，各自繼承自其中一個父類別。這兩個子類別彼此互相依賴，成對一起運作以達成所需功能。這種做法避免了多重繼承常伴隨的複雜性與低效率，同時仍能重用來自不同類別的功能。

循序圖

![Twin 模式循序圖](./etc/twin-sequence-diagram.png)

## Java 中 Twin 模式的程式範例

考慮一個遊戲，其中一顆球需要同時作為 `GameItem` 和 `Thread` 運作。我們不從兩者繼承，而是使用 Twin 模式，搭配兩個緊密連結的物件：`BallItem` 和 `BallThread`。

以下是 `GameItem` 類別：

```java
@Slf4j
public abstract class GameItem {
  public void draw() {
    LOGGER.info("draw");
    doDraw();
  }
  public abstract void doDraw();
  public abstract void click();
}
```

`BallItem` 與 `BallThread` 子類別：

```java
@Slf4j
public class BallItem extends GameItem {
  private boolean isSuspended;
  @Setter
  private BallThread twin;

  @Override
  public void doDraw() {
    LOGGER.info("doDraw");
  }

  public void move() {
    LOGGER.info("move");
  }

  @Override
  public void click() {
    isSuspended = !isSuspended;
    if (isSuspended) {
      twin.suspendMe();
    } else {
      twin.resumeMe();
    }
  }
}
```

```java
@Slf4j
public class BallThread extends Thread {
  @Setter
  private BallItem twin;
  private volatile boolean isSuspended;
  private volatile boolean isRunning = true;

  public void run() {
    while (isRunning) {
      if (!isSuspended) {
        twin.draw();
        twin.move();
      }
      try {
        Thread.sleep(250);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }
  }

  public void suspendMe() {
    isSuspended = true;
    LOGGER.info("Begin to suspend BallThread");
  }

  public void resumeMe() {
    isSuspended = false;
    LOGGER.info("Begin to resume BallThread");
  }

  public void stopMe() {
    this.isRunning = false;
    this.isSuspended = true;
  }
}
```

將這些類別一起使用：

```java
public class App {

    public static void main(String[] args) throws Exception {

        var ballItem = new BallItem();
        var ballThread = new BallThread();

        ballItem.setTwin(ballThread);
        ballThread.setTwin(ballItem);

        ballThread.start();

        waiting();

        ballItem.click();

        waiting();

        ballItem.click();

        waiting();

        // exit
        ballThread.stopMe();
    }

    private static void waiting() throws Exception {
        Thread.sleep(750);
    }
}
```

讓我們拆解 `App` 中發生的事。

1. 建立 `BallItem` 與 `BallThread` 的實例。
2. 將 `BallItem` 與 `BallThread` 實例設定為彼此的雙生對象。這表示每個實例都持有對另一個實例的參照。
3. 啟動 `BallThread`。這會開始執行 `BallThread` 類別的 `run` 方法，只要 `BallThread` 未被暫停，它就會持續呼叫 `BallItem`（它的雙生對象）的 `draw` 與 `move` 方法。
4. 程式等待 750 毫秒。這是為了讓 `BallThread` 能執行幾次它的 `run` 方法。
5. 呼叫 `BallItem` 的 `click` 方法。這會切換 `BallItem` 及其雙生對象 `BallThread` 的 `isSuspended` 狀態。如果 `BallThread` 原本在執行，它會被暫停；如果原本被暫停，它會恢復執行。
6. 重複步驟 4 和 5 兩次。這表示 `BallThread` 被暫停並恢復了一次。
7. 最後，呼叫 `BallThread` 的 `stopMe` 方法來停止它的執行。

主控台輸出：

```
14:29:33.778 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:33.780 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:33.780 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
14:29:34.035 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:34.035 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:34.035 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
14:29:34.291 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:34.291 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:34.291 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
14:29:34.533 [main] INFO com.iluwatar.twin.BallThread -- Begin to suspend BallThread
14:29:35.285 [main] INFO com.iluwatar.twin.BallThread -- Begin to resume BallThread
14:29:35.308 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:35.308 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:35.308 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
14:29:35.564 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:35.564 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:35.565 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
14:29:35.817 [Thread-0] INFO com.iluwatar.twin.GameItem -- draw
14:29:35.817 [Thread-0] INFO com.iluwatar.twin.BallItem -- doDraw
14:29:35.817 [Thread-0] INFO com.iluwatar.twin.BallItem -- move
```

這種安排讓 `BallItem` 與 `BallThread` 能在遊戲中作為一個單一、緊密結合的單位一起運作，善用 `GameItem` 與 `Thread` 兩者的能力，而無需多重繼承。

## 何時在 Java 中使用 Twin 模式

* 當你需要將共用功能、但因各種原因（例如使用不同的框架或語言）而無法繼承自共同基礎類別的類別解耦合時使用。
* 在效能至關重要的應用程式中很有用，因為繼承可能會帶來不必要的額外負擔。
* 適用於需要韌性的系統，透過能替換或更新其中一個雙生對象而不影響另一個來達成。

## Twin 模式 Java 教學

* [Twin – A Design Pattern for Modeling Multiple Inheritance (Hanspeter Mössenböck)](http://www.ssw.uni-linz.ac.at/Research/Papers/Moe99/Paper.pdf)

## Twin 模式在 Java 中的真實應用

* 使用不同框架進行渲染與邏輯處理的使用者介面。
* 將舊有程式碼與新實作整合、且直接繼承不可行的系統。

## Twin 模式的優點與取捨

優點：

* 降低類別之間的耦合，促進模組化並讓維護更容易。
* 提升靈活性，並能跨不同框架或語言重用類別。
* 透過避免繼承帶來的額外負擔，提升效能。

取捨：

* 若管理不當，可能導致程式碼重複。
* 管理雙生類別之間互動的複雜度增加。

## 相關的 Java 設計模式

* [Adapter](https://java-design-patterns.com/patterns/adapter/)：兩種模式都處理相容性問題，但 Adapter 著重於轉換介面，而 Twin 處理的是不使用繼承的類別協作。
* [Bridge](https://java-design-patterns.com/patterns/bridge/)：在將抽象與實作解耦合方面相似，但 Twin 特別避免使用繼承。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：管理物件存取，類似 Twin 處理互動的方式，但 Proxy 通常著重於控制與記錄。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
