---
title: "Java 中的 Leader-Followers 模式：以動態工作者分配提升效率"
shortTitle: Leader-Followers
description: "了解 Leader-Followers 設計模式，以實現有效率的執行緒管理與同步。透過詳細的範例與應用，學習如何最佳化資源使用並提升系統效能。"
category: Concurrency
language: zh-TW
tag:
  - Decoupling
  - Performance
  - Synchronization
  - Thread management
---

## Leader/Followers 設計模式的意圖

為了有效率地管理一組工作者執行緒，Leader-Followers 模式讓多個執行緒輪流共用一組事件來源，相較於一個來源對應一個執行緒的做法，能最佳化資源利用率並提升效能。

## Leader/Followers 模式的詳細說明與真實世界範例

真實世界範例

> 想像經營一家繁忙的餐廳，有多位服務生和一位領班。領班扮演「領導者」的角色，負責迎接客人、管理候位名單並帶客人入座。客人入座後，領班回到入口處理新到的客人。服務生，也就是「跟隨者」，等待領班指派桌子給他們。這種指派以輪流的方式進行，由下一位有空的服務生接待下一組客人。這套系統確保領班能有效率地處理不斷湧入的客人，同時服務生專注於提供服務，就像 Leader and Followers 模式在軟體系統中管理執行緒與任務一樣。這種做法最佳化了資源利用率（在這個例子中是人力），並確保尖峰時段運作順暢，就像它在運算環境中最佳化執行緒的使用一樣。

用白話來說

> Leader-Followers 設計模式利用單一領導者執行緒在多個跟隨者執行緒之間分發工作，有效地管理任務委派與執行緒同步，並提升並行程式設計中的資源效率。

[martinfowler.com](https://martinfowler.com/articles/patterns-of-distributed-systems/leader-follower.html) 這樣說

> 在叢集中選出一台伺服器作為領導者。領導者負責代表整個叢集做決策，並將決策傳播給所有其他伺服器。

循序圖

![Leader-Followers 循序圖](./etc/leader-followers-sequence-diagram.png)

## Java 中 Leader-Followers 模式的程式範例

Leader-Followers 模式是一種並行設計模式，其中一個執行緒（領導者）等待工作到來，進行解多工、分派並處理工作，從而增強 CPU 快取親和性並降低事件分派延遲。一旦領導者完成工作處理，它會將其中一個跟隨者執行緒晉升為新的領導者。此模式有助於增強 CPU 快取親和性、最小化鎖定開銷，並降低事件分派延遲。

在提供的程式碼中，我們有一個 `WorkCenter` 類別，管理一組 `Worker` 執行緒。其中一位工作者被指定為領導者，負責接收並處理任務。一旦任務處理完成，領導者會從剩餘的工作者中晉升一位新的領導者。

```java
// WorkCenter class
public class WorkCenter {

  @Getter
  private Worker leader;
  private final List<Worker> workers = new CopyOnWriteArrayList<>();

  // Method to create workers and set the initial leader
  public void createWorkers(int numberOfWorkers, TaskSet taskSet, TaskHandler taskHandler) {
    for (var id = 1; id <= numberOfWorkers; id++) {
      var worker = new Worker(id, this, taskSet, taskHandler);
      workers.add(worker);
    }
    promoteLeader();
  }

  // Method to promote a new leader
  public void promoteLeader() {
    Worker leader = null;
    if (!workers.isEmpty()) {
      leader = workers.get(0);
    }
    this.leader = leader;
  }
}
```

在 `Worker` 類別中，每位工作者都是一個等待任務來處理的執行緒。如果該工作者是領導者，它會處理任務，然後晉升一位新的領導者。

```java
// Worker class
public class Worker implements Runnable {

  private final long id;
  private final WorkCenter workCenter;
  private final TaskSet taskSet;
  private final TaskHandler taskHandler;

  @Override
  public void run() {
    while (!Thread.interrupted()) {
      try {
        if (workCenter.getLeader() != null && !workCenter.getLeader().equals(this)) {
          synchronized (workCenter) {
            if (workCenter.getLeader() != null && !workCenter.getLeader().equals(this)) {
              workCenter.wait();
              continue;
            }
          }
        }
        final Task task = taskSet.getTask();
        synchronized (workCenter) {
          workCenter.removeWorker(this);
          workCenter.promoteLeader();
          workCenter.notifyAll();
        }
        taskHandler.handleTask(task);
        workCenter.addWorker(this);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }
}
```

在 `App` 類別中，我們建立一個 `WorkCenter`、將任務加入 `TaskSet`，然後啟動工作者。領導者工作者會開始處理任務，一旦完成一項任務，它就會晉升一位新的領導者。

```java
// App class
public class App {

  public static void main(String[] args) throws InterruptedException {
    var taskSet = new TaskSet();
    var taskHandler = new TaskHandler();
    var workCenter = new WorkCenter();
    workCenter.createWorkers(4, taskSet, taskHandler);
    addTasks(taskSet);
    startWorkers(workCenter);
  }

  private static void addTasks(TaskSet taskSet) throws InterruptedException {
    var rand = new SecureRandom();
    for (var i = 0; i < 5; i++) {
      var time = Math.abs(rand.nextInt(1000));
      taskSet.addTask(new Task(time));
    }
  }

  private static void startWorkers(WorkCenter workCenter) throws InterruptedException {
    var workers = workCenter.getWorkers();
    var exec = Executors.newFixedThreadPool(workers.size());
    workers.forEach(exec::submit);
    exec.awaitTermination(2, TimeUnit.SECONDS);
    exec.shutdownNow();
  }
}
```

這是 Leader/Followers 模式的一個基本範例。領導者工作者處理任務，並在完成一項任務後晉升一位新的領導者。新的領導者接著開始處理下一項任務，循環持續下去。

## 何時在 Java 中使用 Leader/Followers 模式

* Leader-Followers 模式適用於需要在單一執行緒上有效率地處理多項服務、避免資源抖動，並在並行程式設計環境中提升可擴展性的情境。
* 適用於必須以最少的資源消耗並行處理多個用戶端請求的伺服器環境。

## Leader-Followers 模式在 Java 中的真實世界應用

* 處理多個傳入連線的網路伺服器。
* 管理大量輸入／輸出來源的事件導向應用程式。

## Leader-Followers 模式的優點與取捨

優點：

* 減少執行緒數量與上下文切換，帶來更好的效能與更低的資源利用率。
* 提升系統的可擴展性與回應速度。

取捨：

* 管理領導者與跟隨者之間同步的複雜度增加。
* 如果實作不正確，可能導致資源利用不足。

## 相關的 Java 設計模式

* [Half-Sync/Half-Async](https://java-design-patterns.com/patterns/half-sync-half-async/)：Leader and Followers 可以看作是一種變體，其中同步面向被劃分在領導者（同步處理）與跟隨者（非同步等待）之間。
* [Thread Pool](https://java-design-patterns.com/patterns/thread-pool/)：兩種模式都管理一組工作者執行緒，但 Thread Pool 將任務指派給任何有空的執行緒，而不是使用領導者來分發工作。

## 參考資料與致謝

* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Pattern-Oriented Software Architecture Volume 2: Patterns for Concurrent and Networked Objects](https://amzn.to/3UgC24V)
