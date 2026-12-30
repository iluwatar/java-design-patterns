---
title: "Java 中的 MapReduce 模式"
shortTitle: MapReduce
description: "透過真實世界範例、類別圖與教學，學習 Java 中的 MapReduce 模式。了解它的意圖、適用性、優點與已知用途，增進你對設計模式的認識。"
category: Functional
language: zh-TW
tag:
    - Concurrency
    - Data processing
    - Data transformation
    - Functional decomposition
    - Immutable
    - Multithreading
    - Scalability
---

## 又稱為

* Map-Reduce
* Divide and Conquer for Data Processing（用於資料處理的分治法）

## Map Reduce 設計模式的意圖

透過將運算分為 map 與 reduce 兩個階段，高效率地處理大規模資料集；這兩個階段可以平行執行，並分散到多個節點上。

## Map Reduce 模式的詳細說明與真實世界範例

真實世界範例

> 想像一家大型電子商務公司想要分析其跨多個地區的銷售資料。他們有數 TB 的交易資料，儲存在數百台伺服器上。使用 MapReduce，他們可以高效率地處理這些資料，計算各產品類別的總銷售額。Map 函式會處理個別的銷售紀錄，輸出 (類別, 銷售金額) 的鍵值對。接著 Reduce 函式會將每個類別的所有銷售金額加總，產生最終結果。

用白話來說

> MapReduce 將一個大問題拆成較小的部分，平行處理它們，然後再把結果合併起來。

Wikipedia 說

> MapReduce 是一種程式設計模型及相關實作，用於在叢集上以平行、分散式演算法處理與產生大數據集。MapReduce 包含兩個主要步驟：
Map 步驟：主節點接收輸入，將它拆成較小的子問題，並分發給工作節點。工作節點也可以再依序這樣做，形成多層的樹狀結構。工作節點處理較小的問題，並將答案傳回它的主節點。Reduce 步驟：主節點接著收集所有子問題的答案，並以某種方式將它們合併，形成輸出——也就是它原本要解決的問題的答案。這種方法能高效率地跨多台機器處理大量資料，使它成為大數據分析與分散式運算中的基礎技術。

流程圖

![MapReduce 流程圖](./etc/mapreduce-flowchart.png)

## Java Map Reduce 的程式範例

### 1. Map 階段（拆分與處理資料）

* 每個輸入字串都會被拆成單字、正規化並計數。
* 輸出：每個輸入字串對應一個 map `{word → count}`。

#### `Mapper.java`

```java
public class Mapper {
    public static Map<String, Integer> map(String input) {
        Map<String, Integer> wordCount = new HashMap<>();
        String[] words = input.split("\\s+");
        for (String word : words) {
            word = word.toLowerCase().replaceAll("[^a-z]", "");
            if (!word.isEmpty()) {
                wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
            }
        }
        return wordCount;
    }
}
```

範例輸入：```"Hello world hello"```
輸出：```{hello=2, world=1}```

### 2. Shuffle 階段 – 跨輸入將單字分組

* 取得所有 mapper 的結果，並依單字將值分組。
* 輸出：一個 map `{word → list of counts}`。

#### `Shuffler.java`

```java
public class Shuffler {
    public static Map<String, List<Integer>> shuffleAndSort(List<Map<String, Integer>> mapped) {
        Map<String, List<Integer>> grouped = new HashMap<>();
        for (Map<String, Integer> map : mapped) {
            for (Map.Entry<String, Integer> entry : map.entrySet()) {
                grouped.putIfAbsent(entry.getKey(), new ArrayList<>());
                grouped.get(entry.getKey()).add(entry.getValue());
            }
        }
        return grouped;
    }
}
```

範例輸入：

```
[
    {"hello": 2, "world": 1},
    {"hello": 1, "java": 1}
]
```

輸出：

```
{
    "hello": [2, 1],
    "world": [1],
    "java": [1]
}
```

### 3. Reduce 階段 – 彙總計數

* 將每個單字的計數清單加總。
* 輸出：依遞減順序排序的單字計數清單。

#### `Reducer.java`

```java
public class Reducer {
    public static List<Map.Entry<String, Integer>> reduce(Map<String, List<Integer>> grouped) {
        Map<String, Integer> reduced = new HashMap<>();
        for (Map.Entry<String, List<Integer>> entry : grouped.entrySet()) {
            reduced.put(entry.getKey(), entry.getValue().stream().mapToInt(Integer::intValue).sum());
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>(reduced.entrySet());
        result.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        return result;
    }
}
```

範例輸入：

```
{
    "hello": [2, 1],
    "world": [1],
    "java": [1]
}
```

輸出：

```
[
    {"hello": 3},
    {"world": 1},
    {"java": 1}
]
```

### 4. MapReduce 協調器 – 執行整個管線

* 協調 map、shuffle 與 reduce 階段。

#### `MapReduce.java`

```java
public class MapReduce {
    public static List<Map.Entry<String, Integer>> mapReduce(List<String> inputs) {
        List<Map<String, Integer>> mapped = new ArrayList<>();
        for (String input : inputs) {
            mapped.add(Mapper.map(input));
        }

        Map<String, List<Integer>> grouped = Shuffler.shuffleAndSort(mapped);

        return Reducer.reduce(grouped);
    }
}
```

### 5. 主程式執行 – 範例用法

* 執行 MapReduce 流程並印出結果。

#### `Main.java`

```java
  public static void main(String[] args) {
    List<String> inputs = Arrays.asList(
            "Hello world hello",
            "MapReduce is fun",
            "Hello from the other side",
            "Hello world"
    );
    List<Map.Entry<String, Integer>> result = MapReduce.mapReduce(inputs);
    for (Map.Entry<String, Integer> entry : result) {
        System.out.println(entry.getKey() + ": " + entry.getValue());
    }
}
```

輸出：

```
hello: 4
world: 2
the: 1
other: 1
side: 1
mapreduce: 1
is: 1
from: 1
fun: 1
```

## 何時使用 Java 中的 Map Reduce 模式

在以下情況使用 MapReduce：

* 處理可以拆成獨立區塊的大型資料集時。
* 資料操作可以自然地分為 map（轉換）與 reduce（彙總）階段時。
* 水平擴展性與平行化不可或缺時，尤其是在分散式或大數據環境中。
* 運用 Hadoop 或 Spark 等以 Java 為基礎的分散式運算平台時。

## Map Reduce 模式 Java 教學

* [MapReduce Tutorial(Apache Hadoop)](https://hadoop.apache.org/docs/stable/hadoop-mapreduce-client/hadoop-mapreduce-client-core/MapReduceTutorial.html)
* [MapReduce Example(Simplilearn)](https://www.youtube.com/watch?v=l2clwKnrtO8)

## Map Reduce 模式的優點與取捨

優點：

* 透過將處理分散到各節點，實現大規模的擴展性。
* 鼓勵函數式風格，促進不可變性與無狀態操作。
* 透過將轉換（map）與彙總（reduce）分離，簡化複雜的資料工作流程。
* 由於處理任務彼此隔離且可復原，具有容錯能力。

取捨：

* 需要合適的問題結構——並非所有任務都適合 map/reduce 典範。
* map 與 reduce 階段之間的資料 shuffle 可能耗費大量效能。
* 除錯與最佳化分散式工作的複雜度較高。
* 中間 I/O 在大規模操作中可能成為瓶頸。

## Java Map Reduce 模式的真實世界應用

* Hadoop MapReduce：使用 MapReduce 進行分散式資料處理的 Java 框架。
* Apache Spark：在其 RDD 與 Dataset API 中使用類似的 map 與 reduce 轉換。
* Elasticsearch：使用 MapReduce 風格的彙總管線來查詢分散式資料。
* Google Bigtable：受 MapReduce 原則影響的底層儲存引擎。
* MongoDB Aggregation Framework：在概念上將 MapReduce 應用於其資料管線。

## 相關的 Java 設計模式

* [Master-Worker](https://java-design-patterns.com/patterns/master-worker/)：類似地將任務分發給工作者，並由主節點協調工作執行。
* [Pipeline](https://java-design-patterns.com/patterns/pipeline/)：可用於將多個 MapReduce 操作串連成分階段的轉換。
* [Iterator](https://java-design-patterns.com/patterns/iterator/)：常用於底層，在 map 與 reduce 步驟中以惰性方式處理輸入串流。

## 參考資料與致謝

* [Big Data: Principles and Paradigms](https://amzn.to/3RJIGPZ)
* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/3E6VhtD)
* [Hadoop: The Definitive Guide: Storage and Analysis at Internet Scale](https://amzn.to/4ij2y7F)
* [Java 8 in Action: Lambdas, Streams, and functional-style programming](https://amzn.to/3QCmGXs)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3HWNf4U)
* [Programming Pig: Dataflow Scripting with Hadoop](https://amzn.to/4cAU36K)
* [What is MapReduce (IBM)](https://www.ibm.com/think/topics/mapreduce)
* [Why MapReduce is not dead (Codemotion)](https://www.codemotion.com/magazine/ai-ml/big-data/mapreduce-not-dead-heres-why-its-still-ruling-in-the-cloud/)
