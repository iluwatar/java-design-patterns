---
title: "Java 中的 Event Queue 模式：高效率地管理並行事件"
shortTitle: Event Queue
description: "了解 Java 中的 Event Queue 設計模式。探索其最佳實務、範例，以及如何在你的 Java 專案中有效地實作它。"
category: Concurrency
language: zh-TW
tag:
  - Asynchronous
  - Decoupling
  - Messaging
  - Event-driven
  - Scalability
---

## 又稱為

* Event Stream（事件串流）
* Message Queue（訊息佇列）

## Event Queue 設計模式的意圖

Event Queue 模式旨在以非同步的方式管理任務，讓應用程式能處理操作，而不阻擋使用者互動或其他程序。這能提升可擴展性與系統效能。

## Event Queue 模式的詳細說明與真實世界範例

真實世界範例

> 現代電子郵件系統是 event-queue 設計模式背後基本流程的一個範例。當電子郵件送出時，寄件者繼續進行日常工作，不需要收件者立即回應。此外，收件者可以自由地在方便時存取與處理郵件。因此，這個流程將寄件者與收件者解耦，讓他們不需要在同一時間與佇列互動。

用白話來說

> 寄件者與收件者之間的緩衝區能提升系統的可維護性與可擴展性。Event queue 通常用於組織與執行程序間通訊（IPC）。

Wikipedia 說

> Message queue（又稱為 event queue）實作了兩個或多個程序／執行緒之間的非同步通訊模式，傳送方與接收方不需要在同一時間與佇列互動。

循序圖

![Event Queue 循序圖](./etc/event-queue-sequence-diagram.png)

## Java Event Queue 模式的程式範例

這個範例示範一個使用 event queue 系統來非同步處理音訊播放的應用程式。

`App` 類別建立 `Audio` 的實例，播放兩個聲音，並等待使用者輸入以結束。它示範了如何使用 event queue 來管理軟體應用程式中的非同步操作。

```java
public class App {

    public static void main(String[] args) throws UnsupportedAudioFileException, IOException,
            InterruptedException {
        var audio = Audio.getInstance();
        audio.playSound(audio.getAudioStream("./etc/Bass-Drum-1.wav"), -10.0f);
        audio.playSound(audio.getAudioStream("./etc/Closed-Hi-Hat-1.wav"), -8.0f);

        LOGGER.info("Press Enter key to stop the program...");
        try (var br = new BufferedReader(new InputStreamReader(System.in))) {
            br.read();
        }
        audio.stopService();
    }
}
```

`Audio` 類別包含 singleton 模式的實作，管理音訊播放請求的佇列，並控制用於非同步處理的執行緒操作。

```java
public class Audio {
    private static final Audio INSTANCE = new Audio();

    private static final int MAX_PENDING = 16;

    private int headIndex;

    private int tailIndex;

    private volatile Thread updateThread = null;

    private final PlayMessage[] pendingAudio = new PlayMessage[MAX_PENDING];

    Audio() {}

    public static Audio getInstance() {
        return INSTANCE;
    }
}
```

這些方法管理用於處理音訊事件的執行緒生命週期。`init` 與 `startThread` 方法確保執行緒被正確初始化並執行。

```java
public synchronized void stopService() throws InterruptedException {
    if(updateThread != null) {
        updateThread.interrupt();
        updateThread.join();
        updateThread = null;
    }
}

public synchronized boolean isServiceRunning() {
    return updateThread != null && updateThread.isAlive();
}

public void init() {
    if(updateThread == null) {
        updateThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                update();
            }
        });
        startThread();
    }
}

private synchronized void startThread() {
    if (!updateThread.isAlive()) {
        updateThread.start();
        headIndex = 0;
        tailIndex = 0;
    }
}
```

`playSound` 方法檢查音訊是否已在佇列中，並更新音量或將新請求排入佇列，示範了 event queue 中非同步任務的管理。

```java
public void playSound(AudioInputStream stream, float volume) {
    init();
    for(var i = headIndex; i != tailIndex; i = (i + 1) % MAX_PENDING) {
        var playMessage = getPendingAudio()[i];
        if(playMessage.getStream() == stream) {
            playMessage.setVolume(Math.max(volume, playMessage.getVolume()));
            return;
        }
    }
    getPendingAudio()[tailIndex] = new PlayMessage(stream, volume);
    tailIndex = (tailIndex + 1) % MAX_PENDING;
}
```

## 何時在 Java 中使用 Event Queue 模式

這個模式適用於任務可以在主要應用程式流程之外非同步處理的情境，例如 GUI 應用程式、伺服器端事件處理，或需要任務排程但不必立即執行的系統。特別是：

* 寄件者不需要收件者的回應。
* 你希望將寄件者與收件者解耦。
* 你想非同步處理事件。
* 你有一項存取受限的資源，而非同步程序是可以接受的存取方式。

## Event Queue 模式在 Java 中的真實世界應用

* 事件驅動架構
* Java 中的 GUI framework（例如 Swing 與 JavaFX）
* 非同步處理請求的伺服器應用程式

## Event Queue 模式的優點與取捨

優點：

* 降低系統耦合。
* 提升應用程式的回應性。
* 透過讓事件處理能分散到多個執行緒或處理器，提升可擴展性。

取捨：

* 管理 event queue 的複雜度。
* 非同步行為可能導致難以追蹤的 bug。
* 維護 event queue 完整性與效能的開銷。
* 由於 event queue 模型將寄件者與收件者的關係解耦，這意味著 event-queue 設計模式不適合寄件者需要回應的情境。例如，這是在線上多人遊戲中的一個突出特徵，因此這種方法需要仔細考量。

## 相關的 Java 設計模式

* [Command](https://java-design-patterns.com/patterns/command/)（用於將請求處理封裝在 command 物件中）
* [Observer](https://java-design-patterns.com/patterns/observer/)（用於訂閱並通知多個 observer 變更）
* [Reactor](https://java-design-patterns.com/patterns/reactor/)（以類似 Event Queue 的非阻塞事件驅動方式處理請求）

## 參考資料與致謝

* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3xzSlC2)
* [Game Programming Patterns](https://amzn.to/3K96fOn)
* [Java Concurrency in Practice](https://amzn.to/3Ji16mX)
* [Pattern-Oriented Software Architecture, Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3U2hlcy)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3xtVtPJ)
* [Event Queue（Game Programming Patterns）](http://gameprogrammingpatterns.com/event-queue.html)
