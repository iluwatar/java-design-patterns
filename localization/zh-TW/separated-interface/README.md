---
title: "Java 中的 Separated Interface 模式：以介面隔離簡化 Java 開發"
shortTitle: Separated Interface
description: "探索 Java 中的 Separated Interface 設計模式：透過將介面與實作解耦，提升軟體的彈性與可維護性。非常適合想改善程式碼可擴展性與適應性的開發者。"
category: Structural
language: zh-TW
tag:
  - API design
  - Decoupling
  - Interface
---

## 又稱為

* API Segregation
* Client-Server Interface

## Separated Interface 設計模式的意圖

Separated Interface 設計模式將用戶端介面定義在與其實作不同的套件中，以便更容易替換實作，並達成更好的關注點分離。

## Separated Interface 模式的詳細說明與真實範例

真實範例

> 想像一家餐廳，其中菜單（介面）與廚房作業（實作）是分開的。
>
> 在這個類比中，菜單列出顧客可以點的菜色，但不詳述它們如何製作。不同的餐廳（甚至同一家餐廳裡不同的主廚）可以使用自己的食譜與方法，來製作菜單上列出的菜色。這種分離讓餐廳能更新菜單或更換主廚，而不干擾整體的用餐體驗。同樣地，在軟體中，Separated Interface 模式將介面與其實作解耦，讓實作的變更與變化不會影響依賴該介面的用戶端程式碼。

簡單來說

> 將用戶端介面定義得與其實作分離，以實現彈性且可互換的元件。

循序圖

![Separated Interface 循序圖](./etc/separated-interface-sequence-diagram.png)

## Java 中 Separated Interface 模式的程式範例

Java 的 Separated Interface 設計模式是一種重要的軟體架構策略，它提倡將介面定義與其實作分離，這對於提升系統的彈性與可擴展性至關重要。這讓用戶端完全不需要知道實作，促進鬆散耦合並提升彈性。

在給定的程式碼中，`InvoiceGenerator` 類別是使用 `TaxCalculator` 介面來計算稅額的用戶端。`TaxCalculator` 介面由兩個類別實作：`ForeignTaxCalculator` 與 `DomesticTaxCalculator`。這些實作在執行期被注入 `InvoiceGenerator` 類別，展示了 Separated Interface 模式。

讓我們拆解這段程式碼：

首先，我們有 `TaxCalculator` 介面。這個介面定義了單一方法 `calculate`，它接收一個金額並回傳計算出的稅額。

```java
public interface TaxCalculator {
  double calculate(double amount);
}
```

接著，我們有兩個類別 `ForeignTaxCalculator` 與 `DomesticTaxCalculator`，它們實作了 `TaxCalculator` 介面。這些類別提供了稅額計算的具體邏輯。

```java
public class ForeignTaxCalculator implements TaxCalculator {
  public static final double TAX_PERCENTAGE = 60;

  @Override
  public double calculate(double amount) {
    return amount * TAX_PERCENTAGE / 100.0;
  }
}

public class DomesticTaxCalculator implements TaxCalculator {
  public static final double TAX_PERCENTAGE = 20;

  @Override
  public double calculate(double amount) {
    return amount * TAX_PERCENTAGE / 100.0;
  }
}
```

`InvoiceGenerator` 類別是使用 `TaxCalculator` 介面的用戶端。它不知道 `TaxCalculator` 介面的具體實作。它只知道自己有一個可以計算稅額的 `TaxCalculator`。

```java
public class InvoiceGenerator {
  private final TaxCalculator taxCalculator;
  private final double amount;

  public InvoiceGenerator(double amount, TaxCalculator taxCalculator) {
    this.amount = amount;
    this.taxCalculator = taxCalculator;
  }

  public double getAmountWithTax() {
    return amount + taxCalculator.calculate(amount);
  }
}
```

最後，在 `App` 類別中，我們以不同的 `TaxCalculator` 實作建立 `InvoiceGenerator` 的實例。這展示了 Separated Interface 模式如何讓我們在執行期注入不同的實作。

```java
public class App {
  public static final double PRODUCT_COST = 50.0;

  public static void main(String[] args) {
    var internationalProductInvoice = new InvoiceGenerator(PRODUCT_COST, new ForeignTaxCalculator());
    LOGGER.info("Foreign Tax applied: {}", "" + internationalProductInvoice.getAmountWithTax());

    var domesticProductInvoice = new InvoiceGenerator(PRODUCT_COST, new DomesticTaxCalculator());
    LOGGER.info("Domestic Tax applied: {}", "" + domesticProductInvoice.getAmountWithTax());
  }
}
```

主控台輸出：

```
11:38:53.208 [main] INFO com.iluwatar.separatedinterface.App -- Foreign Tax applied: 80.0
11:38:53.210 [main] INFO com.iluwatar.separatedinterface.App -- Domestic Tax applied: 60.0
```

以這種方式，Separated Interface 模式讓我們將元件的介面與其實作解耦，提升彈性與可維護性，使它非常適合動態的 Java 應用程式環境。

## 何時在 Java 中使用 Separated Interface 模式

* 當你想將元件的介面與其實作解耦時使用。
* 在大型 Java 系統中特別有效，其中不同團隊負責不同元件，Separated Interface 模式能確保順暢整合與更容易的維護。
* 當實作可能隨時間改變，或在不同部署之間有所差異時最為理想。

## Separated Interface 模式教學

* [Separated Interface Design Pattern Explained (Ram N Java)](https://www.youtube.com/watch?v=d3k-hOA7k2Y)

## Separated Interface 模式在 Java 中的真實應用

* Java 的 JDBC（Java Database Connectivity）API 將用戶端介面與資料庫驅動程式實作分離。
* Java 中的遠端方法呼叫（Remote Method Invocation，RMI），其中用戶端與伺服器介面是與實作分開定義的。

## Separated Interface 模式的好處與取捨

好處：

* 讓多個實作能共存，提升彈性。
* 允許使用模擬實作，方便測試。
* 將變更隔離到程式碼的特定部分，改善可維護性。

取捨：

* 初始設定可能更複雜。
* 可能導致程式碼庫中類別與介面的數量增加。

## 相關的 Java 設計模式

* [Adapter](https://java-design-patterns.com/patterns/adapter/)：將一個介面轉接成另一個介面，可與 Separated Interface 一起使用，以整合不同的實作。
* [Bridge](https://java-design-patterns.com/patterns/bridge/)：將物件的介面與其實作分離，與 Separated Interface 類似，但通常套用於較大規模的架構問題。
* [Dependency Injection](https://java-design-patterns.com/patterns/dependency-injection/)：常用於注入 separated interface 的實作，促進鬆散耦合。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Pattern-Oriented Software Architecture Volume 1: A System of Patterns](https://amzn.to/3xZ1ELU)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Separated Interface (Martin Fowler)](https://www.martinfowler.com/eaaCatalog/separatedInterface.html)
