---
title: "Java 中的 Data Access Object 模式：簡化資料庫互動"
shortTitle: Data Access Object (DAO)
description: "探索 Java Data Access Object（DAO）模式，有效分離商業邏輯與資料庫操作。了解實作策略、真實世界範例與最佳實務。"
category: Structural
language: zh-TW
tag:
  - Abstraction
  - Data access
  - Data processing
  - Decoupling
  - Layered architecture
  - Persistence
---

## 別名

* Data Access Layer（資料存取層）
* DAO

## Data Access Object 設計模式的意圖

Data Access Object（DAO）設計模式旨在將應用程式的商業邏輯與持久化層分離，持久化層通常是資料庫或任何其他儲存機制。透過使用 DAO，應用程式可以存取與操作資料，而不必依賴特定的資料庫實作細節。

## Data Access Object 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個圖書館系統，主應用程式管理圖書借閱、使用者帳號與庫存。在此情境中，Data Access Object（DAO）模式會用來將資料庫操作（例如取得圖書詳細資訊、更新使用者紀錄與檢查庫存）與管理借閱和帳號的商業邏輯分離。舉例來說，會有一個 `BookDAO` 類別負責所有與圖書相關的資料庫互動，例如依 ISBN 取得圖書或更新其可借閱狀態。這種抽象讓圖書館系統的主應用程式碼專注於商業規則與工作流程，而 `BookDAO` 則處理複雜的 SQL 查詢與資料管理。這種分離讓系統更容易維護與測試，因為資料來源或商業邏輯的變更可以獨立管理。

簡單來說

> DAO 是我們在底層持久化機制之上提供的介面。

維基百科說

> 在電腦軟體中，資料存取物件（DAO）是一種模式，提供對某種類型資料庫或其他持久化機制的抽象介面。

循序圖

![Data Access Object 循序圖](./etc/dao-sequence-diagram.png)

## Java 中 DAO 模式的程式範例

有一組客戶需要持久化到資料庫。此外，我們需要完整的 CRUD（建立／讀取／更新／刪除）操作，才能輕鬆操作客戶資料。

逐步來看我們的客戶範例，以下是基本的 `Customer` 實體。

```java
@Setter
@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
public class Customer {

    @EqualsAndHashCode.Include
    private int id;
    private String firstName;
    private String lastName;
}
```

以下是 `CustomerDao` 介面以及它的兩種不同實作。`InMemoryCustomerDao` 在記憶體中維護一個簡單的客戶 map，而 `DBCustomerDao` 則是真正的 RDBMS 實作。

```java
public interface CustomerDao {

    Stream<Customer> getAll() throws Exception;

    Optional<Customer> getById(int id) throws Exception;

    boolean add(Customer customer) throws Exception;

    boolean update(Customer customer) throws Exception;

    boolean delete(Customer customer) throws Exception;
}

public class InMemoryCustomerDao implements CustomerDao {

    private final Map<Integer, Customer> idToCustomer = new HashMap<>();

    // implement the interface using the map
}

@Slf4j
@RequiredArgsConstructor
public class DbCustomerDao implements CustomerDao {

  private final DataSource dataSource;

  // implement the interface using the data source
}
```

最後，以下是我們如何使用 DAO 來管理客戶。

```java

@Slf4j
public class App {
    private static final String DB_URL = "jdbc:h2:mem:dao;DB_CLOSE_DELAY=-1";
    private static final String ALL_CUSTOMERS = "customerDao.getAllCustomers(): ";

    public static void main(final String[] args) throws Exception {
        final var inMemoryDao = new InMemoryCustomerDao();
        performOperationsUsing(inMemoryDao);

        final var dataSource = createDataSource();
        createSchema(dataSource);
        final var dbDao = new DbCustomerDao(dataSource);
        performOperationsUsing(dbDao);
        deleteSchema(dataSource);
    }

    private static void deleteSchema(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(CustomerSchemaSql.DELETE_SCHEMA_SQL);
        }
    }

    private static void createSchema(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(CustomerSchemaSql.CREATE_SCHEMA_SQL);
        }
    }

    private static DataSource createDataSource() {
        var dataSource = new JdbcDataSource();
        dataSource.setURL(DB_URL);
        return dataSource;
    }

    private static void performOperationsUsing(final CustomerDao customerDao) throws Exception {
        addCustomers(customerDao);
        LOGGER.info(ALL_CUSTOMERS);
        try (var customerStream = customerDao.getAll()) {
            customerStream.forEach(customer -> LOGGER.info(customer.toString()));
        }
        LOGGER.info("customerDao.getCustomerById(2): " + customerDao.getById(2));
        final var customer = new Customer(4, "Dan", "Danson");
        customerDao.add(customer);
        LOGGER.info(ALL_CUSTOMERS + customerDao.getAll());
        customer.setFirstName("Daniel");
        customer.setLastName("Danielson");
        customerDao.update(customer);
        LOGGER.info(ALL_CUSTOMERS);
        try (var customerStream = customerDao.getAll()) {
            customerStream.forEach(cust -> LOGGER.info(cust.toString()));
        }
        customerDao.delete(customer);
        LOGGER.info(ALL_CUSTOMERS + customerDao.getAll());
    }

    private static void addCustomers(CustomerDao customerDao) throws Exception {
        for (var customer : generateSampleCustomers()) {
            customerDao.add(customer);
        }
    }

    public static List<Customer> generateSampleCustomers() {
        final var customer1 = new Customer(1, "Adam", "Adamson");
        final var customer2 = new Customer(2, "Bob", "Bobson");
        final var customer3 = new Customer(3, "Carl", "Carlson");
        return List.of(customer1, customer2, customer3);
    }
}
```

程式輸出：

```
10:02:09.788 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): 
10:02:09.793 [main] INFO com.iluwatar.dao.App -- Customer(id=1, firstName=Adam, lastName=Adamson)
10:02:09.793 [main] INFO com.iluwatar.dao.App -- Customer(id=2, firstName=Bob, lastName=Bobson)
10:02:09.793 [main] INFO com.iluwatar.dao.App -- Customer(id=3, firstName=Carl, lastName=Carlson)
10:02:09.794 [main] INFO com.iluwatar.dao.App -- customerDao.getCustomerById(2): Optional[Customer(id=2, firstName=Bob, lastName=Bobson)]
10:02:09.794 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): java.util.stream.ReferencePipeline$Head@4c3e4790
10:02:09.794 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): 
10:02:09.795 [main] INFO com.iluwatar.dao.App -- Customer(id=1, firstName=Adam, lastName=Adamson)
10:02:09.795 [main] INFO com.iluwatar.dao.App -- Customer(id=2, firstName=Bob, lastName=Bobson)
10:02:09.795 [main] INFO com.iluwatar.dao.App -- Customer(id=3, firstName=Carl, lastName=Carlson)
10:02:09.795 [main] INFO com.iluwatar.dao.App -- Customer(id=4, firstName=Daniel, lastName=Danielson)
10:02:09.795 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): java.util.stream.ReferencePipeline$Head@5679c6c6
10:02:09.894 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): 
10:02:09.895 [main] INFO com.iluwatar.dao.App -- Customer(id=1, firstName=Adam, lastName=Adamson)
10:02:09.895 [main] INFO com.iluwatar.dao.App -- Customer(id=2, firstName=Bob, lastName=Bobson)
10:02:09.895 [main] INFO com.iluwatar.dao.App -- Customer(id=3, firstName=Carl, lastName=Carlson)
10:02:09.895 [main] INFO com.iluwatar.dao.App -- customerDao.getCustomerById(2): Optional[Customer(id=2, firstName=Bob, lastName=Bobson)]
10:02:09.896 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): java.util.stream.ReferencePipeline$Head@23282c25
10:02:09.897 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): 
10:02:09.897 [main] INFO com.iluwatar.dao.App -- Customer(id=1, firstName=Adam, lastName=Adamson)
10:02:09.897 [main] INFO com.iluwatar.dao.App -- Customer(id=2, firstName=Bob, lastName=Bobson)
10:02:09.898 [main] INFO com.iluwatar.dao.App -- Customer(id=3, firstName=Carl, lastName=Carlson)
10:02:09.898 [main] INFO com.iluwatar.dao.App -- Customer(id=4, firstName=Daniel, lastName=Danielson)
10:02:09.898 [main] INFO com.iluwatar.dao.App -- customerDao.getAllCustomers(): java.util.stream.ReferencePipeline$Head@f2f2cc1
```

## 何時在 Java 中使用 Data Access Object 模式

在以下任一情況使用 Data Access Object：

* 需要抽象化並封裝所有對資料來源的存取。
* 應用程式需要支援多種類型的資料庫或儲存機制，且不需要大幅修改程式碼。
* 你想讓資料庫存取保持乾淨、簡單，並與商業邏輯分離。

## Data Access Object 模式 Java 教學

* [Java 中的 DAO 模式（Baeldung）](https://www.baeldung.com/java-dao-pattern)
* [Data Access Object 模式（TutorialsPoint）](https://www.tutorialspoint.com/design_pattern/data_access_object_pattern.htm)

## DAO 模式在 Java 中的真實世界應用

* 需要與資料庫互動的企業應用程式。
* 需要讓資料存取能適應多種儲存類型（關聯式資料庫、XML 檔案、平面檔案等）的應用程式。
* 提供通用資料存取功能的框架。

## Data Access Object 模式的優點與取捨

優點：

* 解耦：將資料存取邏輯與商業邏輯分離，提升模組化與清晰度。
* 可重用性：DAO 可以在應用程式的不同部分，甚至不同專案中重複使用。
* 可測試性：讓商業邏輯能與資料存取邏輯分開測試，簡化測試工作。
* 彈性：更容易切換底層儲存機制，對應用程式碼的影響最小。

取捨：

* 層次複雜度：為應用程式引入額外層次，可能增加複雜度與開發時間。
* 額外負擔：對於簡單的應用程式，DAO 模式可能引入超出必要的額外負擔。
* 學習曲線：開發者可能需要時間理解並有效實作此模式，尤其是在複雜專案中。

## 相關 Java 設計模式

* [Abstract Factory](https://java-design-patterns.com/patterns/abstract-factory/)：有助於抽象化 DAO 的建立，尤其是在支援多個資料庫或儲存機制時。
* [Factory](https://java-design-patterns.com/patterns/factory/)：可用於動態實例化 DAO，在實作選擇上提供彈性。
* [Service Layer](https://java-design-patterns.com/patterns/service-layer/)：常與 DAO 模式搭配使用，用來定義應用程式的邊界及其可用操作集合。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：可依情境在執行時期變更資料存取策略。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/49u3r91)
* [Expert One-on-One J2EE Design and Development](https://amzn.to/3vK3pfq)
* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3U5cxEI)
* [Professional Java Development with the Spring Framework](https://amzn.to/49tANF0)
