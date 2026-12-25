---
title: "Java 的 Transaction Script 模式：以整合的指令碼簡化業務邏輯"
shortTitle: Transaction Script
description: "探索 Java 應用程式的 Transaction Script 設計模式。了解如何將簡單的業務邏輯組織成有效率的指令碼，並透過真實範例提升你的程式撰寫效率。"
category: Data access
language: zh-TW
tag:
  - Business
  - Data access
  - Domain
  - Persistence
  - Transactions
---

## 又稱為

* Scripted Transactions

## Transaction Script 設計模式的意圖

Java 的 Transaction Script 模式以程序來組織業務邏輯，每個程序處理來自呈現層的一個請求。

## Transaction Script 模式的詳細說明與真實範例

真實範例

> Transaction Script 設計模式的一個真實類比範例，可以從銀行櫃員的日常作業中看到。想像一家銀行，每筆交易——例如存錢、提領現金，或在帳戶之間轉帳——都由一個特定的、類似指令碼的程序來處理。每個程序接收必要的細節（例如帳號、金額），並以直截了當、一步一步的方式執行交易。這確保了每筆交易都能被正確且獨立地處理，而不需要一套複雜的規則與互動系統。這種簡單、有組織的方法，讓銀行櫃員能有效率地管理一整天的各種交易。

白話來說

> Transaction Script 將業務邏輯組織成系統需要執行的交易。

維基百科說

> Transaction Script 設計模式是一種組織應用程式業務邏輯的直截了當方式，特別適合呈現層的每個請求都能由單一程序處理的場景。這個模式常用於簡單的應用程式，或是快速開發與易於理解至關重要的系統中。每個交易指令碼負責一項特定任務，例如處理訂單或計算結果，並且通常直接與資料庫互動。

流程圖

![Transaction Script 模式流程圖](./etc/transaction-script-flowchart.png)

## Java 的 Transaction Script 模式程式範例

我們的 Java Transaction Script 模式範例是關於預訂飯店房間。

`Hotel` 類別負責預訂與取消房間預訂。

```java
@Slf4j
public class Hotel {

  private final HotelDaoImpl hotelDao;

  public Hotel(HotelDaoImpl hotelDao) {
    this.hotelDao = hotelDao;
  }

  public void bookRoom(int roomNumber) throws Exception {

    Optional<Room> room = hotelDao.getById(roomNumber);

    if (room.isEmpty()) {
      throw new Exception("Room number: " + roomNumber + " does not exist");
    } else {
      if (room.get().isBooked()) {
        throw new Exception("Room already booked!");
      } else {
        Room updateRoomBooking = room.get();
        updateRoomBooking.setBooked(true);
        hotelDao.update(updateRoomBooking);
      }
    }
  }

  public void cancelRoomBooking(int roomNumber) throws Exception {

    Optional<Room> room = hotelDao.getById(roomNumber);

    if (room.isEmpty()) {
      throw new Exception("Room number: " + roomNumber + " does not exist");
    } else {
      if (room.get().isBooked()) {
        Room updateRoomBooking = room.get();
        updateRoomBooking.setBooked(false);
        int refundAmount = updateRoomBooking.getPrice();
        hotelDao.update(updateRoomBooking);

        LOGGER.info("Booking cancelled for room number: " + roomNumber);
        LOGGER.info(refundAmount + " is refunded");
      } else {
        throw new Exception("No booking for the room exists");
      }
    }
  }
}
```

`Hotel` 類別有兩個方法，分別用於預訂與取消房間。每個方法都處理系統中的一筆交易，使 `Hotel` 實作了 Transaction Script 模式。

`bookRoom` 方法整合了所有需要的步驟，例如檢查房間是否已被預訂；如果尚未被預訂，就預訂該房間，並使用 DAO 更新資料庫。

`cancelRoom` 方法整合了諸如檢查房間是否已被預訂等步驟；如果已被預訂，就計算退款金額，並使用 DAO 更新資料庫。

以下是包含 `main` 方法、用於執行範例的 `App` 類別。

```java
public class App {

  private static final String H2_DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
  private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) throws Exception {

    final var dataSource = createDataSource();
    deleteSchema(dataSource);
    createSchema(dataSource);
    final var dao = new HotelDaoImpl(dataSource);

    // Add rooms
    addRooms(dao);

    // Print room booking status
    getRoomStatus(dao);

    var hotel = new Hotel(dao);

    // Book rooms
    hotel.bookRoom(1);
    hotel.bookRoom(2);
    hotel.bookRoom(3);
    hotel.bookRoom(4);
    hotel.bookRoom(5);
    hotel.bookRoom(6);

    // Cancel booking for a few rooms
    hotel.cancelRoomBooking(1);
    hotel.cancelRoomBooking(3);
    hotel.cancelRoomBooking(5);

    getRoomStatus(dao);

    deleteSchema(dataSource);
  }

  private static void getRoomStatus(HotelDaoImpl dao) throws Exception {
    try (var customerStream = dao.getAll()) {
      customerStream.forEach((customer) -> LOGGER.info(customer.toString()));
    }
  }

  private static void deleteSchema(DataSource dataSource) throws java.sql.SQLException {
    try (var connection = dataSource.getConnection();
         var statement = connection.createStatement()) {
      statement.execute(RoomSchemaSql.DELETE_SCHEMA_SQL);
    }
  }

  private static void createSchema(DataSource dataSource) throws Exception {
    try (var connection = dataSource.getConnection();
         var statement = connection.createStatement()) {
      statement.execute(RoomSchemaSql.CREATE_SCHEMA_SQL);
    } catch (Exception e) {
      throw new Exception(e.getMessage(), e);
    }
  }

  private static DataSource createDataSource() {
    var dataSource = new JdbcDataSource();
    dataSource.setUrl(H2_DB_URL);
    return dataSource;
  }

  private static void addRooms(HotelDaoImpl hotelDao) throws Exception {
    for (var room : generateSampleRooms()) {
      hotelDao.add(room);
    }
  }

  private static List<Room> generateSampleRooms() {
    final var room1 = new Room(1, "Single", 50, false);
    final var room2 = new Room(2, "Double", 80, false);
    final var room3 = new Room(3, "Queen", 120, false);
    final var room4 = new Room(4, "King", 150, false);
    final var room5 = new Room(5, "Single", 50, false);
    final var room6 = new Room(6, "Double", 80, false);
    return List.of(room1, room2, room3, room4, room5, room6);
  }
}
```

`App.java` 檔案包含應用程式的 `main` 入口點。它示範了在飯店管理情境中使用 Transaction Script 模式。以下逐步拆解發生了什麼：

1. 使用 `createDataSource()` 方法建立一個新的 H2 資料庫資料來源。這個資料來源用於與記憶體中的 H2 資料庫互動。

2. 使用 `deleteSchema(dataSource)` 方法刪除資料庫中既有的結構描述（如果有的話）。這麼做是為了確保應用程式啟動前處於乾淨的狀態。

3. 使用 `createSchema(dataSource)` 方法在資料庫中建立一個新的結構描述。這個結構描述包含應用程式需要的資料表與關聯。

4. 建立一個 `HotelDaoImpl` 的實例，作為資料存取物件（DAO）。這個物件負責處理與飯店房間相關的資料庫操作。

5. 使用 `addRooms(dao)` 方法將範例房間加入飯店。這個方法會產生一份範例房間清單，並透過 DAO 將它們加入飯店。

6. 使用 `getRoomStatus(dao)` 方法列印所有房間的預訂狀態。

7. 以 DAO 為參數建立一個 `Hotel` 的實例。這個物件代表飯店，並提供預訂與取消房間預訂的方法。

8. 使用 `hotel.bookRoom(roomNumber)` 方法預訂多個房間。

9. 接著使用 `hotel.cancelRoomBooking(roomNumber)` 方法取消其中一些預訂。

10. 再次列印所有房間的預訂狀態，以反映這些變更。

11. 最後，再次使用 `deleteSchema(dataSource)` 方法刪除資料庫中的結構描述，清理資料庫的狀態。

主控台輸出：

```
14:22:20.050 [main] INFO com.iluwatar.transactionscript.App -- Room(id=1, roomType=Single, price=50, booked=false)
14:22:20.051 [main] INFO com.iluwatar.transactionscript.App -- Room(id=2, roomType=Double, price=80, booked=false)
14:22:20.051 [main] INFO com.iluwatar.transactionscript.App -- Room(id=3, roomType=Queen, price=120, booked=false)
14:22:20.051 [main] INFO com.iluwatar.transactionscript.App -- Room(id=4, roomType=King, price=150, booked=false)
14:22:20.051 [main] INFO com.iluwatar.transactionscript.App -- Room(id=5, roomType=Single, price=50, booked=false)
14:22:20.051 [main] INFO com.iluwatar.transactionscript.App -- Room(id=6, roomType=Double, price=80, booked=false)
14:22:20.058 [main] INFO com.iluwatar.transactionscript.Hotel -- Booking cancelled for room number: 1
14:22:20.058 [main] INFO com.iluwatar.transactionscript.Hotel -- 50 is refunded
14:22:20.059 [main] INFO com.iluwatar.transactionscript.Hotel -- Booking cancelled for room number: 3
14:22:20.059 [main] INFO com.iluwatar.transactionscript.Hotel -- 120 is refunded
14:22:20.059 [main] INFO com.iluwatar.transactionscript.Hotel -- Booking cancelled for room number: 5
14:22:20.059 [main] INFO com.iluwatar.transactionscript.Hotel -- 50 is refunded
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=1, roomType=Single, price=50, booked=false)
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=2, roomType=Double, price=80, booked=true)
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=3, roomType=Queen, price=120, booked=false)
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=4, roomType=King, price=150, booked=true)
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=5, roomType=Single, price=50, booked=false)
14:22:20.060 [main] INFO com.iluwatar.transactionscript.App -- Room(id=6, roomType=Double, price=80, booked=true)
```

這個模式適合簡單的業務邏輯，而且容易理解與維護。

## 何時在 Java 中使用 Transaction Script 模式

* 當業務邏輯簡單、能輕易組織成個別程序時使用。
* 適合交易需求簡單的應用程式，或是邏輯不值得採用 Domain Model 等複雜架構的情況。

## Transaction Script 模式 Java 教學

* [Transaction Script Pattern (DZone)](https://dzone.com/articles/transaction-script-pattern#:~:text=Transaction%20Script%20(TS)%20is%20the,need%20big%20architecture%20behind%20them.)
* [Transaction Script (InformIT)](https://www.informit.com/articles/article.aspx?p=1398617)

## Transaction Script 模式在 Java 中的真實應用

* 快速開發至關重要的早期新創公司與小型應用程式。
* 具有明確程序的企業應用程式，例如銀行交易或電子商務訂單處理。
* 業務邏輯已經以指令碼形式撰寫的舊有系統。

## Transaction Script 模式的優點與取捨

優點：

* 運用 Transaction Script 模式能提升程式碼的簡潔性，並加速開發週期，尤其是在新創環境中。
* 實作簡單直截了當。
* 對於直截了當的業務邏輯，容易理解與維護。
* 小型應用程式的開發週期快。

取捨：

* 若未仔細管理，可能導致重複的程式碼。
* 不適合複雜的業務邏輯；隨著應用程式成長，可能變得難以管理。
* 相較於 Domain Model 等更有結構的方法，較難單獨測試。

## 相關的 Java 設計模式

* [Domain Model](https://java-design-patterns.com/patterns/domain-model/)：與 Transaction Script 不同，Domain Model 圍繞資料模型組織業務邏輯，較適合複雜的業務規則。
* [Service Layer](https://java-design-patterns.com/patterns/service-layer/)：常與 Transaction Script 一起使用，以定義應用程式的邊界並封裝業務邏輯。
* [Table Module](https://java-design-patterns.com/patterns/table-module/)：與 Transaction Script 類似，但它以每個資料表一個類別來組織邏輯，而不是每個請求一個程序。

## 參考資料與致謝

* [Enterprise Integration Patterns: Designing, Building, and Deploying Messaging Solutions](https://amzn.to/3WcFVui)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
