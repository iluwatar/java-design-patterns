---
title: "Java 中的 Special Case 模式：以預先定義的案例簡化例外處理"
shortTitle: Special Case
description: "探索 Java 中的 Special Case 設計模式，如何在不讓主要程式邏輯變得雜亂的情況下處理例外情況。了解它的適用情境、實際範例，以及它為乾淨、易維護程式碼帶來的好處。"
category: Structural
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Decoupling
  - Error handling
  - Polymorphism
  - Runtime
---

## 別名

* Exceptional Case

## Special Case 設計模式的意圖

Java 中的 Special Case 設計模式提供了一個穩健的框架，讓我們能在不讓主要程式碼變複雜的情況下，處理軟體開發中的特殊或例外狀況。

## Special Case 模式的詳細說明與實際範例

實際範例

> 想像高速公路上的一個收費站系統。通常車輛通過收費站時，系統會依車輛類型收取通行費。然而，有些特殊情況：救護車和消防車等緊急車輛不應被收費。
>
> 舉例來說，在收費管理系統中，Special Case 模式能為緊急車輛提供分開的處理方式，確保收費流程順暢、無需額外檢查。緊急車輛類別會覆寫通行費計算方法，確保不收取費用，把這種特殊行為封裝起來，而不會讓主要的通行費計算邏輯充滿條件檢查。這樣能保持程式碼乾淨，並確保特殊情況得到一致的處理。

簡單來說

> Special Case 設計模式封裝並隔離例外狀況與特定情境，以簡化主要的程式邏輯並提升可維護性。

在《[Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)》中，Martin Fowler 說：

> 如果你能原諒這個忍不住要講的雙關語，我認為 [Null Object](https://java-design-patterns.com/patterns/null-object/) 是 Special Case 的一種特殊情況。

循序圖

![Special Case 循序圖](./etc/special-case-sequence-diagram.png)

## Java 中 Special Case 模式的程式範例

Special Case 模式是一種軟體設計模式，用來把特定、通常不常見的情況，與程式中的一般情況分開處理。當一個類別的行為需要依其狀態進行條件判斷時，這個模式就很有用。我們可以把特殊行為封裝在子類別中，而不是讓類別充滿條件邏輯。

在電子商務系統中，呈現層依賴應用層來產生特定的檢視模型。其中有一個成功情境，收據檢視模型包含實際的購買資料；另外還有幾個失敗情境。

`Db` 類別是一個單例（singleton），保存使用者、帳戶和產品的資料。它提供把資料寫入資料庫，以及在資料庫中尋找資料的方法。

```java
@RequiredArgsConstructor
@Getter
public class Db {
    // Singleton instance of Db
    private static Db instance;

    // Maps to hold data
    private Map<String, User> userName2User;
    private Map<User, Account> user2Account;
    private Map<String, Product> itemName2Product;

    // Singleton method to get instance of Db
    public static synchronized Db getInstance() {
        if (instance == null) {
            Db newInstance = new Db();
            newInstance.userName2User = new HashMap<>();
            newInstance.user2Account = new HashMap<>();
            newInstance.itemName2Product = new HashMap<>();
            instance = newInstance;
        }
        return instance;
    }

    // Methods to seed data into Db
    public void seedUser(String userName, Double amount) { /*...*/ }

    public void seedItem(String itemName, Double price) { /*...*/ }

    // Methods to find data in Db
    public User findUserByUserName(String userName) { /*...*/ }

    public Account findAccountByUser(User user) { /*...*/ }

    public Product findProductByItemName(String itemName) { /*...*/ }
}
```

接著是呈現層、收據檢視模型介面，以及它在成功情境下的實作。

```java
public interface ReceiptViewModel {
    void show();
}
```

```java
@RequiredArgsConstructor
@Getter
public class ReceiptDto implements ReceiptViewModel {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReceiptDto.class);

    private final Double price;

    @Override
    public void show() {
        LOGGER.info(String.format("Receipt: %s paid", price));
    }
}
```

以下是失敗情境的實作，也就是特殊情況。

```java
public class DownForMaintenance implements ReceiptViewModel {
    private static final Logger LOGGER = LoggerFactory.getLogger(DownForMaintenance.class);

    @Override
    public void show() {
        LOGGER.info("Down for maintenance");
    }
}
```

```java
public class InvalidUser implements ReceiptViewModel {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvalidUser.class);

    private final String userName;

    public InvalidUser(String userName) {
        this.userName = userName;
    }

    @Override
    public void show() {
        LOGGER.info("Invalid user: " + userName);
    }
}
```

```java
public class OutOfStock implements ReceiptViewModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(OutOfStock.class);

    private String userName;
    private String itemName;

    public OutOfStock(String userName, String itemName) {
        this.userName = userName;
        this.itemName = itemName;
    }

    @Override
    public void show() {
        LOGGER.info("Out of stock: " + itemName + " for user = " + userName + " to buy");
    }
}
```

```java
public class InsufficientFunds implements ReceiptViewModel {
    private static final Logger LOGGER = LoggerFactory.getLogger(InsufficientFunds.class);

    private String userName;
    private Double amount;
    private String itemName;

    public InsufficientFunds(String userName, Double amount, String itemName) {
        this.userName = userName;
        this.amount = amount;
        this.itemName = itemName;
    }

    @Override
    public void show() {
        LOGGER.info("Insufficient funds: " + amount + " of user: " + userName
                + " for buying item: " + itemName);
    }
}
```

以下是 `App` 及其執行不同情境的 `main` 函式。

```java
public class App {

    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    private static final String LOGGER_STRING = "[REQUEST] User: {} buy product: {}";
    private static final String TEST_USER_1 = "ignite1771";
    private static final String TEST_USER_2 = "abc123";
    private static final String ITEM_TV = "tv";
    private static final String ITEM_CAR = "car";
    private static final String ITEM_COMPUTER = "computer";

    public static void main(String[] args) {
        // DB seeding
        LOGGER.info("Db seeding: " + "1 user: {\"ignite1771\", amount = 1000.0}, "
                + "2 products: {\"computer\": price = 800.0, \"car\": price = 20000.0}");
        Db.getInstance().seedUser(TEST_USER_1, 1000.0);
        Db.getInstance().seedItem(ITEM_COMPUTER, 800.0);
        Db.getInstance().seedItem(ITEM_CAR, 20000.0);

        final var applicationServices = new ApplicationServicesImpl();
        ReceiptViewModel receipt;

        LOGGER.info(LOGGER_STRING, TEST_USER_2, ITEM_TV);
        receipt = applicationServices.loggedInUserPurchase(TEST_USER_2, ITEM_TV);
        receipt.show();
        MaintenanceLock.getInstance().setLock(false);
        LOGGER.info(LOGGER_STRING, TEST_USER_2, ITEM_TV);
        receipt = applicationServices.loggedInUserPurchase(TEST_USER_2, ITEM_TV);
        receipt.show();
        LOGGER.info(LOGGER_STRING, TEST_USER_1, ITEM_TV);
        receipt = applicationServices.loggedInUserPurchase(TEST_USER_1, ITEM_TV);
        receipt.show();
        LOGGER.info(LOGGER_STRING, TEST_USER_1, ITEM_CAR);
        receipt = applicationServices.loggedInUserPurchase(TEST_USER_1, ITEM_CAR);
        receipt.show();
        LOGGER.info(LOGGER_STRING, TEST_USER_1, ITEM_COMPUTER);
        receipt = applicationServices.loggedInUserPurchase(TEST_USER_1, ITEM_COMPUTER);
        receipt.show();
    }
}
```

以下是執行範例的輸出。

```
11:23:48.669 [main] INFO com.iluwatar.specialcase.App -- Db seeding: 1 user: {"ignite1771", amount = 1000.0}, 2 products: {"computer": price = 800.0, "car": price = 20000.0}
11:23:48.672 [main] INFO com.iluwatar.specialcase.App -- [REQUEST] User: abc123 buy product: tv
11:23:48.672 [main] INFO com.iluwatar.specialcase.DownForMaintenance -- Down for maintenance
11:23:48.672 [main] INFO com.iluwatar.specialcase.MaintenanceLock -- Maintenance lock is set to: false
11:23:48.672 [main] INFO com.iluwatar.specialcase.App -- [REQUEST] User: abc123 buy product: tv
11:23:48.673 [main] INFO com.iluwatar.specialcase.InvalidUser -- Invalid user: abc123
11:23:48.674 [main] INFO com.iluwatar.specialcase.App -- [REQUEST] User: ignite1771 buy product: tv
11:23:48.674 [main] INFO com.iluwatar.specialcase.OutOfStock -- Out of stock: tv for user = ignite1771 to buy
11:23:48.674 [main] INFO com.iluwatar.specialcase.App -- [REQUEST] User: ignite1771 buy product: car
11:23:48.676 [main] INFO com.iluwatar.specialcase.InsufficientFunds -- Insufficient funds: 1000.0 of user: ignite1771 for buying item: car
11:23:48.676 [main] INFO com.iluwatar.specialcase.App -- [REQUEST] User: ignite1771 buy product: computer
11:23:48.676 [main] INFO com.iluwatar.specialcase.ReceiptDto -- Receipt: 800.0 paid
```

總結來說，Special Case 模式透過把特殊情況與一般情況分開，有助於保持程式碼乾淨、易懂。它也促進程式碼重用，讓程式碼更容易維護。

## 何時在 Java 中使用 Special Case 模式

* 當你想封裝並處理特殊情況或錯誤狀況，又想避免條件邏輯散布在主要程式碼中時使用。
* 適用於某些操作有已知的例外情況、需要不同處理方式的情境。

## Java 中 Special Case 模式的實際應用

* 實作 null object 模式，以避免 null 檢查。
* 處理電子商務應用程式中的特定商業規則或驗證邏輯。
* 管理資料處理應用程式中的不同檔案格式或協定。

## Special Case 模式的好處與取捨

好處：

採用 Special Case 設計模式

* 透過把特殊情況的處理從核心演算法中移除，簡化主要邏輯。
* 透過隔離特殊情況，提升程式碼的可讀性與可維護性。

取捨：

* 可能會引入額外的類別或介面，增加系統中的元件數量。
* 需要仔細設計，確保特殊情況被正確封裝，不會引入意外的行為。

## 相關的 Java 設計模式

* [Decorator](https://java-design-patterns.com/patterns/decorator/)：可用來動態地為物件加上特殊情況的行為，而不修改其程式碼。
* [Null Object](https://java-design-patterns.com/patterns/null-object/)：用來為 null 參照提供預設行為，這是特殊情況的一種特定類型。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：透過把特殊情況的行為封裝在不同的策略類別中，允許動態切換這些行為。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Special Case (Martin Fowler)](https://www.martinfowler.com/eaaCatalog/specialCase.html)
