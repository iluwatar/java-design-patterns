---
title: "Java 中的 Lockable Object 模式：實作穩健的同步機制"
shortTitle: Lockable Object
description: "認識 Java 中的 Lockable Object 設計模式。探索它的用法、真實世界範例與優點，以及它如何在多執行緒環境中確保執行緒安全與資源管理。"
category: Concurrency
language: zh-TW
tag:
  - Decoupling
  - Encapsulation
  - Security
  - Synchronization
  - Thread management
---

## 又稱為

* Resource Lock（資源鎖）
* Mutual Exclusion Object（互斥物件）

## Lockable Object 設計模式的意圖

Java 中的 Lockable Object 模式旨在控制多執行緒環境中對共享資源的存取，透過提供資源鎖定機制來確保執行緒安全，保證同一時間只有一個執行緒能存取該資源。

## Lockable Object 模式的詳細說明與真實世界範例

真實世界範例

> 想像忙碌辦公室裡的一台共享印表機，作為 Java 中 Lockable Object 設計模式的真實世界類比。這個模式確保同一時間只有一個執行緒能存取資源，從而維持並行控制與同步。多位員工整天都需要列印文件，但印表機一次只能處理一項列印工作。為了管理這件事，現場設有一套鎖定系統——就像程式設計中的可鎖定物件——確保某個人正在列印時，其他人必須排隊等候。這能防止列印工作彼此重疊或互相干擾，確保每份文件都正確列印，並依照送出的順序完成，映照出軟體開發中執行緒同步與資源鎖定的概念。

用白話來說

> Lockable Object 設計模式透過鎖定機制，讓同一時間只有一個執行緒能存取共享資源，從而確保多執行緒環境中對共享資源的安全存取。

Wikipedia 說

> 在電腦科學中，鎖或 mutex（源自 mutual exclusion，互斥）是一種同步原語，能防止狀態同時被多個執行緒修改或存取。鎖強制執行互斥的並行控制政策，並且由於有多種可行的方法，針對不同應用存在多種獨特的實作。

循序圖

![Lockable Object 循序圖](./etc/lockable-object-sequence-diagram.png)

## Java Lockable Object 模式的程式範例

Lockable Object 模式是 Java 中的一種並行控制設計模式，它讓同一時間只有一個執行緒能存取共享資源，確保互斥並防止資料損壞。與其在需要同步的方法上使用 `synchronized` 關鍵字，不如由實作 Lockable 介面的物件來處理請求。

在這個範例中，我們有一個實作 `Lockable` 介面的 `SwordOfAragorn` 物件。多個 `Creature` 物件，分別由 `Elf`、`Orc` 與 `Human` 類別代表，都在嘗試取得這把劍。每個 `Creature` 都被包裝在一個實作 `Runnable` 的 `Feind` 物件中，讓每個生物都能在各自的執行緒中嘗試取得這把劍。

以下是 `Lockable` 介面：

```java
public interface Lockable {
  boolean isLocked();
  Creature getLocker();
  boolean acquire(Creature creature);
  void release(Creature creature);
}
```

`SwordOfAragorn` 類別實作這個介面：

```java
public class SwordOfAragorn implements Lockable {
  // Implementation details...
}
```

`Creature` 類別及其子類別（`Elf`、`Orc`、`Human`）代表可以嘗試取得這把劍的不同生物：

```java
public abstract class Creature {
  // Implementation details...
}

public class Elf extends Creature {
  // Implementation details...
}

public class Orc extends Creature {
  // Implementation details...
}

public class Human extends Creature {
  // Implementation details...
}
```

`Feind` 類別包裝一個 `Creature` 與一個 `Lockable` 物件，並實作 `Runnable`：

```java
public class Feind implements Runnable {
  private final Creature creature;
  private final Lockable target;

  public Feind(@NonNull Creature feind, @NonNull Lockable target) {
    this.creature = feind;
    this.target = target;
  }

  @Override
  public void run() {
    if (!creature.acquire(target)) {
      fightForTheSword(creature, target.getLocker(), target);
    } else {
      LOGGER.info("{} has acquired the sword!", target.getLocker().getName());
    }
  }

  // Additional methods...
}
```

在 `App` 類別中，會建立多個 `Feind` 物件並提交給 `ExecutorService`，每個都在各自的執行緒中執行：

```java
public class App implements Runnable {
  @Override
  public void run() {
    var sword = new SwordOfAragorn();
    List<Creature> creatures = new ArrayList<>();
    // Creation of creatures...
    ExecutorService service = Executors.newFixedThreadPool(totalFiends);
    for (var i = 0; i < totalFiends; i = i + MULTIPLICATION_FACTOR) {
      service.submit(new Feind(creatures.get(i), sword));
      service.submit(new Feind(creatures.get(i + 1), sword));
      service.submit(new Feind(creatures.get(i + 2), sword));
    }
    // Additional code...
  }
}
```

這個範例透過展示多個執行緒如何嘗試取得共享資源的鎖，且同一時間只有一個執行緒能取得該鎖，來說明 Lockable Object 模式。

## 何時使用 Java 中的 Lockable Object 模式

* 當你需要防止多個執行緒同時存取共享資源而造成資料損壞，確保執行緒安全與穩健的共享資源管理時，使用 Java 中的 Lockable Object 模式。
* 適用於執行緒安全至關重要、且必須在各種操作中維持資料完整性的系統。

## Java Lockable Object 模式的真實世界應用

* Java 的 synchronized 關鍵字與 java.util.concurrent.locks 套件中的 Lock 介面，都實作了可鎖定物件來管理同步。

## Lockable Object 模式的優點與取捨

優點：

* 確保資料一致性並防止競態條件。
* 為管理共享資源的存取提供清晰的結構。

取捨：

* 取得與釋放鎖的額外開銷可能導致效能下降。
* 若實作與管理不夠謹慎，可能發生死結。

## 相關的 Java 設計模式

* [Monitor Object](https://java-design-patterns.com/patterns/monitor/)：兩種模式都管理對共享資源的存取；Monitor Object 結合了同步與條件變數的封裝。
* [Read/Write Lock](https://java-design-patterns.com/patterns/reader-writer-lock/)：Lockable Object 針對讀取操作多於寫入操作情境的特化。

## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
