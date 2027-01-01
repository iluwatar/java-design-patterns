---
title: "Java 中的 Single Table Inheritance 模式：以統一的資料表結構簡化物件對應"
shortTitle: Single Table Inheritance
description: "了解 Single Table Inheritance 模式如何簡化 Java 應用程式的資料庫結構。透過這份完整的指南，學習它的用途、優點與實作方式。"
category: Data access
language: zh-TW
tag:
  - Data access
  - Encapsulation
  - Persistence
  - Polymorphism
---

## 別名

* Class Table Inheritance
* STI

## Single Table Inheritance 設計模式的意圖

Single Table Inheritance 模式簡化了 Java 應用程式的資料庫結構。

將繼承階層簡化儲存在單一資料庫資料表中，其中每一列代表不同類別的物件，每一欄則代表所有屬性的聯集。

## Single Table Inheritance 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個圖書館系統，書籍、雜誌與 DVD 都儲存在單一庫存資料表中。這張表包含所有物品共通屬性的欄位，例如 `Title`、`Author`、`PublicationDate` 與 `ItemType`，也包含某些類型專屬的欄位，例如書籍的 `ISBN`、雜誌的 `IssueNumber` 與 DVD 的 `Duration`。每一列代表圖書館中的一件物品，依物品類型不同，有些欄位會留空。這種做法將所有庫存物品放在同一張表中，簡化了資料庫結構，類似資料庫情境下的 Single Table Inheritance。

簡單來說

> Single Table Inheritance 將整個類別階層儲存在單一資料庫資料表中，使用型別鑑別欄位來區分不同的子類別。

Wikipedia 說

> Single table inheritance 是一種在關聯式資料庫中模擬物件導向繼承的方式。從資料庫資料表對應到物件導向語言中的物件時，資料庫中的一個欄位會指出該物件屬於階層中的哪個類別。所有類別的所有欄位都儲存在同一張表中，因此得名「Single Table Inheritance」。

流程圖

![Single Table Inheritance 流程圖](./etc/single-table-inheritance-flowchart.png)

## Java 中 Single Table Inheritance 模式的程式範例

Single Table Inheritance 是一種設計模式，將類別的繼承階層對應到單一資料庫資料表。表中的每一列代表階層中某個類別的一個實例，並使用特殊的鑑別欄位來識別每一列屬於哪個類別。

當繼承階層中的類別在欄位與行為上沒有顯著差異時，這個模式很有用。它簡化了資料庫結構，並可透過避免 join 來提升效能。

讓我們看看這個模式在所提供的程式碼中如何實作。

我們階層中的基礎類別是 `Vehicle`。這個類別具有所有車輛共通的屬性，例如 `manufacturer` 與 `model`。

```java
public abstract class Vehicle {
  private String manufacturer;
  private String model;
  // other common properties...
}
```

我們有兩個子類別 `PassengerVehicle` 與 `TransportVehicle`，它們繼承 `Vehicle` 並加入額外的屬性。

```java
public abstract class PassengerVehicle extends Vehicle {
  private int noOfPassengers;
  // other properties specific to passenger vehicles...
}

public abstract class TransportVehicle extends Vehicle {
  private int loadCapacity;
  // other properties specific to transport vehicles...
}
```

最後，我們有 `Car` 與 `Truck` 等具體類別，分別繼承 `PassengerVehicle` 與 `TransportVehicle`。

```java
public class Car extends PassengerVehicle {
  private int trunkCapacity;
  // other properties specific to cars...
}

public class Truck extends TransportVehicle {
  private int towingCapacity;
  // other properties specific to trucks...
}
```

在這個範例中，我們使用 Hibernate 作為 ORM。我們使用 `@Entity` 與 `@Inheritance` 註解，將類別階層對應到單一資料表。

```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Vehicle {
  // properties...
}
```

`@DiscriminatorColumn` 註解用來指定資料表中的鑑別欄位。這個欄位會保存每一列的類別名稱。

```java
@DiscriminatorColumn(name = "vehicle_type")
public abstract class Vehicle {
  // properties...
}
```

每個子類別使用 `@DiscriminatorValue` 註解指定其鑑別值。

```java
@DiscriminatorValue("CAR")
public class Car extends PassengerVehicle {
  // properties...
}

@DiscriminatorValue("TRUCK")
public class Truck extends TransportVehicle {
  // properties...
}
```

`VehicleService` 類別提供儲存與取得車輛的方法。當我們儲存 `Car` 或 `Truck` 物件時，Hibernate 會自動將鑑別欄位設定為適當的值。當我們取得一輛車時，Hibernate 會使用鑑別欄位來建立正確的類別。

```java
public class VehicleService {
  public Vehicle saveVehicle(Vehicle vehicle) {
    // save vehicle to database...
  }

  public Vehicle getVehicle(Long id) {
    // retrieve vehicle from database...
  }

  public List<Vehicle> getAllVehicles() {
    // retrieve all vehicles from database...
  }
}
```

最後，這是執行我們範例的 Spring Boot 應用程式。

```java
@SpringBootApplication
@AllArgsConstructor
public class SingleTableInheritance implements CommandLineRunner {

  //Autowiring the VehicleService class to execute the business logic methods
  private final VehicleService vehicleService;

  public static void main(String[] args) {
    SpringApplication.run(SingleTableInheritance.class, args);
  }

  @Override
  public void run(String... args) {

    Logger log = LoggerFactory.getLogger(SingleTableInheritance.class);

    log.info("Saving Vehicles :- ");

    // Saving Car to DB as a Vehicle
    Vehicle vehicle1 = new Car("Tesla", "Model S", 4, 825);
    Vehicle car1 = vehicleService.saveVehicle(vehicle1);
    log.info("Vehicle 1 saved : {}", car1);

    // Saving Truck to DB as a Vehicle
    Vehicle vehicle2 = new Truck("Ford", "F-150", 3325, 14000);
    Vehicle truck1 = vehicleService.saveVehicle(vehicle2);
    log.info("Vehicle 2 saved : {}\n", truck1);


    log.info("Fetching Vehicles :- ");

    // Fetching the Car from DB
    Car savedCar1 = (Car) vehicleService.getVehicle(vehicle1.getVehicleId());
    log.info("Fetching Car1 from DB : {}", savedCar1);

    // Fetching the Truck from DB
    Truck savedTruck1 = (Truck) vehicleService.getVehicle(vehicle2.getVehicleId());
    log.info("Fetching Truck1 from DB : {}\n", savedTruck1);

    log.info("Fetching All Vehicles :- ");

    // Fetching the Vehicles present in the DB
    List<Vehicle> allVehiclesFromDb = vehicleService.getAllVehicles();
    allVehiclesFromDb.forEach(s -> log.info(s.toString()));
  }
}
```

主控台輸出：

```
2024-05-27T12:29:49.949+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Starting SingleTableInheritance using Java 17.0.4.1 with PID 56372 (/Users/ilkka.seppala/git/java-design-patterns/single-table-inheritance/target/classes started by ilkka.seppala in /Users/ilkka.seppala/git/java-design-patterns)
2024-05-27T12:29:49.951+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : No active profile set, falling back to 1 default profile: "default"
2024-05-27T12:29:50.154+03:00  INFO 56372 --- [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2024-05-27T12:29:50.176+03:00  INFO 56372 --- [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 19 ms. Found 1 JPA repository interface.
2024-05-27T12:29:50.315+03:00  INFO 56372 --- [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2024-05-27T12:29:50.345+03:00  INFO 56372 --- [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.4.4.Final
2024-05-27T12:29:50.360+03:00  INFO 56372 --- [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2024-05-27T12:29:50.457+03:00  INFO 56372 --- [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2024-05-27T12:29:50.468+03:00  INFO 56372 --- [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2024-05-27T12:29:50.541+03:00  INFO 56372 --- [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:sti user=SA
2024-05-27T12:29:50.542+03:00  INFO 56372 --- [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2024-05-27T12:29:50.930+03:00  INFO 56372 --- [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2024-05-27T12:29:50.953+03:00  INFO 56372 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2024-05-27T12:29:51.094+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Started SingleTableInheritance in 1.435 seconds (process running for 1.678)
2024-05-27T12:29:51.095+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Saving Vehicles :- 
2024-05-27T12:29:51.114+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Vehicle 1 saved : Car{PassengerVehicle(noOfPassengers=4)}
2024-05-27T12:29:51.115+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Vehicle 2 saved : Truck{ TransportVehicle(loadCapacity=3325), towingCapacity=14000}

2024-05-27T12:29:51.115+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Fetching Vehicles :- 
2024-05-27T12:29:51.129+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Fetching Car1 from DB : Car{PassengerVehicle(noOfPassengers=0)}
2024-05-27T12:29:51.130+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Fetching Truck1 from DB : Truck{ TransportVehicle(loadCapacity=0), towingCapacity=14000}

2024-05-27T12:29:51.130+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Fetching All Vehicles :- 
2024-05-27T12:29:51.169+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Car{PassengerVehicle(noOfPassengers=0)}
2024-05-27T12:29:51.169+03:00  INFO 56372 --- [           main] com.iluwatar.SingleTableInheritance      : Truck{ TransportVehicle(loadCapacity=0), towingCapacity=14000}
2024-05-27T12:29:51.172+03:00  INFO 56372 --- [ionShutdownHook] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'
2024-05-27T12:29:51.173+03:00  INFO 56372 --- [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Shutdown initiated...
2024-05-27T12:29:51.174+03:00  INFO 56372 --- [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Shutdown completed.
```

Single Table Inheritance 模式是一種簡單且有效率的方式，可將繼承階層對應到關聯式資料庫。然而，如果子類別有許多專屬欄位，它可能導致資料表稀疏。在這種情況下，Class Table Inheritance 或 Concrete Table Inheritance 等其他模式可能更合適。

## 何時在 Java 中使用 Single Table Inheritance 模式

* 當你有一個子類別共享共同基礎類別的類別階層，並希望將階層的所有實例儲存在單一資料表中時使用。
* 適合中小型應用程式，其中單一資料表的簡潔性勝過某些子類別 null 欄位的效能成本。

## Single Table Inheritance 模式教學

* [Hibernate Tutorial 18 - Implementing Inheritance - Single Table Strategy (Java Brains)](https://www.youtube.com/watch?v=M5YrLtAHtOo)

## Java 中 Single Table Inheritance 模式的真實世界應用

* Java 應用程式中的 Hibernate 與 JPA 實作常使用 Single Table Inheritance 進行 ORM 對應。
* Rails ActiveRecord 開箱即支援 Single Table Inheritance。

## Single Table Inheritance 模式的優點與取捨

優點：

在 Java ORM 中使用 Single Table Inheritance 模式

* 透過減少資料表數量，簡化資料庫結構。
* 所有資料都在同一張表中，更容易管理關係與查詢。

取捨：

* 可能導致資料表填充稀疏，包含許多 null 值。
* 由於資料表大小與需要依型別篩選，可能對大型階層造成效能問題。
* 繼承階層的變更需要變更資料庫結構。

## 相關的 Java 設計模式

* Class Table Inheritance：為階層中的每個類別使用各自的資料表，減少 null 值，但增加 join 的複雜度。
* Concrete Table Inheritance：階層中的每個類別都有自己的資料表，減少冗餘，但增加資料表數量。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3wlDrze)
* [Java Persistence with Hibernate](https://amzn.to/44tP1ox)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Single Table Inheritance (Martin Fowler)](https://www.martinfowler.com/eaaCatalog/singleTableInheritance.html)
