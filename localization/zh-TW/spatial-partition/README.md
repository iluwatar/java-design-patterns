---
title: "Java 中的 Spatial Partition 模式：最佳化空間查詢以提升效能"
shortTitle: Spatial Partition
description: "探索 Java 的 Spatial Partition 設計模式，非常適合最佳化遊戲開發與模擬。了解它如何透過有效率地管理空間中的物件來提升效能，並附範例與實務應用。"
category: Structural
language: zh-TW
tag:
  - Game programming
  - Optimization
  - Performance
  - Resource management
  - Scalability
---

## 又稱為

* Space Partitioning
* Spatial Indexing

## Spatial Partition 設計模式的意圖

有效率地組織空間中大量的物件，以最佳化查詢與操作。

## 以實際範例詳細說明 Spatial Partition 模式

實際範例

> 想像管理一座大型倉庫，其中物品不斷被移動、新增或取回。為了最佳化特定物品的搜尋並有效率地管理空間，倉庫被劃分為不同的區段或區域。每個區域都包含貨架，而每個貨架存放特定類別的物品。
>
> 這種設置類似於軟體中的 Spatial Partition 設計模式，其中將一個大空間（倉庫）劃分為可管理的部分（區域），以最佳化搜尋物品或盤點庫存（空間查詢）等操作。透過這種方式組織倉庫，會更容易定位與管理物品，就如同空間分割有助於有效率地管理和查詢大型空間環境中的物件一樣。

簡單來說

> Spatial Partition 設計模式將物件組織在一個定義好的空間中，以最佳化空間查詢與操作。

Wikipedia 的說法

> Spatial Partition 設計模式，又稱為 Space Partitioning，涉及將空間劃分為互不重疊的區域，以有效率地管理和查詢空間資料。這種方法廣泛用於電腦圖學，特別是最佳化碰撞偵測、光線追蹤，以及渲染包含眾多物件的大型場景等任務。在 Spatial Partition 模式下，將物件組織成 BSP 樹、Quadtree 或 Octree 等階層結構，能實現更有效率的空間查詢，這對於 Java 應用程式中複雜的圖形渲染與碰撞偵測是一項重大優勢。
>
> 例如，在光線追蹤中，空間分割有助於透過縮小搜尋空間，快速判斷一條光線可能與哪些物件相交，從而加快渲染時間。同樣地，在遊戲開發中，Quadtree 可以透過將空間分割成較小的區域，有效率地管理 2D 遊戲環境，促進更快速的碰撞偵測與渲染。

流程圖

![Spatial Partition 流程圖](./etc/spatial-partition-flowchart.png)

## Java 中 Spatial Partition 模式的程式範例

Java 中的 Spatial Partition 設計模式是一種策略性方法，用於處理廣闊遊戲世界或詳細模擬環境中的多個物件，提升查詢效率與操作速度。它讓我們能夠有效率地管理這些物件，並執行碰撞偵測或範圍查詢等操作。這個模式的運作方式是將空間劃分為較小、可管理的區域，而每個物件都與它所屬的區域相關聯。這樣一來，我們就能將操作限制在特定區域內，而不是把每個物件都與其他每個物件逐一檢查。

在提供的程式碼中，我們有一個戰爭遊戲的範例，其中玩家的 position 會在每一幀更新。處理戰場上互動的簡單方法，是把每位玩家的 position 與其他每位玩家的 position 逐一檢查。然而，這種做法包含許多不必要的檢查，檢查的是相距太遠、彼此無法互相影響的玩家。Spatial Partition 模式可以幫助我們最佳化這個操作。

以下是一個簡化版的程式碼，並加入註解來說明 Spatial Partition 模式：

```java
// This is the simple way to handle interactions on the battlefield
// It includes a lot of unnecessary checks between players who are too far apart to influence each other
public void handleMeLee(Unit units[], int numUnits) {
    for (var a = 0; a < numUnits - 1; a++) {
        for (var b = a + 1; b < numUnits; b++) {
            // We check if two units are at the same position
            if (units[a].position() == units[b].position()) {
                // If they are, we handle the attack
                handleAttack(units[a], units[b]);
            }
        }
    }
}
```

上述程式碼的時間複雜度為 O(n^2)，當單位數量很大時可能相當沒有效率。Spatial Partition 模式可以幫助我們降低這個複雜度。

在 Spatial Partition 模式中，我們會將戰場劃分為較小的區域，而每個單位都與它所屬的區域相關聯。當我們需要檢查互動時，只需要檢查同一區域內的單位，大幅減少檢查次數。

以下是這種做法可能呈現的簡化版：

```java
// We first create a spatial partition (e.g., a grid or a quadtree)
SpatialPartition partition = new SpatialPartition();

// We then add each unit to the partition
for (Unit unit : units) {
    partition.add(unit);
}

// When we need to handle interactions, we only check the units within the same region
for (Unit unit : units) {
    List<Unit> nearbyUnits = partition.getUnitsInSameRegion(unit);
    for (Unit nearbyUnit : nearbyUnits) {
        if (unit.position() == nearbyUnit.position()) {
            handleAttack(unit, nearbyUnit);
        }
    }
}
```

在這段程式碼中，`SpatialPartition` 是一個代表空間分割的類別。`add` 方法用於將一個單位加入分割中，而 `getUnitsInSameRegion` 方法用於取得與給定單位位於同一區域的所有單位。這些方法的確切實作會取決於所使用的空間分割類型（例如格線、quadtree 等）。

透過這種方式，我們可以將尋找某個範圍內單位的時間複雜度從 O(n^2) 降低到 O(nlogn)，在單位數量龐大時大幅減少所需的計算量。

## 何時在 Java 中使用 Spatial Partition 模式

* 當在空間環境中管理大量物件時使用，例如在遊戲或模擬中。
* 有助於最佳化空間查詢，例如尋找附近的物件或偵測碰撞。

## Spatial Partition 模式 Java 教學

* [Coding Challenge #98.1: Quadtree - Part 1 (The Coding Train)](https://www.youtube.com/watch?v=OJxEcs0w_kE)

## Spatial Partition 模式在 Java 中的實際應用

* 2D 遊戲中用於碰撞偵測的 Quadtree。
* 3D 環境中用於渲染與物理計算的 Octree。
* 空間資料庫中用於有效率範圍搜尋的 KD-tree。

## Spatial Partition 模式的優點與取捨

優點：

* 空間查詢效能顯著提升。
* 降低管理大型空間中物件的複雜度。
* 隨著物件數量增加，擴展性良好。

取捨：

* 實作複雜度增加。
* 隨著物件移動，可能需要定期重新平衡或重構。

## 相關的 Java 設計模式

* [Composite](https://java-design-patterns.com/patterns/composite/)：有助於管理空間分割中使用的樹等階層式資料結構。
* [Flyweight](https://java-design-patterns.com/patterns/flyweight/)：可用於有效率地管理儲存在空間分割中的物件的記憶體。

## 參考資料與致謝

* [Game Programming Patterns](https://amzn.to/3K96fOn)
* [Introduction to Algorithms](https://amzn.to/4aC5hW0)
* [Real-Time Collision Detection](https://amzn.to/4as9gnW)
* [Spatial Partition (Game Programming Patterns)](http://gameprogrammingpatterns.com/spatial-partition.html)
