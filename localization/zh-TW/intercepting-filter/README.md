---
title: "Java 的 Intercepting Filter 模式：強化 Web 應用程式的請求處理"
shortTitle: Intercepting Filter
description: "了解 Java 的 Intercepting Filter 模式。透過實際範例與詳細說明，探索如何設計、實作與使用此模式來強化 Web 請求處理。"
category: Architectural
language: zh-TW
tag:
  - API design
  - Decoupling
  - Layered architecture
  - Performance
  - Security
  - Web development
---

## Intercepting Filter 設計模式的意圖

Java 的 Intercepting Filter 模式是一種強大的設計模式，能有效處理 Web 請求。此模式能在 filter chain 中套用多個 filter，以處理與修改請求和回應。

## Intercepting Filter 模式的詳細說明與真實世界範例

真實世界範例

> 想像進入一棟戒備森嚴的辦公大樓，你會通過好幾個檢查點：警衛櫃檯檢查你的證件、金屬探測器確保安全、登記櫃檯記錄你的造訪。每個檢查點就像 Intercepting Filter 模式中的一個 filter，逐步處理與驗證你的進入，就像 filter 在軟體系統中處理 Web 請求與回應的不同面向一樣。

白話來說

> Intercepting Filter 設計模式讓你定義處理步驟（filter），依序執行，在 Web 請求與回應抵達應用程式或送往 client 之前，處理並修改它們。

維基百科說

> Intercepting Filter 是一種 Java 模式，它建立可插拔的 filter，以標準方式處理共同服務，而無需變更核心請求處理程式碼。

架構圖

![Intercepting Filter 架構圖](./etc/intercepting-filter-architecture-diagram.png)

## Java 中 Intercepting Filter 模式的程式範例

在本文中，我們深入探討 Intercepting Filter 模式，並提供 Java 範例來說明其用途。此模式對 Java Web 開發至關重要，為記錄日誌、驗證與資料壓縮等共同服務的處理提供模組化做法。

Intercepting Filter 模式的 Java 實作包含 `FilterManager` 與 `Client` 等類別，協助管理與套用 filter。chain 中的每個 filter 執行特定任務，確保設計乾淨且高效。

`App` 類別是應用程式的進入點。它建立一個 `FilterManager` 實例，將各種 filter 加入其中，並將其設定給 `Client`。

```java
public class App {

  public static void main(String[] args) {
    var filterManager = new FilterManager();
    filterManager.addFilter(new NameFilter());
    filterManager.addFilter(new ContactFilter());
    filterManager.addFilter(new AddressFilter());
    filterManager.addFilter(new DepositFilter());
    filterManager.addFilter(new OrderFilter());

    var client = new Client();
    client.setFilterManager(filterManager);
  }
}
```

`FilterManager` 類別管理 filter，並將它們套用到請求上。

```java
public class FilterManager {
  private final List<Filter> filters = new ArrayList<>();

  public void addFilter(Filter filter) {
    filters.add(filter);
  }

  public void filterRequest(String request) {
    for (Filter filter : filters) {
      filter.execute(request);
    }
  }
}
```

`Client` 類別將請求傳送給 `FilterManager`。

```java
public class Client {
  private FilterManager filterManager;

  public void setFilterManager(FilterManager filterManager) {
    this.filterManager = filterManager;
  }

  public void sendRequest(String request) {
    filterManager.filterRequest(request);
  }
}
```

`Filter` 介面及其實作（`NameFilter`、`ContactFilter`、`AddressFilter`、`DepositFilter`、`OrderFilter`）定義了可套用到請求上的 filter。

```java
public interface Filter {
  void execute(String request);
}

public class NameFilter extends AbstractFilter {

    @Override
    public String execute(Order order) {
        var result = super.execute(order);
        var name = order.getName();
        if (name == null || name.isEmpty() || name.matches(".*[^\\w|\\s]+.*")) {
            return result + "Invalid name! ";
        } else {
            return result;
        }
    }
}

// Other Filter implementations...
```

在此範例中，`App` 類別設定了一個包含各種 filter 的 `FilterManager`，並將其指派給 `Client`。當 `Client` 傳送請求時，`FilterManager` 會將所有 filter 套用到請求上。這是 Intercepting Filter 模式的基本範例，其中共同的處理任務被封裝在 filter 中，並以標準方式套用到請求上。

## 何時在 Java 中使用 Intercepting Filter 模式

在以下情況使用 Intercepting Filter 模式

* 在 Java Web 應用程式中管理橫切關注點。
* 當你需要對請求與回應套用前置處理與後置處理步驟時，通常是在 Web 應用程式中。
* 適合以透明方式處理記錄日誌、驗證、資料壓縮與加密等橫切關注點。

## Intercepting Filter 模式的 Java 教學

* [Introduction to Intercepting Filter Pattern in Java (Baeldung)](https://www.baeldung.com/intercepting-filter-pattern-in-java)
* [Design Pattern - Intercepting Filter Pattern (TutorialsPoint)](http://www.tutorialspoint.com/design_pattern/intercepting_filter_pattern.htm)

## Java 中 Intercepting Filter 模式的真實世界應用

* Spring MVC 等框架與 Apache Tomcat 等 Web 伺服器利用 Intercepting Filter 模式來強化 Java Web 開發。此模式集中控制與簡化 Web 請求處理的能力，使其成為開發者的首選。
* [javax.servlet.FilterChain](https://tomcat.apache.org/tomcat-8.0-doc/servletapi/javax/servlet/FilterChain.html) 與 [javax.servlet.Filter](https://tomcat.apache.org/tomcat-8.0-doc/servletapi/javax/servlet/Filter.html)
* [Struts 2 - Interceptors](https://struts.apache.org/core-developers/interceptors.html)

## Intercepting Filter 模式的優點與取捨

優點：

* 透過讓 filter 能獨立開發、測試與重用，促進關注點分離。
* 透過可設定的 filter chain 提升靈活性。
* 透過在 filter 管理中集中控制，簡化應用程式維護。

取捨：

* 引入許多 filter 可能導致效能負擔，因為每個請求與回應都要通過多個 filter 處理。
* 透過多個 filter 除錯與追蹤請求流程可能很複雜。

## 相關的 Java 設計模式

* [Decorator](https://java-design-patterns.com/patterns/decorator/)：Intercepting Filter 模式中的 filter 可視為 decorator，為請求處理加上額外職責。它們修改請求／回應，而不改變其基本行為。
* [Chain of Responsibility](https://java-design-patterns.com/patterns/chain-of-responsibility/)：filter 被連結成一條 chain，其中每個 filter 處理請求或回應，並可選擇將其傳遞給 chain 中的下一個 filter，就像 Chain of Responsibility 模式中職責的傳遞方式一樣。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
