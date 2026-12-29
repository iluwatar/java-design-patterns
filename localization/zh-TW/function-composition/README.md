---
title: "Java 中的 Function Composition 模式：打造優雅的函式管線"
shortTitle: Function Composition
description: "認識 Java 中的 Function Composition 設計模式。了解如何將較簡單的函式組合成複雜函式，提升程式碼的模組化與可重用性。探索真實世界範例、優點與應用。"
category: Functional
language: zh-TW
tag:
  - Code simplification
  - Composition
  - Functional decomposition
  - Reusability
---

## 別名

* Function Chaining
* Higher-Order Function Wrapping

## Function Composition 設計模式的意圖

將多個小型函式組合成單一操作，依序執行它們，並產生一個新函式作為結果。

## 以真實世界範例詳細說明 Function Composition 模式

真實世界範例

> 想像一間速食餐廳，製作漢堡的過程被拆解成幾個步驟：煎肉餅、烤麵包、加入調味料，以及組裝漢堡。每個步驟都可以看作一個函式。
>
> 在 Function Composition 設計模式中，這些個別步驟（函式）可以組合成完整的漢堡製作流程。每個步驟都保持簡單且可重用。例如，煎烤函式可以重用於製作三明治，或其他需要煎肉餅的餐點。這種模組化方法讓餐廳能透過重用與組合簡單、預先定義的步驟，高效地製作各種菜單品項。

用白話說

> Function Composition 模式允許透過組合較簡單的函式來建構複雜函式，使個別功能更容易管理、測試與重用。

Wikipedia 說

> 函式組合是將簡單函式組合成更複雜函式的行為或機制。如同數學中常見的函式組合，每個函式的結果會作為下一個函式的引數傳入，而最後一個函式的結果就是整體的結果。

循序圖

![Function Composition 循序圖](./etc/function-composition-sequence-diagram.png)

## Java 中 Function Composition 模式的程式範例

在函式程式設計範式中，函式組合是一項強大的技術。例如，在 Java 中，你可以使用高階函式來組合乘法與平方等運算。

使用 Java 的函式介面，我們可以定義簡單函式並將它們組合起來。以下說明函式組合在 Java 中如何運作。

先定義兩個簡單函式。在這個例子中，我們有一個函式 `timesTwo`，將輸入乘以 2；以及一個函式 `square`，將輸入平方：

```java
Function<Integer, Integer> timesTwo = x -> x * 2;
Function<Integer, Integer> square = x -> x * x;
```

接著，我們使用 `FunctionComposer` 類別將這兩個函式組合成一個新函式。`composeFunctions` 方法接受兩個函式作為引數，並回傳一個新函式，也就是輸入函式的組合：

```java
Function<Integer, Integer> composedFunction = FunctionComposer.composeFunctions(timesTwo, square);
```

最後，我們將組合後的函式套用到一個輸入值。在這個例子中，我們將它套用到數字 3。結果是數字 3 乘以 2 後再平方，也就是 36：

```java
public static void main(String[] args) {
    final var logger = LoggerFactory.getLogger(App.class);
    Function<Integer, Integer> timesTwo = x -> x * 2;
    Function<Integer, Integer> square = x -> x * x;

    Function<Integer, Integer> composedFunction = FunctionComposer.composeFunctions(timesTwo, square);

    int result = composedFunction.apply(3);
    logger.info("Result of composing 'timesTwo' and 'square' functions applied to 3 is: " + result);
}
```

這將輸出：

```
Result of composing 'timesTwo' and 'square' functions applied to 3 is: 36
```

這個範例示範了如何使用 Function Composition 模式，透過組合較簡單的函式來建立複雜函式，提升以函式為基礎的邏輯的模組化與可重用性。

## 何時在 Java 中使用 Function Composition 模式

在以下情況使用 Function Composition 模式：

* 當你想在 Java 中透過串連較小、可重用的函式來建構複雜的轉換時。
* 當邏輯最適合以一連串自然銜接、彼此傳遞結果的運算來表達時。
* 當你想透過將每個運算隔離在自己的函式中，來減少程式碼重複並提升可讀性時。

## Function Composition 模式 Java 教學

* [Function Composition in Java (Medium)](https://functionalprogramming.medium.com/function-composition-in-java-beaf39426f52)
* [Functional Programming in Java (Baeldung)](https://www.baeldung.com/java-functional-programming)

## Function Composition 模式在 Java 中的真實世界應用

* Java 的 Stream API，其中 map 與 filter 被組合起來進行資料轉換。
* Google Guava 的 Function 工具。
* 提供函式串連工具的 Apache Commons 函式庫。

## Function Composition 模式的優點與取捨

優點：

* 鼓勵高度模組化且可重用的程式碼。
* 透過將複雜邏輯拆解成較小、可測試的單位來簡化它。
* 使程式碼更具表達力且更容易維護。

取捨：

* 過度串連若做得太過頭，可能降低可讀性。
* 可能因多次函式呼叫而帶來效能負擔。
* 在深度組合的函式管線中，錯誤可能更難追蹤。

## 相關 Java 設計模式

* [Chain of Responsibility](https://java-design-patterns.com/patterns/chain-of-responsibility/) - 兩種模式都允許將處理拆解成一連串步驟，但 Function Composition 著重於函式組合，而非責任委派。
* [Composite](https://java-design-patterns.com/patterns/composite/)：同樣處理組合較小元件，不過它通常關乎物件結構，而非函式運算。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Functional Programming in Java](https://amzn.to/3JUIc5Q)
* [Java 8 in Action: Lambdas, Streams, and functional-style programming](https://amzn.to/3QCmGXs)
