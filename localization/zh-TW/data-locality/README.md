---
title: "Java 中的 Data Locality 模式：以高效的資料管理提升效能"
shortTitle: Data Locality
description: "了解 Java 中的 Data Locality 模式，一種透過改善快取利用率並縮短資料存取時間來最佳化效能的技巧。非常適合遊戲開發與高效能運算。"
category: Performance optimization
language: zh-TW
tag:
  - Caching
  - Data access
  - Game programming
  - Memory management
  - Performance
---

## 別名

* 快取友善設計（Cache-Friendly Design）
* 資料導向設計（Data-Oriented Design）

## Data Locality 設計模式的意圖

Data Locality 設計模式旨在透過在記憶體中安排資料、善用空間區域性（spatial locality），來縮短資料存取時間並改善快取利用率。此模式特別適用於高效能運算、即時資料處理與遊戲開發等存取速度至關重要的領域。

## Data Locality 模式的詳細說明與真實世界範例

真實世界範例

> 想像一家超市，商品依照購買模式與類別來擺放以提高效率。正如 Data Locality 模式在記憶體中組織資料以便快速存取，超市也會把經常被購買的商品放在一起、並放在容易取得的區域。這樣的布局能縮短顧客尋找商品的時間，確保相關且熱門的商品近在咫尺，從而提升購物體驗，就像 data locality 能改善快取利用率並降低運算中的存取延遲一樣。

用白話來說

> Data Locality 模式在記憶體中組織資料，確保經常一起被存取的資料彼此相鄰存放，以此減少存取時間並提升效能。這對遊戲引擎與即時資料處理系統等高效能應用至關重要。

心智圖

![Data Locality 心智圖](./etc/data-locality-mind-map.png)

流程圖

![Data Locality 流程圖](./etc/data-locality-flowchart.png)

## Java 中 Data Locality 模式的程式範例

Data Locality 模式是一種旨在透過在記憶體中安排資料、善用空間區域性來提升效能的設計模式。此模式特別適用於高效能運算與遊戲開發等存取速度至關重要的領域。

在 data-locality 模組中，此模式以一個處理大量遊戲實體的遊戲迴圈來示範。這些實體被分解為不同的領域：AI、物理與渲染。

`GameEntity` 類別是代表遊戲實體的主要類別。它包含 `AiComponent`、`PhysicsComponent` 與 `RenderComponent` 物件的陣列。這些元件代表遊戲實體的不同面向。

```java
public class GameEntity {
    private final AiComponent[] aiComponents;
    private final PhysicsComponent[] physicsComponents;
    private final RenderComponent[] renderComponents;
    // Other properties and methods...
}
```

`GameEntity` 類別有一個 start 方法，用來初始化所有元件。

```java
public void start() {
  for (int i = 0; i < numEntities; i++) {
    aiComponents[i] = new AiComponent();
    physicsComponents[i] = new PhysicsComponent();
    renderComponents[i] = new RenderComponent();
  }
}
```

`GameEntity` 類別也有一個 update 方法，用來更新所有元件。此方法示範了 data locality 模式。它不是一次更新單一實體的所有面向（AI、物理與渲染），而是先更新所有實體的同一個面向（例如 AI），再接著處理下一個面向（例如物理）。這種做法能改善快取利用率，因為更新所需的資料更有可能已經在快取中。

```java
public void update() {
  for (int i = 0; i < numEntities; i++) {
    aiComponents[i].update();
  }
  for (int i = 0; i < numEntities; i++) {
    physicsComponents[i].update();
  }
  for (int i = 0; i < numEntities; i++) {
    renderComponents[i].update();
  }
}
```

`Application` 類別包含 main 方法，用來建立 `GameEntity` 物件並啟動遊戲迴圈。

```java
public class Application {
  public static void main(String[] args) {
    var gameEntity = new GameEntity(NUM_ENTITIES);
    gameEntity.start();
    gameEntity.update();
  }
}
```

主控台輸出：

```
10:19:52.155 [main] INFO com.iluwatar.data.locality.Application -- Start Game Application using Data-Locality pattern
10:19:52.157 [main] INFO com.iluwatar.data.locality.game.GameEntity -- Init Game with #Entity : 5
10:19:52.158 [main] INFO com.iluwatar.data.locality.game.GameEntity -- Start Game
10:19:52.158 [main] INFO com.iluwatar.data.locality.game.component.manager.AiComponentManager -- Start AI Game Component
10:19:52.158 [main] INFO com.iluwatar.data.locality.game.component.manager.PhysicsComponentManager -- Start Physics Game Component 
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.manager.RenderComponentManager -- Start Render Game Component 
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.GameEntity -- Update Game Component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.manager.AiComponentManager -- Update AI Game Component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.AiComponent -- update AI component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.AiComponent -- update AI component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.AiComponent -- update AI component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.AiComponent -- update AI component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.AiComponent -- update AI component
10:19:52.159 [main] INFO com.iluwatar.data.locality.game.component.manager.PhysicsComponentManager -- Update Physics Game Component 
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.PhysicsComponent -- Update physics component of game
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.PhysicsComponent -- Update physics component of game
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.PhysicsComponent -- Update physics component of game
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.PhysicsComponent -- Update physics component of game
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.PhysicsComponent -- Update physics component of game
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.manager.RenderComponentManager -- Update Render Game Component 
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.RenderComponent -- Render Component
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.RenderComponent -- Render Component
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.RenderComponent -- Render Component
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.RenderComponent -- Render Component
10:19:52.160 [main] INFO com.iluwatar.data.locality.game.component.RenderComponent -- Render Component
```

透過這種方式，data-locality 模組示範了 Data Locality 模式。藉由一起更新所有相同類型的元件，更新所需的資料更有可能已經在快取中，進而提升效能。

## 何時在 Java 中使用 Data Locality 模式

此模式適用於處理大型資料集且效能至關重要的情境。它特別適用於：

* 遊戲開發，用於高效的渲染與物理計算。
* 需要快速存取大型資料集的高效能運算任務。
* 延遲是關鍵因素的即時資料處理系統。
* 需要最佳化矩陣運算的科學運算應用。
* 需要強化記憶體存取模式的資料密集型應用。

## Java 中 Data Locality 模式的真實世界應用

* 遊戲引擎（例如 Unity、Unreal Engine），用於最佳化實體與元件的資料存取。
* 科學運算中的高效能矩陣函式庫，用於最佳化矩陣運算。
* 即時串流資料處理系統，用於高效的資料操作與存取。

## Data Locality 模式的優點與取捨

優點：

* 改善快取利用率：透過強化空間區域性，經常一起被存取的資料在記憶體中彼此相鄰存放，提高快取命中率。
* 降低存取延遲：縮短從記憶體擷取資料所需的時間，進而提升效能。
* 提升效能：由於記憶體存取時間減少且資料處理效率提高，整體系統效能得以提升。

取捨：

* 實作複雜度：管理資料布局可能會增加系統設計與實作的複雜度。
* 維護負擔：隨著資料存取模式演變，布局可能需要重新評估，增加維護負擔。
* 靈活性降低：資料布局與存取模式緊密耦合，可能降低資料結構在使用與隨時間演進上的靈活性。

## 相關的 Java 設計模式

* [Flyweight](https://java-design-patterns.com/patterns/flyweight/)：可與 Data Locality 搭配使用，在多個物件之間高效地共享資料。
* [Object Pool](https://java-design-patterns.com/patterns/object-pool/)：經常一起使用，管理一組可重複使用的已初始化物件，進一步最佳化記憶體用量與存取。
* [Iterator](https://java-design-patterns.com/patterns/iterator/)：方便遍歷以 data locality 考量布局的資料集合。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Game Programming Patterns](https://amzn.to/3vK8c0d)
* [High-Performance Java Persistence](https://amzn.to/3TMc8Wd)
* [Java Performance: The Definitive Guide](https://amzn.to/3Ua392J)
* [Game Programming Patterns Optimization Patterns: Data Locality](http://gameprogrammingpatterns.com/data-locality.html)
