---
title: "Java 中的 Property 模式：以動態屬性管理提升靈活性"
shortTitle: Property
description: "探索 Property 設計模式如何促進 Java 物件的動態屬性管理，讓執行期的修改無需改變類別結構。非常適合想提升程式碼靈活性與可維護性的開發者。"
category: Behavioral
language: zh-TW
tag:
  - Abstraction
  - Encapsulation
  - Interface
  - Object composition
  - Polymorphism
---

## 別名

* Dynamic Properties
* Property Bag

## Property 設計模式的意圖

Java 中的 Property 設計模式允許動態新增、移除或修改物件的屬性，為開發者提供一個靈活的解決方案，讓他們能在執行期自訂物件的屬性。

## Property 模式的詳細說明與真實世界範例

真實世界範例

> 想像一家餐廳的客製化漢堡訂購系統。每個漢堡一開始都有基本配置（麵包、肉餅），但顧客可以依喜好新增或移除各種配料（起司、生菜、番茄、醬料）。餐廳的訂購系統使用 Property 設計模式來處理這種靈活性。每個漢堡物件會根據顧客的選擇動態更新其屬性（配料）清單，讓各式各樣的客製化漢堡都能實現，而不需要為每一種可能的組合建立固定的類別結構。這確保了系統能適應任何新配料，而無需修改核心的漢堡類別。

白話說明

> 為物件定義並管理一組動態屬性，讓自訂化無需改變其結構。

序列圖

![Property 序列圖](./etc/property-sequence-diagram.png)

## Java 中 Property 模式的程式範例

Property 設計模式，又稱為 Prototype 繼承，是一種允許由其他物件建立物件、形成物件階層的模式。當你想建立一個與既有物件略有不同的新物件時，這個模式特別有用。

在所給的程式碼中，Property 模式被用來建立不同類型的角色，每個角色都有自己獨特的屬性。

```java
// The Character class represents a character in a game. It has a type and a set of properties.
public class Character {
  private Type type;
  private Map<Stats, Integer> properties;

  // The Character can be created with a type and a prototype. The new character will have the same properties as the prototype.
  public Character(Type type, Character prototype) {
    this.type = type;
    this.properties = new HashMap<>(prototype.properties);
  }

  // Properties can be added or modified using the set method.
  public void set(Stats stat, int value) {
    properties.put(stat, value);
  }

  // Properties can be removed using the remove method.
  public void remove(Stats stat) {
    properties.remove(stat);
  }

  // The has method checks if a property is present.
  public boolean has(Stats stat) {
    return properties.containsKey(stat);
  }

  // The get method retrieves the value of a property.
  public Integer get(Stats stat) {
    return properties.get(stat);
  }
}

// The Stats enum represents the different properties a character can have.
public enum Stats {
  STRENGTH, AGILITY, ARMOR, ATTACK_POWER, INTELLECT, SPIRIT, RAGE, ENERGY
}

// The Type enum represents the different types of characters.
public enum Type {
  MAGE, WARRIOR, ROGUE
}
```

在 `main` 方法中，我們建立一個原型角色，然後根據該原型建立不同類型的角色：

```java
public static void main(String[] args) {
  // Create a prototype character with default properties
  var charProto = new Character();
  charProto.set(Stats.STRENGTH, 10);
  charProto.set(Stats.AGILITY, 10);
  charProto.set(Stats.ARMOR, 10);
  charProto.set(Stats.ATTACK_POWER, 10);

  // Create a mage character based on the prototype and add mage-specific properties
  var mageProto = new Character(Type.MAGE, charProto);
  mageProto.set(Stats.INTELLECT, 15);
  mageProto.set(Stats.SPIRIT, 10);

  // Create a warrior character based on the prototype and add warrior-specific properties
  var warProto = new Character(Type.WARRIOR, charProto);
  warProto.set(Stats.RAGE, 15);
  warProto.set(Stats.ARMOR, 15); // boost default armor for warrior

  // Create a rogue character based on the prototype and add rogue-specific properties
  var rogueProto = new Character(Type.ROGUE, charProto);
  rogueProto.set(Stats.ENERGY, 15);
  rogueProto.set(Stats.AGILITY, 15); // boost default agility for rogue

  // Create specific characters based on the prototypes
  var mag = new Character("Player_1", mageProto);
  var warrior = new Character("Player_2", warProto);
  var rogue = new Character("Player_3", rogueProto);
}
```

程式輸出：

```
08:27:52.567 [main] INFO com.iluwatar.property.App -- Player: Player_1
Character type: MAGE
Stats:
  - AGILITY:10
  - STRENGTH:10
  - ATTACK_POWER:10
  - ARMOR:8
  - INTELLECT:15
  - SPIRIT:10

08:27:52.569 [main] INFO com.iluwatar.property.App -- Player: Player_2
Character type: WARRIOR
Stats:
  - AGILITY:10
  - STRENGTH:10
  - ATTACK_POWER:10
  - ARMOR:15
  - RAGE:15

08:27:52.569 [main] INFO com.iluwatar.property.App -- Player: Player_3
Character type: ROGUE
Stats:
  - AGILITY:15
  - STRENGTH:10
  - ATTACK_POWER:10
  - ARMOR:10
  - ENERGY:15

08:27:52.569 [main] INFO com.iluwatar.property.App -- Player: Player_4
Character type: ROGUE
Stats:
  - AGILITY:15
  - STRENGTH:10
  - ATTACK_POWER:12
  - ARMOR:10
  - ENERGY:15
```

透過這種方式，我們可以輕鬆建立具有不同屬性的新角色，而不需要為每種類型的角色建立一個新類別。

## 何時在 Java 中使用 Property 模式

在以下情況使用 Property 模式

* 當你需要在不改變類別結構的情況下，管理一組靈活的屬性時。
* 當屬性需要在執行期動態新增或移除時。
* 當同一個類別的不同實例需要不同的屬性時。

## Property 模式在 Java 中的真實世界應用

* 應用程式中的組態，其中不同實體需要不同的可組態參數集合。
* 遊戲開發，其中遊戲實體（如角色或物件）需要各種可在遊戲進行中變化的屬性。
* 使用者個人資料管理系統，其中使用者個人資料可以具有動態屬性。

## Property 模式的優點與取捨

優點：

採用 Property 設計模式能提升

* 靈活性：允許動態新增、移除與修改屬性。
* 解耦：減少類別與其屬性之間的相依性。
* 易用性：簡化大型系統中屬性的管理。

取捨：

* 效能開銷：動態屬性管理可能帶來執行期開銷。
* 複雜度：可能增加程式碼的複雜度，使其更難維護與理解。
* 型別安全：由於屬性通常以泛型的鍵值對方式管理，會降低型別安全性。

## 相關的 Java 設計模式

* [Composite](https://java-design-patterns.com/patterns/composite/)：Composite 允許物件的樹狀結構，其中每個節點可以是複雜或簡單的物件。Property 模式可視為其扁平化版本，在沒有階層的情況下管理屬性。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：這兩種模式都能增強物件的行為，但 Property 模式專注於動態新增屬性，而 Decorator 則是新增職責。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：與 Property 模式一樣，Strategy 模式允許動態改變行為，但 Strategy 關注的是改變物件所使用的演算法。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
