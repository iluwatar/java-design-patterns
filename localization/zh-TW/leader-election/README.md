---
title: "Java Leader Election Pattern：精通節點協調與共識"
shortTitle: Leader Election
description: "了解 Leader Election 設計模式如何協助 Java 應用程式在分散式系統中維持一致性、容錯與可擴充性。探索範例、使用情境與實作細節。"
category: Concurrency
language: zh-TW
tag:
  - API design
  - Cloud distributed
  - Fault tolerance
  - Scalability
  - Synchronization
---

## 別名

* Coordinator Election
* Master Election

## Leader Election 設計模式的意圖

Leader Election 設計模式對於讓系統能從一組節點中選出領導者至關重要，確保領導者被一致地認可並能協調任務，而其他節點保持為追隨者。這個模式是分散式系統的基礎，特別是為了達成容錯與高可用性。

## Leader Election Pattern 的詳細說明與真實世界範例

真實世界範例

> Leader Election pattern 的真實世界類比，是體育運動中隊長的選舉。所有隊員（節點）都參與選舉過程，遵循一套共同約定的規則（協定）。一旦選出隊長（領導者），他們就負責協調策略、下達指示，並在討論中代表團隊。若隊長受傷或無法出席，團隊會舉行新的選舉，或指派副隊長（故障轉移機制），以確保領導與方向持續一致地維持。

用白話來說

> leader election pattern 是一種設計方法，讓分散式系統能選出一個節點作為協調者或領導者來管理任務並維持秩序，而其他節點則作為追隨者運作。

Wikipedia 說

> 在分散式運算中，leader election 是指定單一程序作為某項分散在多台電腦（節點）之間任務的組織者之過程。在任務開始之前，所有網路節點要嘛不知道哪個節點將擔任任務的「領導者」（或協調者），要嘛無法與目前的協調者溝通。然而，在執行 leader election 演算法之後，整個網路的每個節點都認可某個特定的、唯一的節點為任務領導者。

循序圖

![Leader Election 循序圖](./etc/leader-election-sequence-diagram.png)

## Java Leader Election Pattern 的程式範例

Leader Election pattern 是一種設計方法，讓分散式系統能選出一個節點作為協調者或領導者來管理任務並維持秩序，而其他節點則作為追隨者運作。這個模式在分散式系統中特別有用，適用於一個節點需要為特定功能或決策過程擔任中央協調者的情況。

在提供的程式碼中，我們有一個 `AbstractMessageManager` 類別和 `AbstractInstance` 類別。`AbstractMessageManager` 類別負責管理實例之間的訊息，並根據某些條件找出下一個實例（潛在領導者）。`AbstractInstance` 類別代表分散式系統中的一個節點。

讓我們拆解程式碼，說明它如何運作：

```java
public abstract class AbstractMessageManager implements MessageManager {

  protected Map<Integer, Instance> instanceMap;

  public AbstractMessageManager(Map<Integer, Instance> instanceMap) {
    this.instanceMap = instanceMap;
  }

  protected Instance findNextInstance(int currentId) {
    // Implementation details...
  }

}
```

`AbstractMessageManager` 類別管理系統中的實例。它包含一個實例的 map，其中鍵是實例 ID，值是實例本身。`findNextInstance` 方法用來找出下一個存活且 ID 最小的實例。這個方法可用於 leader election 過程，在目前領導者故障時決定下一位領導者。

```java
public abstract class AbstractInstance implements Instance {

  protected int id;
  protected boolean alive;
  protected MessageManager messageManager;

  public AbstractInstance(MessageManager messageManager, int id) {
    this.messageManager = messageManager;
    this.id = id;
    this.alive = true;
  }

  public boolean isAlive() {
    return alive;
  }

  public void setAlive(boolean alive) {
    this.alive = alive;
  }

  public void onMessage(Message message) {
    // Implementation details...
  }

}
```

`AbstractInstance` 類別代表分散式系統中的一個節點。每個實例都可以檢查自己是否存活、設定其健康狀態，並消費來自其他實例的訊息。

現在，讓我們看看 `BullyApp` 和 `RingApp` 類別，它們實作了兩種不同的 leader election 演算法：

```java
public class BullyApp {

  public static void main(String[] args) {

    Map<Integer, Instance> instanceMap = new HashMap<>();
    var messageManager = new BullyMessageManager(instanceMap);

    var instance1 = new BullyInstance(messageManager, 1, 1);
    // ... more instances ...

    instanceMap.put(1, instance1);
    // ... more instances ...

    instance1.setAlive(false);
  }
}
```

`BullyApp` 類別實作了 leader election 的 Bully 演算法。在這個演算法中，當一個節點注意到領導者已停機，它會向所有 ID 更高的節點發送選舉訊息來開始選舉。若它沒有收到回應，它就宣布自己為領導者，並向所有 ID 更低的節點發送勝利訊息。

```java
public class RingApp {

  public static void main(String[] args) {

    Map<Integer, Instance> instanceMap = new HashMap<>();
    var messageManager = new RingMessageManager(instanceMap);

    var instance1 = new RingInstance(messageManager, 1, 1);
    // ... more instances ...

    instanceMap.put(1, instance1);
    // ... more instances ...

    instance1.setAlive(false);
  }
}
```

`RingApp` 類別實作了 leader election 的 Ring 演算法。在這個演算法中，每個節點向其在邏輯環狀拓撲中的鄰居發送選舉訊息。當一個節點收到選舉訊息時，若訊息中的 ID 高於自己的 ID，它就將訊息傳下去。這個過程持續進行，直到訊息繞完一整圈，此時 ID 最高的節點成為領導者。

這些範例示範 Leader Election pattern 如何以不同方式實作，以適應分散式系統的特定需求。

## 何時在 Java 中使用 Leader Election Pattern

在以下 Java 應用程式中使用 Leader Election pattern：

* 分散式系統需要一個節點為特定功能或決策過程擔任中央協調者。
* 高可用性至關重要，且領導者在故障時應可被取代。
* 需要在叢集中的不同節點之間進行協調，特別是在雲端環境中。

## Java Leader Election Pattern 的真實世界應用

* Apache ZooKeeper：為分散式服務提供 leader election。
* Kubernetes：選出一個領導者 pod 來管理有狀態工作負載。
* Hazelcast：分散式資料網格使用 leader election 進行叢集管理。

## Leader Election Pattern 的效益與取捨

效益：

* 一致性：確保單一、一致的領導者處理協調任務。
* 容錯：若目前領導者故障，允許取代領導者。
* 可擴充性：在存在多個節點的大型分散式系統中有效運作。

取捨：

* 複雜度：需要仔細實作，以處理網路分割與延遲。
* 負擔：選舉過程可能引入效能負擔。
* 單點故障：即使有冗餘，若設計不夠仔細，領導者仍可能成為瓶頸。

## 相關 Java 設計模式

* [Observer](https://java-design-patterns.com/patterns/observer/)：追隨者可以觀察領導者的變更以保持更新。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：領導者作為單一實例運作，擔任唯一的決策者。
* [State](https://java-design-patterns.com/patterns/state/)：有助於管理狀態轉換，特別是在切換領導角色時。

## 參考資料與致謝

* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/3y6yv1z)
* [Distributed Systems: Principles and Paradigms](https://amzn.to/3UN2vbH)
* [Site Reliability Engineering: How Google Runs Production Systems](https://amzn.to/4brjBRI)
* [Leader Election pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/patterns/leader-election)
