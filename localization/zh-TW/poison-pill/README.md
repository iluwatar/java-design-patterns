---
title: "Java 中的 Poison Pill 模式：優雅地終止多執行緒程序"
shortTitle: Poison Pill
description: "探索 Java 中的 Poison Pill 設計模式，它用於優雅地關閉多執行緒應用程式。了解其意圖、適用性，並查看真實世界範例。非常適合想提升並行與訊息系統的開發人員。"
category: Concurrency
language: zh-TW
tag:
  - Decoupling
  - Fault tolerance
  - Messaging
  - Thread management
---

## 別名

* Shutdown Signal

## Poison Pill 設計模式的意圖

Poison Pill 設計模式用於優雅地關閉服務或生產者—消費者系統，方法是向訊息佇列送出一個特殊訊息（即「poison pill」），表示不會再送出更多訊息，讓消費者得以終止。

## Poison Pill 模式的詳細說明與真實世界範例

真實世界範例

> Poison Pill 設計模式的一個真實世界類比，是零售商店使用「已打烊」標誌。當商店準備結束一天的營業時，經理會在門上放上「已打烊」標誌。這個標誌對任何新顧客來說是一個訊號，表示不會再接待更多顧客，但它不會立即趕走已經在店內的顧客。店員接著會服務剩下的顧客，讓他們完成購買，然後才鎖門並關燈。同樣地，在 Poison Pill 模式中，一個特殊的「poison pill」訊息會通知消費者停止接受新任務，同時讓他們完成目前任務的處理，然後再優雅地關閉。

白話來說

> Poison Pill 是一種已知的訊息結構，用來結束訊息交換。

序列圖

![Poison Pill 序列圖](./etc/poison-pill-sequence-diagram.png)

## Java 中 Poison Pill 模式的程式範例

在這個 Java 範例中，Poison Pill 在訊息佇列中作為關閉訊號，展示了有效的執行緒管理與消費者溝通。

我們先定義訊息結構。有介面 `Message` 與實作 `SimpleMessage`。

```java
public interface Message {
    
  // Other properties and methods...

  enum Headers {
    DATE, SENDER
  }

  void addHeader(Headers header, String value);

  String getHeader(Headers header);

  Map<Headers, String> getHeaders();

  void setBody(String body);

  String getBody();
}

public class SimpleMessage implements Message {

  private final Map<Headers, String> headers = new HashMap<>();
  private String body;

  @Override
  public void addHeader(Headers header, String value) {
    headers.put(header, value);
  }

  @Override
  public String getHeader(Headers header) {
    return headers.get(header);
  }

  @Override
  public Map<Headers, String> getHeaders() {
    return Collections.unmodifiableMap(headers);
  }

  @Override
  public void setBody(String body) {
    this.body = body;
  }

  @Override
  public String getBody() {
    return body;
  }
}
```

為了傳遞訊息，我們使用訊息佇列。在這裡我們定義與訊息佇列相關的類型：`MqPublishPoint`、`MqSubscribePoint` 與 `MessageQueue`。`SimpleMessageQueue` 實作了所有這些介面。

```java
public interface MqPublishPoint {
  void put(Message msg) throws InterruptedException;
}

public interface MqSubscribePoint {
  Message take() throws InterruptedException;
}

public interface MessageQueue extends MqPublishPoint, MqSubscribePoint {}

public class SimpleMessageQueue implements MessageQueue {

  private final BlockingQueue<Message> queue;

  public SimpleMessageQueue(int bound) {
    queue = new ArrayBlockingQueue<>(bound);
  }

  @Override
  public void put(Message msg) throws InterruptedException {
    queue.put(msg);
  }

  @Override
  public Message take() throws InterruptedException {
    return queue.take();
  }
}
```

接下來，我們需要訊息 `Producer` 與 `Consumer`。它們在內部使用上面定義的訊息佇列。重要的是要注意，當 `Producer` 停止時，它會送出 poison pill，通知 `Consumer` 訊息傳遞已經結束。

```java
public class Producer {

  // Other properties and methods...

  public void send(String body) {
    if (isStopped) {
      throw new IllegalStateException(String.format(
          "Producer %s was stopped and fail to deliver requested message [%s].", body, name));
    }
    var msg = new SimpleMessage();
    msg.addHeader(Headers.DATE, new Date().toString());
    msg.addHeader(Headers.SENDER, name);
    msg.setBody(body);

    try {
      queue.put(msg);
    } catch (InterruptedException e) {
      // allow thread to exit
      LOGGER.error("Exception caught.", e);
    }
  }

  public void stop() {
    isStopped = true;
    try {
      queue.put(Message.POISON_PILL);
    } catch (InterruptedException e) {
      // allow thread to exit
      LOGGER.error("Exception caught.", e);
    }
  }
}

public class Consumer {

  // Other properties and methods...

  public void consume() {
    while (true) {
      try {
        var msg = queue.take();
        if (Message.POISON_PILL.equals(msg)) {
          LOGGER.info("Consumer {} receive request to terminate.", name);
          break;
        }
        var sender = msg.getHeader(Headers.SENDER);
        var body = msg.getBody();
        LOGGER.info("Message [{}] from [{}] received by [{}]", body, sender, name);
      } catch (InterruptedException e) {
        // allow thread to exit
        LOGGER.error("Exception caught.", e);
        return;
      }
    }
  }
}
```

最後，我們準備好呈現整個範例的實際運作。

```java
  public static void main(String[] args) {
    var queue = new SimpleMessageQueue(10000);

    final var producer = new Producer("PRODUCER_1", queue);
    final var consumer = new Consumer("CONSUMER_1", queue);

    new Thread(consumer::consume).start();

    new Thread(() -> {
        producer.send("hand shake");
        producer.send("some very important information");
        producer.send("bye!");
        producer.stop();
    }).start();
}
```

程式輸出：

```
07:43:01.518 [Thread-0] INFO com.iluwatar.poison.pill.Consumer -- Message [hand shake] from [PRODUCER_1] received by [CONSUMER_1]
07:43:01.520 [Thread-0] INFO com.iluwatar.poison.pill.Consumer -- Message [some very important information] from [PRODUCER_1] received by [CONSUMER_1]
07:43:01.520 [Thread-0] INFO com.iluwatar.poison.pill.Consumer -- Message [bye!] from [PRODUCER_1] received by [CONSUMER_1]
07:43:01.520 [Thread-0] INFO com.iluwatar.poison.pill.Consumer -- Consumer CONSUMER_1 receive request to terminate.
```

## 何時在 Java 中使用 Poison Pill 模式

在以下情況使用 Poison Pill 慣用法：

* 系統在多執行緒環境中需要強健的容錯能力與無縫的消費者關閉。
* 在生產者—消費者情境中，消費者需要被告知訊息處理已經結束。
* 確保消費者能在關閉前完成處理剩餘的訊息。

## Java 中 Poison Pill 模式的真實世界應用

* Java ExecutorService 使用特殊任務來通知關閉。
* 訊息系統中，特定訊息表示佇列處理結束。
* [Akka framework](https://doc.akka.io/japi/akka/2.5/akka/actor/typed/internal/PoisonPill.html)

## Poison Pill 模式的優點與取捨

優點：

* 簡化消費者的關閉流程。
* 確保所有待處理任務在終止前都已完成。
* 將關閉邏輯與主要處理邏輯解耦。

取捨：

* 消費者需要檢查 poison pill，增加了一些額外負擔。
* 如果管理不當，可能導致消費者無法辨識 poison pill，造成無限期阻塞。

## 相關的 Java 設計模式

* [Producer-Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：與 Poison Pill 模式協同運作，處理消費者的溝通與關閉。
* Message Queue：經常使用 poison pill 來通知佇列中的訊息處理結束。
* [Observer](https://java-design-patterns.com/patterns/observer/)：可用來通知訂閱者關閉事件。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Effective Java](https://amzn.to/4cGk2Jz)
