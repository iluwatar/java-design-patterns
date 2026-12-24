---
title: "Java Microservices Log Aggregation Pattern：集中日誌以強化監控"
shortTitle: Microservices Log Aggregation
description: "了解 Microservices Log Aggregation pattern，這是一種集中日誌收集與分析的方法，可強化分散式系統中的監控、除錯與維運情報。"
category: Integration
language: zh-TW
tag:
  - Data processing
  - Decoupling
  - Enterprise patterns
  - Fault tolerance
  - Messaging
  - Microservices
  - Performance
  - Scalability
---

## 別名

* Centralized Logging
* Log Management

## Microservices Log Aggregation 設計模式的意圖

Log Aggregation 是重要的微服務設計模式，它集中來自多個來源的日誌收集、儲存與分析，促進高效的監控、除錯與維運情報。

## Microservices Log Aggregation Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個使用微服務架構的電子商務平台，其中每個服務都會產生日誌。一套日誌彙總系統利用 ELK Stack（Elasticsearch、Logstash、Kibana）等工具集中這些日誌。這種設置讓管理員能即時有效地監控與分析整個平台的活動。透過收集每個微服務的日誌並加以集中，系統提供統一的檢視，實現快速的問題排查，以及對使用者行為與系統效能的全面分析。

用白話來說

> Log Aggregation 設計模式集中來自多個應用程式或服務的日誌資料收集與分析，以簡化監控與問題排查。

維基百科說

> 你已套用 Microservice 架構模式。應用程式由多個服務與服務實例組成，運行在多台機器上。請求常常跨越多個服務實例。每個服務實例都會把自己正在做什麼的資訊，以標準化格式寫入日誌檔。日誌檔包含錯誤、警告、資訊與除錯訊息。

流程圖

![Microservices Log Aggregration 流程圖](./etc/microservices-log-aggregation-flowchart.png)

## Java Microservices Log Aggregation Pattern 的程式範例

Log Aggregation 是一種集中來自多個來源的日誌收集、儲存與分析的模式，以促進監控、除錯與維運情報。它在分散式系統中特別有用，因為來自各種元件的日誌需要集中起來，以利更好的管理與分析。

在這個範例中，我們將用一個簡單的 Java 應用程式示範 Log Aggregation pattern。該應用程式由多個產生日誌的服務組成。這些日誌由日誌彙總器收集，並儲存在中央日誌儲存庫中。

`CentralLogStore` 負責儲存從各種服務收集到的日誌。在這個範例中，為了簡單起見，我們使用記憶體內儲存。

```java
public class CentralLogStore {

  private final List<LogEntry> logs = new ArrayList<>();

  public void storeLog(LogEntry logEntry) {
    logs.add(logEntry);
  }

  public void displayLogs() {
    logs.forEach(System.out::println);
  }
}
```

`LogAggregator` 從各種服務收集日誌，並將它們儲存在 `CentralLogStore` 中。它會依日誌等級篩選日誌。

```java
public class LogAggregator {

  private final CentralLogStore centralLogStore;
  private final LogLevel minimumLogLevel;

  public LogAggregator(CentralLogStore centralLogStore, LogLevel minimumLogLevel) {
    this.centralLogStore = centralLogStore;
    this.minimumLogLevel = minimumLogLevel;
  }

  public void collectLog(LogEntry logEntry) {
    if (logEntry.getLogLevel().compareTo(minimumLogLevel) >= 0) {
      centralLogStore.storeLog(logEntry);
    }
  }
}
```

`LogProducer` 代表一個產生日誌的服務。它把日誌傳送給 `LogAggregator`。

```java
public class LogProducer {

  private final String serviceName;
  private final LogAggregator logAggregator;

  public LogProducer(String serviceName, LogAggregator logAggregator) {
    this.serviceName = serviceName;
    this.logAggregator = logAggregator;
  }

  public void generateLog(LogLevel logLevel, String message) {
    LogEntry logEntry = new LogEntry(serviceName, logLevel, message, LocalDateTime.now());
    logAggregator.collectLog(logEntry);
  }
}
```

`main` 應用程式建立服務、產生日誌、彙總，最後顯示日誌。

```java
public class App {

  public static void main(String[] args) throws InterruptedException {
    final CentralLogStore centralLogStore = new CentralLogStore();
    final LogAggregator aggregator = new LogAggregator(centralLogStore, LogLevel.INFO);

    final LogProducer serviceA = new LogProducer("ServiceA", aggregator);
    final LogProducer serviceB = new LogProducer("ServiceB", aggregator);

    serviceA.generateLog(LogLevel.INFO, "This is an INFO log from ServiceA");
    serviceB.generateLog(LogLevel.ERROR, "This is an ERROR log from ServiceB");
    serviceA.generateLog(LogLevel.DEBUG, "This is a DEBUG log from ServiceA");

    centralLogStore.displayLogs();
  }
}
```

在這個範例中，`LogProducer` 服務產生不同等級的日誌。`LogAggregator` 收集這些日誌，若它們符合最低日誌等級要求，就將它們儲存在 `CentralLogStore` 中。最後，日誌由 `CentralLogStore` 顯示。

## 何時在 Java 中使用 Microservices Log Aggregation Pattern

* 微服務日誌彙總在分散式系統中至關重要，能更好地管理與分析日誌資料。
* 適用於合規與稽核需要整合日誌資料的環境。
* 有益於需要高可用性與韌性的系統，確保即使個別元件故障，日誌資料仍被保存且可存取。

## Java Microservices Log Aggregation Pattern 的真實世界應用

* 使用 Log4j2 或 SLF4J 等框架，並搭配 ELK stack 或 Splunk 等集中式日誌管理工具的 Java 應用程式，受益於微服務日誌彙總。
* 微服務架構中，每個服務輸出的日誌被彙總到單一系統，以提供系統健康與行為的統一檢視。

## Microservices Log Aggregation Pattern 的效益與取捨

效益：

* 在微服務環境中集中日誌，提升跨多個服務的可除錯性與可追蹤性。
* 透過提供集中的日誌分析平台，強化監控能力。
* 促進遵守日誌保留與可稽核性的法規要求。

取捨：

* 若日誌彙總系統的韌性不足，會引入潛在的單點故障。
* 可能導致高資料量，需要大量儲存與處理資源。

## 相關 Java 設計模式

* Messaging Patterns：Log Aggregation 常利用訊息系統傳輸日誌資料，促進解耦與非同步資料處理。
* Microservices：常運用於微服務架構中，以高效處理來自各種服務的日誌。
* Publish/Subscribe：利用 pub/sub 模型收集日誌資料，其中元件發布日誌，彙總系統訂閱它們。

## 參考資料與致謝

* [Cloud Native Java: Designing Resilient Systems with Spring Boot, Spring Cloud, and Cloud Foundry](https://amzn.to/44vDTat)
* [Logging in Action: With Fluentd, Kubernetes and more](https://amzn.to/3JQLzdT)
* [Release It! Design and Deploy Production-Ready Software](https://amzn.to/3Uul4kF)
* [Pattern: Log aggregation (microservices.io)](https://microservices.io/patterns/observability/application-logging.html)
