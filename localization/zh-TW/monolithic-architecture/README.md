---
title: "Java 中的 Monolithic Architecture：凝聚一體的應用程式模型"
shortTitle: Monolithic Architecture
description: "探索 Monolithic Architecture 的應用程式結構、設計意圖、優點、限制與真實世界應用，了解它的簡潔性與實務使用情境。"
category: Architectural
language: zh-TW
tag:
    - Architecture
    - Cohesion
    - Encapsulation
    - Layered architecture
    - Modularity
---

## 別名

* 單層架構（Single-tier architecture）
* Monolith（單體）

## Monolithic 設計模式的意圖

把應用程式的全部功能封裝在單一、凝聚一體的程式碼庫中。

## Monolithic Architecture 模式的詳細說明與真實世界範例

真實世界範例

> Monolithic Architecture 模式的一個真實世界類比是百貨公司。就像單體 Java 應用程式一樣，百貨公司把所有商品類別、銷售、倉儲與顧客服務都放在單一大型建築物內。它把一切整合在同一屋簷下，簡化購物，讓營運直接且易於管理。然而，隨著時間推移，擴充或重新安排特定部門會越來越困難，就像在單體系統中擴展個別功能會變得複雜而笨重一樣。

用白話來說

> 單體設計模式把應用程式組織成單一統一的單位，所有元件緊密耦合，並在單一程序中執行。

維基百科說

> 在軟體工程中，單體應用程式是單一統一的軟體應用程式，它自給自足、獨立於其他應用程式，但通常缺乏彈性。以單體式軟體架構建構應用程式各有優缺點，取決於需求。單體應用程式相對簡單且成本低，但缺點是缺乏彈性、容錯能力與可擴展性。

心智圖

![Monolithic Architecture 心智圖](./etc/monolithic-architecture-mind-map.png)

流程圖

![Monolithic Architecture 流程圖](./etc/monolithic-architecture-flowchart.png)

## Java 中 Monolithic Architecture 模式的程式範例

這是主應用程式的簡化版，展示單體架構如何實作。在這裡，所有核心服務——例如使用者管理（`UserCon`）、商品管理（`ProductCon`）與訂單處理（`OrderCon`）——都緊密整合在單一可執行的 Java 應用程式中。CLI 提供直接的使用者互動點，處理使用者註冊、新增商品與下訂單等操作。

```java
@SpringBootApplication
public class EcommerceApp implements CommandLineRunner {

  private static final Logger log = LogManager.getLogger(EcommerceApp.class);
  private final UserCon userService;
  private final ProductCon productService;
  private final OrderCon orderService;
  public EcommerceApp(UserCon userService, ProductCon productService, OrderCon orderService) {
    this.userService = userService;
    this.productService = productService;
    this.orderService = orderService;
  }
  public static void main(String... args) {
    SpringApplication.run(EcommerceApp.class, args);
  }
  @Override
  public void run(String... args) {
    Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

    log.info("Welcome to the Monolithic E-commerce CLI!");
    while (true) {
      log.info("\nChoose an option:");
      log.info("1. Register User");
      log.info("2. Add Product");
      log.info("3. Place Order");
      log.info("4. Exit");
      log.info("Enter your choice: ");

      int userInput = scanner.nextInt();
      scanner.nextLine();

      switch (userInput) {
        case 1 -> registerUser(scanner);
        case 2 -> addProduct(scanner);
        case 3 -> placeOrder(scanner);
        case 4 -> {
          log.info("Exiting the application. Goodbye!");
          return;
        }
        default -> log.info("Invalid choice! Please try again.");
      }
    }
  }
  protected void registerUser(Scanner scanner) {
    log.info("Enter user details:");
    log.info("Name: ");
    String name = scanner.nextLine();
    log.info("Email: ");
    String email = scanner.nextLine();
    log.info("Password: ");
    String password = scanner.nextLine();

    User user = new User(null, name, email, password);
    userService.registerUser(user);
    log.info("User registered successfully!");
  }

}
```

在這個範例中，核心商業功能緊密相連、共用共同資源，並位於同一個程式碼庫中。這種做法簡化初期的應用程式開發、測試與部署，因為每個元件都能直接存取其他元件，不需要服務間通訊的額外負擔。然而，隨著應用程式成長，獨立擴展個別元件會變得更困難，凸顯單體架構固有的關鍵取捨。

## 何時使用 Monolithic Architecture 模式

* 適用於中小型應用程式，其中簡潔性、凝聚的開發方式與部署便利性比可擴展性與彈性需求更重要。
* 適用於優先考量初期快速開發與測試便利性的情境。

## Monolithic Architecture 模式在 Java 中的真實世界應用

* 使用 Spring MVC、Java EE（Servlets/JSP）或 Play 等框架開發的早期 Java 網頁應用程式。
* 以 WAR 或 EAR 檔案打包並部署在 Apache Tomcat、Jetty 或 WildFly 等應用程式伺服器上的傳統 Java 企業應用程式。
* 打包成單一可執行 JAR 檔案的獨立 Java 應用程式與桌面應用程式。

## Monolithic Architecture 模式的優點與取捨

優點：

* 應用程式是單一單位，開發、測試與部署都更簡單。
* 單一統一的執行環境讓除錯與效能監控更容易。
* 通常初期開發較快，相依性管理也直接明瞭。

取捨：

* 隨著應用程式成長，可擴展性差且可能出現效能瓶頸。
* 模組化有限，導致複雜度增加，長期可維護性變差。
* 單一大型程式碼庫使部署與更新緩慢。
* 難以獨立擴展個別功能。

## 相關模式

* Microservices Architecture：把單體應用程式拆解成可獨立部署的服務，直接解決單體在可擴展性與可維護性上的限制。
* [Layered Architecture](https://java-design-patterns.com/patterns/layered-architecture/)：經常在單體內部使用，在展示層、商業邏輯層與持久化層之間提供清楚的分離。

## 參考資料

* [Building Microservices](https://amzn.to/3UACtrU)
* [Fundamentals of Software Architecture: An Engineering Approach](https://amzn.to/4cx4A2N)
* [Monolithic Architecture - 系統設計（GeeksforGeeks）](https://www.geeksforgeeks.org/monolithic-architecture-system-design/)
* [單體應用程式（維基百科）](https://en.wikipedia.org/wiki/Monolithic_application)
* [模式：Monolithic Architecture（Microservices.io）](https://microservices.io/patterns/monolithic.html)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [什麼是 Monolithic Architecture？（IBM）](https://www.ibm.com/think/topics/monolithic-architecture)
