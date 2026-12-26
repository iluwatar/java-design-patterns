---
title: "Java 的 Registry 模式：為 Java 物件實作集中式的控制機制"
shortTitle: Registry
description: "探索 Java 的 Registry 設計模式：了解它如何集中管理物件，以改善存取與控制。非常適合希望最佳化 Java 應用程式架構的軟體開發者與架構師。"
category: Creational
language: zh-TW
tag:
  - API design
  - Data access
  - Decoupling
  - Dependency management
  - Enterprise patterns
  - Instantiation
---

## Registry 設計模式的意圖

Registry 設計模式集中管理一組全域物件的建立與管理，提供單一的存取點，並確保受控的實例化。

## Registry 模式的詳細說明與真實世界範例

真實世界範例

> 在一間大型企業中，管理筆記型電腦、桌上型電腦、伺服器與軟體授權等 IT 資產可能相當有挑戰性。為了簡化這個流程，公司使用集中式的 IT 資產管理系統，它扮演 Registry 的角色。
>
> * 該系統為所有 IT 資產的註冊、追蹤與資訊檢索提供單一存取點。
> * 當採購了新的裝置或軟體時，它會被註冊到系統中，包含序號、購買日期、保固期限與指派使用者等詳細資訊。
> * IT 人員可以查詢系統以取得任何資產的詳細資訊、檢查其目前狀態，並依需要更新資訊。
> * 這種集中式管理促進了資產的有效利用與維護，確保軟體授權的合規性，並有助於規劃升級或更換。
>
> 在這個比喻中，IT 資產管理系統扮演 Registry 的角色，管理組織內 IT 資產的生命週期，並提供對其資訊的全域存取。

簡單來說

> Registry 是一個眾所周知的物件，其他物件可以用它來尋找共通的物件與服務。

wiki.c2.com 指出

> Registry 是從鍵（key）到物件的全域關聯，讓這些物件可以從任何地方被存取。它涉及兩個方法：一個接受鍵與物件，並將物件加入 registry；另一個接受鍵，並回傳該鍵對應的物件。它類似於 MultitonPattern，但不將實例限制為僅限 registry 中的那些。

流程圖

![Registry 流程圖](./etc/registry-flowchart.png)

## Java 中 Registry 模式的程式範例

Registry 設計模式是軟體設計中一個眾所周知的模式，物件被儲存在其中，並提供對它們的全域存取點。當你需要管理一組全域物件、將物件的建立與其使用解耦、確保物件受控的生命週期，並避免物件的重複建立時，這個模式特別有用。

首先，我們有 `Customer` record。它代表將被儲存在 registry 中的物件。每個 `Customer` 都有一個 `id` 和一個 `name`。

```java
public record Customer(String id, String name) {

    @Override
    public String toString() {
        return "Customer{"
                + "id='" + id + '\''
                + ", name='" + name + '\''
                + '}';
    }
}
```

接著，我們有 `CustomerRegistry` 類別。這個類別是實際的 registry，`Customer` 物件儲存在其中。它提供新增與檢索顧客的方法。`CustomerRegistry` 是一個單例（singleton），意味著應用程式中只有它的一個實例。

```java
public final class CustomerRegistry {

    @Getter
    private static final CustomerRegistry instance = new CustomerRegistry();

    private final Map<String, Customer> customerMap;

    private CustomerRegistry() {
        customerMap = new ConcurrentHashMap<>();
    }

    public Customer addCustomer(Customer customer) {
        return customerMap.put(customer.id(), customer);
    }

    public Customer getCustomer(String id) {
        return customerMap.get(id);
    }

}
```

最後，我們有 `App` 類別。這個類別示範如何使用 `CustomerRegistry`。它建立兩個 `Customer` 物件，將它們加入 `CustomerRegistry`，然後再檢索它們。

```java
public class App {

  private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) {
    CustomerRegistry customerRegistry = CustomerRegistry.getInstance();
    var john = new Customer("1", "John");
    customerRegistry.addCustomer(john);
    var julia = new Customer("2", "Julia");
    customerRegistry.addCustomer(julia);

    LOGGER.info("John {}", customerRegistry.getCustomer("1"));
    LOGGER.info("Julia {}", customerRegistry.getCustomer("2"));
  }

}
```

在這個範例中，`CustomerRegistry` 提供對 `Customer` 物件的全域存取點。這讓我們能以集中式的方式管理這些物件，促進重用與共享，並有助於元件之間的解耦。

執行範例會產生以下輸出：

```
09:55:31.109 [main] INFO com.iluwatar.registry.App -- John Customer{id='1', name='John'}
09:55:31.113 [main] INFO com.iluwatar.registry.App -- Julia Customer{id='2', name='Julia'}
```

## 何時在 Java 中使用 Registry 模式

* 當你需要管理一組全域物件時。
* 當你需要將物件的建立與其使用解耦時。
* 當你需要確保物件（例如服務或資源）受控的生命週期時。
* 當你想避免物件的重複建立時。

## Java 中 Registry 模式的真實世界應用

* 在企業應用程式中管理資料庫連線。
* 在模組化應用程式中提供註冊與檢索服務或元件的中央位置。
* 建立一個集中式的設定 registry，讓應用程式的各個部分都能存取。

## Registry 模式的優點與取捨

優點：

在 Java 中採用 Registry 模式的主要好處

* 集中管理物件，讓應用程式更容易維護。
* 促進物件的重用與共享，可減少記憶體佔用與初始化時間。
* 有助於元件之間的解耦。

取捨：

* 如果實作效率不佳，可能成為瓶頸。
* 如果 registry 的設計不具容錯能力，可能引入單點故障。
* 增加管理物件生命週期的複雜度。

## 相關模式

* [Singleton](https://java-design-patterns.com/patterns/singleton/)：經常與 Registry 一起使用，以確保 Registry 只有單一實例。
* [Factory](https://java-design-patterns.com/patterns/factory/)：用來封裝從 Registry 檢索物件時可能需要的實例化邏輯。
* [Service Locator](https://java-design-patterns.com/patterns/service-locator/)：一個意圖與結構都與 Registry 類似的模式，經常與 Registry 互換使用。
* [Dependency Injection](https://java-design-patterns.com/patterns/dependency-injection/)：提供另一種管理相依性的方法，有時可以取代對 Registry 的需求。
* [Multiton](https://java-design-patterns.com/patterns/multiton/)：與 Registry 類似，同樣管理多個實例，但它是依鍵來管理，確保每個鍵只有一個實例。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3yhh525)
* [Registry (Martin Fowler)](https://www.martinfowler.com/eaaCatalog/registry.html)
* [Registry pattern (wiki.c2.com)](https://wiki.c2.com/?RegistryPattern)
