---
title: "Java 的 Prototype 模式：掌握物件複製，實現高效率的實例化"
shortTitle: Prototype
description: "透過完整的實作、優點與實際應用說明，探索 Java 中的 Prototype 設計模式。了解如何在 Java 應用程式中高效率地複製物件，並管理物件的建立。"
category: Creational
language: zh-TW
tag: 
  - Gang of Four
  - Instantiation
  - Object composition
  - Polymorphism
---

## 又稱為

* Clone

## Prototype 設計模式的意圖

Prototype 模式用於指定要建立的物件種類，方式是使用一個原型實例，並透過物件複製來建立新的實例。

## 以實際範例詳細說明 Prototype 模式

實際範例

> 想像一家製造客製化家具的公司。每當接到訂單時，他們不會每次都從零開始打造每一件家具，而是保留最受歡迎設計的原型。當顧客訂購某種特定設計時，公司只需複製該設計的原型，再做必要的客製化調整。這種做法節省了時間與資源，因為基本結構與設計細節都已經就緒，讓公司能夠快速完成訂單，並維持一致的品質。
>
> 在這個情境中，家具原型就像軟體中的物件原型，讓我們能夠根據既有模型，高效率地建立新的客製化產品。

簡單來說

> 透過複製，根據一個既有物件來建立物件。

Wikipedia 的說法

> Prototype 模式是軟體開發中的一種建立型設計模式。當要建立的物件類型由一個原型實例決定時，就會使用它；該原型實例會被複製，以產生新的物件。

循序圖

![Prototype sequence diagram](./etc/prototype-sequence-diagram.png)

## Java 中 Prototype 模式的程式範例

在 Java 中，建議以下列方式實作 Prototype 模式。首先，建立一個介面，其中包含複製物件的方法。在這個範例中，`Prototype` 介面透過它的 `copy` 方法來完成這件事。

```java
public abstract class Prototype<T> implements Cloneable {
    @SneakyThrows
    public T copy() {
        return (T) super.clone();
    }
}
```

我們的範例包含一個由不同生物組成的階層結構。例如，讓我們看看 `Beast` 和 `OrcBeast` 類別。

```java
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public abstract class Beast extends Prototype<Beast> {
  public Beast(Beast source) {}
}
```

```java
@EqualsAndHashCode(callSuper = false)
@RequiredArgsConstructor
public class OrcBeast extends Beast {

  private final String weapon;

  public OrcBeast(OrcBeast orcBeast) {
    super(orcBeast);
    this.weapon = orcBeast.weapon;
  }

  @Override
  public String toString() {
    return "Orcish wolf attacks with " + weapon;
  }
}
```

我們不想深入太多細節，但完整的範例還包含基底類別 `Mage` 和 `Warlord`，以及它們針對精靈和獸人的專門實作。

為了充分發揮 Prototype 模式的優勢，我們建立 `HeroFactory` 和 `HeroFactoryImpl` 類別，根據原型來產生不同種類的生物。

```java
public interface HeroFactory {
  Mage createMage();
  Warlord createWarlord();
  Beast createBeast();
}
```

```java
@RequiredArgsConstructor
public class HeroFactoryImpl implements HeroFactory {

  private final Mage mage;
  private final Warlord warlord;
  private final Beast beast;

  public Mage createMage() {
    return mage.copy();
  }

  public Warlord createWarlord() {
    return warlord.copy();
  }

  public Beast createBeast() {
    return beast.copy();
  }
}
```

現在，我們可以展示完整的 Prototype 模式實際運作，透過複製既有實例來產生新的生物。

```java
public static void main(String[] args) {
    var factory = new HeroFactoryImpl(
            new ElfMage("cooking"),
            new ElfWarlord("cleaning"),
            new ElfBeast("protecting")
    );
    var mage = factory.createMage();
    var warlord = factory.createWarlord();
    var beast = factory.createBeast();
    LOGGER.info(mage.toString());
    LOGGER.info(warlord.toString());
    LOGGER.info(beast.toString());

    factory = new HeroFactoryImpl(
            new OrcMage("axe"),
            new OrcWarlord("sword"),
            new OrcBeast("laser")
    );
    mage = factory.createMage();
    warlord = factory.createWarlord();
    beast = factory.createBeast();
    LOGGER.info(mage.toString());
    LOGGER.info(warlord.toString());
    LOGGER.info(beast.toString());
}
```

以下是執行範例的主控台輸出。

```
08:36:19.012 [main] INFO com.iluwatar.prototype.App -- Elven mage helps in cooking
08:36:19.013 [main] INFO com.iluwatar.prototype.App -- Elven warlord helps in cleaning
08:36:19.014 [main] INFO com.iluwatar.prototype.App -- Elven eagle helps in protecting
08:36:19.014 [main] INFO com.iluwatar.prototype.App -- Orcish mage attacks with axe
08:36:19.014 [main] INFO com.iluwatar.prototype.App -- Orcish warlord attacks with sword
08:36:19.014 [main] INFO com.iluwatar.prototype.App -- Orcish wolf attacks with laser
```

## 何時在 Java 中使用 Prototype 模式

* 當要實例化的類別是在執行時期指定的時候，例如透過動態載入。
* 為了避免建立一套與產品類別階層平行的工廠類別階層。
* 當一個類別的實例只能有少數幾種不同的狀態組合時。安裝相應數量的原型並複製它們，可能會比每次都手動以適當狀態實例化該類別更方便。
* 當建立物件的成本比複製更高時。
* 當要實例化的具體類別要到執行時期才知道時。

## Prototype 模式在 Java 中的實際應用

* 在 Java 中，`Object.clone()` 方法是 Prototype 模式的經典實作。
* GUI 程式庫常使用原型來建立按鈕、視窗和其他小工具。
* 在遊戲開發中，建立多個具有相似屬性的物件（例如敵方角色）。

## Prototype 模式的優點與取捨

優點：

在 Java 應用程式中運用 Prototype 模式

* 隱藏實例化新物件的複雜性。
* 減少類別的數量。
* 允許在執行時期新增和移除物件。

取捨：

* 需要實作複製機制，這可能會很複雜。
* 深層複製可能難以正確實作，尤其是當類別具有複雜的物件圖並包含循環參照時。

## 相關的 Java 設計模式

* [Abstract Factory](https://java-design-patterns.com/patterns/abstract-factory/)：兩者都涉及建立物件，但 Prototype 使用原型實例的複製，而 Abstract Factory 使用工廠方法建立物件。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：如果 Singleton 允許複製它唯一的實例，它可以使用原型來建立實例。
* [Composite](https://java-design-patterns.com/patterns/composite/)：原型常被用於複合結構中，以允許動態建立元件樹。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
