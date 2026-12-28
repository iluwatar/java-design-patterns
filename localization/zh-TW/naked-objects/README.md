---
title: "Java 中的 Naked Objects 模式：運用領域物件動態產生使用者介面"
shortTitle: Naked Objects
description: “探索 Java 中的 Naked Objects 設計模式。透過範例與最佳實務，了解如何從領域物件動態建立使用者介面。”
category: Architectural
language: zh-TW
tag:
  - Architecture
  - Business
  - Decoupling
  - Domain
  - Enterprise patterns
  - Instantiation
  - Object composition
  - Persistence
---

## 又稱為

* Transparent Objects

## Naked Objects 設計模式的意圖

透過直接呈現所有業務物件，並從這些定義自動建立使用者介面，讓可維護的系統能快速開發。對於希望讓使用者介面與領域模型無縫對齊的開發者來說，Naked Objects 設計模式至關重要。

## 以實際範例詳細說明 Naked Objects 模式

實際範例

> 在 Naked Objects 設計模式中，一家公司可能會開發一套顧客關係管理（CRM）系統，其中每個業務物件，例如「Customer」、「Order」與「Product」，都被直接呈現。這讓使用者介面能以最少的開發者介入，動態且具適應性地反映底層的領域模型。使用者介面會根據這些領域物件自動產生，讓業務代表能查看與編輯顧客資訊、追蹤訂單，並管理庫存，而不需要另外設計的使用者介面。
>
> 這種做法確保業務邏輯或領域模型的任何變更，都會立即反映在使用者介面上，大幅減少開發與維護時間。舉例來說，如果在「Customer」物件上新增一個「Loyalty Points」欄位來追蹤獎勵，這個欄位會自動出現在 CRM 的使用者介面中，不需要額外的使用者介面開發。這讓系統保持彈性，並與不斷演進的業務需求緊密對齊。

簡單來說

> Naked Objects 設計模式會從領域物件自動產生使用者介面，透過確保使用者介面直接反映底層的業務模型，讓開發快速且容易維護。

Wikipedia 的說法

> Naked Objects 是軟體工程中使用的一種架構模式。它由三個原則定義：
>
> 1. 所有業務邏輯都應該封裝在領域物件上。這個原則並非 Naked Objects 獨有；它代表對封裝的強烈堅持。
> 2. 使用者介面應該是領域物件的直接呈現，所有使用者操作都由建立、取得或呼叫領域物件上的方法組成。這個原則也並非 Naked Objects 獨有：它是物件導向使用者介面的一種詮釋。
>
> Naked Objects 模式的創新之處，在於將第 1 與第 2 個原則結合成第 3 個原則：3. 使用者介面應完全從領域物件的定義自動建立。這可以透過反射（reflection）或原始碼產生來完成。

架構圖

![Naked Objects 架構圖](./etc/naked-objects-architecture-diagram.png)


## Java 中 Naked Objects 模式的程式範例

考慮一個簡化的範例，其中領域物件代表書籍與作者。在使用 Naked Objects 模式的 Java 應用程式中，我們定義 `Book` 與 `Author` 等領域物件。這個範例說明 Naked Objects 如何簡化使用者介面的產生與領域物件的操作。

假設我們在 Java 應用程式中有以下領域物件：

````java
@DomainObject
public class Book {
    @Property
    private String title;

    @Property
    private String author;

    @Action
    public void borrow() {
        // Implement borrowing logic here
    }
}

@DomainObject
public class Author {
    @Property
    private String name;

    @Collection
    public List<Book> getBooks() {
        // Implement logic to retrieve books by this author
    }

    @Action
    public Book createBook(String title) {
        // Implement logic to create a new book by this author
    }
}
````

在這個範例中，我們定義了兩個領域物件：`Book` 與 `Author`。`Book` 類別有 `title` 與 `author` 屬性，以及一個借閱書籍的 `borrow` 動作。`Author` 類別有作者 `name` 的屬性、一個他們所寫書籍的集合（`getBooks`），以及一個建立新書的動作（`createBook`）。

透過 Naked Objects 框架或工具，管理書籍與作者的使用者介面可以根據這些領域物件定義自動產生。使用者可以與產生的使用者介面互動，透過友善的介面直接建立、取得、更新與刪除書籍和作者。

以下是如何以程式方式使用這些領域物件來建立書籍與作者，並與它們互動：

```java
var author = new Author();
author.setName("J.K. Rowling");
var book = author.createBook("Harry Potter and the Philosopher's Stone");
book.setAuthor(author);
book.borrow();
var booksByAuthor = author.getBooks();
```

這個範例展示了 Naked Objects 模式如何在 Java 應用程式中，以書籍與作者的領域物件來實作。使用者可以透過產生的使用者介面，直接操作這些領域物件。

## 何時在 Java 中使用 Naked Objects 模式

* 當目標是建立一個系統，讓領域物件能被輕易理解與操作，而不需要明確的使用者介面設計時。
* 對於需要動態、具適應性使用者介面的應用程式，該介面能以最少的開發者介入反映底層的領域模型。

## Naked Objects 模式在 Java 中的實際應用

* 以業務規則與領域邏輯為主的企業應用程式。
* 能從動態且具適應性的使用者介面中受益的系統。

## Naked Objects 模式的優點與取捨

優點：

* 快速開發
* 提升可維護性
* 容易理解領域
* 使用者介面與業務模型對齊

取捨：

* 使用者介面的彈性降低
* 可能過度暴露領域模型
* 依賴框架的能力

## 相關的 Java 設計模式

Active Record：在直接暴露領域模型這一點上相似，但 Active Record 通常也涉及持久化層面。
Domain-Driven Design：同樣著重於領域建模，但沒有 Naked Objects 的自動使用者介面產生功能。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3wlDrze)
* [Naked Objects](https://amzn.to/3yhrfQr)
* [Naked Objects (Richard Pawson)](http://downloads.nakedobjects.net/resources/Pawson%20thesis.pdf)
* [Introducing Apache Isis (Apache Isis)](https://isis.apache.org/versions/1.16.0/pages/downloadable-presentations/resources/downloadable-presentations/IntroducingApacheIsis-notes.pdf)
