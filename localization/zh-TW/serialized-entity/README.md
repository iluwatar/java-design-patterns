---
title: "Java 中的 Serialized Entity 模式：簡化資料持久化與交換"
shortTitle: Serialized Entity
description: "探索 Java 中的 Serialized Entity 設計模式，實現高效的物件序列化與儲存。了解此模式如何促進不同系統之間輕鬆的資料傳輸與持久化。"
categories: Data access
language: zh-TW
tag:
  - Data access
  - Data transfer
  - Persistence
---

## 別名

* Object Serialization（物件序列化）

## Serialized Entity 設計模式的意圖

Java 中的 Serialized Entity 模式利用物件序列化來簡化資料傳輸與儲存。它能輕鬆地將 Java 物件轉換為序列化格式，也能從序列化格式轉回物件，讓物件能被有效率地儲存與傳輸。

## Serialized Entity 模式的詳細說明與真實世界範例

真實世界範例

> Serialized Entity 設計模式在真實世界中的範例，可見於電子遊戲中儲存與載入遊戲狀態的過程。當玩家決定儲存進度時，目前的遊戲狀態（包括玩家位置、物品欄與成就）會被序列化成 JSON 或二進位等檔案格式。這個檔案接著可以儲存在玩家的裝置上或雲端伺服器上。當玩家想繼續遊戲時，序列化資料會被反序列化回遊戲物件，讓玩家能從上次離開的地方繼續。這個機制確保複雜的遊戲狀態能輕鬆儲存與還原，提供流暢的遊戲體驗。

簡單來說

> Serialized Entity 設計模式能將 Java 物件轉換為序列化格式，也能從序列化格式轉回物件，方便儲存與傳輸。

維基百科說

> 在運算領域中，序列化是將資料結構或物件狀態轉換為可儲存（例如輔助儲存裝置中的檔案、主要儲存裝置中的資料緩衝區）或可傳輸（例如電腦網路上的資料串流）格式，並在之後重建（可能在不同的電腦環境中）的過程。當產生的位元序列依照序列化格式重新讀取時，可用來建立與原始物件語意相同的複本。對於許多複雜物件，例如大量使用參照的物件，這個過程並不直接。物件的序列化不包含它們先前連結的任何相關方法。

流程圖

![Serialized Entity 流程圖](./etc/serialized-entity-flowchart.png)

## Java 中 Serialized Entity 模式的程式範例

Serialized Entity 設計模式是一種能輕鬆將 Java 物件持久化到資料庫的方法。它使用 `Serializable` 介面與 DAO（Data Access Object）模式。此模式先使用 `Serializable` 將 Java 物件轉換為一組位元組，再使用 DAO 模式將這組位元組以 BLOB（Binary Large OBject）形式儲存在資料庫中。

首先，我們有 `Country` 類別，它是一個簡單的 POJO（Plain Old Java Object），代表將被序列化並儲存在資料庫中的資料。實作 Java `Serializable` 介面在 Serialized Entity 設計模式中至關重要，這代表物件可以轉換為位元組串流，並從中還原。

```java
@Getter
@Setter
@EqualsAndHashCode
@ToString
@AllArgsConstructor
public class Country implements Serializable {

    private int code;
    private String name;
    private String continents;
    private String language;
    @Serial
    private static final long serialVersionUID = 7149851;
}
```

接下來，我們有 `CountryDao` 介面，它定義了將 `Country` 物件持久化到資料庫，以及從資料庫取得 `Country` 物件的方法。

```java
public interface CountryDao {
    int insertCountry() throws IOException;
    int selectCountry() throws IOException, ClassNotFoundException;
}
```

`CountrySchemaSql` 類別實作了 `CountryDao` 介面。它使用 `DataSource` 連接資料庫，並使用一個 `Country` 物件，將其序列化後儲存在資料庫中。

```java
@Slf4j
public class CountrySchemaSql implements CountryDao {
    
    public static final String CREATE_SCHEMA_SQL = "CREATE TABLE IF NOT EXISTS WORLD (ID INT PRIMARY KEY, COUNTRY BLOB)";
    public static final String DELETE_SCHEMA_SQL = "DROP TABLE WORLD IF EXISTS";

    private Country country;
    private DataSource dataSource;

    public CountrySchemaSql(Country country, DataSource dataSource) {
        this.country = new Country(
                country.getCode(),
                country.getName(),
                country.getContinents(),
                country.getLanguage()
        );
        this.dataSource = dataSource;
    }

    @Override
    public int insertCountry() throws IOException {
        var sql = "INSERT INTO WORLD (ID, COUNTRY) VALUES (?, ?)";
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(sql);
             ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oss = new ObjectOutputStream(baos)) {

            oss.writeObject(country);
            oss.flush();

            preparedStatement.setInt(1, country.getCode());
            preparedStatement.setBlob(2, new ByteArrayInputStream(baos.toByteArray()));
            preparedStatement.execute();
            return country.getCode();
        } catch (SQLException e) {
            LOGGER.info("Exception thrown " + e.getMessage());
        }
        return -1;
    }

    @Override
    public int selectCountry() throws IOException, ClassNotFoundException {
        var sql = "SELECT ID, COUNTRY FROM WORLD WHERE ID = ?";
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, country.getCode());

            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    Blob countryBlob = rs.getBlob("country");
                    ByteArrayInputStream baos = new ByteArrayInputStream(countryBlob.getBytes(1, (int) countryBlob.length()));
                    ObjectInputStream ois = new ObjectInputStream(baos);
                    country = (Country) ois.readObject();
                    LOGGER.info("Country: " + country);
                }
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            LOGGER.info("Exception thrown " + e.getMessage());
        }
        return -1;
    }
}
```

最後，在 `App` 類別中，我們建立 `Country` 物件與 `CountrySchemaSql` 物件。接著呼叫 `insertCountry` 方法，將 `Country` 物件序列化並儲存在資料庫中。我們也呼叫 `selectCountry` 方法，取得序列化後的 `Country` 物件，並將其反序列化回 `Country` 物件。

```java
public static void main(String[] args) throws IOException, ClassNotFoundException {
    final var dataSource = createDataSource();

    deleteSchema(dataSource);
    createSchema(dataSource);

    final var China = new Country(86, "China", "Asia", "Chinese");
    final var UnitedArabEmirates = new Country(971, "United Arab Emirates", "Asia", "Arabic");

    final var serializedChina = new CountrySchemaSql(China, dataSource);
    final var serializedUnitedArabEmirates = new CountrySchemaSql(UnitedArabEmirates, dataSource);

    serializedChina.insertCountry();
    serializedUnitedArabEmirates.insertCountry();

    serializedChina.selectCountry();
    serializedUnitedArabEmirates.selectCountry();
}
```

主控台輸出：

```
11:55:32.842 [main] INFO com.iluwatar.serializedentity.CountrySchemaSql -- Country: Country(code=86, name=China, continents=Asia, language=Chinese)
11:55:32.870 [main] INFO com.iluwatar.serializedentity.CountrySchemaSql -- Country: Country(code=971, name=United Arab Emirates, continents=Asia, language=Arabic)
```

這是 Serialized Entity 設計模式的一個基本範例。它展示如何序列化 Java 物件、將其儲存在資料庫中，然後再取得並反序列化它們。

## 何時在 Java 中使用 Serialized Entity 模式

* 此模式特別適合需要在 Java 環境中跨各種狀態持久化資料的應用程式。
* 適用於物件需要在網路上共享或儲存到檔案的情境。

## Serialized Entity 模式在 Java 中的真實世界應用

* Java 內建的序列化機制，使用 `Serializable` 介面。
* 在網頁應用程式中儲存工作階段資料。
* 快取物件以提升效能。
* 在分散式系統中使用 RMI 或其他 RPC 機制傳輸物件。

## Serialized Entity 模式的優點與取捨

優點：

* 簡化儲存與還原物件狀態的過程。
* 促進物件在系統不同部分之間的傳輸。
* 減少手動序列化與反序列化的樣板程式碼。

取捨：

* 若處理不當，可能引入安全風險（例如反序列化攻擊）。
* 序列化格式可能不容易被人類閱讀或編輯。
* 類別結構的變更可能破壞與先前序列化資料的相容性。

## 相關 Java 設計模式

* [Data Transfer Object (DTO)](https://java-design-patterns.com/patterns/data-transfer-object/)：用於封裝資料並透過網路傳送。常被序列化以便傳輸。
* [Memento](https://java-design-patterns.com/patterns/memento/)：提供擷取與還原物件狀態的方法，常使用序列化。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：Proxy 可以序列化請求，以與遠端物件互動。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
