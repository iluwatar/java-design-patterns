---
title: "Java 的 Null Object 模式：以優雅的預設值簡化錯誤處理"
shortTitle: Null Object
description: "了解 Null Object 模式如何透過有效處理 null 參照來簡化你的 Java 程式碼。探索它的實作方式、優點與實際使用案例。"
category: Behavioral
language: zh-TW
tag:
  - Code simplification
  - Decoupling
  - Polymorphism
---

## 又稱為

* Active Nothing
* Stub

## Null Object 設計模式的意圖

Null Object 模式是一種重要的 Java 設計模式，它提供了一種無縫的方式來處理不存在的物件，無需進行 null 檢查，讓你的 Java 應用程式更加簡潔流暢。

## 以實際範例詳細說明 Null Object 模式

實際範例

> Null Object 模式的實際類比可以在客戶服務的情境中找到。想像一個客戶服務系統，其中有不同類型的支援代表：真人客服人員和自動化機器人。當收到客戶請求時，系統可以將它指派給真人客服人員，或者在沒有客服人員可用時，指派給自動化機器人。如果真人客服人員和自動化機器人都不可用，系統會將請求指派給「Null Representative」。
>
> Null Representative 是一個佔位符，它什麼都不做，但能確保系統不會因為缺少支援代表而當機或引發錯誤。它提供像是「您的請求正在處理中」這樣的預設回覆，而不進行任何實際處理，從而維持系統穩定，並避免在整個程式碼庫中進行 null 檢查。

簡單來說

> Null Object 模式能優雅地處理「空」物件。

Wikipedia 的說法

> 在物件導向的電腦程式設計中，null 物件是一個沒有參照值，或具有已定義的中性（「null」）行為的物件。Null Object 設計模式描述了這類物件的用途及其行為（或缺乏行為）。

循序圖

![Null Object sequence diagram](./etc/null-object-sequence-diagram.png)

## Java 中 Null Object 的程式範例

透過實作 Null Object 模式，Java 開發者可以確保他們的應用程式更優雅地處理「空」物件，提升程式碼的穩定性與可讀性。

我們正在用節點建立一棵二元樹。其中有普通的節點和「空」節點。正常遍歷這棵樹不應該引發錯誤，所以我們在必要的地方使用 Null Object 模式。

以下是 `Node` 介面的定義。

```java
public interface Node {

  String getName();

  int getTreeSize();

  Node getLeft();

  Node getRight();

  void walk();
}
```

我們有兩種 `Node` 的實作：正常的實作 `NodeImpl`，以及用於空節點的 `NullNode`。

```java
@Slf4j
public class NodeImpl implements Node {

  private final String name;
  private final Node left;
  private final Node right;

  public NodeImpl(String name, Node left, Node right) {
    this.name = name;
    this.left = left;
    this.right = right;
  }

  @Override
  public int getTreeSize() {
    return 1 + left.getTreeSize() + right.getTreeSize();
  }

  @Override
  public Node getLeft() {
    return left;
  }

  @Override
  public Node getRight() {
    return right;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public void walk() {
    LOGGER.info(name);
    if (left.getTreeSize() > 0) {
      left.walk();
    }
    if (right.getTreeSize() > 0) {
      right.walk();
    }
  }
}

public final class NullNode implements Node {

  private static final NullNode instance = new NullNode();

  private NullNode() {
  }

  public static NullNode getInstance() {
    return instance;
  }

  @Override
  public int getTreeSize() {
    return 0;
  }

  @Override
  public Node getLeft() {
    return null;
  }

  @Override
  public Node getRight() {
    return null;
  }

  @Override
  public String getName() {
    return null;
  }

  @Override
  public void walk() {
    // Do nothing
  }
}
```

然後，我們可以如下建構並遍歷這棵二元樹，而不會出錯。

```java
var root = new NodeImpl("1", new NodeImpl("11", new NodeImpl("111", NullNode.getInstance(), NullNode.getInstance()), NullNode.getInstance()),
        new NodeImpl("12", NullNode.getInstance(), new NodeImpl("122", NullNode.getInstance(), NullNode.getInstance())));
root.walk();
```

程式輸出：

```
1
11
111
12
122
```

## 何時在 Java 中使用 Null Object 模式

* 當你需要提供預設行為來取代 null 物件時。
* 為了透過消除 null 檢查來簡化用戶端程式碼。
* 當預設動作比處理 null 參照更可取時。

## Null Object 模式在 Java 中的實際應用

* 常用於日誌系統中，Null Object 有助於防止 NullPointerException，使它成為可靠 Java 軟體開發的關鍵模式。
* 使用 NullIterator 來優雅處理空集合的集合。
* GUI 系統中可以使用 NullComponent 來代表一個什麼都不做的元件。

## Null Object 模式的優點與取捨

優點：

* 消除 null 檢查的需要，降低 NullPointerException 的風險。
* 簡化用戶端程式碼並提升可讀性。
* 透過共同介面處理預設行為，促進多型（polymorphism）的使用。

取捨：

* 可能會引入額外的類別，潛在地增加系統的整體複雜性。
* 預設行為可能會掩蓋本來能透過明確的 null 處理捕捉到的潛在問題。

## 相關的 Java 設計模式

* [Strategy](https://java-design-patterns.com/patterns/strategy/)：Null Object 可以被視為 Strategy 模式的一個特殊情況，其中策略就是什麼都不做。
* [State](https://java-design-patterns.com/patterns/state/)：相似之處在於兩種模式都能處理不同的狀態或行為；Null Object 就像一個什麼都不做的狀態。
* [Factory](https://java-design-patterns.com/patterns/factory/)：常用於提供 Null Object 來取代實際物件。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Pattern Languages of Program Design 3](https://amzn.to/3UZkRF6)
* [Refactoring to Patterns](https://amzn.to/3VOO4F5)
* [Refactoring: Improving the Design of Existing Code](https://amzn.to/3UJ7etA)
