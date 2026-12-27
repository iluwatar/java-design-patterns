---
title: "Java 的 Type Object 模式：以動態類別定義提升靈活性"
shortTitle: Type Object
description: "探索 Java 的 Type Object 模式如何允許動態且靈活地建立類別，而無需修改既有程式碼。非常適合想理解並在真實 Java 應用程式中運用這個強大設計模式的開發者。"
category: Creational
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Data processing
  - Game programming
  - Extensibility
  - Instantiation
  - Object composition
  - Polymorphism
---

## 又稱為

* Type Descriptor
* Type Safe Enumeration

## Type Object 設計模式的意圖

允許建立靈活且可擴充的相關型別集合。

## Type Object 模式的詳細說明與真實世界範例

真實世界範例

> Type Object 模式的一個類比真實範例，可以從角色扮演遊戲（RPG）的角色自訂系統看出。在這類遊戲中，玩家可以從戰士（Warrior）、法師（Mage）和弓箭手（Archer）等各種角色職業中選擇，每種職業都有其獨特的能力與屬性組合。Type Object 模式讓遊戲能動態定義這些角色職業及其行為。遊戲不將每個職業的細節寫死，而是使用一個靈活的系統，讓新的角色型別可以被加入、或既有型別可以被修改，而無需改變底層的遊戲邏輯。這種可擴充性讓開發者能透過更新或擴充內容引入新的角色職業，使遊戲對玩家保持新鮮與吸引力。

用白話來說

> Type Object 模式能動態建立與管理靈活且可擴充的相關類別集合，非常適合尋求模組化、又不想修改既有程式碼庫的 Java 開發者。

gameprogrammingpatterns.com 的說法

> 定義一個 type object 類別和一個 typed object 類別。每個 type object 實例代表一個不同的邏輯型別。每個 typed object 都儲存一個參照，指向描述其型別的 type object。

流程圖

![Type Object 模式流程圖](./etc/type-object-flowchart.png)

## Java 中 Type Object 模式的程式範例

Type Object 模式是一種設計模式，它透過建立一個帶有欄位來代表物件「型別」的類別，允許建立靈活且可重用的物件。對於事先未定義預期 Java 型別、或需要修改或新增型別的情境，這種設計模式非常寶貴，能確保高效的 Java 開發而無需頻繁重新編譯。

在所提供的程式碼中，Type Object 模式實作於一個迷你糖果消除遊戲中。這個遊戲有許多不同的糖果，隨著遊戲升級，這些糖果可能會隨時間改變。

讓我們拆解這個實作的關鍵元件：

1. **Candy 類別**：這個類別代表此模式中的「型別」物件。每個 `Candy` 都有 `name`、`parent`、`points` 和 `type`。`type` 是一個列舉（enum），可以是 `CRUSHABLE_CANDY` 或 `REWARD_FRUIT`。

```java
class Candy {
  String name;
  Candy parent;
  String parentName;
  int points;
  Type type;

  Candy(String name, String parentName, Type type, int points) {
    // constructor implementation
  }

  int getPoints() {
    // implementation
  }

  Type getType() {
    // implementation
  }

  void setPoints(int a) {
    // implementation
  }
}
```

2. **JsonParser 類別**：這個類別負責解析包含糖果細節的 JSON 檔案。它為 JSON 檔案中的每個糖果建立一個 `Candy` 物件，並將它們儲存在一個 `Hashtable` 中。

```java
public class JsonParser {
  Hashtable<String, Candy> candies;

  JsonParser() {
    this.candies = new Hashtable<>();
  }

  void parse() throws JsonParseException {
    // implementation
  }

  void setParentAndPoints() {
    // implementation
  }
}
```

3. **Cell 類別**：這個類別代表遊戲矩陣中的一個格子。每個格子包含一顆可以被消除的糖果。它也包含關於如何進行消除、如何重新配置矩陣、以及如何獲得分數的資訊。

```java
class Cell {
  Candy candy;
  int positionX;
  int positionY;

  Cell() {
    // implementation
  }

  Cell(Candy candy, int positionX, int positionY) {
    // implementation
  }

  void crush(CellPool pool, Cell[][] cellMatrix) {
    // implementation
  }

  // other methods...
}
```

4. **CandyGame 類別**：這個類別包含遊戲延續的規則。

```java
class CandyGame {
  Cell[][] cells;
  CellPool pool;
  int totalPoints;

  CandyGame(int num, CellPool pool) {
    // implementation
  }

  boolean continueRound() {
    // implementation
  }

  // other methods...
}
```

5. **CellPool 類別**：這個類別是一個池（pool），重用已被消除的糖果格子，而不是反覆建立新的格子。

```java
class CellPool {
  int pointer;
  List<Cell> pool;
  Candy[] randomCode;

  CellPool(int num) {
    // implementation
  }

  void addNewCell(Cell c) {
    // implementation
  }

  Candy[] assignRandomCandytypes() {
    // implementation
  }

  Cell getNewCell() {
    // implementation
  }
}
```

6. **App 類別**：這個類別包含啟動遊戲的 main 方法。

```java
@Slf4j
public class App {
  public static void main(String[] args) {
      var givenTime = 50; //50ms
      var toWin = 500; //points
      var pointsWon = 0;
      var numOfRows = 3;
      var start = System.currentTimeMillis();
      var end = System.currentTimeMillis();
      var round = 0;
      while (pointsWon < toWin && end - start < givenTime) {
          round++;
          var pool = new CellPool(numOfRows * numOfRows + 5);
          var cg = new CandyGame(numOfRows, pool);
          if (round > 1) {
              LOGGER.info("Refreshing..");
          } else {
              LOGGER.info("Starting game..");
          }
          cg.printGameStatus();
          end = System.currentTimeMillis();
          cg.round((int) (end - start), givenTime);
          pointsWon += cg.totalPoints;
          end = System.currentTimeMillis();
      }
      LOGGER.info("Game Over");
      if (pointsWon >= toWin) {
          LOGGER.info("" + pointsWon);
          LOGGER.info("You win!!");
      } else {
          LOGGER.info("" + pointsWon);
          LOGGER.info("Sorry, you lose!");
      }
  }
}
```

讓我們拆解 `App` 類別中發生的事。

1. `main` 方法是應用程式的進入點。它一開始先初始化幾個變數：
  - `givenTime` 設定為 50 毫秒。這是遊戲的時間限制。
  - `toWin` 設定為 500 分。這是獲勝的目標分數。
  - `pointsWon` 初始化為 0。這個變數追蹤目前為止獲得的總分。
  - `numOfRows` 設定為 3。這是遊戲棋盤的列數。
  - `start` 和 `end` 都設定為目前的系統時間（毫秒）。這些變數用來追蹤經過的時間。
  - `round` 初始化為 0。這個變數追蹤目前的回合數。

2. 遊戲進入一個迴圈，持續到玩家獲得足夠分數（`pointsWon >= toWin`）或達到時間限制（`end - start < givenTime`）為止。

3. 在每一回合開始時，會建立新的 `CellPool` 和 `CandyGame`。`CellPool` 以遊戲棋盤格子數為基礎的大小初始化（`numOfRows * numOfRows + 5`）。`CandyGame` 以列數和 `CellPool` 初始化。

4. 如果不是第一回合，會記錄「Refreshing..」訊息。如果是第一回合，會記錄「Starting game..」訊息。

5. 透過呼叫 `cg.printGameStatus()` 印出目前的遊戲狀態。

6. `end` 時間更新為目前的系統時間。

7. 透過呼叫 `cg.round((int) (end - start), givenTime)` 進行遊戲回合。經過的時間與時間限制會作為引數傳入。

8. 該回合獲得的分數加到總分中。

9. `end` 時間再次更新為目前的系統時間。

10. 迴圈之後，會記錄「Game Over」訊息。

11. 如果獲得的總分大於或等於目標分數，會記錄獲勝訊息。否則，會記錄落敗訊息。

這是一個類似 Candy Crush 的遊戲簡化版，玩家試著在給定的時間限制內盡可能獲得高分。遊戲以回合方式進行，並追蹤玩家的分數與經過的時間。

主控台輸出：

```
14:36:14.453 [main] INFO com.iluwatar.typeobject.App -- Starting game..
14:36:14.455 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --        cherry       |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --        mango        |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --   purple popsicle   |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --   purple popsicle   |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame --        mango        |
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.458 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.459 [main] INFO com.iluwatar.typeobject.CandyGame -- +20 points!
...
...
...
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --        cherry       |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --        mango        |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   purple popsicle   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- +20 points!
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --        cherry       |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   purple popsicle   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   green jellybean   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --        mango        |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --   purple popsicle   |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame --      orange gum     |
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.CandyGame -- 
14:36:14.465 [main] INFO com.iluwatar.typeobject.App -- Game Over
14:36:14.465 [main] INFO com.iluwatar.typeobject.App -- 660
14:36:14.465 [main] INFO com.iluwatar.typeobject.App -- You win!!
```

在這個實作中，Type Object 模式允許靈活地建立 `Candy` 物件。每顆糖果的型別是在執行時期透過解析 JSON 檔案決定的，這讓新增、修改或移除糖果型別變得容易，而無需重新編譯程式碼。

## 何時在 Java 中使用 Type Object 模式

這個模式可用於以下情況：

* 當你需要建立一組可擴充的相關類別、又不想修改既有程式碼時使用。
* 非常適合型別及其行為需要在執行時期或以靈活方式定義的情境。
* 適合型別數量龐大、且可能隨時間改變的情況。
* 不同「型別」物件之間的差異在於資料，而不是行為。

## Type Object 模式 Java 教學

* [Types as Objects Pattern (Jon Pearce)](http://www.cs.sjsu.edu/~pearce/modules/patterns/analysis/top.htm)

## Type Object 模式在 Java 中的真實應用

* Java Collections Framework：使用 List、Set 和 Map 等各種集合型別。
* 圖形函式庫：定義具有特定屬性與行為的不同形狀。
* 遊戲開發：建立具有獨特屬性與行為的不同類型角色或物品。

## Type Object 模式的優點與取捨

優點：

* 提升程式碼的靈活性與可擴充性。
* 簡化新型別的新增，無需修改既有程式碼。
* 透過組織相關的行為與屬性，提升程式碼可讀性。

取捨：

* 若管理不當，可能增加複雜度。
* 可能因動態型別檢查與處理而帶來效能額外負擔。

## 相關的 Java 設計模式

* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：常與 Type Object 搭配使用，以建立這些型別的實例。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：相似之處在於它定義一族演算法或行為，但著重於可互換的行為。
* [Prototype](https://java-design-patterns.com/patterns/prototype/)：可用來透過複製既有實例建立新實例，支援動態且靈活的型別建立。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
* [Type Object (Game Programming Patterns)](http://gameprogrammingpatterns.com/type-object.html)
