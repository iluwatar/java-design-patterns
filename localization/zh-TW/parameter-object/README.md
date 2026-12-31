---
title: "Java 中的 Parameter Object 模式：用結構化資料簡化方法簽名"
shortTitle: Parameter Object
description: "在 Java Design Patterns 探索 Parameter Object 模式。透過真實世界範例與詳細程式碼片段，了解它如何簡化方法簽名、提升可維護性並促進封裝。"
category: Structural
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Decoupling
  - Encapsulation
  - Object composition
---

## 別名

* Argument Object（引數物件）

## Parameter Object 設計模式的意圖

Parameter Object 模式是重要的 Java 設計模式，旨在透過把參數封裝成單一物件來降低方法複雜度，從而改善程式碼可維護性。

## Parameter Object 模式的詳細說明與真實世界範例

真實世界範例

> 想像預訂一個包含機票、飯店與租車的旅遊套裝。旅行社不要求顧客每次都分別提供每個組成部分的細節（機票細節、飯店細節與租車細節），而是請顧客填寫一份封裝所有必要資訊的單一完整表單：
>
> - 機票細節：出發城市、目的地城市、出發日期、回程日期。
> - 飯店細節：飯店名稱、入住日期、退房日期、房型。
> - 租車細節：取車地點、還車地點、租車日期、車型。
> 
> 在這個類比中，完整表單就是參數物件。它把所有相關細節（參數）群組到單一實體中，讓預訂流程更精簡、更易管理。旅行社（方法）只需要處理一份表單（參數物件），不必同時應付多份資訊。

用白話來說

> Parameter Object 模式把多個相關參數封裝成單一物件，以簡化方法簽名並提升程式碼可維護性。

wiki.c2.com 說

> 用 ParameterObject 取代 LongParameterList；它是一個物件或結構，其資料成員代表要傳入的引數。

心智圖

![Parameter Object 心智圖](./etc/parameter-object-mind-map.png)

流程圖

![Parameter Object 流程圖](./etc/parameter-object-flowchart.png)

## Java 中 Parameter Object 模式的程式範例

Parameter Object 設計模式是把多個參數群組到單一物件的做法。它簡化方法簽名並提升程式碼可維護性，讓 Java 開發者能精簡複雜的方法呼叫，專注於更乾淨、更易維護的 Java 程式碼。

首先，讓我們看 `ParameterObject` 類別。這個類別封裝搜尋操作所需的參數。它使用 [Builder 模式](https://java-design-patterns.com/patterns/builder/) 讓物件容易建立，即使參數很多也一樣。

```java
public class ParameterObject {

    private final String type;
    private final String sortBy;
    private final SortOrder sortOrder;

    private ParameterObject(Builder builder) {
        this.type = builder.type;
        this.sortBy = builder.sortBy;
        this.sortOrder = builder.sortOrder;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    // getters and Builder class omitted for brevity
}
```

`ParameterObject` 內的 `Builder` 類別提供建構 `ParameterObject` 實例的方式。它有設定每個參數的方法，以及建立 `ParameterObject` 的 `build` 方法。

```java
public static class Builder {

    private String type = "all";
    private String sortBy = "price";
    private SortOrder sortOrder = SortOrder.ASCENDING;

    public Builder withType(String type) {
        this.type = type;
        return this;
    }

    public Builder sortBy(String sortBy) {
        this.sortBy = sortBy;
        return this;
    }

    public Builder sortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
        return this;
    }

    public ParameterObject build() {
        return new ParameterObject(this);
    }
}
```

`SearchService` 類別有一個 `search()` 方法，接收 `ParameterObject` 作為參數。這個方法使用封裝在 `ParameterObject` 中的參數來執行搜尋操作。

```java
public class SearchService {

    public String search(ParameterObject parameterObject) {
        return getQuerySummary(parameterObject.getType(), parameterObject.getSortBy(),
                parameterObject.getSortOrder());
    }

    // getQuerySummary method omitted for brevity
}
```

最後，在 `App` 類別中，我們用它的 builder 建立 `ParameterObject`，然後把它傳給 `SearchService` 的 `search()` 方法。

```java
public class App {

    public static void main(String[] args) {
        ParameterObject params = ParameterObject.newBuilder()
                .withType("sneakers")
                .sortBy("brand")
                .build();
        LOGGER.info(params.toString());
        LOGGER.info(new SearchService().search(params));
    }
}
```

這個範例展示 Parameter Object 模式如何簡化方法簽名並讓程式碼更易維護。它也展示這個模式如何與 Builder 模式結合，讓物件建立更彈性、更易讀。

## 何時使用 Parameter Object 模式

* 方法需要多個在邏輯上屬於同一組的參數。
* 需要降低方法簽名的複雜度。
* 參數可能隨時間演進，在不破壞既有方法簽名的情況下加入更多屬性。
* 把資料透過方法鏈傳遞是有益的。

## Parameter Object 模式 Java 教學

* [Java 有預設參數嗎？（Daniel Olszewski）](http://dolszewski.com/java/java-default-parameters)

## Parameter Object 模式在 Java 中的真實世界應用

* Java 函式庫：許多 Java 框架與函式庫使用這個模式。例如，Java 的 java.util.Calendar 類別有各種方法，其中使用參數物件來代表日期與時間組成部分。
* 企業應用程式：在大型企業系統中，參數物件用來封裝傳給服務或 API 端點的設定資料。

## Parameter Object 模式的優點與取捨

優點：

* 封裝：把相關參數群組到單一物件中，促進封裝。
* 可維護性：當參數需要新增或修改時，減少方法簽名的變更。
* 可讀性：簡化方法簽名，讓程式碼更容易閱讀與理解。
* 可重用性：參數物件可在不同方法間重用，減少冗餘。

取捨：

* 額外負擔：引入參數物件可能增加一些額外負擔，特別是對沒有從這個抽象中明顯受益的簡單方法。
* 複雜度：參數物件的初期建立可能增加複雜度，特別是對初學者而言。

## 相關模式

* [Builder](https://java-design-patterns.com/patterns/builder/)：有助於逐步建立複雜物件，經常與參數物件並用來管理這些物件的建構。
* [Composite](https://java-design-patterns.com/patterns/composite/)：有時與參數物件並用，處理階層式參數資料。
* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：可用來建立參數物件的實例，特別是需要不同參數組合時。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Refactoring: Improving the Design of Existing Code](https://amzn.to/3TVEgaB)
