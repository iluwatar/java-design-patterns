---
title: "Java 中的物件池模式：以可重複使用的物件管理提升效能"
shortTitle: Object Pool
description: "了解物件池（Object Pool）設計模式如何透過有效重複使用昂貴的物件來提升效能。探索 Java 中的範例、優點與最佳實務。"
category: Creational
language: zh-TW
tag:
  - Game programming
  - Instantiation
  - Memory management
  - Performance
  - Resource management
  - Scalability
---

## 又稱為

* Resource Pool

## 物件池設計模式的意圖

Java 中的物件池設計模式管理一池可重複使用的物件，透過回收物件、而非反覆建立與銷毀它們，來最佳化記憶體管理與應用程式效能。

## 物件池模式的詳細說明與真實世界範例

真實世界範例

> 想像一間圖書館，只有數量有限的自習室，卻經常供不應求。圖書館不是讓每位學生在需要時自己蓋一間自習室，而是管理一池可用的自習室。當學生需要自習室時，就從池中借出一間。用完後，再把自習室歸還到池中供其他人使用。這確保自習室能被有效利用，不必每次都蓋新的房間，從而節省時間與資源，就像物件池模式在軟體中管理昂貴物件的重複使用一樣。   

白話說明

> 物件池管理一組實例，而不是依需求建立與銷毀它們。 

維基百科如此說

> 物件池模式是一種軟體建立型設計模式，它使用一組已初始化、隨時可用的物件——也就是一個「池」——而不是依需求配置與銷毀它們。

循序圖

![物件池循序圖](./etc/object-pool-sequence-diagram.png)

## Java 物件池模式的程式範例

在我們的戰爭遊戲中，我們需要使用猛獁象（oliphaunts），這種巨大而神話般的野獸，但問題是牠們的建立成本極高。解決方案是建立一個牠們的池，追蹤哪些正在使用中，並且不銷毀牠們，而是重複使用這些實例。

這是基本的 `Oliphaunt` 類別。這些巨獸的建立成本非常高。

```java
public class Oliphaunt {

    private static final AtomicInteger counter = new AtomicInteger(0);

    @Getter
    private final int id;

    public Oliphaunt() {
        id = counter.incrementAndGet();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            LOGGER.error("Error occurred: ", e);
        }
    }

    @Override
    public String toString() {
        return String.format("Oliphaunt id=%d", id);
    }
}
```

接著，我們介紹 `ObjectPool`，更具體地說是 `OliphauntPool`。

```java
public abstract class ObjectPool<T> {

  private final Set<T> available = new HashSet<>();
  private final Set<T> inUse = new HashSet<>();

  protected abstract T create();

  public synchronized T checkOut() {
    if (available.isEmpty()) {
      available.add(create());
    }
    var instance = available.iterator().next();
    available.remove(instance);
    inUse.add(instance);
    return instance;
  }

  public synchronized void checkIn(T instance) {
    inUse.remove(instance);
    available.add(instance);
  }

  @Override
  public synchronized String toString() {
    return String.format("Pool available=%d inUse=%d", available.size(), inUse.size());
  }
}

public class OliphauntPool extends ObjectPool<Oliphaunt> {

  @Override
  protected Oliphaunt create() {
    return new Oliphaunt();
  }
}
```

最後，這是我們如何利用這個池。

```java
public static void main(String[] args) {
    var pool = new OliphauntPool();
    LOGGER.info(pool.toString());
    var oliphaunt1 = pool.checkOut();
    String checkedOut = "Checked out {}";

    LOGGER.info(checkedOut, oliphaunt1);
    LOGGER.info(pool.toString());
    var oliphaunt2 = pool.checkOut();
    LOGGER.info(checkedOut, oliphaunt2);
    var oliphaunt3 = pool.checkOut();
    LOGGER.info(checkedOut, oliphaunt3);
    LOGGER.info(pool.toString());
    LOGGER.info("Checking in {}", oliphaunt1);
    pool.checkIn(oliphaunt1);
    LOGGER.info("Checking in {}", oliphaunt2);
    pool.checkIn(oliphaunt2);
    LOGGER.info(pool.toString());
    var oliphaunt4 = pool.checkOut();
    LOGGER.info(checkedOut, oliphaunt4);
    var oliphaunt5 = pool.checkOut();
    LOGGER.info(checkedOut, oliphaunt5);
    LOGGER.info(pool.toString());
}
```

程式輸出：

```
21:21:55.126 [main] INFO com.iluwatar.object.pool.App -- Pool available=0 inUse=0
21:21:56.130 [main] INFO com.iluwatar.object.pool.App -- Checked out Oliphaunt id=1
21:21:56.132 [main] INFO com.iluwatar.object.pool.App -- Pool available=0 inUse=1
21:21:57.137 [main] INFO com.iluwatar.object.pool.App -- Checked out Oliphaunt id=2
21:21:58.143 [main] INFO com.iluwatar.object.pool.App -- Checked out Oliphaunt id=3
21:21:58.145 [main] INFO com.iluwatar.object.pool.App -- Pool available=0 inUse=3
21:21:58.145 [main] INFO com.iluwatar.object.pool.App -- Checking in Oliphaunt id=1
21:21:58.145 [main] INFO com.iluwatar.object.pool.App -- Checking in Oliphaunt id=2
21:21:58.146 [main] INFO com.iluwatar.object.pool.App -- Pool available=2 inUse=1
21:21:58.146 [main] INFO com.iluwatar.object.pool.App -- Checked out Oliphaunt id=2
21:21:58.146 [main] INFO com.iluwatar.object.pool.App -- Checked out Oliphaunt id=1
21:21:58.146 [main] INFO com.iluwatar.object.pool.App -- Pool available=0 inUse=3
```

## 何時在 Java 中使用物件池模式

在以下情況使用物件池模式

* 你需要頻繁建立與銷毀物件，導致高昂的資源配置與釋放成本。
* 物件的建立與維護成本很高（例如資料庫連線、執行緒池）。
* 需要控制固定數量的物件，例如連線池。
* 物件重複使用能顯著提升系統效能與資源管理。

## Java 物件母體模式的真實世界應用

* Java 應用程式中的資料庫連線池。
* Java 並行程式設計中的執行緒池。
* 網路應用程式中的 socket 連線池。
* 遊戲開發中針對頻繁建立與銷毀的遊戲物件的物件池。

## 物件池模式的優點與取捨

優點：

* 效能提升：減少物件建立與垃圾回收的負擔。
* 資源管理：控制實例數量，減少資源爭用並限制資源使用。
* 可擴展性：透過重複使用固定數量的物件，讓應用程式能處理更多請求。

取捨：

* 複雜度：為程式碼庫增加複雜度，需要仔細管理池。
* 執行緒安全：需要仔細處理對池的並行存取，可能引入同步問題。
* 初始化成本：池的初始建立可能耗費大量資源。

## 相關的 Java 設計模式

* [Singleton](https://java-design-patterns.com/patterns/singleton/)：確保只使用單一池實例，提供全域存取點。
* [Flyweight](https://java-design-patterns.com/patterns/flyweight/)：共享細粒度物件以減少記憶體使用，透過有效管理物件狀態來補充物件池。
* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：常用於在池中建立物件，抽象化實例化過程。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
