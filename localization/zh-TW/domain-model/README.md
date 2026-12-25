---
title: "Java 的 Domain Model 模式：建構穩健的業務邏輯"
shortTitle: Domain Model
description: "透過詳細說明、範例與應用，了解 Java 設計中的 Domain Model 模式。提升你的軟體的模組化、可維護性與可擴展性。"
category: Structural
language: zh-TW
tag:
  - Abstraction
  - Business
  - Data processing
  - Domain
  - Encapsulation
  - Layered architecture
  - Persistence
  - Polymorphism
---

## 別名

* Conceptual Model
* Domain Object Model

## Domain Model 設計模式的意圖

Domain Model 模式旨在於你的軟體中建立一個概念模型，使其與它所要代表的真實世界系統相符。它涉及使用豐富的領域物件，這些物件同時封裝與應用程式領域相關的資料與行為，確保業務邏輯集中化。

## Domain Model 模式的詳細說明與真實世界範例

真實世界範例

> 考慮一個使用 Domain Model 設計模式的線上書店系統。在這個系統中，各種領域物件，例如 `Book`、`Author`、`Customer` 和 `Order`，封裝了核心業務邏輯與規則。例如，`Book` 物件包含書名、作者、價格與庫存數量等屬性，以及管理這些屬性的方法。`Order` 物件管理訂單細節、計算總價，並驗證庫存是否充足。這種做法確保業務邏輯集中在領域物件內，使系統更模組化、更容易維護，並且隨著新功能的加入而具備可擴展性。

白話來說

> Domain Model 是一個領域的物件模型，它同時包含行為與資料。

心智圖

![Domain Model 心智圖](./etc/domain-model-mind-map.png)

## Java 中 Domain Model 模式的程式範例

假設我們需要建構一個電子商務網頁應用程式。在分析需求時，你會注意到有幾個名詞你會反覆提到。它們是你的 Customer，以及顧客所尋找的 Product。這兩者是你的領域專屬類別，而每個類別都會包含一些其領域專屬的業務邏輯。

在電子商務應用程式的範例中，我們需要處理顧客想要購買產品、並在需要時退貨的領域邏輯。我們可以使用 domain model 模式，建立 `Customer` 和 `Product` 類別，其中該類別的每個實例都同時包含行為與資料，並且只代表底層資料表中的一筆記錄。

```java
public class Customer {
    // Customer properties and methods
}

public class Product {
    // Product properties and methods
}
```

資料存取物件（DAO）：這些物件提供一個抽象的資料庫介面。它們用於取得領域實體，並將變更儲存回資料庫。在提供的程式碼中，`CustomerDaoImpl` 和 `ProductDaoImpl` 就是 DAO。

```java
public class CustomerDaoImpl implements CustomerDao {
    // Implementation of the methods defined in the CustomerDao interface
}

public class ProductDaoImpl implements ProductDao {
    // Implementation of the methods defined in the ProductDao interface
}
```

領域邏輯：這被封裝在領域實體內。例如，`Customer` 類別有 `buyProduct` 和 `returnProduct` 等方法，代表顧客可以執行的動作。

```java
public class Customer {
    
    // Other properties and methods...

    public void buyProduct(Product product) {
        // Implementation of buying a product
    }

    public void returnProduct(Product product) {
        // Implementation of returning a product
    }
}
```

應用程式：`App` 類別使用領域實體及其方法來實作應用程式的業務邏輯。

```java
public class App {

    public static final String H2_DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";

    public static final String CREATE_SCHEMA_SQL =
            "CREATE TABLE CUSTOMERS (name varchar primary key, money decimal);"
                    + "CREATE TABLE PRODUCTS (name varchar primary key, price decimal, expiration_date date);"
                    + "CREATE TABLE PURCHASES ("
                    + "product_name varchar references PRODUCTS(name),"
                    + "customer_name varchar references CUSTOMERS(name));";

    public static final String DELETE_SCHEMA_SQL =
            "DROP TABLE PURCHASES IF EXISTS;"
                    + "DROP TABLE CUSTOMERS IF EXISTS;"
                    + "DROP TABLE PRODUCTS IF EXISTS;";

    public static void main(String[] args) throws Exception {

        // Create data source and create the customers, products and purchases tables
        final var dataSource = createDataSource();
        deleteSchema(dataSource);
        createSchema(dataSource);

        // create customer
        var customerDao = new CustomerDaoImpl(dataSource);

        var tom =
                Customer.builder()
                        .name("Tom")
                        .money(Money.of(USD, 30))
                        .customerDao(customerDao)
                        .build();

        tom.save();

        // create products
        var productDao = new ProductDaoImpl(dataSource);

        var eggs =
                Product.builder()
                        .name("Eggs")
                        .price(Money.of(USD, 10.0))
                        .expirationDate(LocalDate.now().plusDays(7))
                        .productDao(productDao)
                        .build();

        var butter =
                Product.builder()
                        .name("Butter")
                        .price(Money.of(USD, 20.00))
                        .expirationDate(LocalDate.now().plusDays(9))
                        .productDao(productDao)
                        .build();

        var cheese =
                Product.builder()
                        .name("Cheese")
                        .price(Money.of(USD, 25.0))
                        .expirationDate(LocalDate.now().plusDays(2))
                        .productDao(productDao)
                        .build();

        eggs.save();
        butter.save();
        cheese.save();

        // show money balance of customer after each purchase
        tom.showBalance();
        tom.showPurchases();

        // buy eggs
        tom.buyProduct(eggs);
        tom.showBalance();

        // buy butter
        tom.buyProduct(butter);
        tom.showBalance();

        // trying to buy cheese, but receive a refusal
        // because he didn't have enough money
        tom.buyProduct(cheese);
        tom.showBalance();

        // return butter and get money back
        tom.returnProduct(butter);
        tom.showBalance();

        // Tom can buy cheese now because he has enough money
        // and there is a discount on cheese because it expires in 2 days
        tom.buyProduct(cheese);

        tom.save();

        // show money balance and purchases after shopping
        tom.showBalance();
        tom.showPurchases();
    }

    private static DataSource createDataSource() {
        var dataSource = new JdbcDataSource();
        dataSource.setUrl(H2_DB_URL);
        return dataSource;
    }

    private static void deleteSchema(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(DELETE_SCHEMA_SQL);
        }
    }

    private static void createSchema(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(CREATE_SCHEMA_SQL);
        }
    }
}
```

程式輸出：

```java
12:17:23.834 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 30.00
12:17:23.836 [main] INFO com.iluwatar.domainmodel.Customer -- Tom didn't bought anything
12:17:23.841 [main] INFO com.iluwatar.domainmodel.Customer -- Tom want to buy Eggs($10,00)...
12:17:23.842 [main] INFO com.iluwatar.domainmodel.Customer -- Tom bought Eggs!
12:17:23.842 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 20.00
12:17:23.842 [main] INFO com.iluwatar.domainmodel.Customer -- Tom want to buy Butter($20,00)...
12:17:23.843 [main] INFO com.iluwatar.domainmodel.Customer -- Tom bought Butter!
12:17:23.843 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 0.00
12:17:23.843 [main] INFO com.iluwatar.domainmodel.Customer -- Tom want to buy Cheese($20,00)...
12:17:23.843 [main] ERROR com.iluwatar.domainmodel.Customer -- Not enough money!
12:17:23.843 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 0.00
12:17:23.843 [main] INFO com.iluwatar.domainmodel.Customer -- Tom want to return Butter($20,00)...
12:17:23.844 [main] INFO com.iluwatar.domainmodel.Customer -- Tom returned Butter!
12:17:23.844 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 20.00
12:17:23.844 [main] INFO com.iluwatar.domainmodel.Customer -- Tom want to buy Cheese($20,00)...
12:17:23.844 [main] INFO com.iluwatar.domainmodel.Customer -- Tom bought Cheese!
12:17:23.846 [main] INFO com.iluwatar.domainmodel.Customer -- Tom balance: USD 0.00
12:17:23.846 [main] INFO com.iluwatar.domainmodel.Customer -- Tom bought: Eggs - $10.00, Cheese - $20.00
```

## 何時在 Java 中使用 Domain Model 模式

* 適用於具有豐富業務邏輯的複雜應用程式。
* 當業務邏輯或領域複雜度很高，且需要一個能密切代表真實世界實體及其關係的模型時。
* 適合領域專家參與開發流程的應用程式，以確保模型準確反映領域概念。

## Domain Model 模式 Java 教學

* [Architecture patterns: domain model and friends (Inviqa)](https://inviqa.com/blog/architecture-patterns-domain-model-and-friends)

## Java 中 Domain Model 模式的真實世界應用

* 企業應用程式（ERP、CRM 系統）
* 金融系統（銀行、交易平台）
* 醫療保健應用程式（病患記錄管理）
* 電子商務平台（產品目錄、購物車）

## Domain Model 模式的優點與取捨

優點：

* 改善溝通：為開發者與領域專家提供共同語言，增進理解與協作。
* 彈性：將業務邏輯封裝在領域實體內，使其更容易修改與擴充，而不影響系統其他部分。
* 可維護性：結構良好的領域模型可以簡化應用程式隨著時間的維護與演進。
* 可重用性：領域類別通常可以在同一領域的不同專案之間重用。

取捨：

* 複雜度：可能引入複雜度，尤其是在簡單的應用程式中，領域模型可能過於繁重。
* 效能疑慮：具有複雜行為的豐富領域物件可能導致效能瓶頸，需要仔細最佳化。
* 學習曲線：需要對領域有良好的理解，對於不熟悉領域概念的開發者而言，可能涉及陡峭的學習曲線。

## 相關的 Java 設計模式

* [Data Access Object (DAO)](https://java-design-patterns.com/patterns/dao/)：用於抽象化並封裝對資料來源的所有存取。
* [Repository](https://java-design-patterns.com/patterns/repository/)：在領域層與資料對應層之間進行中介，表現得像一個記憶體內的領域物件集合。
* [Service Layer](https://java-design-patterns.com/patterns/service-layer/)：透過一層服務來定義應用程式的邊界，該層建立一組可用的操作，並協調應用程式在每個操作中的回應。
* [Unit of Work](https://java-design-patterns.com/patterns/unit-of-work/)：維護受業務交易影響的物件清單，並協調變更的寫出。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3vMCjnP)
* [Implementing Domain-Driven Design](https://amzn.to/4cUX4OL)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Domain Model (Martin Fowler)](https://martinfowler.com/eaaCatalog/domainModel.html)
