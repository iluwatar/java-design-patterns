---
title: "Java 中的 Extension Objects 模式：彈性地增強物件功能"
shortTitle: Extension Objects
description: "了解 Java 中的 Extension Objects 設計模式。透過範例理解其目的、優點與實作，以強化你的軟體設計。"
category: Structural
language: zh-TW
tag:
  - Encapsulation
  - Extensibility
  - Object composition
  - Polymorphism
---

## 又稱為

* Interface Extensions（介面擴充）

## Extension Objects 設計模式的意圖

Extension Objects 模式透過附加可以動態新增功能的額外物件，讓物件的行為能在不修改其結構的情況下被彈性擴充。

## Extension Objects 模式的詳細說明與真實世界範例

真實世界範例

> Extension Objects 設計模式在真實世界中的類比範例，可以在模組化廚房電器中找到。想像一台基礎果汁機主機，可以加上不同的配件，例如食物調理機、榨汁機或研磨機。每個配件都為果汁機新增功能，而不改變主機本身。使用者可以根據當下需求，動態切換不同功能，讓果汁機非常多用途且能適應各種任務。這呼應了軟體中的 Extension Objects 模式：新功能以動態且依情境的方式加入物件，提升彈性與重用性。

用白話來說

> Extension Objects 模式用於在不修改物件核心類別的情況下，動態為物件新增功能。它是一種行為型設計模式，用於為程式中既有的類別與物件新增功能。這個模式讓程式設計師能夠擴充／修改類別功能，而無需重構既有的原始碼。

Wikipedia 說

> 在物件導向電腦程式設計中，extension objects 模式是一種在原始物件編譯後才加入該物件的設計模式。被修改的物件通常是一個類別、原型或型別。Extension object 模式是某些物件導向程式語言的功能。呼叫 extension 方法與呼叫型別定義中宣告的方法之間，沒有語法上的差異。

循序圖

![Extension Objects 循序圖](./etc/extension-objects-sequence-diagram.png)

## Java Extension Objects 模式的程式範例

Extension Objects 模式透過附加可以動態新增功能的額外物件，讓物件的行為能在不修改其結構的情況下被彈性擴充。

在這個 Java 實作中，我們有三種類型的單位：`SoldierUnit`、`SergeantUnit` 與 `CommanderUnit`。每個單位都可以有提供額外功能的擴充。這些擴充是 `SoldierExtension`、`SergeantExtension` 與 `CommanderExtension`。

`Unit` 類別是所有單位的基底類別。它有一個 `getUnitExtension` 方法，會根據擴充名稱回傳一個擴充物件。

```java
public abstract class Unit {
  private String name;

  protected Unit(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public abstract UnitExtension getUnitExtension(String extensionName);
}
```

`UnitExtension` 介面是所有擴充的基底介面。每個具體的擴充都會實作這個介面。

```java
public interface UnitExtension {
  String getName();
}
```

`SoldierUnit` 類別是一種具體的單位類型。它覆寫了 `getUnitExtension` 方法，以回傳一個 `SoldierExtension` 物件。

```java
public class SoldierUnit extends Unit {
  public SoldierUnit(String name) {
    super(name);
  }

  @Override
  public UnitExtension getUnitExtension(String extensionName) {
    if ("SoldierExtension".equals(extensionName)) {
      return new SoldierExtension(this);
    }
    return null;
  }
}
```

`SoldierExtension` 類別是一種具體的擴充類型。它實作了 `UnitExtension` 介面，並為 `SoldierUnit` 提供額外功能。

```java
public class SoldierExtension implements UnitExtension {
  private SoldierUnit unit;

  public SoldierExtension(SoldierUnit unit) {
    this.unit = unit;
  }

  @Override
  public String getName() {
    return "SoldierExtension";
  }

  public void soldierReady() {
    // additional functionality for SoldierUnit
  }
}
```

在 `main` 應用程式中，我們建立不同類型的單位，並檢查每個單位是否有擴充。如果擴充存在，我們就呼叫擴充物件上的特定方法。

```java
public class App {
  public static void main(String[] args) {
    var soldierUnit = new SoldierUnit("SoldierUnit1");
    var sergeantUnit = new SergeantUnit("SergeantUnit1");
    var commanderUnit = new CommanderUnit("CommanderUnit1");

    checkExtensionsForUnit(soldierUnit);
    checkExtensionsForUnit(sergeantUnit);
    checkExtensionsForUnit(commanderUnit);
  }

  private static void checkExtensionsForUnit(Unit unit) {
    var extension = "SoldierExtension";
    Optional.ofNullable(unit.getUnitExtension(extension))
        .map(e -> (SoldierExtension) e)
        .ifPresentOrElse(SoldierExtension::soldierReady, () -> System.out.println(unit.getName() + " without " + extension));
  }
}
```

這會產生以下主控台輸出。

```
22:58:03.779 [main] INFO concreteextensions.Soldier -- [Soldier] SoldierUnit1 is ready!
22:58:03.781 [main] INFO App -- SoldierUnit1 without SergeantExtension
22:58:03.782 [main] INFO App -- SoldierUnit1 without CommanderExtension
22:58:03.782 [main] INFO App -- SergeantUnit1 without SoldierExtension
22:58:03.783 [main] INFO concreteextensions.Sergeant -- [Sergeant] SergeantUnit1 is ready!
22:58:03.783 [main] INFO App -- SergeantUnit1 without CommanderExtension
22:58:03.783 [main] INFO App -- CommanderUnit1 without SoldierExtension
22:58:03.783 [main] INFO App -- CommanderUnit1 without SergeantExtension
22:58:03.783 [main] INFO concreteextensions.Commander -- [Commander] CommanderUnit1 is ready!
```

這個範例示範了 Extension Objects 模式如何讓物件的行為能在不修改其結構的情況下被彈性擴充。

## 何時使用 Java 中的 Extension Objects 模式

這個模式適用於需要在執行期擴充物件功能、避免子類別化所帶來複雜性的情境。它在物件能力需要在部署後增強的系統中特別有用，或者在能力可能因實例不同而有顯著差異的情況下也很有用。

## Java Extension Objects 模式的真實世界應用

* 在不改變既有程式碼的情況下，擴充應用程式伺服器中的服務。
* 像 IntelliJ IDEA 或 Eclipse 這類 IDE 中的外掛程式，用來為基礎應用程式新增功能。
* 根據授權等級，在企業軟體中啟用額外功能。
* [OpenDoc](https://en.wikipedia.org/wiki/OpenDoc)
* [Object Linking and Embedding](https://en.wikipedia.org/wiki/Object_Linking_and_Embedding)

## Extension Objects 模式的優點與取捨

優點：

* 透過允許動態擴充物件的能力，提升彈性。
* 促進基底物件與其擴充之間的鬆耦合。
* 支援[開放/封閉原則](https://java-design-patterns.com/principles/#open-closed-principle)，讓物件對擴充開放、對修改封閉。

取捨：

* 由於需要管理擴充物件，可能增加複雜度。
* 如果物件與擴充之間的互動設計得不夠有效率，可能引入效能負擔。

## 相關的 Java 設計模式

* [Decorator](https://java-design-patterns.com/patterns/decorator/)：意圖相似，都是動態新增職責，但使用的結構不同。
* [Composite](https://java-design-patterns.com/patterns/composite/)：同樣管理一組物件，可以被視為一種擴充的形式。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：提供另一種動態改變物件行為的方式。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/4aBMuuL)
* [Pattern-Oriented Software Architecture: A System of Patterns](https://amzn.to/3Q9YOtX)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3W6IZYQ)
