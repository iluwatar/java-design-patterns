---
title: "Java 中的 Master-Worker 模式：輕鬆協調並行處理"
shortTitle: Master-Worker
description: "探索 Java 中的 Master-Worker 設計模式。了解它如何透過平行任務處理提升並行性、可擴展性與效能。包含真實範例與程式碼片段。"
category: Concurrency
language: zh-TW
tag:
  - Multithreading
  - Performance
  - Scalability
---

## 別名

* Master-Slave
* Controller-Worker

## Master-Worker 設計模式的意圖

Master-Worker 設計模式旨在透過將任務分配給一個主控（master）行程與多個工作者（worker）行程，來執行平行運算。此模式能提升軟體系統的並行性、效能與可擴展性。

## Master-Worker 模式的詳細說明與真實範例

真實範例

> Master-Worker 模式能最佳化平行任務處理與吞吐量。例如，在餐廳廚房中，主廚（master）將任務分派給各站廚師（workers），他們同時工作以準備訂單。主廚從用餐區接收訂單，並將每份訂單拆解成具體任務，例如烤肉、準備沙拉與製作甜點。每項任務會依各站廚師的專長與目前工作量，分配給不同的廚師。各站廚師平行準備自己負責的部分，同時主廚監督整個過程，確保一切正確且及時地準備完成。當訂單的每個部分都就緒後，主廚彙集所有部分，做最後檢查，然後將菜餚擺盤上桌。這種廚房運作方式模仿了 Master-Worker 模式，透過分配與管理任務來最佳化效率與產出。

白話說明

> Master-Worker 模式由一個主控行程將任務分派給多個工作者行程，工作者同時執行任務並回報結果，從而最佳化平行任務處理與吞吐量。

維基百科的說明

> 主從（Master–slave）是一種不對稱通訊或控制模型，其中一個裝置或行程（主控）控制一個或多個其他裝置或行程（從屬），並作為它們的通訊中樞。在某些系統中，會從一組符合資格的裝置中選出一個主控，其餘裝置則扮演從屬的角色。

循序圖

![Master-Worker 循序圖](./etc/master-worker-sequence-diagram.png)

## Java 中 Master-Worker 模式的程式範例

在提供的程式碼中，`MasterWorker` 類別啟動並行運算流程。`Master` 類別將工作分配給各個 `Worker` 物件，每個物件平行執行其任務，從而最佳化任務處理並提升系統效率。

```java
// The MasterWorker class acts as the main entry point for the Master-Worker system.
public class MasterWorker {
  private Master master;

  public MasterWorker(Master master) {
    this.master = master;
  }

  public Result getResult(Input input) {
    return master.computeResult(input);
  }
}
```

在這段程式碼中，`MasterWorker` 類別以一個 `Master` 物件初始化。`getResult` 方法用於啟動運算流程。

```java
// The Master class is responsible for dividing the work among the workers.
public abstract class Master {
  protected List<Worker> workers;

  public Master(List<Worker> workers) {
    this.workers = workers;
  }

  public abstract Result computeResult(Input input);
}
```

`Master` 類別有一個 `Worker` 物件清單。`computeResult` 方法是抽象的，應在子類別中實作，以定義如何劃分工作以及如何彙總結果。

```java
// The Worker class is responsible for performing the actual computation.
public abstract class Worker extends Thread {
  protected Input input;

  public void setInput(Input input) {
    this.input = input;
  }

  public abstract Result compute();
}
```

`Worker` 類別繼承 `Thread`，使其能平行執行運算。`compute` 方法是抽象的，應在子類別中實作，以定義實際的運算邏輯。

```java
// The Input and Result classes are used to encapsulate the input data and the result data.
public abstract class Input<T> {
  public final T data;

  public Input(T data) {
    this.data = data;
  }

  public abstract List<Input<T>> divideData(int num);
}

public abstract class Result<T> {
  public final T data;

  public Result(T data) {
    this.data = data;
  }
}
```

`Input` 類別有一個 `divideData` 方法，用於將輸入資料劃分成子任務。`Result` 類別則單純封裝結果資料。

## 何時在 Java 中使用 Master-Worker 模式

* 適用於任務可分解成更小、彼此獨立的任務的情境。
* 適用於需要並行執行以提升效能的應用程式。
* 適用於分散式運算，其中任務需要由多個處理器或機器處理。

## Master-Worker 模式 Java 教學

* [Master-Worker 模式（Gigaspaces）](https://docs.gigaspaces.com/sbp/master-worker-pattern.html)

## Java 中 Master-Worker 模式的真實應用

* 實作於分散式系統中，用於跨不同運算資源管理任務。
* 用於伺服器架構中，同時處理多個用戶端請求。
* 用於科學運算框架，其中大型資料集需要平行處理。

## Master-Worker 模式的優點與取捨

優點：

* 透過平行化任務提升效能。
* 提升處理大量請求之系統的回應速度。
* 在任務協調與任務執行之間提供清楚的關注點分離，簡化設計。

取捨：

* 管理主控與工作者之間的同步與狀態一致性較為複雜。
* 管理主控與工作者之間通訊的額外開銷，尤其是在分散式環境中。

## 相關的 Java 設計模式

* 任務平行化與資料平行化：Master-Worker 利用這些模式將工作劃分為任務或資料區段。
* [Producer-Consumer](https://java-design-patterns.com/patterns/producer-consumer/)：結構相似，但著重於平衡生產與消費速率；Master-Worker 則更著重於任務分配與彙總。
* [Pipeline](https://java-design-patterns.com/patterns/pipeline/)：兩者都組織處理步驟，但 Pipeline 以線性方式排列，而 Master-Worker 可能不施加這樣的順序。

## 參考資料與致謝

* [Distributed Systems: Principles and Paradigms](https://amzn.to/3UN2vbH)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
