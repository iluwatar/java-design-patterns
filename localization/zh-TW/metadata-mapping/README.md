---
title: "Java 中的 Metadata Mapping 模式：無縫銜接物件與資料儲存"
shortTitle: Metadata Mapping
description: "探索 Metadata Mapping 設計模式，用於管理 Java 應用程式中資料庫記錄與物件之間的對應。了解使用 Hibernate 的實作方式、使用情境、優點與最佳實務。"
category: Data access
language: zh-TW
tag:
  - Decoupling
  - Enterprise patterns
  - Object mapping
  - Persistence
---

## Metadata Mapping 設計模式的意圖

Metadata Mapping 設計模式旨在管理資料庫記錄與 Java 物件之間的對應，使資料庫結構與物件模型保持解耦且易於管理。

## Metadata Mapping 模式的詳細說明與真實範例

真實範例

> Metadata Mapping 設計模式的類似真實範例可見於線上零售系統。在這類系統中，產品往往依其類別而有不同的屬性。例如，電子產品可能有電池續航力與螢幕尺寸等屬性，而服飾可能有尺寸與布料類型等屬性。使用 Metadata Mapping，系統可以動態地將這些不同的屬性對應到產品物件，而無需修改底層的類別結構。這種彈性讓新類別與屬性推出時，產品屬性的更新與管理變得容易，確保系統能隨著產品格局的變化而演進。

白話說明

> Metadata Mapping 指定類別與資料表之間的對應，使我們能像對待 Java 類別一樣對待任何資料庫的資料表。

維基百科的說明

> 建立一個可在程式語言內部使用的「虛擬[物件資料庫](https://en.wikipedia.org/wiki/Object_database)」。

流程圖

![Metadata Mapping 流程圖](./etc/metadata-mapping-flowchart.png)

## Java 中 Metadata Mapping 模式的程式範例

Hibernate ORM 工具使用 Metadata Mapping 模式，透過 XML 或程式碼中的註解來指定類別與資料表之間的對應。

我們給出一個存取 `h2` 資料庫中 `user_account` 資料表資訊的範例。首先，我們用 `h2` 建立 `user_account` 資料表：

```java
@Slf4j
public class DatabaseUtil {
  private static final String DB_URL = "jdbc:h2:mem:metamapping";
  private static final String CREATE_SCHEMA_SQL = "DROP TABLE IF EXISTS `user_account`;"
      + "CREATE TABLE `user_account` (\n"
      + "  `id` int(11) NOT NULL AUTO_INCREMENT,\n"
      + "  `username` varchar(255) NOT NULL,\n"
      + "  `password` varchar(255) NOT NULL,\n"
      + "  PRIMARY KEY (`id`)\n"
      + ");";
    
  static {
    LOGGER.info("create h2 database");
    var source = new JdbcDataSource();
    source.setURL(DB_URL);
    try (var statement = source.getConnection().createStatement()) {
      statement.execute(CREATE_SCHEMA_SQL);
    } catch (SQLException e) {
      LOGGER.error("unable to create h2 data source", e);
    }
  }
}
```

相應地，以下是基本的 `User` 實體。

```java
@Setter
@Getter
@ToString
public class User {
  private Integer id;
  private String username;
  private String password;
    
  public User(String username, String password) {
    this.username = username;
    this.password = password;
  }
}
```

接著我們撰寫一個 `xml` 檔案，來呈現資料表與物件之間的對應：

```xml
<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE hibernate-mapping PUBLIC
    "-//Hibernate/Hibernate Mapping DTD//EN"
    "http://www.hibernate.org/dtd/hibernate-mapping-3.0.dtd">

<hibernate-mapping>
  <class name="com.iluwatar.metamapping.model.User" table="user_account">
    <id name="id" type="java.lang.Integer" column="id">
      <generator class="native"/>
    </id>
    <property name="username" column="username" type="java.lang.String"/>
    <property name="password" column="password" type="java.lang.String"/>
  </class>
</hibernate-mapping>
```

我們使用 `Hibernate` 來解析對應並連接資料庫，以下是其設定：

```xml
<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE hibernate-configuration PUBLIC
    "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
    "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">
<hibernate-configuration>
  <session-factory>
    <!-- JDBC Database connection settings -->
    <property name="connection.url">jdbc:h2:mem:metamapping</property>
    <property name="connection.driver_class">org.h2.Driver</property>
    <!-- JDBC connection pool settings ... using built-in test pool -->
    <property name="connection.pool_size">1</property>
    <!-- Select our SQL dialect -->
    <property name="dialect">org.hibernate.dialect.H2Dialect</property>
    <!-- Echo the SQL to stdout -->
    <property name="show_sql">false</property>
    <!-- Drop and re-create the database schema on startup -->
    <property name="hbm2ddl.auto">create-drop</property>
    <mapping resource="com/iluwatar/metamapping/model/User.hbm.xml" />
  </session-factory>
</hibernate-configuration>
```

接著我們就能透過 `Hibernate` 像存取物件一樣存取資料表，以下是一些 CRUD 操作：

```java
@Slf4j
public class UserService {
  private static final SessionFactory factory = HibernateUtil.getSessionFactory();

  public List<User> listUser() {
    LOGGER.info("list all users.");
    List<User> users = new ArrayList<>();
    try (var session = factory.openSession()) {
      var tx = session.beginTransaction();
      List<User> userIter = session.createQuery("FROM User").list();
      for (var iterator = userIter.iterator(); iterator.hasNext();) {
        users.add(iterator.next());
      }
      tx.commit();
    } catch (HibernateException e) {
      LOGGER.debug("fail to get users", e);
    }
    return users;
  }
  
  // other CRUDs ->
  // ...
    
  public void close() {
    HibernateUtil.shutdown();
  }
}
```

以下是我們的 `App` 類別，其中包含用於執行範例的 `main` 函式。

```java
@Slf4j
public class App {

  public static void main(String[] args) {
    // get service
    var userService = new UserService();
    // use create service to add users
    for (var user : generateSampleUsers()) {
      var id = userService.createUser(user);
      LOGGER.info("Add user" + user + "at" + id + ".");
    }
    // use list service to get users
    var users = userService.listUser();
    LOGGER.info(String.valueOf(users));
    // use get service to get a user
    var user = userService.getUser(1);
    LOGGER.info(String.valueOf(user));
    // change password of user 1
    user.setPassword("new123");
    // use update service to update user 1
    userService.updateUser(1, user);
    // use delete service to delete user 2
    userService.deleteUser(2);
    // close service
    userService.close();
  }

  public static List<User> generateSampleUsers() {
    final var user1 = new User("ZhangSan", "zhs123");
    final var user2 = new User("LiSi", "ls123");
    final var user3 = new User("WangWu", "ww123");
    return List.of(user1, user2, user3);
  }
}
```

主控台輸出：

```
14:44:17.792 [main] INFO  org.hibernate.Version - HHH000412: Hibernate ORM core version 5.6.12.Final
14:44:17.977 [main] INFO  o.h.annotations.common.Version - HCANN000001: Hibernate Commons Annotations {5.1.2.Final}
14:44:18.216 [main] WARN  o.hibernate.orm.connections.pooling - HHH10001002: Using Hibernate built-in connection pool (not for production use!)
14:44:18.217 [main] INFO  o.hibernate.orm.connections.pooling - HHH10001005: using driver [org.h2.Driver] at URL [jdbc:h2:mem:metamapping]
14:44:18.217 [main] INFO  o.hibernate.orm.connections.pooling - HHH10001001: Connection properties: {}
14:44:18.217 [main] INFO  o.hibernate.orm.connections.pooling - HHH10001003: Autocommit mode: false
14:44:18.219 [main] INFO  o.h.e.j.c.i.DriverManagerConnectionProviderImpl - HHH000115: Hibernate connection pool size: 1 (min=1)
14:44:18.276 [main] INFO  org.hibernate.dialect.Dialect - HHH000400: Using dialect: org.hibernate.dialect.H2Dialect
14:44:18.463 [main] INFO  o.hibernate.orm.connections.access - HHH10001501: Connection obtained from JdbcConnectionAccess [org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator$ConnectionProviderJdbcConnectionAccess@73a8e994] for (non-JTA) DDL execution was not in auto-commit mode; the Connection 'local transaction' will be committed and the Connection will be set into auto-commit mode.
14:44:18.465 [main] INFO  o.hibernate.orm.connections.access - HHH10001501: Connection obtained from JdbcConnectionAccess [org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator$ConnectionProviderJdbcConnectionAccess@7affc159] for (non-JTA) DDL execution was not in auto-commit mode; the Connection 'local transaction' will be committed and the Connection will be set into auto-commit mode.
14:44:18.470 [main] INFO  o.h.e.t.j.p.i.JtaPlatformInitiator - HHH000490: Using JtaPlatform implementation: [org.hibernate.engine.transaction.jta.platform.internal.NoJtaPlatform]
14:44:18.473 [main] INFO  c.i.metamapping.service.UserService - create user: ZhangSan
14:44:18.508 [main] INFO  c.i.metamapping.service.UserService - create user ZhangSan at 1
14:44:18.508 [main] INFO  com.iluwatar.metamapping.App - Add userUser(id=1, username=ZhangSan, password=zhs123)at1.
14:44:18.508 [main] INFO  c.i.metamapping.service.UserService - create user: LiSi
14:44:18.509 [main] INFO  c.i.metamapping.service.UserService - create user LiSi at 2
14:44:18.509 [main] INFO  com.iluwatar.metamapping.App - Add userUser(id=2, username=LiSi, password=ls123)at2.
14:44:18.509 [main] INFO  c.i.metamapping.service.UserService - create user: WangWu
14:44:18.512 [main] INFO  c.i.metamapping.service.UserService - create user WangWu at 3
14:44:18.512 [main] INFO  com.iluwatar.metamapping.App - Add userUser(id=3, username=WangWu, password=ww123)at3.
14:44:18.512 [main] INFO  c.i.metamapping.service.UserService - list all users.
14:44:18.542 [main] INFO  com.iluwatar.metamapping.App - [User(id=1, username=ZhangSan, password=zhs123), User(id=2, username=LiSi, password=ls123), User(id=3, username=WangWu, password=ww123)]
14:44:18.542 [main] INFO  c.i.metamapping.service.UserService - get user at: 1
14:44:18.545 [main] INFO  com.iluwatar.metamapping.App - User(id=1, username=ZhangSan, password=zhs123)
14:44:18.545 [main] INFO  c.i.metamapping.service.UserService - update user at 1
14:44:18.548 [main] INFO  c.i.metamapping.service.UserService - delete user at: 2
14:44:18.550 [main] INFO  o.h.t.s.i.SchemaDropperImpl$DelayedDropActionImpl - HHH000477: Starting delayed evictData of schema as part of SessionFactory shut-down'
14:44:18.550 [main] INFO  o.hibernate.orm.connections.access - HHH10001501: Connection obtained from JdbcConnectionAccess [org.hibernate.engine.jdbc.env.internal.JdbcEnvironmentInitiator$ConnectionProviderJdbcConnectionAccess@7b5cc918] for (non-JTA) DDL execution was not in auto-commit mode; the Connection 'local transaction' will be committed and the Connection will be set into auto-commit mode.
14:44:18.551 [main] INFO  o.hibernate.orm.connections.pooling - HHH10001008: Cleaning up connection pool [jdbc:h2:mem:metamapping]
```

## 何時在 Java 中使用 Metadata Mapping 模式

當你需要在 Java 應用程式中銜接物件導向領域模型與關聯式資料庫之間的落差，且不將資料庫查詢寫死在領域邏輯中時，使用 Metadata Mapping 設計模式。

## Java 中 Metadata Mapping 模式的真實應用

* Hibernate、JPA、EclipseLink 與 MyBatis 等物件關聯對應（ORM）框架經常利用 Metadata Mapping 設計模式，將 Java 物件對應到資料庫資料表。
* 在企業應用程式中將資料庫資料列對應到領域物件。

## Metadata Mapping 模式的優點與取捨

優點：

* 將物件模型與資料庫結構解耦，使兩者能獨立演進。
* 減少與資料存取相關的樣板程式碼。
* 集中對應邏輯，使變更更易於管理。

取捨：

* 由於多了一層抽象，增加了複雜度。
* 若未妥善最佳化，可能影響效能。

## 相關的 Java 設計模式

* [Data Mapper](https://java-design-patterns.com/patterns/data-mapper/)：Metadata Mapping 經常在更廣泛的 Data Mapper 模式內使用，以促進對應流程。
* Active Record：與 Active Record 不同，Metadata Mapping 將資料存取邏輯與領域實體分離。
* [Repository](https://java-design-patterns.com/patterns/repository/)：與 Repository 模式搭配良好，透過進一步抽象化資料存取，使更複雜的領域邏輯能與資料對應乾淨地分離。

## 參考資料與致謝

* [J2EE Design Patterns](https://amzn.to/4dpzgmx)
* [Java Persistence with Hibernate](https://amzn.to/44tP1ox)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Pro JPA 2: Mastering the Java Persistence API](https://amzn.to/4b7UoMC)
