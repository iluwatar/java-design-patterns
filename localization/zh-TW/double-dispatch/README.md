---
title: "Java 中的 Double Dispatch 模式：增強多型行為"
shortTitle: Double Dispatch
description: "透過詳細的實作範例，學習 Java 中的 Double Dispatch 模式。了解如何運用這個設計模式來強化你的 Java 應用程式。閱讀我們的完整指南。"
category: Behavioral
language: zh-TW
tag:
  - Decoupling
  - Dynamic typing
  - Polymorphism
  - Runtime
---

## 又稱為

* Multi-methods（多重方法）

## Double Dispatch 設計模式的意圖

Double Dispatch 模式用於依據方法呼叫中涉及的兩個物件的型別，實現動態多型。它讓方法的行為能根據被呼叫方法的物件與傳入參數的物件，兩者在執行期的型別組合而有所不同。

## Double Dispatch 模式的詳細說明與真實世界範例

真實世界範例

> 在一家物流公司中，不同類型的運送車輛（如卡車、無人機與自行車）會與各種類型的包裹（易碎、超大、標準）互動。Double Dispatch 設計模式用來決定最佳的運送方式：卡車可能處理超大物品，無人機用於快速運送輕型包裹，自行車則用於市區。每種車輛與包裹的組合都會產生不同的處理與運送策略，並在執行期根據車輛與包裹兩者的型別動態決定。

用白話來說

> Java 中的 Double Dispatch 設計模式讓程式能根據呼叫中涉及的兩個物件的型別，選擇要執行的不同函式，提升處理它們之間互動的彈性。

Wikipedia 說

> 在軟體工程中，double dispatch 是 multiple dispatch 的一種特殊形式，也是一種機制，會根據呼叫中涉及的兩個物件在執行期的型別，將函式呼叫分派到不同的具體函式。在大多數物件導向系統中，程式碼中函式呼叫實際呼叫的具體函式取決於單一物件的動態型別，因此這類呼叫被稱為 single dispatch 呼叫，或簡稱為 virtual function 呼叫。

循序圖

![Double Dispatch 循序圖](./etc/double-dispatch-sequence-diagram.png)

## Java Double Dispatch 模式的程式範例

Java 中的 Double Dispatch 模式用於處理不同類型遊戲物件之間的碰撞。每個遊戲物件都是繼承 `GameObject` 抽象類別的類別實例。`GameObject` 類別有一個 `collision(GameObject)` 方法，每個子類別都會覆寫它，以定義與另一個遊戲物件發生碰撞時的行為。以下是 `GameObject` 類別及其子類別的簡化版本：

```java
public abstract class GameObject {
  // Other properties and methods...

  public abstract void collision(GameObject gameObject);
}

public class FlamingAsteroid extends GameObject {
  // Other properties and methods...

  @Override
  public void collision(GameObject gameObject) {
    gameObject.collisionWithFlamingAsteroid(this);
  }
}

public class SpaceStationMir extends GameObject {
  // Other properties and methods...

  @Override
  public void collision(GameObject gameObject) {
    gameObject.collisionWithSpaceStationMir(this);
  }
}
```

在 App 類別中，Double Dispatch 模式用於檢查所有遊戲物件配對之間的碰撞：

```java
public static void main(String[] args) {
    // initialize game objects and print their status
    LOGGER.info("Init objects and print their status");
    var objects = List.of(
            new FlamingAsteroid(0, 0, 5, 5),
            new SpaceStationMir(1, 1, 2, 2),
            new Meteoroid(10, 10, 15, 15),
            new SpaceStationIss(12, 12, 14, 14)
    );
    objects.forEach(o -> LOGGER.info(o.toString()));

    // collision check
    LOGGER.info("Collision check");
    objects.forEach(o1 -> objects.forEach(o2 -> {
        if (o1 != o2 && o1.intersectsWith(o2)) {
            o1.collision(o2);
        }
    }));

    // output eventual object statuses
    LOGGER.info("Print object status after collision checks");
    objects.forEach(o -> LOGGER.info(o.toString()));
}
```

當偵測到兩個物件之間的碰撞時，會在第一個物件（o1）上呼叫 `collision(GameObject)` 方法，並以第二個物件（o2）作為引數。這個方法呼叫會在執行期被分派到 o1 所屬類別中適當的 `collision(GameObject)` 方法。在這個方法內部，會在 o2 上進行另一個方法呼叫 `gameObject.collisionWithX(this)`（其中 X 是 o1 的型別），而它會在執行期被分派到 o2 所屬類別中適當的 `collisionWithX(GameObject)` 方法。這就是 Java 中的「double dispatch」——兩個方法呼叫會根據兩個物件的型別在執行期被分派。

以下是程式輸出：

```
15:47:23.763 [main] INFO com.iluwatar.doubledispatch.App -- Init objects and print their status
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.App -- FlamingAsteroid at [0,0,5,5] damaged=false onFire=true
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.App -- SpaceStationMir at [1,1,2,2] damaged=false onFire=false
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.App -- Meteoroid at [10,10,15,15] damaged=false onFire=false
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.App -- SpaceStationIss at [12,12,14,14] damaged=false onFire=false
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.App -- Collision check
15:47:23.772 [main] INFO com.iluwatar.doubledispatch.SpaceStationMir -- FlamingAsteroid hits SpaceStationMir. SpaceStationMir is damaged! SpaceStationMir is set on fire!
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.Meteoroid -- SpaceStationMir hits FlamingAsteroid.
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.SpaceStationMir --  {} is damaged! hits Meteoroid.
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.Meteoroid -- SpaceStationIss hits Meteoroid.
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.App -- Print object status after collision checks
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.App -- FlamingAsteroid at [0,0,5,5] damaged=false onFire=true
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.App -- SpaceStationMir at [1,1,2,2] damaged=true onFire=true
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.App -- Meteoroid at [10,10,15,15] damaged=false onFire=false
15:47:23.773 [main] INFO com.iluwatar.doubledispatch.App -- SpaceStationIss at [12,12,14,14] damaged=true onFire=false
```

## 何時使用 Java 中的 Double Dispatch 模式

* 當方法的行為不只需要根據被呼叫的物件而變化，也需要根據參數的型別而變化時。
* 在針對物件型別進行 if-else 或 switch-case 型別檢查既繁瑣又不易擴展的情境中。
* 在領域類別中實作操作，同時不讓其程式碼被關於其他領域類別的複雜決策邏輯污染時。

## Java Double Dispatch 模式的真實世界應用

* 圖形化使用者介面，其中不同類型的滑鼠事件與不同類型的元素互動時，會採取不同的動作。
* 模擬系統，其中不同類型物件之間的互動需要觸發不同的行為。

## Double Dispatch 模式的優點與取捨

優點：

* 以易於理解與維護的方式處理物件之間的互動，提升程式碼的彈性。
* 有助於遵循[開放/封閉原則](https://java-design-patterns.com/principles/#open-closed-principle)，讓新類別可以被引入，而無需修改既有類別。

取捨：

* 可能導致更複雜的程式碼結構，尤其是在像 Java 這樣不原生支援此模式的語言中。
* 隨著新類別加入，維護與擴展可能需要額外投入。

## 相關的 Java 設計模式

* [Strategy](https://java-design-patterns.com/patterns/strategy/)：意圖相似，都是用於在執行期選擇演算法，不過 Strategy 著重於單一物件的情境，而非多個物件之間的互動。
* [Visitor](https://java-design-patterns.com/patterns/visitor/)：經常與 Double Dispatch 一起使用，以封裝對一組元素物件執行的操作。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/4awj7cV)
* [Java Design Pattern Essentials](https://amzn.to/3Jg8ZZV)
* [Refactoring to Patterns](https://amzn.to/3vRBJ8k)
