---
title: "Java Optimistic Offline Lock Pattern：掌握資料庫交易中的衝突解決"
shortTitle: Optimistic Offline Lock
description: "探索 Java 中的 Optimistic Offline Lock 設計模式，包含詳細實作指引與實務範例。了解如何在 Java 應用程式中有效管理資料並行。"
category: Data access
language: zh-TW
tag:
  - Concurrency
  - Data access
  - Fault tolerance
  - Isolation
  - Persistence
  - Transactions
---

## 別名

* Optimistic Concurrency Control

## Optimistic Offline Lock 設計模式的意圖

Java 中的 Optimistic Offline Lock pattern 專為管理並行資料修改而設計，無需長時間的資料庫鎖定，藉此提升系統效能與可擴展性。

## Optimistic Offline Lock Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一間圖書館，多位使用者借還書籍。圖書館不鎖定使用者瀏覽或決定是否借閱的每一本書，而是採用樂觀方法。每本書都有時間戳記或版本號。當使用者決定借書時，他們檢查書的版本號。若與目前版本相符，交易繼續進行。若另一位使用者在此期間已借走該書，導致版本不符，第一位使用者會被告知重試。這種方法讓多位使用者能同時瀏覽並嘗試借書，提升圖書館效率與使用者滿意度，而不需鎖定整個目錄。

用白話來說

> Optimistic Offline Lock pattern 透過讓交易在無鎖情況下進行、僅在衝突發生時才解決，來管理並行資料修改，以提升效能與可擴展性。

維基百科說

> 樂觀並行控制（OCC），又稱樂觀鎖定，是一種應用於交易系統（如關聯式資料庫管理系統與軟體交易記憶體）的並行控制方法。

循序圖

![Optimistic Offline Lock 循序圖](./etc/optimistic-offline-lock-sequence-diagram.png)

## Java Optimistic Offline Lock Pattern 的程式範例

在本節中，我們深入探討 Java 中 Optimistic Offline Lock 的實務實作。遵循這些步驟，你能確保應用程式以最小負擔處理資料衝突與並行。

Optimistic Offline Lock pattern 是一種並行控制方法，讓多個交易能在無鎖情況下進行，僅在衝突發生時才解決。此模式適用於交易衝突可能性低、且長時間鎖定可能妨礙效能與可擴展性的情境。

首先，我們有一個 `Card` entity，代表一張銀行卡，包含金額與版本號。

```java

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    private long id;

    private long personId;

    private float sum;

    private int version;
}
```

`CardUpdateService` 類別實作 `UpdateService` 介面，並提供 `doUpdate` 方法來更新 Card entity。`doUpdate` 方法先取得 `Card` entity 的目前版本。接著執行一些業務邏輯來更新 `Card` 中的金額。在更新資料庫中的 `Card` 之前，它檢查資料庫中 `Card` 的版本是否與最初取得的版本相同。若版本相符，則繼續更新。若版本不符，表示另一個交易已在此期間更新了 `Card`，它會拋出 `ApplicationException`。

```java

@RequiredArgsConstructor
public class CardUpdateService implements UpdateService<Card> {

    private final JpaRepository<Card> cardJpaRepository;

    @Override
    @Transactional(rollbackFor = ApplicationException.class) //will roll back transaction in case ApplicationException
    public Card doUpdate(Card card, long cardId) {
        float additionalSum = card.getSum();
        Card cardToUpdate = cardJpaRepository.findById(cardId);
        int initialVersion = cardToUpdate.getVersion();
        float resultSum = cardToUpdate.getSum() + additionalSum;
        cardToUpdate.setSum(resultSum);
        //Maybe more complex business-logic e.g. HTTP-requests and so on

        if (initialVersion != cardJpaRepository.getEntityVersionById(cardId)) {
            String exMessage = String.format("Entity with id %s were updated in another transaction", cardId);
            throw new ApplicationException(exMessage);
        }

        cardJpaRepository.update(cardToUpdate);
        return cardToUpdate;
    }
}
```

在此程式碼片段中，CardUpdateService 類別的 doUpdate 方法是 Optimistic Offline Lock pattern 的程式範例。它讓 Card entity 能在無鎖情況下更新，並透過在更新前檢查 Card 的版本來解決衝突。

## 何時在 Java 中使用 Optimistic Offline Lock Pattern

* 當多個交易需要同時存取與修改相同資料而不造成資料不一致時。
* 在交易衝突可能性低的系統中。
* 當你想避免可能妨礙效能與可擴展性的長時間鎖定時。

## Optimistic Offline Lock Pattern Java 教學

* [Offline Concurrency Control (Baeldung)](https://www.baeldung.com/cs/offline-concurrency-control)
* [Optimistic Locking in JPA (Baeldung)](https://www.baeldung.com/jpa-optimistic-locking)

## Java Optimistic Offline Lock Pattern 的真實世界應用

* 具有高讀取、低寫入存取模式的 Web 應用程式。
* 長時間鎖定資源不可行的分散式系統。
* 使用 JPA 或 Hibernate 進行資料持久化的 Java 企業應用程式。

## Optimistic Offline Lock Pattern 的效益與取捨

效益：

* 減少鎖定資源的需求，提升效能。
* 讓更多交易能並行進行，提升系統可擴展性。
* 僅在衝突發生時才處理，簡化交易管理。

取捨：

* 需要額外邏輯（版本控制、回復／重試）來處理衝突，可能使應用程式碼複雜化。
* 若衝突常見，可能導致交易更頻繁重試。
* 不適合資料修改碰撞頻繁的高衝突情境。

## 相關 Java 設計模式

* Pessimistic Offline Lock：與 Optimistic Offline Lock 不同，此模式使用鎖來防止衝突，在整個交易期間鎖定資料。它適用於高衝突情境。
* [Unit of Work](https://java-design-patterns.com/patterns/unit-of-work/)：有助於將一組變更管理為單一交易，確保資料完整性。它可與 Optimistic Offline Lock 搭配使用，處理複雜交易。
* [Version Number](https://java-design-patterns.com/patterns/version-number/)：Optimistic Offline Lock 中常用的一種技術，透過為每個資料 entity 維護版本號來偵測衝突。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Java Persistence with Hibernate](https://amzn.to/44tP1ox)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Optimistic Offline Lock (Martin Fowler)](https://martinfowler.com/eaaCatalog/optimisticOfflineLock.html)
