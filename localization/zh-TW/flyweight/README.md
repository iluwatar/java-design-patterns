---
title: "Java 享元模式：以共享物件實例最大化記憶體效率"
shortTitle: 享元
description: "了解享元設計模式如何透過在相似物件之間共享資料，優化 Java 應用程式的記憶體使用。透過實際範例與詳細說明提升效能並減少記憶體占用。"
category: Structural
language: zh-TW
tag:
  - Gang of Four
  - Memory management
  - Object composition
  - Optimization
  - Performance
---

## 享元設計模式的目的

Java 中的享元設計模式對於優化記憶體使用與提升應用程式效能至關重要。透過盡量減少建立的物件數量，它大幅降低記憶體占用。享元模式的主要目標是在相似物件之間盡可能共享資料，從而提升效率與效能。

## 享元模式的詳細說明與真實世界範例

真實世界範例

> Java 中享元模式的真實應用可見於 Microsoft Word 或 Google Docs 等文字編輯器。這些應用程式使用享元共享字元物件來有效管理記憶體，大幅降低記憶體占用。在這類應用程式中，文件中的每個字元都可能是一個獨立物件，就記憶體使用而言非常沒有效率。相反地，享元模式可以用來共享字元物件。例如，字母 'A' 的所有實例可以共享單一 'A' 物件及其內在狀態（例如字元的形狀）。外在狀態，例如位置、字型與顏色，可以分開儲存並依需要套用。這樣，應用程式透過重用既有物件來處理多次出現的字元，有效管理記憶體。

簡單來說

> 它透過與相似物件盡可能共享，來盡量減少記憶體使用或運算成本。

維基百科指出

> 在電腦程式設計中，享元是一種軟體設計模式。享元是一個透過與其他相似物件盡可能共享資料來盡量減少記憶體使用的物件；當簡單的重複表示會使用不可接受的記憶體量時，它是一種大量使用物件的方法。

循序圖

![享元循序圖](./etc/flyweight-sequence-diagram.png)

## Java 享元模式的程式範例

煉金術士的商店貨架上擺滿魔法藥水。許多藥水相同，因此不需要為每一瓶建立新物件。相反地，一個物件實例可以代表多個貨架物品，使記憶體占用保持很小。

首先，我們有不同的 `Potion` 類型：

```java
public interface Potion {
  void drink();
}
```

```java
@Slf4j
public class HealingPotion implements Potion {
  @Override
  public void drink() {
    LOGGER.info("You feel healed. (Potion={})", System.identityHashCode(this));
  }
}
```

```java
@Slf4j
public class HolyWaterPotion implements Potion {
  @Override
  public void drink() {
    LOGGER.info("You feel blessed. (Potion={})", System.identityHashCode(this));
  }
}
```

```java
@Slf4j
public class InvisibilityPotion implements Potion {
  @Override
  public void drink() {
    LOGGER.info("You become invisible. (Potion={})", System.identityHashCode(this));
  }
}
```

接著是真正的享元類別 `PotionFactory`，它是建立藥水的工廠。

```java
public class PotionFactory {

  private final Map<PotionType, Potion> potions;

  public PotionFactory() {
    potions = new EnumMap<>(PotionType.class);
  }

  Potion createPotion(PotionType type) {
    var potion = potions.get(type);
    if (potion == null) {
      switch (type) {
        case HEALING -> potion = new HealingPotion();
        case HOLY_WATER -> potion = new HolyWaterPotion();
        case INVISIBILITY -> potion = new InvisibilityPotion();
        default -> {
        }
      }
      potions.put(type, potion);
    }
    return potion;
  }
}
```

`AlchemistShop` 包含兩層魔法藥水貨架。藥水是使用上述 `PotionFactory` 建立的。

```java
@Slf4j
public class AlchemistShop {

  private final List<Potion> topShelf;
  private final List<Potion> bottomShelf;

  public AlchemistShop() {
    var factory = new PotionFactory();
    topShelf = List.of(
        factory.createPotion(PotionType.INVISIBILITY),
        factory.createPotion(PotionType.INVISIBILITY),
        factory.createPotion(PotionType.STRENGTH),
        factory.createPotion(PotionType.HEALING),
        factory.createPotion(PotionType.INVISIBILITY),
        factory.createPotion(PotionType.STRENGTH),
        factory.createPotion(PotionType.HEALING),
        factory.createPotion(PotionType.HEALING)
    );
    bottomShelf = List.of(
        factory.createPotion(PotionType.POISON),
        factory.createPotion(PotionType.POISON),
        factory.createPotion(PotionType.POISON),
        factory.createPotion(PotionType.HOLY_WATER),
        factory.createPotion(PotionType.HOLY_WATER)
    );
  }

  public final List<Potion> getTopShelf() {
    return List.copyOf(this.topShelf);
  }

  public final List<Potion> getBottomShelf() {
    return List.copyOf(this.bottomShelf);
  }

  public void drinkPotions() {
    LOGGER.info("Drinking top shelf potions\n");
    topShelf.forEach(Potion::drink);
    LOGGER.info("Drinking bottom shelf potions\n");
    bottomShelf.forEach(Potion::drink);
  }
}
```

在我們的情境中，一位勇敢的訪客走進煉金術士商店，喝下所有藥水。

```java
public static void main(String[] args) {
    // 建立擺有藥水的煉金術士商店
    var alchemistShop = new AlchemistShop();
    // 一位勇敢的訪客走進煉金術士商店並喝下所有藥水
    alchemistShop.drinkPotions();
}
```

程式輸出：

```
09:02:52.731 [main] INFO com.iluwatar.flyweight.AlchemistShop -- Drinking top shelf potions
09:02:52.733 [main] INFO com.iluwatar.flyweight.InvisibilityPotion -- You become invisible. (Potion=1395089624)
09:02:52.733 [main] INFO com.iluwatar.flyweight.InvisibilityPotion -- You become invisible. (Potion=1395089624)
09:02:52.733 [main] INFO com.iluwatar.flyweight.StrengthPotion -- You feel strong. (Potion=1450821318)
09:02:52.733 [main] INFO com.iluwatar.flyweight.HealingPotion -- You feel healed. (Potion=668849042)
09:02:52.733 [main] INFO com.iluwatar.flyweight.InvisibilityPotion -- You become invisible. (Potion=1395089624)
09:02:52.733 [main] INFO com.iluwatar.flyweight.StrengthPotion -- You feel strong. (Potion=1450821318)
09:02:52.733 [main] INFO com.iluwatar.flyweight.HealingPotion -- You feel healed. (Potion=668849042)
09:02:52.733 [main] INFO com.iluwatar.flyweight.HealingPotion -- You feel healed. (Potion=668849042)
09:02:52.733 [main] INFO com.iluwatar.flyweight.AlchemistShop -- Drinking bottom shelf potions
09:02:52.734 [main] INFO com.iluwatar.flyweight.PoisonPotion -- Urgh! This is poisonous. (Potion=2096057945)
09:02:52.734 [main] INFO com.iluwatar.flyweight.PoisonPotion -- Urgh! This is poisonous. (Potion=2096057945)
09:02:52.734 [main] INFO com.iluwatar.flyweight.PoisonPotion -- Urgh! This is poisonous. (Potion=2096057945)
09:02:52.734 [main] INFO com.iluwatar.flyweight.HolyWaterPotion -- You feel blessed. (Potion=1689843956)
09:02:52.734 [main] INFO com.iluwatar.flyweight.HolyWaterPotion -- You feel blessed. (Potion=1689843956)
```

## 何時在 Java 中使用享元模式

享元模式的效果很大程度取決於使用方式與場景。當以下條件全部成立時，套用享元模式：

* 享元模式在大量使用物件的 Java 應用程式中特別有效。
* 當儲存成本因物件數量而很高時，享元透過共享內在資料並分開管理外在狀態來幫忙。
* 大部分物件狀態可以改為外在狀態。
* 移除外在狀態後，許多組物件可以由相對少數的共享物件取代。
* 應用程式不依賴物件身分。由於享元物件可能被共享，概念上不同的物件在身分測試時會回傳 true。

## 享元模式的實際應用

* [java.lang.Integer#valueOf(int)](http://docs.oracle.com/javase/8/docs/api/java/lang/Integer.html#valueOf%28int%29)，Byte、Character 與其他包裝類型也是如此。
* Java 的 String 類別利用享元模式有效管理字串字面值。
* GUI 應用程式常使用享元共享字型或圖形元件等物件，從而節省記憶體並提升效能。

## 享元模式的優點與取捨

優點：

* 減少物件實例的數量，節省記憶體。
* 集中狀態管理，降低狀態不一致的風險。

取捨：

* 因加入共享物件的管理層而增加複雜度。
* 若實作不佳，存取共享物件可能有額外開銷。

## 相關 Java 設計模式

* [組合](https://java-design-patterns.com/patterns/composite/)：當組合物件可共享時，常與享元結合。兩者都用來管理物件的階層與結構。
* [狀態](https://java-design-patterns.com/patterns/state/)：可用來管理共享享元物件中的狀態，區分內部狀態（不變）與外部狀態（依情境而定）。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
