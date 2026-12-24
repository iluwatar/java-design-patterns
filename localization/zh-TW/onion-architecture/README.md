---
title: "Java Onion Architecture：打造易維護且可測試應用程式的分層方法"
shortTitle: Onion Architecture
description: "了解 Onion Architecture pattern 如何促進 Java 應用程式的可維護性、可測試性與關注點分離。探索範例、效益與最佳實務。"
category: Architectural
language: zh-TW
tag:
  - Decoupling
  - Enterprise patterns
  - Integration
  - Microservices
  - Scalability
  - Security
---
## Microservices API Gateway 設計模式的意圖

在此專案中，實作展示了 **Onion Architecture**，相依方向清楚：基礎設施與應用層相依於領域層，但領域層是獨立的。

核心意圖是將業務規則放在 `domain`、在 `application` 中協調使用案例，並將交付／持久化／API 細節隔離在 `infrastructure`。

目前實作重點：

* `domain`：`Person`、`Category`、`PersonRepository`、`DomainException`
* `application`：`SavePersonUseCase`、`GetPersonUseCase`、DTO records
* `infrastructure`：Spring Boot REST controller、JPA entities、repository adapter、bean wiring

## 別名

* Ports and Adapters Architecture
* Hexagonal-style layering（概念上相關）
* Dependency-rule-first architecture

## Onion Architecture Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個人員管理服務，其業務驗證無論資料如何儲存或暴露都必須保持一致。在此程式碼庫中，`Person` 與 `Category` 強制不變量（例如 age >= 18、必填 email/category），使用案例協調行為，基礎設施則適配 HTTP + JPA 的關注點。這讓持久化或 Web 層能演進，而不需改變核心領域規則。

用白話來說

> 此專案將業務邏輯放在中心，並將框架視為其周圍可替換的細節。

維基百科說

> Onion Architecture 是一種軟體架構模式，透過將程式碼組織成同心層、領域模型位於中心，強調關注點分離與相依反轉。

循序圖

![Onion Architecture 類別圖](./etc/onion-architecture.png)

此實作中的請求流程：

1. 用戶端呼叫 `PersonController` 中的 REST 端點（`/api/persons`、`/api/persons/{id}`）
2. Controller 委派給 `SavePersonUseCase` 或 `GetPersonUseCase`
3. 使用案例與來自 `domain` 的 `PersonRepository` 抽象互動
4. `PersonRepositoryAdapter` 對應 domain <-> JPA 並委派給 `SpringDataPersonRepository`
5. 回應 DTO（`PersonResponse`）回傳給用戶端

## Java Onion Architecture Pattern 的程式範例

此儲存庫公開了一個簡單的人員 API，由使用案例與領域模型支援。

Controller（基礎設施層）：

```java
@RestController
@RequestMapping("/api")
public class PersonController {

    @GetMapping("/persons/{id}")
    public ResponseEntity<PersonResponse> getPerson(@PathVariable Long id) {
        var person = getPersonUseCase.execute(id);
        return ResponseEntity.ok(person);
    }

    @GetMapping("/persons")
    public ResponseEntity<List<PersonResponse>> getAllPersons() {
        var persons = getPersonUseCase.executeAll();
        return ResponseEntity.ok(persons);
    }

    @PostMapping("/persons")
    public ResponseEntity<PersonResponse> savePerson(@RequestBody SavePersonCommand command) {
        try {
            var savedPerson = savePersonUseCase.execute(command);
            return ResponseEntity.status(HttpStatus.OK).body(savedPerson);
        } catch (DomainException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
```

使用案例（應用層）：

```java
public class SavePersonUseCase {

    private final PersonRepository repository;

    public PersonResponse execute(SavePersonCommand command) {
        var category = new Category(command.categoryId(), command.categoryType());
        var person = new Person(
                null,
                command.firstName(),
                command.lastName(),
                command.age(),
                command.phoneNumber(),
                command.email(),
                category);

        var savedPerson = repository.save(person);
        return new PersonResponse(
                savedPerson.getId(),
                savedPerson.getFirstName(),
                savedPerson.getLastName(),
                savedPerson.getAge(),
                savedPerson.getPhoneNumber(),
                savedPerson.getEmail(),
                savedPerson.getCategory().getId(),
                savedPerson.getCategory().getType()
        );
    }
}
```

領域驗證（領域層）：

```java
public class Person {
    public Person(Long id, String firstName, String lastName, int age,
                  String phoneNumber, String email, Category category) {
        validateNames(firstName, lastName);
        validateAge(age);
        validatePhone(phoneNumber);
        validateEmail(email);
        validateCategory(category);
        // assign fields...
    }
}
```

Repository adapter（基礎設施 -> 領域 port）：

```java
@Repository
public class PersonRepositoryAdapter implements PersonRepository {

    private final SpringDataPersonRepository repository;

    @Override
    public Optional<Person> findById(Long id) {
        return repository.findById(id).map(this::mapToDomain);
    }

    @Override
    public Person save(Person person) {
        JpaPersonEntity savedEntity = repository.save(mapToEntity(person));
        return mapToDomain(savedEntity);
    }
}
```

- **Maven 3.6.0** 或更高版本

### 建置步驟

1. **前往 onion-architecture 模組目錄：**
   ```bash
   cd java-design-patterns/onion-architecture
   ```

2. **建置所有模組：**
   ```bash
   mvn clean package
   ```
   這將編譯 `domain`、`application` 與 `infrastructure` 模組，並將它們打包成 Spring Boot 可執行 JAR。

3. **執行 Spring Boot 應用程式：**
   ```bash
   mvn -pl infrastructure spring-boot:run
   ```
   或者，建置後直接執行 JAR：
   ```bash
   java -jar infrastructure/target/infrastructure-1.26.0-SNAPSHOT.jar
   ```

### 存取 API

應用程式在 `http://localhost:8080/api` 公開 REST 端點：
`etc/postman` 資料夾中有 Postman collection 可用於測試 API。

- **取得所有人員：**
  ```bash
  GET http://localhost:8080/api/persons
  ```

- **依 ID 取得人員：**
  ```bash
  GET http://localhost:8080/api/persons/{id}
  ```

- **建立新人員：**
  ```bash
  POST http://localhost:8080/api/persons
  Content-Type: application/json

  {
    "firstName": "John",
    "lastName": "Doe",
    "age": 30,
    "phoneNumber": "555-1234",
    "email": "john.doe@example.com",
    "address": "123 Main St",
    "categoryId": 1,
    "categoryType": "individual"
  }
  ```

### 執行測試

若要執行所有模組的單元測試：

```bash
mvn clean test
```

若要執行特定模組的測試：

```bash
mvn -pl domain test
mvn -pl application test
mvn -pl infrastructure test
```

### 資料庫

應用程式使用 **H2 記憶體內資料庫** 作為示範。設定位於 `infrastructure/src/main/resources/application.properties`：

- **JDBC URL：** `jdbc:h2:mem:testdb`
- **使用者名稱：** `sa`
- **密碼：** `password`

範例資料在應用程式啟動時由 `infrastructure/src/main/resources/data.sql` 初始化。

## 何時在 Java 中使用 Onion Architecture Pattern

* 當領域規則必須穩定且獨立於框架時。
* 當你希望使用案例能在沒有 HTTP 或資料庫設定下測試時。
* 當基礎設施細節（Web、JPA、資料庫）應可替換時。
* 當相依方向必須由外層朝向領域核心強制執行時。

## Onion Architecture Pattern Java 教學

* [Clean Architecture with Spring Boot (Baeldung)](https://www.baeldung.com/spring-boot-clean-architecture)
* [Hexagonal Architecture Explained (Cockburn)](https://alistair.cockburn.us/hexagonal-architecture)
* [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)

## Microservices API Gateway Pattern 的效益與取捨

效益：

* 業務驗證集中在領域建構子（`Person`、`Category`）。
* 使用案例保持獨立於 Spring、JPA 與傳輸關注點。
* Repository 抽象（`PersonRepository`）讓應用邏輯與持久化無關。
* 各層的可測試性強（領域、使用案例、adapter、controller 測試）。

取捨：

* 領域模型、DTO 與 JPA entities 之間需要額外的對應程式碼。
* 比簡單的 controller CRUD 方法有更多類別與模組。
* 需要自律，避免將基礎設施關注點洩漏到領域／應用層。

## Java Microservices API Gateway Pattern 的真實世界應用

* 具有嚴格資料驗證的人員／聯絡人管理服務。
* 多種交付機制（REST、批次、訊息）能共享相同核心領域的內部平台。
* 需要漸進式基礎設施演進，同時保留業務邏輯的系統。

## 相關 Java 設計模式

* [Repository](https://martinfowler.com/eaaCatalog/repository.html) - `PersonRepository` 定義面向領域的持久化契約。
* [Adapter](https://refactoring.guru/design-patterns/adapter) - `PersonRepositoryAdapter` 連接領域模型與 Spring Data JPA。
* [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) - `ApplicationConfig` 將使用案例 bean 與 repository 實作連接起來。

## 參考資料與致謝

* 專案模組：`domain`、`application`、`infrastructure`
* Java 21 + Maven 多模組設定
* Spring Boot 3.3（`spring-boot-starter-web`、`spring-boot-starter-data-jpa`、H2）
* 每個模組中以層為焦點的測試，驗證領域不變量與使用案例行為

