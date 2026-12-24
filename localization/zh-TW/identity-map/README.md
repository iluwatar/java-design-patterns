---
title: "Java Identity Map Pattern：管理物件身分以提升效率"
shortTitle: Identity Map
description: "了解 Java 中的 Identity Map pattern。此設計模式防止記憶體中的重複物件，提升應用程式的效能與一致性。探索實作範例、效益與最佳實務。"
category: Behavioral
language: zh-TW
tag:
  - Data access
  - Decoupling
  - Enterprise patterns
  - Object mapping
  - Persistence
  - Performance
---

## Identity Map 設計模式的意圖

Java 中的 Identity Map 設計模式旨在透過將每個已載入物件保存在 map 中，確保每個物件只載入一次，提升資料庫效能與記憶體管理。

## Identity Map Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像你正在籌辦一場會議，並有一個報到櫃檯，每位與會者都必須報到。此情境說明了 Java 中防止重複物件的 Identity Map pattern。為避免不必要的延遲與混亂，每位與會者的詳細資料在首次報到時就輸入電腦系統。若同一位與會者再次來到櫃檯，系統能快速取得其詳細資料，無需他們重新提交相同資訊。這確保每位與會者的資訊都能有效且一致地處理，類似 Identity Map pattern 確保物件只載入一次並在整個應用程式中重用。

用白話來說

> Identity Map 設計模式確保每個獨特物件只載入一次，並從中央註冊表中重用，防止應用程式記憶體中的重複物件。

維基百科說

> 在 DBMS 設計中，identity map pattern 是一種資料庫存取設計模式，用於透過提供特定上下文的記憶體內快取，防止從資料庫重複取得相同物件資料，以提升效能。

循序圖

![Identity Map 循序圖](./etc/identity-map-sequence-diagram.png)

## Java Identity Map Pattern 的程式範例

為了在 Java 程式設計中示範，假設我們已建立資料庫實例，展示 Identity Map pattern 如何避免記憶體中的重複物件。

先來看 `Person` entity 的實作及其欄位：

```java
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter
@Setter
@AllArgsConstructor
public final class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    @EqualsAndHashCode.Include
    private int personNationalId;
    private String name;
    private long phoneNum;

    @Override
    public String toString() {
        return "Person ID is : " + personNationalId + " ; Person Name is : " + name + " ; Phone Number is :" + phoneNum;
    }
}

```

以下是 `PersonFinder` 的實作，它是使用者將用來在資料庫中搜尋記錄的 entity。它附有相關的 DB。它也維護一個 `IdentityMap` 來儲存最近讀取的記錄。

```java
@Slf4j
@Getter
@Setter
public class PersonFinder {
    private static final long serialVersionUID = 1L;
    //  Access to the Identity Map
    private IdentityMap identityMap = new IdentityMap();
    private PersonDbSimulatorImplementation db = new PersonDbSimulatorImplementation();

    public Person getPerson(int key) {
        // Try to find person in the identity map
        Person person = this.identityMap.getPerson(key);
        if (person != null) {
            LOGGER.info("Person found in the Map");
            return person;
        } else {
            // Try to find person in the database
            person = this.db.find(key);
            if (person != null) {
                this.identityMap.addPerson(person);
                LOGGER.info("Person found in DB.");
                return person;
            }
            LOGGER.info("Person with this ID does not exist.");
            return null;
        }
    }
}

```

上述類別中的 identity map 欄位只是 hashMap 的抽象，以 **personNationalId** 為鍵、對應的人員物件為值。以下是其實作：

```java
@Slf4j
@Getter
public class IdentityMap {
    private Map<Integer, Person> personMap = new HashMap<>();

    public void addPerson(Person person) {
        if (!personMap.containsKey(person.getPersonNationalId())) {
            personMap.put(person.getPersonNationalId(), person);
        } else { // Ensure that addPerson does not update a record. This situation will never arise in our implementation. Added only for testing purposes.
            LOGGER.info("Key already in Map");
        }
    }

    public Person getPerson(int id) {
        Person person = personMap.get(id);
        if (person == null) {
            LOGGER.info("ID not in Map.");
        }
        return person;
    }

    public int size() {
        if (personMap == null) {
            return 0;
        }
        return personMap.size();
    }
}
```

現在，來看 identity map 在我們 `App` 的 `main` 函式中如何運作。

```java
public static void main(String[] args) {

    // Dummy Persons
    Person person1 = new Person(1, "John", 27304159);
    Person person2 = new Person(2, "Thomas", 42273631);
    Person person3 = new Person(3, "Arthur", 27489171);
    Person person4 = new Person(4, "Finn", 20499078);
    Person person5 = new Person(5, "Michael", 40599078);

    // Init database
    PersonDbSimulatorImplementation db = new PersonDbSimulatorImplementation();
    db.insert(person1);
    db.insert(person2);
    db.insert(person3);
    db.insert(person4);
    db.insert(person5);

    // Init a personFinder
    PersonFinder finder = new PersonFinder();
    finder.setDb(db);

    // Find persons in DataBase not the map.
    LOGGER.info(finder.getPerson(2).toString());
    LOGGER.info(finder.getPerson(4).toString());
    LOGGER.info(finder.getPerson(5).toString());
    // Find the person in the map.
    LOGGER.info(finder.getPerson(2).toString());
}
```

執行範例產生以下主控台輸出：

```
11:19:43.775 [main] INFO com.iluwatar.identitymap.IdentityMap -- ID not in Map.
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonDbSimulatorImplementation -- Person ID is : 2 ; Person Name is : Thomas ; Phone Number is :42273631
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonFinder -- Person found in DB.
11:19:43.780 [main] INFO com.iluwatar.identitymap.App -- Person ID is : 2 ; Person Name is : Thomas ; Phone Number is :42273631
11:19:43.780 [main] INFO com.iluwatar.identitymap.IdentityMap -- ID not in Map.
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonDbSimulatorImplementation -- Person ID is : 4 ; Person Name is : Finn ; Phone Number is :20499078
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonFinder -- Person found in DB.
11:19:43.780 [main] INFO com.iluwatar.identitymap.App -- Person ID is : 4 ; Person Name is : Finn ; Phone Number is :20499078
11:19:43.780 [main] INFO com.iluwatar.identitymap.IdentityMap -- ID not in Map.
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonDbSimulatorImplementation -- Person ID is : 5 ; Person Name is : Michael ; Phone Number is :40599078
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonFinder -- Person found in DB.
11:19:43.780 [main] INFO com.iluwatar.identitymap.App -- Person ID is : 5 ; Person Name is : Michael ; Phone Number is :40599078
11:19:43.780 [main] INFO com.iluwatar.identitymap.IdentityMap -- Person ID is : 2 ; Person Name is : Thomas ; Phone Number is :42273631
11:19:43.780 [main] INFO com.iluwatar.identitymap.PersonFinder -- Person found in the Map
11:19:43.780 [main] INFO com.iluwatar.identitymap.App -- Person ID is : 2 ; Person Name is : Thomas ; Phone Number is :42273631
```

## 何時在 Java 中使用 Identity Map Pattern

Identity Map 設計模式用於在單一工作階段或交易內多次存取相同資料的 Java 應用程式，確保有效的物件對應與一致性。

## Identity Map Pattern Java 教學

* [Identity Map Pattern (Source Code Examples)](https://www.sourcecodeexamples.net/2018/04/identity-map-pattern.html)

## Java Identity Map Pattern 的真實世界應用

* Java 中的 ORM（物件關聯對應）框架通常實作 Identity Maps，以更有效處理資料庫互動，展現此模式在 Java 設計模式中的重要性。
* 企業應用程式在不同業務流程間維持一致的資料狀態。

## Identity Map Pattern 的效益與取捨

效益：

* 透過確保每個物件只有一份副本存在記憶體中，減少記憶體使用。
* 防止更新期間的不一致，因為應用程式所有部分都參照相同實例。
* 透過避免重複讀取資料庫中的相同資料，提升效能。

取捨：

* 增加物件管理與持久化邏輯的複雜度。
* 若管理不當，可能導致資料過時，尤其在並行環境中。

## 相關 Java 設計模式

* [Data Mapper](https://java-design-patterns.com/patterns/data-mapper/)：將持久化邏輯與領域邏輯分離。Data Mapper 可使用 Identity Map 確保每個物件只載入一次，提升效能與資料一致性。
* [Unit of Work](https://java-design-patterns.com/patterns/unit-of-work/)：透過追蹤變更與處理交易一致性，協調多個物件的動作。Identity Map 在 Unit of Work 內用於追蹤受交易影響的物件。

## 參考資料與致謝

* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Java Persistence with Hibernate](https://amzn.to/4aUfyhd)
* [Pro Java EE Spring Patterns: Best Practices and Design Strategies Implementing Java EE Patterns with the Spring Framework](https://amzn.to/49YQN24)
