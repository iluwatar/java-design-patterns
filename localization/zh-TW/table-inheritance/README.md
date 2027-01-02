---
title: "Java 中的 Table Inheritance 模式：在關聯式資料庫中建模階層式資料"
shortTitle: Table Inheritance
description: "透過真實世界範例、資料庫結構與教學，探索 Java 中的 Table Inheritance 模式。了解如何在關聯式資料庫中優雅地建模類別階層。"
category: Data access
language: zh-TW
tag:
    - Data access
    - Database
    - Inheritance
    - Persistence
    - Polymorphism
---

## 別名

* Class Table Inheritance（類別資料表繼承）
* Joined Table Inheritance（連接資料表繼承）

## Table Inheritance 設計模式的意圖

透過將階層中的每個類別對應到一張資料庫資料表，在關聯式資料庫中表示繼承階層。

## Table Inheritance 模式的詳細說明與真實世界範例

真實世界範例

> Table Inheritance（Joined Table）模式的一個經典真實世界類比，是管理組織中的員工紀錄：
> 想像一家公司的資料庫儲存員工資訊。所有員工都有共同屬性（姓名、員工編號、到職日期），儲存在一般的「Employee」資料表中。然而，公司也有不同類型的員工：全職員工（有薪資與福利）和約聘人員（時薪、合約期間）。每種員工類型都有不同的資料，儲存在各自專屬的資料表中（「FullTimeEmployee」和「Contractor」），這些資料表會參照主要的「Employee」資料表。
> 這種結構正呼應 Table Inheritance 模式——共同欄位放在共用資料表，獨有欄位拆分到子類別專屬的資料表。

簡單來說

> Table Inheritance 模式將繼承階層中的每個類別對應到它自己的資料庫資料表，將共同屬性儲存在基礎資料表，並將子類別專屬屬性儲存在分開的連接資料表中。

Martin Fowler 說

> 關聯式資料庫不支援繼承，這在對應物件時會造成不一致。為了解決這個問題，Table Inheritance 為階層中的每個類別使用一張分開的資料表，同時透過外來鍵維持關係，讓資料庫中的類別更容易連結在一起。

心智圖

![Table Inheritance 模式心智圖](./etc/table-inheritance-mind-map.png)

## Java 中 Table Inheritance 模式的程式範例

`Vehicle` 類別將作為父類別，我們還會有繼承 `Vehicle` 的子類別 `Car` 和 `Truck`。父類別 `Vehicle` 儲存共同屬性，而子類別儲存它們各自專屬的屬性。

### 模式的關鍵面向：

**父類別（`Vehicle`）：**

父類別儲存共用屬性：

* `make`：車輛的製造商。
* `model`：車輛的型號。
* `year`：製造年份。
* `id`：車輛的唯一識別碼。

這些共同屬性將存放在一張專屬的資料庫資料表中（`Vehicle` 資料表）。

**子類別（`Car` 和 `Truck`）：**

每個子類別新增其類型專屬的屬性：

* `Car`：`numberOfDoors`，表示汽車有幾扇門。
* `Truck`：`payloadCapacity`，表示卡車能承載多少載重。

每個子類別將這些專屬屬性儲存在各自的資料表中（`Car` 和 `Truck` 資料表）。

**外來鍵關係：**

每個子類別資料表透過外來鍵參照父類別資料表。子類別的 `id` 連結到父類別的主鍵，藉此連接共同資料與子類別專屬資料。

### 使用 JPA 註解的 Java 實作：

```java
@Setter
@Getter
public class Vehicle {

   private String make;
   private String model;
   private int year;
   private int id;

   public Vehicle(int year, String make, String model, int id) {
      this.make = make;
      this.model = model;
      this.year = year;
      this.id = id;
   }

   @Override
   public String toString() {
      return "Vehicle{"
              + "id="
              + id
              + ", make='"
              + make
              + '\''
              + ", model='"
              + model
              + '\''
              + ", year="
              + year
              + '}';
   }
}

@Getter
public class Car extends Vehicle {
   private int numDoors;

   public Car(int year, String make, String model, int numDoors, int id) {
      super(year, make, model, id);
      if (numDoors <= 0) {
         throw new IllegalArgumentException("Number of doors must be positive.");
      }
      this.numDoors = numDoors;
   }

   public void setNumDoors(int doors) {
      if (doors <= 0) {
         throw new IllegalArgumentException("Number of doors must be positive.");
      }
      this.numDoors = doors;
   }

   @Override
   public String toString() {
      return "Car{"
              + "id="
              + getId()
              + ", make='"
              + getMake()
              + '\''
              + ", model='"
              + getModel()
              + '\''
              + ", year="
              + getYear()
              + ", numberOfDoors="
              + getNumDoors()
              + '}';
   }
}

@Getter
public class Truck extends Vehicle {
   private double loadCapacity;

   public Truck(int year, String make, String model, double loadCapacity, int id) {
      super(year, make, model, id);
      if (loadCapacity <= 0) {
         throw new IllegalArgumentException("Load capacity must be positive.");
      }
      this.loadCapacity = loadCapacity;
   }

   public void setLoadCapacity(double capacity) {
      if (capacity <= 0) {
         throw new IllegalArgumentException("Load capacity must be positive.");
      }
      this.loadCapacity = capacity;
   }

   @Override
   public String toString() {
      return "Truck{"
              + "id="
              + getId()
              + ", make='"
              + getMake()
              + '\''
              + ", model='"
              + getModel()
              + '\''
              + ", year="
              + getYear()
              + ", payloadCapacity="
              + getLoadCapacity()
              + '}';
   }
}
```

### 上面所用 JPA 註解的說明：

* `@Entity`：表示該類別是一個對應到資料庫資料表的 JPA 實體。
* `@Inheritance(strategy = InheritanceType.JOINED)`：設定連接資料表繼承，意即每個類別（父類別與子類別）都對應到它自己的資料表。
* `@Table(name = "XYZ")`：為了清楚起見，明確指定資料庫資料表名稱。
* `@Id`：標記實體的主鍵。
* `@GeneratedValue(strategy = GenerationType.IDENTITY)`：指定由資料庫自動產生主鍵值。

### 資料庫結構結果：

套用這段程式碼將產生三張結構如下的資料庫資料表：

**Vehicle 資料表**
* id
* make
* model
* year

**Car 資料表**
* id（FK 指向 Vehicle）
* numberOfDoors

**Truck 資料表**
* id（FK 指向 Vehicle）
* payloadCapacity

這種做法清楚地表示了 Table Inheritance（Joined Table）模式，共同屬性集中在父類別資料表中管理，子類別專屬屬性則乾淨地分開放在各自的資料表中。

## 何時在 Java 中使用 Table Inheritance 模式

* 當要在關聯式資料庫中持久化 Java 類別的繼承階層時。
* 適用於類別共用共同屬性、但也有不同欄位的情況。
* 當經常需要跨子類別的多型查詢時特別有幫助。

## Table Inheritance 模式 Java 教學

- [Software Patterns Lexicon：Class Table Inheritance](https://softwarepatternslexicon.com/patterns-sql/4/4/2/)
- [Martin Fowler：Class Table Inheritance](http://thierryroussel.free.fr/java/books/martinfowler/www.martinfowler.com/isa/classTableInheritance.html)

## Table Inheritance 模式在 Java 中的真實世界應用

* Hibernate ORM（Java 中的 `@Inheritance(strategy = InheritanceType.JOINED)`）
* EclipseLink（JPA 中的 Joined Inheritance 策略）
* 建模複雜領域階層的 Spring Data JPA 應用程式。

## Table Inheritance 模式的優點與取捨

優點：

 * 正規化的資料庫結構減少冗餘。
 * 在資料庫層級清楚地建模類別階層。
 * 由於類別區分清楚，較容易實作多型查詢。

取捨：

 * 涉及多個 join 的資料庫查詢複雜度增加。
 * 深層繼承階層因昂貴的 join 而效能降低。
 * 維護負擔隨繼承結構的複雜度而增加。

## 相關 Java 設計模式

* [Single Table Inheritance](https://java-design-patterns.com/patterns/single-table-inheritance/)：另一種策略，將整個類別階層對應到單一資料庫資料表，當偏好較少 join、代價是可為 null 的欄位時很有用。
* Concrete Table Inheritance – 每個子類別都有它自己獨立的資料表；在提供儲存繼承階層的替代做法上與本模式相關。

## 參考資料與致謝

* [Java Persistence with Hibernate](https://amzn.to/44tP1ox)
* [Object-Relational Mapping (Wikipedia)](https://en.wikipedia.org/wiki/Object-relational_mapping)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Pro JPA 2: Mastering the Java Persistence API](https://amzn.to/4b7UoMC)
