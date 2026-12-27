---
title: "Java 的 Monad 模式：掌握函數式程式設計範式"
shortTitle: Monad
description: "了解如何在 Java 中實作 Monad 設計模式以進行函數式程式設計。探索其優點、真實世界範例與最佳實務，以提升程式碼可讀性與錯誤處理。"
category: Functional
language: zh-TW
tag:
  - Abstraction
  - Accumulation
  - Decoupling
  - Encapsulation
  - Functional decomposition
  - Generic
  - Idiom
  - Instantiation
  - Interface
  - Layered architecture
  - Object composition
---

## 別名

* Computation Wrapper（計算包裝器）
* Monadic Interface（Monad 介面）

## Monad 設計模式的意圖

Java 中的 Monad 設計模式提供了一種機制，用來封裝計算或副作用，允許串接運算，同時以無副作用的方式管理上下文與資料流。

## Monad 模式的詳細說明與真實世界範例

真實世界範例

> 以餐廳點餐流程為例，思考 Java 中 Monad 的真實世界範例。這種封裝與串接允許乾淨、受錯誤管理的進程，類似於 Monad 在函數式程式設計中處理資料與運算的方式。在這個情境中，選擇主菜、添加配菜與選擇飲料的每個步驟，都可以視為一個 Monad 運算。每個運算都封裝了訂單的目前狀態（例如已選擇主菜），並允許進行下一個選擇（例如選擇配菜），而不需要向顧客暴露整個訂單細節的複雜性。
>
> 就像函數式 Monad 一樣，如果任何步驟失敗（例如某道菜無法供應），整個流程都可以停止或轉向，而不需要拋出例外，維持順暢的流程。這種封裝與串接允許從選擇主菜到完成整份餐點訂單的乾淨、受錯誤管理的進程，類似於 Monad 在函數式程式設計中處理資料與運算的方式。這種做法確保一致的體驗，其中每個選擇都以受控的方式建立在前一個選擇之上。

白話說明

> Monad 模式確保每個運算都會執行，不論先前的運算成功或失敗。

維基百科的說法

> 在函數式程式設計中，Monad 是一種結構，它結合程式片段（函數），並將其回傳值包裝在一個具有額外計算的型別中。除了定義包裝用的 Monad 型別之外，Monad 還定義了兩個運算子：一個用來將值包裝進 Monad 型別，另一個用來組合輸出 Monad 型別值的函數（這些稱為 Monad 函數）。通用型語言使用 Monad 來減少常見運算所需的樣板程式碼（例如處理未定義的值或可能失敗的函數，或封裝簿記程式碼）。函數式語言使用 Monad 將複雜的函數序列轉換為簡潔的管線，抽象化控制流與副作用。

流程圖

![Monad 流程圖](./etc/monad-flowchart.png)

## Java 中 Monad 模式的程式範例

以下是 Monad 在 Java 中的實作。`Validator` 類別封裝了一個物件，並以 Monad 的方式執行驗證步驟，展示 Monad 模式在錯誤處理與狀態管理方面的優點。

```java
public class Validator<T> {
  private final T obj;
  private final List<Throwable> exceptions = new ArrayList<>();

   private Validator(T obj) {
    this.obj = obj;
  }
  public static <T> Validator<T> of(T t) {
    return new Validator<>(Objects.requireNonNull(t));
  }

  public Validator<T> validate(Predicate<? super T> validation, String message) {
    if (!validation.test(obj)) {
      exceptions.add(new IllegalStateException(message));
    }
    return this;
  }

  public <U> Validator<T> validate(
      Function<? super T, ? extends U> projection,
      Predicate<? super U> validation,
      String message
  ) {
    return validate(projection.andThen(validation::test)::apply, message);
  }

  public T get() throws IllegalStateException {
    if (exceptions.isEmpty()) {
      return obj;
    }
    var e = new IllegalStateException();
    exceptions.forEach(e::addSuppressed);
    throw e;
  }
}
```

接著我們定義一個列舉 `Sex`。

```java
public enum Sex {
  MALE, FEMALE
}
```

現在我們可以介紹 `User`。

```java
public record User(String name, int age, Sex sex, String email) {
}
```

最後，使用 `Validator` Monad 驗證一個 `User` 物件的姓名、電子郵件與年齡。

```java
public static void main(String[] args) {
    var user = new User("user", 24, Sex.FEMALE, "foobar.com");
    LOGGER.info(Validator.of(user).validate(User::name, Objects::nonNull, "name is null")
        .validate(User::name, name -> !name.isEmpty(), "name is empty")
        .validate(User::email, email -> !email.contains("@"), "email doesn't contains '@'")
        .validate(User::age, age -> age > 20 && age < 30, "age isn't between...").get()
        .toString());
}
```

主控台輸出：

```
15:06:17.679 [main] INFO com.iluwatar.monad.App -- User[name=user, age=24, sex=FEMALE, email=foobar.com]
```

## 何時在 Java 中使用 Monad 模式

Monad 設計模式適用於以下情況：

* 需要一致且統一的錯誤處理，而不依賴例外，特別是在函數式程式設計範式中。
* 非同步計算需要清晰且可維護的串接。
* 狀態需要在函數式流程中被管理與封裝。
* 相依性與延遲評估需要乾淨且有效率地處理。

## Monad 模式 Java 教學

* [Design Pattern Reloaded (Remi Forax)](https://youtu.be/-k2X7guaArU)

## Monad 模式在 Java 中的真實世界應用

* Java 標準函式庫中的 Optional，用於處理值可能不存在的情況。
* Stream，用於建構函數式管線以操作集合。
* Vavr 等框架透過提供 Monad 結構來增強 Java 中的函數式程式設計，以提升程式碼可維護性。

## Monad 模式的優點與取捨

優點：

* 提升程式碼可讀性並減少樣板程式碼。
* 鼓勵宣告式程式設計風格。
* 促進不可變性與執行緒安全。
* 簡化複雜的錯誤處理與狀態管理。

取捨：

* 對不熟悉函數式程式設計的開發者來說可能具有挑戰性。
* 由於額外的抽象層，可能帶來效能負擔。
* 由於運算流程較不透明，偵錯可能較困難。

## 相關 Java 設計模式

與 Java 中 Monad 相關的設計模式包括：

* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：相似之處在於它有助於實例化 Monad，封裝物件建立邏輯。
* [Command](https://java-design-patterns.com/patterns/command/)：同樣封裝運算，但 Monad 還加入了上下文管理。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：動態增強功能，而 Monad 則使用靜態型別以確保一致的可組合性。

## 參考資料與致謝

* [Functional Programming in Java](https://amzn.to/3JUIc5Q)
* [Java 8 in Action: Lambdas, Streams, and functional-style programming](https://amzn.to/3QCmGXs)
* [Real-World Software Development: A Project-Driven Guide to Fundamentals in Java](https://amzn.to/4btoN7U)
* [Monad (functional programming) (Wikipedia)](https://en.wikipedia.org/wiki/Monad_(functional_programming))
