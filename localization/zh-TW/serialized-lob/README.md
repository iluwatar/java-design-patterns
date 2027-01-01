---
title: "Java 中的 Serialized LOB 模式：輕鬆管理大型資料物件"
shortTitle: Serialized LOB
description: "探索 Serialized LOB 模式，瞭解如何在 Java 應用程式中管理大型物件。學習它如何簡化檔案、多媒體與大型字串的資料存取與儲存，並提升效率。"
category: Data access
language: zh-TW
tag:
  - Data access
  - Data processing
  - Persistence
---

## 別名

* Serialized Large Object（序列化大型物件）
* Serialized BLOB（序列化 BLOB）
* Serialized CLOB（序列化 CLOB）

## Serialized LOB 設計模式的意圖

運用 Java 中的 Serialized LOB 模式，有效管理與儲存多媒體檔案、大量文字字串等大型資料物件，作為穩健的資料庫最佳化策略。

## Serialized LOB 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個為效能最佳化的社群媒體平台，使用者可以上傳並流暢地分享多媒體內容，平台運用 Java 的 Serialized LOB 模式來強化資料處理。平台不把這些大型多媒體檔案存放在獨立的檔案伺服器上，而是使用 Serialized LOB 設計模式，直接把檔案存進資料庫。每張上傳的圖片或每段影片都會序列化成二進位大型物件（BLOB），並儲存在該使用者的紀錄中。這種做法確保多媒體檔案與其他使用者資料在同一個交易情境下管理，提供一致性，並簡化資料的存取與擷取。

白話說明

> Serialized LOB 設計模式透過把檔案或多媒體等大型物件序列化並直接儲存在資料庫中，來管理大型物件的儲存。

流程圖

![Serialized LOB 流程圖](./etc/serialized-lob-flowchart.png)

## Java 中 Serialized LOB 模式的程式範例

Serialized Large Object（LOB）設計模式是一種在資料庫中處理大型物件的方式。它把物件圖序列化成單一大型物件（BLOB 或 CLOB，分別代表 Binary Large Object 二進位大型物件與 Character Large Object 字元大型物件），並儲存在資料庫中。當需要擷取物件圖時，就從資料庫讀出，再反序列化回原本的物件圖。

以下是 Serialized LOB 設計模式的程式範例：

```java
public abstract class LobSerializer implements AutoCloseable {
  // ... omitted for brevity
  public abstract Object serialize(Forest toSerialize) throws Exception;
  public abstract Forest deSerialize(Object toDeserialize) throws Exception;
  // ... omitted for brevity
}
```

`LobSerializer` 類別是一個抽象類別，提供序列化與反序列化物件的結構。它有兩個抽象方法：`serialize` 與 `deSerialize`。這些方法由子類別 `ClobSerializer` 與 `BlobSerializer` 實作。

```java
public class ClobSerializer extends LobSerializer {
  // ... omitted for brevity
  @Override
  public Object serialize(Forest forest) throws ParserConfigurationException, TransformerException {
    // ... omitted for brevity
  }

  @Override
  public Forest deSerialize(Object toDeserialize)
      throws ParserConfigurationException, IOException, SAXException {
    // ... omitted for brevity
  }
}
```

`ClobSerializer` 類別提供把物件序列化與反序列化成 XML 字串的實作。`serialize` 方法把 `Forest` 物件轉換成 XML 字串，`deSerialize` 方法則把 XML 字串轉換回 `Forest` 物件。

```java
public class BlobSerializer extends LobSerializer {
  // ... omitted for brevity
  @Override
  public Object serialize(Forest toSerialize) throws IOException {
    // ... omitted for brevity
  }

  @Override
  public Forest deSerialize(Object toDeserialize) throws IOException, ClassNotFoundException {
    // ... omitted for brevity
  }
}
```

`BlobSerializer` 類別提供把物件序列化與反序列化成二進位資料的實作。`serialize` 方法把 `Forest` 物件轉換成二進位資料，`deSerialize` 方法則把二進位資料轉換回 `Forest` 物件。

最後，這是含有 `main` 方法的 `App` 類別，可用來執行序列化範例。

```java
public class App {

  public static final String CLOB = "CLOB";
  private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) throws SQLException {
    Forest forest = createForest();
    LobSerializer serializer = createLobSerializer(args);
    executeSerializer(forest, serializer);
  }

  private static LobSerializer createLobSerializer(String[] args) throws SQLException {
    LobSerializer serializer;
    if (args.length > 0 && Objects.equals(args[0], CLOB)) {
      serializer = new ClobSerializer();
    } else {
      serializer = new BlobSerializer();
    }
    return serializer;
  }

  private static Forest createForest() {
    Plant grass = new Plant("Grass", "Herb");
    Plant oak = new Plant("Oak", "Tree");

    Animal zebra = new Animal("Zebra", Set.of(grass), Collections.emptySet());
    Animal buffalo = new Animal("Buffalo", Set.of(grass), Collections.emptySet());
    Animal lion = new Animal("Lion", Collections.emptySet(), Set.of(zebra, buffalo));

    return new Forest("Amazon", Set.of(lion, buffalo, zebra), Set.of(grass, oak));
  }

  private static void executeSerializer(Forest forest, LobSerializer lobSerializer) {
    try (LobSerializer serializer = lobSerializer) {

      Object serialized = serializer.serialize(forest);
      int id = serializer.persistToDb(1, forest.getName(), serialized);

      Object fromDb = serializer.loadFromDb(id, Forest.class.getSimpleName());
      Forest forestFromDb = serializer.deSerialize(fromDb);

      LOGGER.info(forestFromDb.toString());
    } catch (SQLException | IOException | TransformerException | ParserConfigurationException
             | SAXException
             | ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }
}
```

主控台輸出：

```
12:01:21.061 [main] INFO com.iluwatar.slob.App -- 
Forest Name = Amazon
Animals found in the Amazon Forest: 

--------------------------

Animal Name = Lion
	Animals Eaten by Lion: 
		
Animal Name = Buffalo

	Plants Eaten by Buffalo: 
		Name = Grass,Type = Herb
		
Animal Name = Zebra

	Plants Eaten by Zebra: 
		Name = Grass,Type = Herb

--------------------------

--------------------------

Animal Name = Buffalo

	Plants Eaten by Buffalo: 
		Name = Grass,Type = Herb
--------------------------

--------------------------

Animal Name = Zebra

	Plants Eaten by Zebra: 
		Name = Grass,Type = Herb
--------------------------

Plants in the Amazon Forest: 

--------------------------
Name = Oak,Type = Tree
--------------------------

--------------------------
Name = Grass,Type = Herb
--------------------------
```

## 何時在 Java 中使用 Serialized LOB 模式

* 當你需要把大型物件儲存在資料庫中，並希望最佳化資料存取與儲存時使用。
* 非常適合處理大型二進位或字元資料的應用程式，例如多媒體檔案、日誌或文件。

## Serialized LOB 模式在 Java 中的真實世界應用

* 在資料庫中儲存與擷取圖片或多媒體檔案。
* 在企業應用程式中管理大型文字文件或日誌。
* 在需要有效擷取與儲存資料的應用程式中處理二進位資料。

## Serialized LOB 模式的優點與取捨

優點：

* 運用 Java 序列化，簡化大型物件的處理。
* 減少對外部檔案儲存系統的需求。
* 把 LOB 與其他資料儲存在同一個交易情境下，確保一致性。

取捨：

* 儲存序列化資料會增加資料庫大小。
* 序列化與反序列化期間可能產生效能負擔。
* 需要謹慎管理序列化格式，以維持向後相容性。

## 相關的 Java 設計模式

* [DAO (Data Access Object)](https://java-design-patterns.com/patterns/dao/)：常與 Serialized LOB 搭配使用，以封裝資料存取邏輯。
* Active Record：可以使用 Serialized LOB，在同一筆紀錄中管理大型資料。
* [Repository](https://java-design-patterns.com/patterns/repository/)：使用 Serialized LOB 處理涉及大型物件的複雜查詢與資料操作。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4cGk2Jz)
* [Java Persistence with Hibernate](https://amzn.to/44tP1ox)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Serialized LOB (Martin Fowler)](https://martinfowler.com/eaaCatalog/serializedLOB.html)
