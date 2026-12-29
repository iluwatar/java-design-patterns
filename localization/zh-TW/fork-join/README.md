---
title: "Java 中的 Fork/Join 模式：平行分治處理"
shortTitle: Fork/Join
description: "透過實際範例、類別圖與程式碼範例，學習 Java 中的 Fork/Join 設計模式。了解如何把大型任務拆成平行的子任務，以提升效能。"
category: Concurrency
language: zh-TW
tag:
  - Performance
  - Scalability
  - Concurrency
---

## 又稱為

* 分治並行（Divide and Conquer Parallelism）
* 工作竊取並行（Work-Stealing Parallelism）

## Fork/Join 設計模式的意圖

Fork/Join 模式會遞迴地把一個大型任務拆成獨立的子任務（fork），
在多個 threads 上平行處理它們，並合併它們的結果（join），以
產生最終結果。它能為計算密集的問題最大化 CPU 利用率。

## Fork/Join 模式的詳細說明與實際範例

實際範例

> 想像一座大型倉庫，需要清點 100 條走道中的所有庫存品項。
> 與其由一個人依序清點每條走道，經理把倉庫劃分
> 成多個區域，並指派一組工人同時清點每個區域。一旦
> 每個區域都清點完畢，經理收集所有部分計數，並加總成
> 庫存總數。這就是 Fork/Join 模式：拆分工作、平行執行、合併
> 結果。

用簡單的話說

> Fork/Join 把一個大問題拆成較小的片段，在不同的
> threads 上平行解決每個片段，再把所有結果合併回來。

## Java 中 Fork/Join 模式的程式範例

我們透過使用 Java 內建的
`ForkJoinPool` 與 `RecursiveTask` 平行計算大型陣列的總和，來示範這個模式。

`SumTask` 是一個遞迴任務，當陣列太大時會將其拆分：

```java
public class SumTask extends RecursiveTask<Long> {

  private static final int THRESHOLD = 1000;
  private final long[] numbers;
  private final int start;
  private final int end;

  @Override
  protected Long compute() {
    int length = end - start;

    if (length <= THRESHOLD) {
      // 基本情況：直接加總
      long sum = 0;
      for (int i = start; i < end; i++) {
        sum += numbers[i];
      }
      return sum;
    }

    // Fork：拆成兩半
    int mid = start + length / 2;
    SumTask leftTask = new SumTask(numbers, start, mid);
    SumTask rightTask = new SumTask(numbers, mid, end);

    leftTask.fork();                    // 非同步執行左半部
    long rightResult = rightTask.compute();  // 在這裡計算右半部
    long leftResult = leftTask.join();       // 等待左半部

    // Join：合併結果
    return leftResult + rightResult;
  }
}
```

`ForkJoinSumCalculator` 提供了一個簡潔的 API：

```java
public class ForkJoinSumCalculator {

  private final ForkJoinPool pool;

  public ForkJoinSumCalculator() {
    this.pool = ForkJoinPool.commonPool();
  }

  public long calculateSum(long[] numbers) {
    SumTask task = new SumTask(numbers, 0, numbers.length);
    return pool.invoke(task);
  }
}
```

在 `App` 中執行這個範例：

```java
long[] numbers = LongStream.rangeClosed(1, 10_000_000).toArray();
ForkJoinSumCalculator calculator = new ForkJoinSumCalculator();
long result = calculator.calculateSum(numbers);
System.out.println("Fork/Join sum: " + result);
```

程式輸出：

```
Fork/Join sum: 50000005000000
Expected sum:  50000005000000
Correct: true
Time taken: 45 ms
Available processors: 8
```

## 何時在 Java 中使用 Fork/Join 模式

* 當你有一個大型的、CPU 密集的任務，可以拆成獨立的子任務時。
* 當子任務的大小大致相同，且彼此不互相依賴時。
* 當你想利用多個 CPU 核心，又不想手動管理 threads 時。
* 當問題自然適合分治策略時（例如排序、搜尋、
  數值計算）。

## 何時不要使用 Fork/Join

* 用於 I/O 密集的任務（網路呼叫、檔案讀取）——改用 virtual threads 或非同步 I/O。
* 當子任務太小時——fork 的額外負擔會超過收益。
* 當任務彼此有依賴關係、無法獨立執行時。

## Fork/Join 模式的優點與取捨

優點：

* 透過 work-stealing 演算法最大化 CPU 利用率。
* 會隨著可用處理器的數量自動擴展。
* 內建於 Java 標準函式庫（`java.util.concurrent`）——沒有外部相依性。
* 簡潔的遞迴拆解使程式碼易讀且易於維護。

取捨：

* 對於非常小的問題，任務建立與 thread 管理會帶來額外負擔。
* 要求任務彼此獨立——共用的可變狀態會引入 bug。
* 選擇適當的門檻值需要調整，才能達到最佳效能。
* 除錯平行程式碼本質上比循序程式碼更困難。

## 相關的 Java 設計模式

* [Divide and Conquer](https://java-design-patterns.com/patterns/divide-and-conquer/)：
  Fork/Join 是經典分治策略的平行執行變體。
* [Thread Pool](https://java-design-patterns.com/patterns/thread-pool/)：Fork/Join 使用一個
  具有 work-stealing 語意的專用 pool。

## 參考資料

* [Java Documentation for ForkJoinPool](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ForkJoinPool.html)
* [Java Concurrency in Practice — Brian Goetz](https://amzn.to/4aRMruW)
* [Java Documentation for RecursiveTask](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/RecursiveTask.html)
