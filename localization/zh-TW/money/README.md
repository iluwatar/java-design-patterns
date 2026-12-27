---
title: "Java 的 Money 模式：封裝貨幣值並確保幣別一致性"
shortTitle: Money
description: "了解 Java 的 Money 設計模式如何確保幣別安全、精確度處理，以及可維護的金融運算。探索此模式的範例、適用情境與優點。"
category: Structural
language: zh-TW
tag:
    - Business
    - Domain
    - Encapsulation
    - Immutable
---

## 別名

* Monetary Value Object（貨幣值物件）

## Money 設計模式的意圖

將貨幣值及其相關聯的幣別封裝在一個領域專屬的物件中。

## Money 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個線上禮物卡系統，每張禮物卡都持有特定幣別的餘額。系統不使用浮點數值來表示餘額，而是使用 Money 物件精確追蹤金額與幣別。每當有人使用禮物卡時，系統都會以精確的計算更新餘額，避免浮點數捨入誤差，確保領域邏輯保持一致且準確。

白話說明

> Money 模式封裝了金額與其幣別，確保金融運算精確、一致且易於維護。

維基百科的說法

> Money 設計模式封裝了貨幣值及其幣別，允許安全的算術運算與換算，同時在金融計算中保持準確性與一致性。

心智圖

![Money 模式心智圖](./etc/money-mind-map.png)

流程圖

![Money 模式流程圖](./etc/money-flowchart.png)

## Java 中 Money 模式的程式範例

在這個範例中，我們建立一個 `Money` 類別，示範如何將貨幣值連同其幣別一起封裝。這種做法有助於避免浮點數不精確的問題，確保算術運算以一致的方式處理，並提供一種以領域為核心、清晰的貨幣處理方式。

```java
@AllArgsConstructor
@Getter
public class Money {
    private double amount;
    private String currency;

    public Money(double amnt, String curr) {
        this.amount = amnt;
        this.currency = curr;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public void addMoney(Money moneyToBeAdded) throws CannotAddTwoCurrienciesException {
        if (!moneyToBeAdded.getCurrency().equals(this.currency)) {
            throw new CannotAddTwoCurrienciesException("You are trying to add two different currencies");
        }
        this.amount = roundToTwoDecimals(this.amount + moneyToBeAdded.getAmount());
    }

    public void subtractMoney(Money moneyToBeSubtracted) throws CannotSubtractException {
        if (!moneyToBeSubtracted.getCurrency().equals(this.currency)) {
            throw new CannotSubtractException("You are trying to subtract two different currencies");
        } else if (moneyToBeSubtracted.getAmount() > this.amount) {
            throw new CannotSubtractException("The amount you are trying to subtract is larger than the amount you have");
        }
        this.amount = roundToTwoDecimals(this.amount - moneyToBeSubtracted.getAmount());
    }

    public void multiply(int factor) {
        if (factor < 0) {
            throw new IllegalArgumentException("Factor must be non-negative");
        }
        this.amount = roundToTwoDecimals(this.amount * factor);
    }

    public void exchangeCurrency(String currencyToChangeTo, double exchangeRate) {
        if (exchangeRate < 0) {
            throw new IllegalArgumentException("Exchange rate must be non-negative");
        }
        this.amount = roundToTwoDecimals(this.amount * exchangeRate);
        this.currency = currencyToChangeTo;
    }
}
```

將所有與貨幣相關的邏輯封裝在單一類別中，可以降低混用不同幣別的風險、提升程式碼庫的清晰度，並方便未來的修改，例如新增幣別或調整捨入規則。這個模式最終強化了領域模型，將貨幣視為一個獨立的概念，而不只是另一個數值。

## 何時使用 Money 模式

* 當金融計算或貨幣操作是商業邏輯的一部分時
* 當需要精確處理幣別金額，以避免浮點數不精確的問題時
* 當希望採用領域驅動設計原則與強型別時

## Money 模式在 Java 中的真實世界應用

* Java 中的 JSR 354（Java Money and Currency）函式庫
* 電子商務與會計系統中的自訂領域模型

## Money 模式的優點與取捨

優點

* 提供單一、型別安全的貨幣金額與幣別表示方式
* 鼓勵封裝相關運算，例如加法、減法與格式化
* 透過使用整數或專門的十進位函式庫，避免浮點數誤差

取捨

* 需要額外的類別與基礎設施來處理幣別換算與格式化
* 在執行大量貨幣運算時，可能帶來效能負擔

## 相關設計模式

* [Value Object](https://java-design-patterns.com/patterns/value-object/)：Money 通常是領域驅動設計中值物件的典型範例。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3wlDrze)
* [Implementing Domain-Driven Design](https://amzn.to/4dmBjrB)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
