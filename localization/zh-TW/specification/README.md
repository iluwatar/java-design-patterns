---
title: "Java 中的規格模式：以解耦邏輯強化業務規則"
shortTitle: Specification
description: "深入探討 Java 中的規格（Specification）設計模式，這是一種封裝業務規則的策略性解決方案。了解如何在你的軟體開發專案中有效地實作、組合與應用此模式。"
category: Behavioral
language: zh-TW
tag:
  - Business
  - Domain
  - Encapsulation
  - Enterprise patterns
  - Extensibility
---

## 又稱為

* Filter
* Criteria

## 規格設計模式的意圖

封裝物件必須滿足的業務規則與條件，讓這些規則能在應用程式的各個部分進行檢查。

## 規格模式的詳細說明與真實世界範例

真實世界範例

> 想像你正在籌辦一場研討會，需要根據特定條件篩選與會者，例如註冊狀態、付款完成與否，以及感興趣的場次。
> 
> 使用規格設計模式時，你會為每個條件建立個別的規格（例如「IsRegistered」、「HasPaid」、「IsInterestedInSessionX」）。這些規格可以動態組合，篩選出符合所有必要條件的與會者，例如已註冊、已完成付款，且對某個特定場次有興趣。這種做法讓業務規則靈活且可重複使用，確保篩選邏輯能依需求輕鬆調整，而不必更動底層的與會者物件。

白話說明

> Java 中的規格設計模式能有效封裝並重複使用業務規則，提供靈活且動態的方式來組合條件，以打造穩健的軟體開發

維基百科如此說

> 在電腦程式設計中，規格模式是一種特定的軟體設計模式，業務規則可以透過布林邏輯串連在一起，重新組合。

流程圖

![規格模式流程圖](./etc/specification-flowchart.png)

## Java 規格模式的程式範例

讓我們來看一個生物池的範例。我們有一群具有特定屬性的生物。這些屬性可能屬於一組預先定義的有限集合（以 `Size`、`Movement` 與 `Color` 等 enum 表示），也可能是連續值（例如 `Creature` 的質量）。對於連續值的情況，最好使用「參數化規格」，在建立 `Creature` 實例時將屬性值作為引數傳入，以獲得更大的靈活性。此外，預先定義的屬性與／或參數化屬性可以透過布林邏輯組合，提供近乎無限的篩選可能性（這稱為「複合規格」，下文會進一步說明）。每種做法的優缺點會在本文件末尾的表格中詳細列出。

首先，這是 `Creature` 介面。

```java
public interface Creature {
    String getName();

    Size getSize();

    Movement getMovement();

    Color getColor();

    Mass getMass();
}
```

而 `Dragon` 的實作如下所示。

```java
public class Dragon extends AbstractCreature {

  public Dragon() {
    super("Dragon", Size.LARGE, Movement.FLYING, Color.RED, new Mass(39300.0));
  }
}
```

現在我們想篩選出其中一部分，就會使用選擇器。若要篩選會飛的生物，應該使用 `MovementSelector`。這段程式碼也展示了基礎類別 `AbstractSelector`。

```java
public abstract class AbstractSelector<T> implements Predicate<T> {

    public AbstractSelector<T> and(AbstractSelector<T> other) {
        return new ConjunctionSelector<>(this, other);
    }

    public AbstractSelector<T> or(AbstractSelector<T> other) {
        return new DisjunctionSelector<>(this, other);
    }

    public AbstractSelector<T> not() {
        return new NegationSelector<>(this);
    }
}
```

```java
public class MovementSelector extends AbstractSelector<Creature> {

  private final Movement movement;

  public MovementSelector(Movement m) {
    this.movement = m;
  }

  @Override
  public boolean test(Creature t) {
    return t.getMovement().equals(movement);
  }
}
```

另一方面，當要篩選比選定重量更重的生物時，我們使用 `MassGreaterThanSelector`。

```java
public class MassGreaterThanSelector extends AbstractSelector<Creature> {

  private final Mass mass;

  public MassGreaterThanSelector(double mass) {
    this.mass = new Mass(mass);
  }

  @Override
  public boolean test(Creature t) {
    return t.getMass().greaterThan(mass);
  }
}
```

有了這些基本元件後，我們就可以進行一些搜尋。

```java
@Slf4j
public class App {

  public static void main(String[] args) {
    // initialize creatures list
    var creatures = List.of(
        new Goblin(),
        new Octopus(),
        new Dragon(),
        new Shark(),
        new Troll(),
        new KillerBee()
    );
    // so-called "hard-coded" specification
    LOGGER.info("Demonstrating hard-coded specification :");
    // find all walking creatures
    LOGGER.info("Find all walking creatures");
    print(creatures, new MovementSelector(Movement.WALKING));
    // find all dark creatures
    LOGGER.info("Find all dark creatures");
    print(creatures, new ColorSelector(Color.DARK));
    LOGGER.info("\n");
    // so-called "parameterized" specification
    LOGGER.info("Demonstrating parameterized specification :");
    // find all creatures heavier than 500kg
    LOGGER.info("Find all creatures heavier than 600kg");
    print(creatures, new MassGreaterThanSelector(600.0));
    // find all creatures heavier than 500kg
    LOGGER.info("Find all creatures lighter than or weighing exactly 500kg");
    print(creatures, new MassSmallerThanOrEqSelector(500.0));
    LOGGER.info("\n");
    // so-called "composite" specification
    LOGGER.info("Demonstrating composite specification :");
    // find all red and flying creatures
    LOGGER.info("Find all red and flying creatures");
    var redAndFlying = new ColorSelector(Color.RED).and(new MovementSelector(Movement.FLYING));
    print(creatures, redAndFlying);
    // find all creatures dark or red, non-swimming, and heavier than or equal to 400kg
    LOGGER.info("Find all scary creatures");
    var scaryCreaturesSelector = new ColorSelector(Color.DARK)
        .or(new ColorSelector(Color.RED)).and(new MovementSelector(Movement.SWIMMING).not())
        .and(new MassGreaterThanSelector(400.0).or(new MassEqualSelector(400.0)));
    print(creatures, scaryCreaturesSelector);
  }

  private static void print(List<? extends Creature> creatures, Predicate<Creature> selector) {
    creatures.stream().filter(selector).map(Objects::toString).forEach(LOGGER::info);
  }
}
```

主控台輸出：

```
12:49:24.808 [main] INFO com.iluwatar.specification.app.App -- Demonstrating hard-coded specification :
12:49:24.810 [main] INFO com.iluwatar.specification.app.App -- Find all walking creatures
12:49:24.812 [main] INFO com.iluwatar.specification.app.App -- Goblin [size=small, movement=walking, color=green, mass=30.0kg]
12:49:24.812 [main] INFO com.iluwatar.specification.app.App -- Troll [size=large, movement=walking, color=dark, mass=4000.0kg]
12:49:24.812 [main] INFO com.iluwatar.specification.app.App -- Find all dark creatures
12:49:24.815 [main] INFO com.iluwatar.specification.app.App -- Octopus [size=normal, movement=swimming, color=dark, mass=12.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Troll [size=large, movement=walking, color=dark, mass=4000.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- 

12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Demonstrating parameterized specification :
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Find all creatures heavier than 600kg
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Dragon [size=large, movement=flying, color=red, mass=39300.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Troll [size=large, movement=walking, color=dark, mass=4000.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Find all creatures lighter than or weighing exactly 500kg
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Goblin [size=small, movement=walking, color=green, mass=30.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Octopus [size=normal, movement=swimming, color=dark, mass=12.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Shark [size=normal, movement=swimming, color=light, mass=500.0kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- KillerBee [size=small, movement=flying, color=light, mass=6.7kg]
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- 

12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Demonstrating composite specification :
12:49:24.816 [main] INFO com.iluwatar.specification.app.App -- Find all red and flying creatures
12:49:24.817 [main] INFO com.iluwatar.specification.app.App -- Dragon [size=large, movement=flying, color=red, mass=39300.0kg]
12:49:24.817 [main] INFO com.iluwatar.specification.app.App -- Find all scary creatures
12:49:24.818 [main] INFO com.iluwatar.specification.app.App -- Dragon [size=large, movement=flying, color=red, mass=39300.0kg]
12:49:24.818 [main] INFO com.iluwatar.specification.app.App -- Troll [size=large, movement=walking, color=dark, mass=4000.0kg]
```

採用規格模式能顯著提升 Java 應用程式中業務規則的靈活性與可重複使用性，有助於打造更易維護的程式碼。

## 何時在 Java 中使用規格模式

在以下情況套用 Java 規格模式

* 你需要根據不同條件篩選物件。
* 篩選條件可以動態改變。
* 非常適合涉及複雜業務規則、且需要在應用程式不同部分重複使用的使用情境。

## Java 規格模式的真實世界應用

* 在企業應用程式中驗證使用者輸入。
* 在電子商務應用程式中篩選搜尋結果。
* 領域驅動設計（DDD）中的業務規則驗證。

## 規格模式的優點與取捨

優點：

* 提升業務規則的靈活性與可重複使用性。
* 透過將業務規則與實體分離，促進[單一職責原則](https://java-design-patterns.com/principles/#single-responsibility-principle)。
* 有助於業務規則的單元測試。

取捨：

* 可能導致小型類別大量增生，增加複雜度。
* 可能因規格的動態檢查而帶來效能負擔。

## 相關的 Java 設計模式

* [Composite](https://java-design-patterns.com/patterns/composite/)：常與規格模式一起使用，以組合多個規格。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：可用來動態地為規格加上額外條件。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：兩種模式都涉及封裝一組演算法。策略模式封裝不同的策略或演算法，而規格模式封裝業務規則。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3wlDrze)
* [Implementing Domain-Driven Design](https://amzn.to/4dmBjrB)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Specifications (Martin Fowler)](http://martinfowler.com/apsupp/spec.pdf)
