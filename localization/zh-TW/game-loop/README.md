---
title: "Java 中的 Game Loop 模式：掌握流暢的遊戲機制"
shortTitle: Game Loop
description: "認識 Game Loop 設計模式、它在 Java 中的實作，以及它如何透過持續更新遊戲狀態、處理輸入與渲染，確保流暢的遊戲體驗。非常適合即時模擬與遊戲。"
category: Behavioral
language: zh-TW
tag:
  - Concurrency
  - Event-driven
  - Game programming
  - Performance
---

## 別名

* Game Cycle
* Main Game Loop

## Game Loop 設計模式的意圖

Game Loop 設計模式透過促進遊戲的持續執行，對於打造流暢且互動的遊戲體驗至關重要。每個迴圈週期都會處理輸入、更新遊戲狀態，並將遊戲狀態渲染到畫面上，確保在所有硬體設定下都有一致的效能。

## 以真實世界範例詳細說明 Game Loop 模式

真實世界範例

> Game Loop 的實際類比可以在遊樂園設施中看到，例如雲霄飛車。如同設施以迴圈方式運作、更新其狀態並確保流暢運行，Game Loop 持續處理輸入並更新遊戲狀態，帶來無縫的遊戲體驗。雲霄飛車以連續迴圈運作，設施的狀態（飛車的位置與速度）在運行期間持續更新。雲霄飛車的控制系統確保車廂沿著軌道流暢移動、調整速度，並即時處理設施的安全系統。就如同 game loop，這個控制系統反覆處理輸入（例如目前的速度與位置）、更新狀態，並觸發輸出（例如調整煞車或加速車廂），以在設施運行的整個期間維持所需的運作。

用白話說

> Game Loop 模式確保遊戲時間在所有不同的硬體設定下，都以相同的速度推進。

Wikipedia 說

> 從程式設計的角度來看，任何遊戲的核心元件就是 game loop。Game loop 讓遊戲無論使用者有無輸入，都能流暢運行。

流程圖

![Game Loop 流程圖](./etc/game-loop-flowchart.png)

## Java 中 Game Loop 模式的程式範例

在我們的 Java 範例中，我們示範一個簡單的 game loop，控制子彈的移動、更新其位置、確保流暢渲染，並回應使用者輸入。Game Loop 是驅動所有遊戲渲染執行緒的主要流程，存在於所有現代遊戲中。它處理輸入處理、內部狀態更新、渲染、AI 與其他流程。從一個簡單的 `Bullet` 類別開始，我們示範遊戲中子彈的移動，為了示範目的，聚焦於它的一維位置。

```java
public class Bullet {

  private float position;

  public Bullet() {
    position = 0.0f;
  }

  public float getPosition() {
    return position;
  }

  public void setPosition(float position) {
    this.position = position;
  }
}
```

`GameController` 負責移動遊戲中的物件，包括上述的子彈。

```java
public class GameController {

  protected final Bullet bullet;

  public GameController() {
    bullet = new Bullet();
  }

  public void moveBullet(float offset) {
    var currentPosition = bullet.getPosition();
    bullet.setPosition(currentPosition + offset);
  }

  public float getBulletPosition() {
    return bullet.getPosition();
  }
}
```

現在我們介紹 game loop。實際上，在這個示範中我們有 3 種不同的 game loop。先來看基礎類別 `GameLoop`。

```java
public enum GameStatus {

  RUNNING, STOPPED
}

public abstract class GameLoop {

  protected final Logger logger = LoggerFactory.getLogger(this.getClass());

  protected volatile GameStatus status;

  protected GameController controller;

  private Thread gameThread;

  public GameLoop() {
    controller = new GameController();
    status = GameStatus.STOPPED;
  }

  public void run() {
    status = GameStatus.RUNNING;
    gameThread = new Thread(this::processGameLoop);
    gameThread.start();
  }

  public void stop() {
    status = GameStatus.STOPPED;
  }

  public boolean isGameRunning() {
    return status == GameStatus.RUNNING;
  }

  protected void processInput() {
    try {
      var lag = new Random().nextInt(200) + 50;
      Thread.sleep(lag);
    } catch (InterruptedException e) {
      logger.error(e.getMessage());
    }
  }

  protected void render() {
    var position = controller.getBulletPosition();
    logger.info("Current bullet position: " + position);
  }

  protected abstract void processGameLoop();
}
```

以下是第一種 game loop 實作，`FrameBasedGameLoop`：

```java
public class FrameBasedGameLoop extends GameLoop {

  @Override
  protected void processGameLoop() {
    while (isGameRunning()) {
      processInput();
      update();
      render();
    }
  }

  protected void update() {
    controller.moveBullet(0.5f);
  }
}
```

以下是第二種 game loop 實作，`FixedStepGameLoop`：

```java
public class FixedStepGameLoop extends GameLoop {

  /**
   * 20 ms per frame = 50 FPS.
   */
  private static final long MS_PER_FRAME = 20;

  @Override
  protected void processGameLoop() {
    var previousTime = System.currentTimeMillis();
    var lag = 0L;
    while (isGameRunning()) {
      var currentTime = System.currentTimeMillis();
      var elapsedTime = currentTime - previousTime;
      previousTime = currentTime;
      lag += elapsedTime;

      processInput();

      while (lag >= MS_PER_FRAME) {
        update();
        lag -= MS_PER_FRAME;
      }

      render();
    }
  }

  protected void update() {
    controller.moveBullet(0.5f * MS_PER_FRAME / 1000);
  }
}
```

以及第三種 game loop 實作，`VariableStepGameLoop`：

```java
public class VariableStepGameLoop extends GameLoop {

  @Override
  protected void processGameLoop() {
    var lastFrameTime = System.currentTimeMillis();
    while (isGameRunning()) {
      processInput();
      var currentFrameTime = System.currentTimeMillis();
      var elapsedTime = currentFrameTime - lastFrameTime;
      update(elapsedTime);
      lastFrameTime = currentFrameTime;
      render();
    }
  }

  protected void update(Long elapsedTime) {
    controller.moveBullet(0.5f * elapsedTime / 1000);
  }

}
```

最後，我們展示所有 game loop 的運作。

```java
public static void main(String[] args) {

    try {
        LOGGER.info("Start frame-based game loop:");
        var frameBasedGameLoop = new FrameBasedGameLoop();
        frameBasedGameLoop.run();
        Thread.sleep(GAME_LOOP_DURATION_TIME);
        frameBasedGameLoop.stop();
        LOGGER.info("Stop frame-based game loop.");

        LOGGER.info("Start variable-step game loop:");
        var variableStepGameLoop = new VariableStepGameLoop();
        variableStepGameLoop.run();
        Thread.sleep(GAME_LOOP_DURATION_TIME);
        variableStepGameLoop.stop();
        LOGGER.info("Stop variable-step game loop.");

        LOGGER.info("Start fixed-step game loop:");
        var fixedStepGameLoop = new FixedStepGameLoop();
        fixedStepGameLoop.run();
        Thread.sleep(GAME_LOOP_DURATION_TIME);
        fixedStepGameLoop.stop();
        LOGGER.info("Stop variable-step game loop.");

    } catch (InterruptedException e) {
        LOGGER.error(e.getMessage());
    }
}
```

程式輸出：

```java
Start frame-based game loop:
Current bullet position: 0.5
Current bullet position: 1.0
Current bullet position: 1.5
Current bullet position: 2.0
Current bullet position: 2.5
Current bullet position: 3.0
Current bullet position: 3.5
Current bullet position: 4.0
Current bullet position: 4.5
Current bullet position: 5.0
Current bullet position: 5.5
Current bullet position: 6.0
Stop frame-based game loop.
Start variable-step game loop:
Current bullet position: 6.5
Current bullet position: 0.038
Current bullet position: 0.084
Current bullet position: 0.145
Current bullet position: 0.1805
Current bullet position: 0.28
Current bullet position: 0.32
Current bullet position: 0.42549998
Current bullet position: 0.52849996
Current bullet position: 0.57799995
Current bullet position: 0.63199997
Current bullet position: 0.672
Current bullet position: 0.778
Current bullet position: 0.848
Current bullet position: 0.8955
Current bullet position: 0.9635
Stop variable-step game loop.
Start fixed-step game loop:
Current bullet position: 0.0
Current bullet position: 1.086
Current bullet position: 0.059999995
Current bullet position: 0.12999998
Current bullet position: 0.24000004
Current bullet position: 0.33999994
Current bullet position: 0.36999992
Current bullet position: 0.43999985
Current bullet position: 0.5399998
Current bullet position: 0.65999967
Current bullet position: 0.68999964
Current bullet position: 0.7299996
Current bullet position: 0.79999954
Current bullet position: 0.89999944
Current bullet position: 0.98999935
Stop variable-step game loop.
```

## 何時在 Java 中使用 Game Loop 模式

Game Loop 模式非常適合即時模擬與遊戲，在這些情境中，持續的狀態更新與流暢的畫面更新率至關重要。

## Game Loop 模式在 Java 中的真實世界應用

* 各種平台上的 2D 與 3D 電玩遊戲。
* 需要穩定畫面更新率來更新邏輯與渲染的即時模擬。

## Game Loop 模式的優點與取捨

優點：

* 確保遊戲流暢且以確定性的方式推進。
* 促進遊戲狀態、使用者輸入與畫面渲染之間的同步。
* 為遊戲開發者提供清楚的結構，來管理遊戲動態與時序。

取捨：

* 如果迴圈管理不當，可能導致效能問題，尤其是在資源密集的更新或渲染中。
* 在不同硬體上管理不同的畫面更新率有其困難。

## 相關 Java 設計模式

* [State](https://java-design-patterns.com/patterns/state/)：常用於 game loop 內，管理遊戲的不同狀態（例如選單、遊玩中、暫停）。其關聯在於管理各狀態專屬的行為，並在 game loop 內流暢地轉換。
* [Observer](https://java-design-patterns.com/patterns/observer/)：在 game loop 中用於事件處理，遊戲實體可以訂閱並回應事件（例如碰撞、得分）。

## 參考資料與致謝

* [Game Programming Patterns](https://amzn.to/3K96fOn)
* [Game Engine Architecture, Third Edition](https://amzn.to/3VgB4av)
* [Real-Time Collision Detection](https://amzn.to/3W9Jj8T)
* [Game Programming Patterns - Game Loop](http://gameprogrammingpatterns.com/game-loop.html)
