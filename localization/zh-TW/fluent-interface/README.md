---
title: "Java 流暢介面模式：以流暢 API 提升程式碼表達力"
shortTitle: 流暢介面
description: "了解如何在 Java 中實作流暢介面設計模式。透過實際範例探索方法串連與流暢 API，並提升程式碼的可讀性與可維護性。"
category: Behavioral
language: zh-TW
tag: 
  - API design
  - Code simplification
  - Decoupling
  - Object composition
  - Reactive
---

## 又稱為

* 流暢 API
* 方法串連

## 流暢介面設計模式的目的

流暢介面模式的主要目標，是透過串連方法呼叫（通常稱為方法串連）提供容易閱讀且流暢的 API。這種方式非常適合逐步建構複雜物件，並改善整體開發者體驗。

## 流暢介面模式的詳細說明與真實世界範例

真實世界範例

> 想像你在咖啡店逐步客製化你的訂單。這種方式類似 Java 中流暢介面設計模式的運作方式，讓你能串連方法呼叫，依序建構與設定物件。你不是一次把所有需求都告訴咖啡師，而是以自然流暢的方式逐步指定每一項客製化。例如，你可能會說：「我要一杯大杯咖啡，加兩份濃縮咖啡，不要糖，最後加上杏仁奶。」這種方式類似流暢介面設計模式，讓你在程式碼中串連方法呼叫，以易讀且直觀的方式設定物件。正如你依序指定咖啡訂單的每一部分，流暢介面也讓你能串連方法呼叫，逐步在程式碼中建構與設定物件。

簡單來說

> 流暢介面模式為程式碼提供容易閱讀的流暢介面。

維基百科指出

> 在軟體工程中，流暢介面是一種物件導向 API，其設計大量依賴方法串連。它的目標是透過建立領域特定語言（DSL）來提升程式碼的可讀性。

循序圖

![流暢介面循序圖](./etc/fluent-interface-sequence-diagram.png)

## Java 流暢介面模式的程式範例

我們需要從清單中依不同條件挑選數字。這正是運用流暢介面模式、提供易讀且容易使用的開發者體驗的好機會。

本範例提供了 `FluentIterable` 介面的兩種實作。

```java
public interface FluentIterable<E> extends Iterable<E> {

  FluentIterable<E> filter(Predicate<? super E> predicate);

  Optional<E> first();

  FluentIterable<E> first(int count);

  Optional<E> last();

  FluentIterable<E> last(int count);

  <T> FluentIterable<T> map(Function<? super E, T> function);

  List<E> asList();

  static <E> List<E> copyToList(Iterable<E> iterable) {
    var copy = new ArrayList<E>();
    iterable.forEach(copy::add);
    return copy;
  }
}
```

`SimpleFluentIterable` 會立即求值，對真實世界應用程式而言成本過高。

```java
public class SimpleFluentIterable<E> implements FluentIterable<E> {
  // ...
}
```

`LazyFluentIterable` 則在終止操作時才求值。

```java
public class LazyFluentIterable<E> implements FluentIterable<E> {
  // ...
}
```

它們的用法以一個簡單的數字清單示範，該清單會被篩選、轉換並收集。之後會印出結果。

```java
public static void main(String[] args) {

    var integerList = List.of(1, -61, 14, -22, 18, -87, 6, 64, -82, 26, -98, 97, 45, 23, 2, -68);

    prettyPrint("The initial list contains: ", integerList);

    var firstFiveNegatives = SimpleFluentIterable
            .fromCopyOf(integerList)
            .filter(negatives())
            .first(3)
            .asList();
    prettyPrint("The first three negative values are: ", firstFiveNegatives);


    var lastTwoPositives = SimpleFluentIterable
            .fromCopyOf(integerList)
            .filter(positives())
            .last(2)
            .asList();
    prettyPrint("The last two positive values are: ", lastTwoPositives);

    SimpleFluentIterable
            .fromCopyOf(integerList)
            .filter(number -> number % 2 == 0)
            .first()
            .ifPresent(evenNumber -> LOGGER.info("The first even number is: {}", evenNumber));


    var transformedList = SimpleFluentIterable
            .fromCopyOf(integerList)
            .filter(negatives())
            .map(transformToString())
            .asList();
    prettyPrint("A string-mapped list of negative numbers contains: ", transformedList);


    var lastTwoOfFirstFourStringMapped = LazyFluentIterable
            .from(integerList)
            .filter(positives())
            .first(4)
            .last(2)
            .map(number -> "String[" + number + "]")
            .asList();
    prettyPrint("The lazy list contains the last two of the first four positive numbers "
            + "mapped to Strings: ", lastTwoOfFirstFourStringMapped);

    LazyFluentIterable
            .from(integerList)
            .filter(negatives())
            .first(2)
            .last()
            .ifPresent(number -> LOGGER.info("Last amongst first two negatives: {}", number));
}
```

程式輸出：

```
08:50:08.260 [main] INFO com.iluwatar.fluentinterface.app.App -- The initial list contains: 1, -61, 14, -22, 18, -87, 6, 64, -82, 26, -98, 97, 45, 23, 2, -68.
08:50:08.265 [main] INFO com.iluwatar.fluentinterface.app.App -- The first three negative values are: -61, -22, -87.
08:50:08.265 [main] INFO com.iluwatar.fluentinterface.app.App -- The last two positive values are: 23, 2.
08:50:08.266 [main] INFO com.iluwatar.fluentinterface.app.App -- The first even number is: 14
08:50:08.267 [main] INFO com.iluwatar.fluentinterface.app.App -- A string-mapped list of negative numbers contains: String[-61], String[-22], String[-87], String[-82], String[-98], String[-68].
08:50:08.270 [main] INFO com.iluwatar.fluentinterface.app.App -- The lazy list contains the last two of the first four positive numbers mapped to Strings: String[18], String[6].
08:50:08.270 [main] INFO com.iluwatar.fluentinterface.app.App -- Last amongst first two negatives: -22
```

## 何時在 Java 中使用流暢介面模式

在以下情況使用 Java 流暢介面模式：

* 設計被大量使用、且用戶端程式碼可讀性非常重要的 API 時。
* 逐步建構複雜物件，且需要讓程式碼更直觀、更不易出錯時。
* 提升程式碼清晰度並減少樣板程式碼，特別是在設定與物件建構情境中。

## Java 流暢介面模式教學

* [An Approach to Internal Domain-Specific Languages in Java (InfoQ)](http://www.infoq.com/articles/internal-dsls-java)

## Java 流暢介面模式的真實世界應用

* [Java 8 Stream API](http://www.oracle.com/technetwork/articles/java/ma14-java-se-8-streams-2177646.html)
* [Google Guava FluentIterable](https://github.com/google/guava/wiki/FunctionalExplained)
* [JOOQ](http://www.jooq.org/doc/3.0/manual/getting-started/use-cases/jooq-as-a-standalone-sql-builder/)
* [Mockito](http://mockito.org/)
* [Java Hamcrest](http://code.google.com/p/hamcrest/wiki/Tutorial)
* Apache Camel 等函式庫中用於整合工作流程的建構器。

## 流暢介面模式的優點與取捨

優點：

* 在 Java 專案中採用流暢介面模式，能顯著提升程式碼的可讀性與可維護性。
* 鼓勵建構不可變物件，因為方法通常會回傳新的實例。
* 減少對變數的需求，因為上下文會保留在串連中。

取捨：

* 對不熟悉此模式的人而言，可能導致程式碼較不直觀。
* 由於方法呼叫串連在一起，除錯可能具有挑戰性。
* 過度使用可能導致複雜且難以維護的程式碼結構。

## 相關的 Java 設計模式

* [建造者](https://java-design-patterns.com/patterns/builder/)：通常使用流暢介面來逐步建構物件。建造者模式專注於建構複雜物件，而流暢介面則強調方法串連機制。
* [責任鏈](https://java-design-patterns.com/patterns/chain-of-responsibility/)：流暢介面可視為責任鏈的一種特定運用，其中串連中的每個方法處理任務的一部分，再委派給下一個方法。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3UrXkh2)
* [Domain Specific Languages](https://amzn.to/3R1UYDA)
* [Effective Java](https://amzn.to/4d4azvL)
* [Java Design Pattern Essentials](https://amzn.to/44bs6hG)
* [Fluent Interface (Martin Fowler)](http://www.martinfowler.com/bliki/FluentInterface.html)
