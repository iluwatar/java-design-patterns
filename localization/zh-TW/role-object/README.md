---
title: "Java 的 Role Object 模式：提升物件角色與行為的靈活性"
shortTitle: Role Object
description: "探索 Java 的 Role Object 設計模式，它讓物件能動態承擔各種角色，提升靈活性與系統適應能力。非常適合想在應用程式中實作動態行為的開發者。"
category: Structural
language: zh-TW
tag:
  - Abstraction
  - Decoupling
  - Extensibility
  - Interface
  - Object composition
  - Polymorphism
  - Runtime
---

## Role Object 設計模式的意圖

高效率地為 Java 物件指派動態角色，讓它們能即時調整行為與職責，最佳化執行時期的靈活性。

## Role Object 模式的詳細說明與真實世界範例

真實世界範例

> 想像一間餐廳，員工可以依照當下需求擔任不同角色。例如，一名員工可以依情況是服務生、收銀員或廚房幫手。當餐廳忙碌時，服務生也可能同時擔任收銀員的角色，協助快速處理付款。稍後，同一名員工可能在尖峰時段到廚房幫忙。這種靈活性讓餐廳能動態分配職責，以滿足即時需求，提升效率與顧客滿意度。軟體中的 Role Object 模式正是模仿這一點，讓物件能在執行時期承擔不同角色與行為，提供類似的靈活性與適應能力。

用白話來說

> Java 的 Role Object 模式透過獨立、動態管理的角色物件，來建模特定情境下的檢視（view），強化模組化設計與執行時期的適應能力。

wiki.c2.com 說

> 透過透明附加的角色物件，讓物件適應不同用戶端的需求，每個角色物件都代表該物件在該用戶端情境中必須扮演的一個角色。物件會動態管理它的角色集合。藉由將角色表示為個別物件，不同情境能保持分離，系統組態也變得更簡單。

循序圖

![Role Object 循序圖](./etc/role-object-sequence-diagram.png)

## Java Role Object 模式的程式範例

Role Object 設計模式建議將物件在特定情境下的檢視，建模為獨立的角色物件。這些角色物件會動態地附加到核心物件上，也能從核心物件移除。由核心與其角色物件組成的複合物件結構，稱為主體（subject）。一個主體經常扮演多個角色，而同一個角色也可能由不同主體扮演。

在提供的程式碼中，我們有一個 `Customer` 物件，它能扮演不同的角色，例如 `Borrower` 與 `Investor`。這些角色分別由 `BorrowerRole` 與 `InvestorRole` 類別表示，兩者都繼承 `CustomerRole` 類別。

以下是 `Customer` 類別：

```java
public abstract class Customer {

  public abstract boolean addRole(Role role);

  public abstract boolean hasRole(Role role);

  public abstract boolean remRole(Role role);

  public abstract <T extends Customer> Optional<T> getRole(Role role, Class<T> expectedRole);

  public static Customer newCustomer() {
    return new CustomerCore();
  }

  public static Customer newCustomer(Role... role) {
    var customer = newCustomer();
    Arrays.stream(role).forEach(customer::addRole);
    return customer;
  }
}
```

以下是 `BorrowerRole` 類別：

```java
@Getter
@Setter
public class BorrowerRole extends CustomerRole {

  private String name;

  public String borrow() {
    return String.format("Borrower %s wants to get some money.", name);
  }
}
```

在這個類別中，`borrow` 方法代表 `Borrower` 角色專屬的一個操作。

同樣地，`InvestorRole` 類別代表 `Investor` 角色：

```java
@Getter
@Setter
public class InvestorRole extends CustomerRole {

  private String name;

  private long amountToInvest;

  public String invest() {
    return String.format("Investor %s has invested %d dollars", name, amountToInvest);
  }
}
```

在 `InvestorRole` 類別中，`invest` 方法代表 `Investor` 角色專屬的一個操作。

`Customer` 物件可以扮演這兩個角色中的任一個，也可以同時扮演兩者。這在 `main` 函式中有示範：

```java
public static void main(String[] args) {
    var customer = Customer.newCustomer(BORROWER, INVESTOR);

    LOGGER.info("New customer created : {}", customer);

    var hasBorrowerRole = customer.hasRole(BORROWER);
    LOGGER.info("Customer has a borrower role - {}", hasBorrowerRole);
    var hasInvestorRole = customer.hasRole(INVESTOR);
    LOGGER.info("Customer has an investor role - {}", hasInvestorRole);

    customer.getRole(INVESTOR, InvestorRole.class)
            .ifPresent(inv -> {
                inv.setAmountToInvest(1000);
                inv.setName("Billy");
            });
    customer.getRole(BORROWER, BorrowerRole.class)
            .ifPresent(inv -> inv.setName("Johny"));

    customer.getRole(INVESTOR, InvestorRole.class)
            .map(InvestorRole::invest)
            .ifPresent(LOGGER::info);

    customer.getRole(BORROWER, BorrowerRole.class)
            .map(BorrowerRole::borrow)
            .ifPresent(LOGGER::info);
}
```

在這個類別中，建立了一個同時具有 `Borrower` 與 `Investor` 角色的 `Customer` 物件。`hasRole` 方法用來檢查 `Customer` 物件是否具有特定角色。`getRole` 方法用來取得角色物件的參考，接著再用它來執行角色專屬的操作。

執行範例會輸出：

```
10:22:02.561 [main] INFO com.iluwatar.roleobject.ApplicationRoleObject -- New customer created : Customer{roles=[INVESTOR, BORROWER]}
10:22:02.564 [main] INFO com.iluwatar.roleobject.ApplicationRoleObject -- Customer has a borrower role - true
10:22:02.564 [main] INFO com.iluwatar.roleobject.ApplicationRoleObject -- Customer has an investor role - true
10:22:02.574 [main] INFO com.iluwatar.roleobject.ApplicationRoleObject -- Investor Billy has invested 1000 dollars
10:22:02.575 [main] INFO com.iluwatar.roleobject.ApplicationRoleObject -- Borrower Johny wants to get some money.
```

## 何時在 Java 中使用 Role Object 模式

* 當物件需要依照其角色動態改變行為時。
* 當多個物件共享共通行為，但應該依照各自的角色以不同方式展現那些行為時。
* 在角色可以在執行時期新增、移除或變更的情境中。

## Role Object 模式在 Java 中的真實世界應用

* 應用程式中的使用者角色管理，使用者可以擁有不同的權限與職責。
* 遊戲角色的角色，角色可以動態擔任不同角色（例如治療者、戰士、法師）。
* 工作流程系統，任務可以依照情境被指派不同的角色。

## Role Object 模式的優點與取捨

優點：

* 讓 Java 物件能動態切換角色，以因應不斷演進的應用程式需求，強化軟體靈活性。
* 將角色專屬行為與核心物件邏輯解耦，強化程式碼可維護性。
* 方便新增角色，而不需要修改既有程式碼。

取捨：

* 由於需要管理多個角色物件，複雜度會增加。
* 角色指派與行為切換的動態性質，可能帶來效能額外負擔。

## 相關的 Java 設計模式

* [Strategy](https://java-design-patterns.com/patterns/strategy/)：同樣能動態改變物件的行為，但 Role Object 著重於可以組合的角色。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：兩者都能為物件新增行為，但 Role Object 允許動態切換角色，而不是靜態強化。
* [State](https://java-design-patterns.com/patterns/state/)：管理類似角色變更的狀態轉換，但 Role Object 處理的是行為角色，而不是狀態。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Pattern-Oriented Software Architecture Volume 1: A System of Patterns](https://amzn.to/3xZ1ELU)
* [Role-Based Access Control](https://amzn.to/3UJzL2l)
* [Dealing with Roles (Martin Fowler)](https://martinfowler.com/apsupp/roles.pdf)
* [Role Object (wiki.c2.com)](http://wiki.c2.com/?RoleObject)
* [The Role Object Pattern (Dirk Bäumer, Dirk Riehle, Wolf Siberski, and Martina Wulf)](https://hillside.net/plop/plop97/Proceedings/riehle.pdf)
