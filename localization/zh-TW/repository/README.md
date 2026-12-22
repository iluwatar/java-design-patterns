---
title: "Java 的 Repository 模式：以抽象化的持久化簡化資料存取"
shortTitle: Repository
description: "了解 Java 的 Repository 設計模式如何強化資料存取與抽象化，簡化應用程式架構，同時提升可維護性與解耦程度。非常適合希望簡化資料管理的 Java 開發者。"
category: Data access
language: zh-TW
tag:
  - Abstraction
  - Data access
  - Decoupling
  - Persistence
---

## Repository 設計模式的意圖

Repository 設計模式是管理所有 Java 資料存取邏輯的中央樞紐，它將資料儲存與擷取的細節從應用程式的其他部分抽象出來。

## Repository 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個圖書館系統，圖書館員就扮演 repository 的角色。讀者不必自己在整個圖書館裡搜尋一本書（資料），而是去找圖書館員（repository），他確切知道每本書在哪裡，無論書是在書架上、儲藏室裡，還是被別人借走了。圖書館員抽象化了書籍儲存的複雜性，讓讀者無需理解儲存系統就能索取書籍。這種安排簡化了讀者（client）的流程，並集中管理書籍（資料存取邏輯）。

用白話來說

> Repository 模式提供了一個集中處理所有資料存取邏輯的地方，將資料儲存與擷取的複雜性從應用程式的其他部分抽象出來。

[Microsoft 文件](https://docs.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/infrastructure-persistence-layer-design) 說

> Repository 是封裝存取資料來源所需邏輯的類別或元件。它們集中了常見的資料存取功能，提供更好的可維護性，並將存取資料庫所用的基礎架構或技術與領域模型層解耦。

循序圖

![Repository 循序圖](./etc/repository-sequence-diagram.png)

## Java 中 Repository 模式的程式範例

我們先來看需要持久化的 person 實體。

```java

@ToString
@EqualsAndHashCode
@Setter
@Getter
@Entity
@NoArgsConstructor
public class Person {

    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String surname;
    private int age;

    public Person(String name, String surname, int age) {
        this.name = name;
        this.surname = surname;
        this.age = age;
    }
}
```

我們使用 Spring Data 來建立 `PersonRepository`，因此變得非常簡單。

```java
@Repository
public interface PersonRepository extends CrudRepository<Person, Long>, JpaSpecificationExecutor<Person> {
    Person findByName(String name);
}
```

此外，我們定義了一個輔助類別 `PersonSpecifications`，用於 specification 查詢。

```java
public class PersonSpecifications {

    public static class AgeBetweenSpec implements Specification<Person> {

        private final int from;
        private final int to;

        public AgeBetweenSpec(int from, int to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public Predicate toPredicate(Root<Person> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
            return cb.between(root.get("age"), from, to);
        }
    }

    public static class NameEqualSpec implements Specification<Person> {

        public String name;

        public NameEqualSpec(String name) {
            this.name = name;
        }

        public Predicate toPredicate(Root<Person> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
            return cb.equal(root.get("name"), this.name);
        }
    }
}
```

以下是 repository 範例的實際運作。

```java
  public static void main(String[] args) {

    var context = new ClassPathXmlApplicationContext("applicationContext.xml");
    var repository = context.getBean(PersonRepository.class);

    var peter = new Person("Peter", "Sagan", 17);
    var nasta = new Person("Nasta", "Kuzminova", 25);
    var john = new Person("John", "lawrence", 35);
    var terry = new Person("Terry", "Law", 36);

    // Add new Person records
    repository.save(peter);
    repository.save(nasta);
    repository.save(john);
    repository.save(terry);

    // Count Person records
    LOGGER.info("Count Person records: {}", repository.count());

    // Print all records
    var persons = (List<Person>) repository.findAll();
    persons.stream().map(Person::toString).forEach(LOGGER::info);

    // Update Person
    nasta.setName("Barbora");
    nasta.setSurname("Spotakova");
    repository.save(nasta);

    repository.findById(2L).ifPresent(p -> LOGGER.info("Find by id 2: {}", p));

    // Remove record from Person
    repository.deleteById(2L);

    // count records
    LOGGER.info("Count Person records: {}", repository.count());

    // find by name
    repository
            .findOne(new PersonSpecifications.NameEqualSpec("John"))
            .ifPresent(p -> LOGGER.info("Find by John is {}", p));

    // find by age
    persons = repository.findAll(new PersonSpecifications.AgeBetweenSpec(20, 40));

    LOGGER.info("Find Person with age between 20,40: ");
    persons.stream().map(Person::toString).forEach(LOGGER::info);

    repository.deleteAll();

    context.close();
}
```

程式輸出：

```
INFO  [2024-05-27 07:00:32,847] com.iluwatar.repository.App: Count Person records: 4
INFO  [2024-05-27 07:00:32,859] com.iluwatar.repository.App: Person(id=1, name=Peter, surname=Sagan, age=17)
INFO  [2024-05-27 07:00:32,859] com.iluwatar.repository.App: Person(id=2, name=Nasta, surname=Kuzminova, age=25)
INFO  [2024-05-27 07:00:32,859] com.iluwatar.repository.App: Person(id=3, name=John, surname=lawrence, age=35)
INFO  [2024-05-27 07:00:32,859] com.iluwatar.repository.App: Person(id=4, name=Terry, surname=Law, age=36)
INFO  [2024-05-27 07:00:32,869] com.iluwatar.repository.App: Find by id 2: Person(id=2, name=Barbora, surname=Spotakova, age=25)
INFO  [2024-05-27 07:00:32,873] com.iluwatar.repository.App: Find by John is Person(id=3, name=John, surname=lawrence, age=35)
INFO  [2024-05-27 07:00:32,878] com.iluwatar.repository.App: Find Person with age between 20,40: 
INFO  [2024-05-27 07:00:32,881] com.iluwatar.repository.App: Person(id=3, name=John, surname=lawrence, age=35)
INFO  [2024-05-27 07:00:32,881] com.iluwatar.repository.App: Person(id=4, name=Terry, surname=Law, age=36)
```

## 何時在 Java 中使用 Repository 模式

* 當你希望在 Java 應用程式中將商業邏輯與資料存取層解耦，確保程式碼更具彈性與可維護性時，套用 Repository 模式。
* 適用於可能使用多個資料來源，且商業邏輯應無需知道資料來源細節的情境。
* 非常適合測試用途，因為它允許使用 mock repository。

## Repository 模式 Java 教學

* [Don’t use DAO, use Repository (Thinking in Objects)](http://thinkinginobjects.com/2012/08/26/dont-use-dao-use-repository/)
* [Advanced Spring Data JPA - Specifications and Querydsl (Spring)](https://spring.io/blog/2011/04/26/advanced-spring-data-jpa-specifications-and-querydsl/)
* [Repository Pattern Benefits and Spring Implementation (Stack Overflow)](https://stackoverflow.com/questions/40068965/repository-pattern-benefits-and-spring-implementation)
* [Design patterns that I often avoid: Repository pattern (InfoWorld)](https://www.infoworld.com/article/3117713/design-patterns-that-i-often-avoid-repository-pattern.html)

## Repository 模式在 Java 中的真實世界應用

* Spring Data JPA 是 Repository 模式的典範，它在 JPA 實作之上提供了一個強大的 repository 抽象層，專為 Java 量身打造。
* Hibernate：經常與扮演 repository 角色的 DAO 一起使用，用於存取與管理資料實體。
* Java EE 應用程式經常利用 repository 模式，將商業邏輯與資料存取程式碼分離。

## Repository 模式的好處與取捨

好處：

* 透過集中資料存取邏輯，提升程式碼的可維護性與可讀性。
* 允許使用 repository 的 mock 實作，增強可測試性。
* 促進商業邏輯與資料存取層之間的鬆散耦合。

取捨：

* 引入額外的抽象層，可能增加複雜度。
* 抽象層可能帶來效能負擔。

## 相關的 Java 設計模式

* [Data Mapper](https://java-design-patterns.com/patterns/data-mapper/)：Repository 處理資料存取，而 Data Mapper 負責在物件與資料庫之間傳輸資料，維護資料完整性。
* [Unit of Work](https://java-design-patterns.com/patterns/unit-of-work/)：經常與 Repository 一起使用，用於管理交易並追蹤資料的變更。

## 參考資料與致謝

* [Domain-Driven Design: Tackling Complexity in the Heart of Software](https://amzn.to/3wlDrze)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
