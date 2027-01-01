---
title: "Java 中的 Subclass Sandbox 模式：以沙盒技巧提升程式碼重用性"
shortTitle: Subclass Sandbox
description: "探索 Java 中的 Subclass Sandbox 設計模式，它非常適合在物件導向程式設計中靈活自訂行為。特別適用於遊戲開發與擴充類別行為。"
category: Behavioral
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Decoupling
  - Extensibility
  - Game programming
  - Polymorphism
---

## 別名

* Hook Method

## Subclass Sandbox 設計模式的意圖

Java 中的 Subclass Sandbox 設計模式允許子類別透過提供某些方法的特定實作來改變類別的核心行為，同時保持整體結構不變。

## Subclass Sandbox 模式的詳細說明與實際範例

實際範例

> 想像一堂烹飪課，講師提供一套標準的食譜結構，包括「準備食材」、「烹調」和「上菜」等步驟。每位學員都遵循這個結構，但可以自訂特定步驟，做出自己獨特的菜餚。例如，一位學員可能選擇做沙拉，另一位可能做快炒，兩者都遵循相同的整體食譜格式。這樣一來，講師能確保所有菜餚都依照一致的流程製作，同時學員也有彈性去個人化食譜的關鍵部分。這正呼應了 Subclass Sandbox 模式：核心結構由超類別定義，特定行為則在子類別中自訂。

簡單來說

> Subclass Sandbox 模式允許子類別在超類別提供的預先定義演算法結構中，自訂特定行為。

[gameprogrammingpatterns.com](https://gameprogrammingpatterns.com/) 說

> 一個基底類別定義了一個抽象的沙盒方法，以及數個提供的操作。把它們標記為 protected，能清楚表明它們是供衍生類別使用的。每個衍生的沙盒子類別都使用這些提供的操作來實作沙盒方法。

流程圖

![Subclass Sandbox 流程圖](./etc/subclass-sandbox-flowchart.png)

## Java 中 Subclass Sandbox 模式的程式範例

使用 Subclass Sandbox 模式，開發者能在 Java 應用程式中建立不同的功能，提升遊戲開發與軟體設計的品質。

假設你想在遊戲中建立各種超能力，每種超能力都需要伴隨音效移動並產生粒子。你應該建立許多具有相似方法的類別，還是讓它們衍生自一個基底類別？Subclass Sandbox 模式讓你能透過讓這些類別衍生自共同的基底類別，高效地處理這件事。

我們從基底類別 `Superpower` 開始。它包含一個抽象的沙盒方法 `active`，以及一些提供的操作。

```java
public abstract class Superpower {

  protected Logger logger;

  protected abstract void activate();

  protected void move(double x, double y, double z) {
    logger.info("Move to ( " + x + ", " + y + ", " + z + " )");
  }

  protected void playSound(String soundName, int volume) {
    logger.info("Play " + soundName + " with volume " + volume);
  }

  protected void spawnParticles(String particleType, int count) {
    logger.info("Spawn " + count + " particle with type " + particleType);
  }
}
```

接著，我們可以建立衍生的沙盒子類別，使用提供的操作來實作沙盒方法。以下是第一種超能力：

```java
public class SkyLaunch extends Superpower {

  public SkyLaunch() {
    super();
    logger = LoggerFactory.getLogger(SkyLaunch.class);
  }

  @Override
  protected void activate() {
    move(0, 0, 20);
    playSound("SKYLAUNCH_SOUND", 1);
    spawnParticles("SKYLAUNCH_PARTICLE", 100);
  }
}
```

以下是第二種超能力。

```java
public class GroundDive extends Superpower {

  public GroundDive() {
    super();
    logger = LoggerFactory.getLogger(GroundDive.class);
  }

  @Override
  protected void activate() {
    move(0, 0, -20);
    playSound("GROUNDDIVE_SOUND", 5);
    spawnParticles("GROUNDDIVE_PARTICLE", 20);
  }
}
```

最後，以下是超能力啟動的樣子。

```java
public static void main(String[] args) {
    LOGGER.info("Use superpower: sky launch");
    var skyLaunch = new SkyLaunch();
    skyLaunch.activate();
    LOGGER.info("Use superpower: ground dive");
    var groundDive = new GroundDive();
    groundDive.activate();
}
```

程式輸出：

```
13:10:23.177 [main] INFO com.iluwatar.subclasssandbox.App -- Use superpower: sky launch
13:10:23.179 [main] INFO com.iluwatar.subclasssandbox.SkyLaunch -- Move to ( 0.0, 0.0, 20.0 )
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.SkyLaunch -- Play SKYLAUNCH_SOUND with volume 1
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.SkyLaunch -- Spawn 100 particle with type SKYLAUNCH_PARTICLE
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.App -- Use superpower: ground dive
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.GroundDive -- Move to ( 0.0, 0.0, -20.0 )
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.GroundDive -- Play GROUNDDIVE_SOUND with volume 5
13:10:23.180 [main] INFO com.iluwatar.subclasssandbox.GroundDive -- Spawn 20 particle with type GROUNDDIVE_PARTICLE
```

## 何時在 Java 中使用 Subclass Sandbox 模式

* 當你想建立一個框架，讓使用者能透過擴充類別來定義自己的行為時使用。
* 適用於你需要強制執行特定演算法結構，同時允許某些步驟被覆寫的情境。

## Java 中 Subclass Sandbox 模式的實際應用

* GUI 框架中的 Template Method 模式，框架提供結構，子類別實作細節。
* 遊戲開發，其中核心遊戲迴圈已定義，但特定行為透過子類別化來提供。
* 像 `AbstractList` 這樣的 Java 函式庫，其中核心方法已定義，某些行為可透過擴充類別來自訂。

## Subclass Sandbox 模式的好處與取捨

好處：

Java 中的 Subclass Sandbox 模式

* 透過允許在超類別中共用程式碼，鼓勵程式碼重用。
* 透過子類別化，簡化新行為的新增。
* 透過把演算法的結構與特定實作分開，提升程式碼的可讀性與可維護性。

取捨：

* 可能導致子類別數量龐大。
* 需要仔細設計，確保基底類別對各種擴充都夠靈活。
* 由於多層繼承，增加了理解程式流程的複雜度。

## 相關的 Java 設計模式

* [Strategy](https://java-design-patterns.com/patterns/strategy/)：兩者都涉及可互換的行為，但 Strategy 模式使用組合（composition）而非繼承。
* [Template Method](https://java-design-patterns.com/patterns/template-method/)：類似地強制執行一個結構，其中某些步驟可由子類別覆寫。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Game Programming Patterns](https://amzn.to/3K96fOn)
* [Subclass Sandbox (Game Programming Patterns)](https://gameprogrammingpatterns.com/subclass-sandbox.html)
