---
title: "Java Strangler Pattern：以增量更新現代化舊系統"
shortTitle: Strangler
description: "探索 Java 的 Strangler 設計模式，這是一種在不造成中斷的情況下增量現代化舊系統的策略方法。了解它如何促進向新架構的順暢轉換，附真實世界應用與程式碼範例。"
category: Structural
language: zh-TW
tag:
  - Migration
  - Modernization
  - Refactoring
---

## 別名

* Strangler Fig

## Strangler 設計模式的意圖

Strangler Pattern 透過在舊系統旁建立新系統，增量取代舊系統，最終扼殺舊系統。使用這個模式能提供從舊系統到新系統的無縫轉換。

## Strangler Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個都市規劃部門決定現代化一座對每日通勤至關重要的舊橋。與其拆除舊橋並造成重大中斷，他們在舊橋旁建一座新的現代橋。隨著新橋的各個部分完成，交通逐漸從舊橋改道到新橋。最終，全部交通流量都移到新橋，舊橋則被除役或拆除。這樣一來，轉換順暢，城市的日常活動受到的影響最小。這種做法呼應了 Strangler 設計模式，其中舊系統被新系統增量取代，確保轉換期間持續運作。

用白話來說

> Strangler 設計模式透過在舊系統旁開發新系統並逐步遷移功能，增量取代舊系統，直到舊系統被完全取代。

Wikipedia 說

> Strangler 設計模式涉及透過逐步以新系統取代舊系統，增量遷移舊系統。它以新程式碼包裝舊程式碼，重新導向或記錄舊程式碼的使用，以確保無縫轉換。這個模式以絞殺榕植物命名，這種植物會圍繞宿主樹生長，最終完全取代它。它特別適用於以最小風險與中斷，現代化單體應用程式並將其轉換為微服務架構。

流程圖

![Strangler 流程圖](./etc/strangler-flowchart.png)

## Java Strangler Pattern 的程式範例

Java 中的 Strangler 設計模式是一種軟體設計模式，透過逐步以新的應用程式與服務取代特定功能，增量遷移舊系統。隨著舊系統的功能被取代，新系統最終取代舊系統的全部功能，扼殺舊系統，讓你可以將其除役。

在提供的程式碼中，我們有一個 Strangler pattern 實際運作的範例。`OldArithmetic` 類別代表舊系統，而 `HalfArithmetic` 與 `NewArithmetic` 類別代表不同開發階段的新系統。

讓我們拆解程式碼，了解 Strangler pattern 如何實作。

```java
public class OldArithmetic {
  private final OldSource source;

  public OldArithmetic(OldSource source) {
    this.source = source;
  }

  // The sum and mul methods represent the functionality of the legacy system.
  public int sum(int... nums) {
    return source.accumulateSum(nums);
  }

  public int mul(int... nums) {
    return source.accumulateMul(nums);
  }
}
```

`OldArithmetic` 類別代表舊系統。它有兩個方法 `sum` 與 `mul`，它們相依於 `OldSource` 類別。

```java
public class HalfArithmetic {
  private final HalfSource newSource;
  private final OldSource oldSource;

  public HalfArithmetic(HalfSource newSource, OldSource oldSource) {
    this.newSource = newSource;
    this.oldSource = oldSource;
  }

  // The sum method has been migrated to use the new source.
  public int sum(int... nums) {
    return newSource.accumulateSum(nums);
  }

  // The mul method still uses the old source.
  public int mul(int... nums) {
    return oldSource.accumulateMul(nums);
  }

  // The ifHasZero method is a new feature added in the new system.
  public boolean ifHasZero(int... nums) {
    return !newSource.ifNonZero(nums);
  }
}
```

`HalfArithmetic` 類別代表遷移過程中的系統。它同時相依於 `OldSource` 與 `HalfSource` 類別。`sum` 方法已遷移為使用新來源，而 `mul` 方法仍使用舊來源。`ifHasZero` 方法是新系統中新增的功能。

```java
public class NewArithmetic {
  private final NewSource source;

  public NewArithmetic(NewSource source) {
    this.source = source;
  }

  // All methods now use the new source.
  public int sum(int... nums) {
    return source.accumulateSum(nums);
  }

  public int mul(int... nums) {
    return source.accumulateMul(nums);
  }

  public boolean ifHasZero(int... nums) {
    return !source.ifNonZero(nums);
  }
}
```

`NewArithmetic` 類別代表遷移過程之後的系統。它只相依於 `NewSource` 類別。所有方法現在都使用新來源。

以下是執行我們範例的 `main` 方法。

```java
public static void main(final String[] args) {
    final var nums = new int[]{1, 2, 3, 4, 5};
    //Before migration
    final var oldSystem = new OldArithmetic(new OldSource());
    oldSystem.sum(nums);
    oldSystem.mul(nums);
    //In process of migration
    final var halfSystem = new HalfArithmetic(new HalfSource(), new OldSource());
    halfSystem.sum(nums);
    halfSystem.mul(nums);
    halfSystem.ifHasZero(nums);
    //After migration
    final var newSystem = new NewArithmetic(new NewSource());
    newSystem.sum(nums);
    newSystem.mul(nums);
    newSystem.ifHasZero(nums);
  }
```

主控台輸出：

```
13:02:25.030 [main] INFO com.iluwatar.strangler.OldArithmetic -- Arithmetic sum 1.0
13:02:25.032 [main] INFO com.iluwatar.strangler.OldSource -- Source module 1.0
13:02:25.032 [main] INFO com.iluwatar.strangler.OldArithmetic -- Arithmetic mul 1.0
13:02:25.032 [main] INFO com.iluwatar.strangler.OldSource -- Source module 1.0
13:02:25.032 [main] INFO com.iluwatar.strangler.HalfArithmetic -- Arithmetic sum 1.5
13:02:25.032 [main] INFO com.iluwatar.strangler.HalfSource -- Source module 1.5
13:02:25.033 [main] INFO com.iluwatar.strangler.HalfArithmetic -- Arithmetic mul 1.5
13:02:25.033 [main] INFO com.iluwatar.strangler.OldSource -- Source module 1.0
13:02:25.033 [main] INFO com.iluwatar.strangler.HalfArithmetic -- Arithmetic check zero 1.5
13:02:25.033 [main] INFO com.iluwatar.strangler.HalfSource -- Source module 1.5
13:02:25.034 [main] INFO com.iluwatar.strangler.NewArithmetic -- Arithmetic sum 2.0
13:02:25.034 [main] INFO com.iluwatar.strangler.NewSource -- Source module 2.0
13:02:25.034 [main] INFO com.iluwatar.strangler.NewArithmetic -- Arithmetic mul 2.0
13:02:25.034 [main] INFO com.iluwatar.strangler.NewSource -- Source module 2.0
13:02:25.034 [main] INFO com.iluwatar.strangler.NewArithmetic -- Arithmetic check zero 2.0
13:02:25.035 [main] INFO com.iluwatar.strangler.NewSource -- Source module 2.0
```

這是 Strangler pattern 的典型範例。舊系統（`OldArithmetic`）逐漸被新系統（`HalfArithmetic` 與 `NewArithmetic`）取代。新系統增量開發，在每個階段，它扼殺舊系統的一部分，直到舊系統被完全取代。

## 何時在 Java 中使用 Strangler Pattern

* 當你需要增量取代單體或舊系統時使用。
* 適合因風險或複雜度而無法一次取代系統的情境。
* 適合你需要在確保持續運作的同時，現代化應用程式部分功能的情況。
* 非常適合需要零停機更新的應用程式，Strangler pattern 支援複雜 Java 系統中的增量更新。

## Strangler Pattern Java 教學

* [Legacy Application Strangulation: Case Studies (Paul Hammant)](https://paulhammant.com/2013/07/14/legacy-application-strangulation-case-studies/)

## Java Strangler Pattern 的真實世界應用

* 以微服務架構取代舊的單體應用程式。
* 從地端系統轉換到雲端系統。
* 在不停機的情況下，增量地從舊資料庫綱要遷移到新綱要。

## Strangler Pattern 的效益與取捨

效益：

* 透過允許逐步取代，降低風險。
* 在遷移期間實現持續交付與運作。
* 允許在完全取代之前，測試與驗證新元件。

取捨：

* 需要管理新舊系統之間的互動，這可能很複雜。
* 可能因新舊系統共存而引入暫時的效能負擔。
* 因整合需求，可能增加初期開發時間。

## 相關 Java 設計模式

* [Adapter](https://java-design-patterns.com/patterns/adapter/)：用於在轉換期間讓新系統與舊系統互動。
* [Facade](https://java-design-patterns.com/patterns/facade/)：可以為新舊系統提供統一介面，簡化用戶端互動。
* 微服務：在許多套用 Strangler Pattern 的情況下，這是目標架構。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Refactoring: Improving the Design of Existing Code](https://amzn.to/3TVEgaB)
* [Strangler pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/patterns/strangler)
