---
title: "Java 中的 Double Buffer 模式：提升動畫與圖形效能"
shortTitle: Double Buffer
description: "了解 Java 中的 Double Buffer 模式如何最佳化效能並確保應用程式的圖形渲染流暢。探索實作範例與真實世界使用案例。"
category: Behavioral
language: zh-TW
tag:
  - Buffering
  - Game programming
  - Optimization
  - Performance
---

## 別名

* 緩衝區切換（Buffer Switching）
* Ping-Pong Buffer

## Double Buffer 設計模式的意圖

Java 中的 Double Buffer 模式旨在透過使用兩個緩衝區，減少渲染時間並提升圖形或運算應用程式的效能。此模式對流暢的圖形渲染至關重要，常用於遊戲開發與其他即時應用程式。

## Double Buffer 模式的詳細說明與真實世界範例

真實世界範例

> 想像一間忙碌的餐廳廚房，廚師不斷準備餐點，服務生則不斷取走已完成的餐點送給顧客。為了避免混亂與延誤，餐廳使用 double buffer 系統。他們有兩個檯面：一個供廚師放置新準備好的餐點，另一個供服務生取走餐點。當廚師把準備好的餐點填滿一個檯面時，服務生同時清空另一個檯面、取走餐點送餐。一旦服務生清空了他們檯面上的所有餐點，他們就切換到廚師已放置新餐點的檯面，而廚師則開始填滿現在已空出的檯面。這個系統確保工作流程順暢且持續不斷，雙方都不必閒等，最大化效率並最小化停滯時間。

用白話來說

> 它確保正在被渲染的狀態正確無誤，即使該狀態正被逐步修改。它廣泛用於電腦圖形。

Wikipedia 如此說

> 在電腦科學中，多重緩衝（multiple buffering）是使用一個以上的緩衝區來存放一塊資料，讓「讀者」看到的是完整（雖然可能較舊）版本的資料，而不是「寫者」正在建立的部分更新版本。它非常常用於電腦顯示影像。

循序圖

![Double Buffer 循序圖](./etc/double-buffer-sequence-diagram.png)

## Java 中 Double Buffer 模式的程式範例

一個典型的範例，也是每個遊戲引擎都必須處理的，就是渲染。當遊戲繪製使用者看到的世界時，它是一次繪製一個部分——遠方的山脈、起伏的丘陵、樹木，各自依序繪製。如果使用者看著畫面如此逐步繪製，連貫世界的幻象就會被打破。場景必須順暢且快速地更新，顯示一系列完整的影格，每個影格瞬間出現。Double buffering 解決了這個問題。

`Buffer` 介面保證了緩衝區的基本功能。

```java
public interface Buffer {

    void clear(int x, int y);

    void draw(int x, int y);

    void clearAll();

    Pixel[] getPixels();
}
```

`Buffer` 介面的其中一種實作。

```java
public class FrameBuffer implements Buffer {

    public static final int WIDTH = 10;
    public static final int HEIGHT = 8;

    private final Pixel[] pixels = new Pixel[WIDTH * HEIGHT];

    public FrameBuffer() {
        clearAll();
    }

    @Override
    public void clear(int x, int y) {
        pixels[getIndex(x, y)] = Pixel.WHITE;
    }

    @Override
    public void draw(int x, int y) {
        pixels[getIndex(x, y)] = Pixel.BLACK;
    }

    @Override
    public void clearAll() {
        Arrays.fill(pixels, Pixel.WHITE);
    }

    @Override
    public Pixel[] getPixels() {
        return pixels;
    }

    private int getIndex(int x, int y) {
        return x + WIDTH * y;
    }
}
```

我們支援黑白像素。

```java
public enum Pixel {

    WHITE,
    BLACK
}
```

`Scene` 代表遊戲場景，其中目前的緩衝區已經渲染完成。

```java
@Slf4j
public class Scene {

    private final Buffer[] frameBuffers;

    private int current;

    private int next;

    public Scene() {
        frameBuffers = new FrameBuffer[2];
        frameBuffers[0] = new FrameBuffer();
        frameBuffers[1] = new FrameBuffer();
        current = 0;
        next = 1;
    }

    public void draw(List<? extends Pair<Integer, Integer>> coordinateList) {
        LOGGER.info("Start drawing next frame");
        LOGGER.info("Current buffer: " + current + " Next buffer: " + next);
        frameBuffers[next].clearAll();
        coordinateList.forEach(coordinate -> {
            var x = coordinate.getKey();
            var y = coordinate.getValue();
            frameBuffers[next].draw(x, y);
        });
        LOGGER.info("Swap current and next buffer");
        swap();
        LOGGER.info("Finish swapping");
        LOGGER.info("Current buffer: " + current + " Next buffer: " + next);
    }

    public Buffer getBuffer() {
        LOGGER.info("Get current buffer: " + current);
        return frameBuffers[current];
    }

    private void swap() {
        current = current ^ next;
        next = current ^ next;
        current = current ^ next;
    }

}
```

現在，我們可以展示驅動 double buffering 範例的 `App` 類別。

```java
@Slf4j
public class App {

    public static void main(String[] args) {
        final var scene = new Scene();
        var drawPixels1 = List.of(
                new MutablePair<>(1, 1),
                new MutablePair<>(5, 6),
                new MutablePair<>(3, 2)
        );
        scene.draw(drawPixels1);
        var buffer1 = scene.getBuffer();
        printBlackPixelCoordinate(buffer1);

        var drawPixels2 = List.of(
                new MutablePair<>(3, 7),
                new MutablePair<>(6, 1)
        );
        scene.draw(drawPixels2);
        var buffer2 = scene.getBuffer();
        printBlackPixelCoordinate(buffer2);
    }

    private static void printBlackPixelCoordinate(Buffer buffer) {
        StringBuilder log = new StringBuilder("Black Pixels: ");
        var pixels = buffer.getPixels();
        for (var i = 0; i < pixels.length; ++i) {
            if (pixels[i] == Pixel.BLACK) {
                var y = i / FrameBuffer.WIDTH;
                var x = i % FrameBuffer.WIDTH;
                log.append(" (").append(x).append(", ").append(y).append(")");
            }
        }
        LOGGER.info(log.toString());
    }
}
```

主控台輸出：

```text
12:33:02.525 [main] INFO com.iluwatar.doublebuffer.Scene -- Start drawing next frame
12:33:02.529 [main] INFO com.iluwatar.doublebuffer.Scene -- Current buffer: 0 Next buffer: 1
12:33:02.529 [main] INFO com.iluwatar.doublebuffer.Scene -- Swap current and next buffer
12:33:02.529 [main] INFO com.iluwatar.doublebuffer.Scene -- Finish swapping
12:33:02.529 [main] INFO com.iluwatar.doublebuffer.Scene -- Current buffer: 1 Next buffer: 0
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Get current buffer: 1
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.App -- Black Pixels:  (1, 1) (3, 2) (5, 6)
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Start drawing next frame
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Current buffer: 1 Next buffer: 0
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Swap current and next buffer
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Finish swapping
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Current buffer: 0 Next buffer: 1
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.Scene -- Get current buffer: 0
12:33:02.530 [main] INFO com.iluwatar.doublebuffer.App -- Black Pixels:  (6, 1) (3, 7)
```

## 何時在 Java 中使用 Double Buffer 模式

* 即時應用程式：非常適合電玩遊戲、模擬與 GUI 應用程式，這些應用需要頻繁且流暢的顯示更新。
* 高運算量任務：適合需要密集資料準備的應用程式，能進行平行處理與顯示。
* 最小化延遲：有效減少資料或圖形顯示中的延遲或卡頓。

## Java 中 Double Buffer 模式的真實世界應用

* 圖形渲染引擎：廣泛用於 2D 與 3D 渲染引擎，確保動畫與轉場流暢。
* GUI 框架：提升使用者介面的回應速度與流暢度。
* 模擬與建模：確保模擬中的即時更新不會中斷進行中的程序。
* 影片播放軟體：透過在顯示目前影格時預載下一個影格，提供無縫的影片播放。

## Double Buffer 模式的優點與取捨

優點：

* 流暢的使用者體驗：預先渲染影格，提供流暢的動畫與轉場。
* 效能最佳化：允許背景渲染，最佳化整體應用程式效能。
* 最小化閃爍：減少圖形應用程式中的閃爍與視覺瑕疵。

取捨：

* 記憶體負擔：需要額外記憶體存放第二個緩衝區，可能增加記憶體用量。
* 實作複雜度：增加架構複雜度，需要謹慎管理緩衝區。
* 延遲：可能引入些微延遲，因為資料必須在後緩衝區完全渲染後才能顯示。

## 相關的 Java 設計模式

* Triple Buffering：Double Buffer 模式的延伸，使用三個緩衝區進一步最佳化渲染並降低延遲。
* [Producer-Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：Double Buffer 模式可視為 Producer-Consumer 模式的一種變體，其中一個緩衝區被「生產」，另一個被「消費」。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：經常與 Strategy 模式搭配使用，根據執行期條件動態選擇緩衝策略。

## 參考資料與致謝

* [Game Programming Patterns](https://amzn.to/4ayDNkS)
* [Real-Time Design Patterns: Robust Scalable Architecture for Real-Time Systems](https://amzn.to/3xFfNxA)
* [Double Buffer (Game Programming Patterns)](https://gameprogrammingpatterns.com/double-buffer.html)
