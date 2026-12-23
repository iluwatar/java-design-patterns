---
title: "Java Feature Toggle Pattern：在正式環境中無縫管理功能"
shortTitle: Feature Toggle
description: "了解如何在 Java 中實作 Feature Toggle 設計模式。本指南涵蓋動態功能管理、效益、使用情境與實務範例，協助你改善軟體開發流程。"
category: Behavioral
language: zh-TW
tag:
  - Decoupling
  - Extensibility
  - Feature management
  - Scalability
---

## 別名

* Feature Flag
* Feature Switch

## Feature Toggle 設計模式的意圖

在不部署新程式碼的情況下，動態啟用或停用軟體應用程式中的功能。

## Feature Toggle Pattern 的詳細說明與真實世界範例

真實世界範例

> Feature Toggle pattern 的真實世界範例，是 Netflix 推出新的使用者介面功能。當 Netflix 決定導入新功能，例如重新設計的首頁版面或新的推薦演算法時，他們使用 feature toggle 來控制發布。起初，新功能對大多數使用者是關閉的，只允許一小群使用者（例如 beta 測試者）體驗該功能並提供回饋。根據回饋與效能指標，Netflix 可以迅速為更廣大的受眾開啟該功能，或在偵測到問題時將其關閉，全程無需重新部署應用程式。這種做法讓 Netflix 能持續創新並改善平台，同時將風險降到最低，確保穩定的使用者體驗。

用白話來說

> Java 中的 Feature Toggle 設計模式讓開發者能逐步導入新功能，而不是一次全部部署，有助於更好的動態功能管理。

Wikipedia 說

> 軟體開發中的 feature toggle，提供了維護原始碼中多個功能分支的替代方案。程式碼中的一個條件會在執行期間啟用或停用某項功能。在敏捷環境中，toggle 用於正式環境，可依需求為部分或全部使用者開啟該功能。

流程圖

![Feature Toggle 流程圖](./etc/feature-toggle-flowchart.png)

## Java Feature Toggle Pattern 的程式範例

這個 Java 程式碼範例示範：當開發者啟用了某項功能，且使用者是應用程式的 Premium 會員時，如何顯示該功能。這種做法適用於管理以訂閱鎖定的功能。

Feature Toggle pattern 能無縫啟用或停用整段程式碼的執行。這讓功能能根據使用者資訊或設定屬性動態管理。

主要元件：

1. `PropertiesFeatureToggleVersion`：這個類別使用 properties 來控制 feature toggle。這些 properties 決定個人化的加強版歡迎訊息是開啟還是關閉。

2. `TieredFeatureToggleVersion`：這個類別使用使用者資訊來控制 feature toggle。個人化歡迎訊息這項功能，取決於使用者所屬的使用者群組。

3. `User`：這個類別代表應用程式的使用者。

4. `UserGroup`：這個類別代表使用者所屬的群組。

```java
public static void main(String[] args) {

    // Demonstrates the PropertiesFeatureToggleVersion running with properties
    // that set the feature toggle to enabled.

    final var properties = new Properties();
    properties.put("enhancedWelcome", true);
    var service = new PropertiesFeatureToggleVersion(properties);
    final var welcomeMessage = service.getWelcomeMessage(new User("Jamie No Code"));
    LOGGER.info(welcomeMessage);

    // Demonstrates the PropertiesFeatureToggleVersion running with properties
    // that set the feature toggle to disabled. Note the difference in the printed welcome message
    // where the username is not included.

    final var turnedOff = new Properties();
    turnedOff.put("enhancedWelcome", false);
    var turnedOffService = new PropertiesFeatureToggleVersion(turnedOff);
    final var welcomeMessageturnedOff =
            turnedOffService.getWelcomeMessage(new User("Jamie No Code"));
    LOGGER.info(welcomeMessageturnedOff);

    // Demonstrates the TieredFeatureToggleVersion setup with
    // two users: one on the free tier and the other on the paid tier. When the
    // Service#getWelcomeMessage(User) method is called with the paid user, the welcome
    // message includes their username. In contrast, calling the same service with the free tier user results
    // in a more generic welcome message without the username.

    var service2 = new TieredFeatureToggleVersion();

    final var paidUser = new User("Jamie Coder");
    final var freeUser = new User("Alan Defect");

    UserGroup.addUserToPaidGroup(paidUser);
    UserGroup.addUserToFreeGroup(freeUser);

    final var welcomeMessagePaidUser = service2.getWelcomeMessage(paidUser);
    final var welcomeMessageFreeUser = service2.getWelcomeMessage(freeUser);
    LOGGER.info(welcomeMessageFreeUser);
    LOGGER.info(welcomeMessagePaidUser);
}
```

執行範例會產生以下輸出。

```
07:31:50.802 [main] INFO com.iluwatar.featuretoggle.App -- Welcome Jamie No Code. You're using the enhanced welcome message.
07:31:50.804 [main] INFO com.iluwatar.featuretoggle.App -- Welcome to the application.
07:31:50.804 [main] INFO com.iluwatar.featuretoggle.App -- I suppose you can use this software.
07:31:50.804 [main] INFO com.iluwatar.featuretoggle.App -- You're amazing Jamie Coder. Thanks for paying for this awesome software.
```

## 何時在 Java 中使用 Feature Toggle Pattern

在以下情況使用 Java 的 Feature Toggle Pattern：

* 對不同使用者與群組進行動態功能管理。
* 逐步推出新功能。
* 在開發與正式環境之間切換。
* 快速停用有問題的功能
* 從外部管理功能部署
* 能維護某項功能的多個版本發布
* 「隱藏」部署：將功能發布在程式碼中供指定測試使用，但不公開提供

## Java Feature Toggle Pattern 的真實世界應用

* 許多網頁開發平台利用 Feature Toggle 設計模式逐步向使用者推出新功能，確保穩定性與有效的動態功能管理。
* 企業應用程式使用 feature toggle 在執行期間啟用或停用功能，以因應不同市場需求。

## Feature Toggle Pattern 的效益與取捨

效益：

* 有助於 A/B 測試與 canary 發布。
* 允許更快速的回復，以及風險最低的部署。
* 無需重新部署應用程式，即可有條件地執行功能。

取捨：

* 程式碼複雜度增加。
* 測試多種狀態更困難且更耗時。
* 若 toggle 在程式碼中留存的時間超過必要，可能產生技術債。
* toggle 設定錯誤的風險可能導致非預期行為。

## 相關 Java 設計模式

* [Strategy](https://java-design-patterns.com/patterns/strategy/)：兩種模式都允許在執行期間改變軟體行為。Feature Toggle 動態改變功能，Strategy 則允許切換演算法或策略。
* [Observer](https://java-design-patterns.com/patterns/observer/)：可用於實作 feature toggle，方法是通知元件功能狀態的變更，讓功能能動態修改而無需重新啟動。

## 參考資料與致謝

* [Continuous Delivery: Reliable Software Releases through Build, Test, and Deployment Automation](https://amzn.to/4488ESM)
* [Release It! Design and Deploy Production-Ready Software](https://amzn.to/3UoeJY4)
* [Feature Toggle (Martin Fowler)](http://martinfowler.com/bliki/FeatureToggle.html)
