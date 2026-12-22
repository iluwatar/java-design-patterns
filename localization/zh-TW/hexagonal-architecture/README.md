---
title: "Java 六角架構模式：解耦核心邏輯以提升彈性"
shortTitle: Hexagonal Architecture
description: "探索 Java 中的六角架構模式。了解它如何將核心邏輯與外部介面解耦、提升可維護性，並透過實務範例改善可測試性。"
category: Architectural
language: zh-TW
tag:
  - Decoupling
  - Layered architecture
---

## 又稱為

* Ports and Adapters（連接埠與配接器）

## 六角架構設計模式的目的

六角架構（Hexagonal Architecture），又稱為 Ports and Adapters，是一種 Java 設計模式，旨在促進核心商業邏輯與資料庫、使用者介面等外部介面之間的解耦。這種架構方法能提升軟體系統的可維護性與可測試性。

## 六角架構模式的詳細說明與真實世界範例

真實世界範例

> 在網路銀行系統中，六角架構讓核心銀行邏輯不受使用者介面或第三方服務變更的影響。這種解耦確保了系統的可維護性與彈性。在這類系統中，核心銀行邏輯（例如處理交易、管理帳戶與計算利息）代表應用程式的核心。這個核心周圍環繞著各種配接器（adapter），讓系統能與不同的外部介面互動，而不影響商業邏輯。舉例來說，客戶可能透過網頁介面、行動 App，甚至 ATM 服務存取自己的帳戶。同時，銀行系統也需要與外部服務介接，以進行信用查核、詐欺偵測與跨行交易。這些介面各自透過專門設計的配接器與核心銀行邏輯互動，將外部呼叫與應用程式內部 API 之間來回轉換。這種安排讓銀行能修改或擴充其外部介面，而不必更動核心商業邏輯，進而提升彈性與可維護性。

簡單來說

> 六角架構將應用程式組織成一個商業邏輯的中央核心，周圍環繞著連接埠（port）與配接器，負責管理與使用者介面、資料庫等外部系統的互動，讓核心能獨立於外部考量之外。

維基百科指出

> 六角架構，或稱連接埠與配接器架構，是一種用於軟體設計的架構模式。它旨在建立鬆散耦合的應用程式元件，這些元件能透過連接埠與配接器輕鬆連接到其軟體環境。這使元件在任何層級都能交換，並有助於測試自動化。

架構圖

![六角架構圖](./etc/hexagonal-architecture-diagram.png)


## Java 六角架構模式的程式範例

六角架構，又稱為 Ports and Adapters，是一種設計模式，旨在建立鬆散耦合的應用程式，讓核心商業邏輯與資料庫、使用者介面或第三方服務等外部介面隔離。這讓核心應用程式能保持獨立且易於測試。

以下 Java 程式碼範例說明六角架構如何利用相依注入（dependency injection）隔離核心商業邏輯，使應用程式具有高度可測試性，且獨立於外部元件。

在提供的程式碼中，我們可以在 `App` 類別看到六角架構模式的範例，以及 Google Guice 用於相依注入的用法。

`App` 類別是應用程式的進入點。它透過相依注入建立 `LotteryAdministration` 與 `LotteryService` 的實例，並用它們來處理各種工作。

```java
public class App {

  public static void main(String[] args) {

    var injector = Guice.createInjector(new LotteryTestingModule());

    // start new lottery round
    var administration = injector.getInstance(LotteryAdministration.class);
    administration.resetLottery();

    // submit some lottery tickets
    var service = injector.getInstance(LotteryService.class);
    SampleData.submitTickets(service, 20);

    // perform lottery
    administration.performLottery();
  }
}
```

`LotteryAdministration` 類別負責管理樂透回合。它有開始新回合、執行開獎與重置樂透的方法。

```java
public class LotteryAdministration {

  private final LotteryTicketRepository repository;
  private final LotteryEventLog notifications;
  private final WireTransfers wireTransfers;

  @Inject
  public LotteryAdministration(LotteryTicketRepository repository, LotteryEventLog notifications,
                               WireTransfers wireTransfers) {
    this.repository = repository;
    this.notifications = notifications;
    this.wireTransfers = wireTransfers;
  }

  public Map<LotteryTicketId, LotteryTicket> getAllSubmittedTickets() {
    return repository.findAll();
  }

  public LotteryNumbers performLottery() {
    // Implementation details...
  }

  public void resetLottery() {
    repository.deleteAll();
  }
}
```

`LotteryService` 類別負責管理樂透彩券。它有提交彩券、檢查彩券狀態與取得中獎彩券的方法。

```java
public class LotteryService {

  private final LotteryTicketRepository repository;
  private final LotteryEventLog notifications;
  private final WireTransfers wireTransfers;

  @Inject
  public LotteryService(LotteryTicketRepository repository, LotteryEventLog notifications,
                        WireTransfers wireTransfers) {
    this.repository = repository;
    this.notifications = notifications;
    this.wireTransfers = wireTransfers;
  }

  public Optional<LotteryTicketId> submitTicket(LotteryTicket ticket) {
    // Implementation details...
  }

  public LotteryTicketCheckResult checkTicketForPrize(
      LotteryTicketId id,
      LotteryNumbers winningNumbers
  ) {
    // Implementation details...
  }
}
```

執行 App 類別的主函式會產生以下輸出：

```
11:06:58.357 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was submitted. Bank account 334-746 was charged for 3 credits.
11:06:58.359 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for arnold@google.com was submitted. Bank account 114-988 was charged for 3 credits.
11:06:58.359 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for ollie@google.com was submitted. Bank account 190-045 was charged for 3 credits.
11:06:58.359 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for peter@google.com was submitted. Bank account 335-886 was charged for 3 credits.
11:06:58.359 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for ray@google.com was submitted. Bank account 843-073 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was submitted. Bank account 334-746 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for lisa@google.com was submitted. Bank account 024-653 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for harriet@google.com was submitted. Bank account 842-404 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for larry@google.com was submitted. Bank account 734-853 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for lars@google.com was submitted. Bank account 746-936 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for tyron@google.com was submitted. Bank account 310-992 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for xavier@google.com was submitted. Bank account 143-947 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for kevin@google.com was submitted. Bank account 453-936 was charged for 3 credits.
11:06:58.360 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for yngwie@google.com was submitted. Bank account 241-465 was charged for 3 credits.
11:06:58.361 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was submitted. Bank account 334-746 was charged for 3 credits.
11:06:58.361 [main] ERROR com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for larry@google.com could not be submitted because the credit transfer of 3 credits failed.
11:06:58.362 [main] ERROR com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for larry@google.com could not be submitted because the credit transfer of 3 credits failed.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for mary@google.com was submitted. Bank account 234-987 was charged for 3 credits.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for edwin@google.com was submitted. Bank account 895-345 was charged for 3 credits.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for jacob@google.com was submitted. Bank account 444-766 was charged for 3 credits.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for ollie@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for jacob@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for peter@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for ray@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for lisa@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for harriet@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for larry@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for lars@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for tyron@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for xavier@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for kevin@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for yngwie@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for calvin@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for mary@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for arnold@google.com was checked and unfortunately did not win this time.
11:06:58.362 [main] INFO com.iluwatar.hexagonal.eventlog.StdOutEventLog -- Lottery ticket for edwin@google.com was checked and unfortunately did not win this time.
```

在本範例中，`LotteryAdministration` 與 `LotteryService` 類別是應用程式的核心。它們透過相依注入與 `LotteryTicketRepository`、`LotteryEventLog` 與 `WireTransfers` 等外部介面互動，讓核心商業邏輯與外部考量保持解耦。這是六角架構模式的一個基本範例，其中核心應用程式位於輸入／輸出系統的中心。

## 何時在 Java 中使用六角架構模式

六角架構在以下情境特別有益：

* 應用程式需要與多個外部系統互動。
* 需要高度的可測試性與可維護性。
* 應用程式應不受外部介面變更的影響。

## Java 六角架構模式的真實世界應用

* 廣泛實作於運用 Spring 等框架的企業應用程式中。
* 用於微服務架構，以維持服務之間清楚的邊界與協定。
* 採用於需要與各種資料庫或外部 API 整合、且不影響商業邏輯的系統。

## 六角架構模式的優點與取捨

優點：

* 提升可測試性：讓核心功能能獨立於外部元件進行測試。
* 彈性：方便新增或替換與應用程式互動的元件，而不必修改核心商業邏輯。
* 可維護性：降低對外部介面的相依，簡化升級與維護。

取捨：

* 複雜度：引入更多抽象與層次，可能使系統設計與理解變得更複雜。
* 額外負擔：對於簡單的應用程式可能屬於過度設計，較簡單的架構模式就已足夠。

## 相關的 Java 設計模式

* [Layered Architecture](https://java-design-patterns.com/patterns/layers/)：同樣具有依職責組織程式碼的概念；然而，六角架構強調以連接埠為基礎與外部元素互動。
* Microservices：常與六角架構搭配使用，以定義服務之間清楚的邊界與協定。

## 參考資料與致謝

* [Implementing Domain-Driven Design](https://amzn.to/4dmBjrB)
* [Building Microservices](https://amzn.to/3UACtrU)
