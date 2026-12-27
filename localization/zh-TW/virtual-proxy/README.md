---
title: "Java 的 Virtual Proxy 模式：以延遲載入技術提升效能"
shortTitle: Virtual Proxy
description: "探索 Java 的 Virtual Proxy 設計模式，改善你的應用程式。學習這個模式如何透過控制耗資源物件的建立與存取，最佳化效能並有效管理資源。非常適合想提升系統回應速度的開發者。"
category: Structural
language: zh-TW
tag:
  - Caching
  - Decoupling
  - Lazy initialization
---

## 又稱為

* Lazy Initialization Proxy（延遲初始化代理）
* Virtual Surrogate（虛擬替身）

## Virtual Proxy 設計模式的意圖

Virtual Proxy 設計模式是 Java 設計模式中的重要組成部分，透過受控的物件建立，實現有效的資源管理與效能最佳化。它為另一個物件提供替身或佔位者，以控制其建立與存取，特別是在處理耗資源的操作時。

## 以實際範例詳細說明 Virtual Proxy 模式

實際範例

> 就像高級藝廊使用照片來節省資源並降低風險一樣，Java 的 Virtual Proxy 模式透過只顯示必要的物件來管理耗資源的操作，顯著提升系統效率。為了保護真正的藝術品並降低損壞或遭竊的風險，藝廊最初展示藝術品的高品質照片。當認真的買家表現出真正的興趣時，藝廊才從安全的儲藏區取出原作供其觀賞。
> 
> 在這個比喻中，高品質照片扮演了真正藝術品的虛擬代理。真正的藝術品只在確實需要時才會被取出並展示，從而節省資源並降低風險，就像 Virtual Proxy 模式將物件的建立延後到需要時才進行一樣。

簡單來說

> Virtual Proxy 模式讓一個代表類別代替另一個類別，以控制對它的存取，特別是針對耗資源的操作。

Wikipedia 的說法

> 一種控制存取建立成本高昂之資源的代理。

循序圖

![Virtual Proxy 循序圖](./etc/virtual-proxy-sequence-diagram.png)

## Java 中 Virtual Proxy 模式的程式範例

Java 的 Virtual Proxy 設計模式可以最佳化資源利用與系統效能。

考慮一個線上影音串流平台，其中影片物件因資料量龐大且需要大量運算能力而非常耗資源。為了有效管理資源，系統使用虛擬代理來處理影片物件。虛擬代理將實際影片物件的建立延後到明確需要播放時才進行，從而節省系統資源並改善使用者的回應時間。

以我們的影音串流服務範例來說，它的實作方式可能如下：

首先，我們定義一個 `ExpensiveObject` 介面，概述處理影片的方法。

```java
public interface ExpensiveObject {
    void process();
}
```

以下是 `RealVideoObject` 的實作，它代表一個建立成本高昂的影片物件。

```java
@Slf4j
@Getter
public class RealVideoObject implements ExpensiveObject {

    public RealVideoObject() {
        heavyInitialConfiguration();
    }

    private void heavyInitialConfiguration() {
        LOGGER.info("Loading initial video configurations...");
    }

    @Override
    public void process() {
        LOGGER.info("Processing and playing video content...");
    }
}
```

`VideoObjectProxy` 扮演 `RealExpensiveObject` 的替身。

```java
@Getter
public class VideoObjectProxy implements ExpensiveObject {
    
    private RealVideoObject realVideoObject;

    public void setRealVideoObject(RealVideoObject realVideoObject) {
        this.realVideoObject = realVideoObject;
    }

    @Override
    public void process() {
        if (realVideoObject == null) {
            realVideoObject = new RealVideoObject();
        }
        realVideoObject.process();
    }
}
```

以下是代理在系統中的使用方式。

```java
public static void main(String[] args) {
    ExpensiveObject videoObject = new VideoObjectProxy();
    videoObject.process();  // The first call creates and plays the video
    videoObject.process();  // Subsequent call uses the already created object
}
```

程式輸出：

```
14:54:30.602 [main] INFO com.iluwatar.virtual.proxy.RealVideoObject -- Loading initial video configurations...
14:54:30.604 [main] INFO com.iluwatar.virtual.proxy.RealVideoObject -- Processing and playing video content...
14:54:30.604 [main] INFO com.iluwatar.virtual.proxy.RealVideoObject -- Processing and playing video content...
```

## 何時在 Java 中使用 Virtual Proxy 模式

在以下情況使用 Virtual Proxy 模式：

* 物件建立非常耗資源，且並非所有實例都會立即被使用，甚至永遠不會被使用。
* 將物件的建立延後到需要時，可以顯著改善系統效能。
* 在處理大量高負擔物件的系統中，需要控制資源的使用。

## Virtual Proxy 模式 Java 教學

* [The Proxy Pattern in Java (Baeldung)](https://www.baeldung.com/java-proxy-pattern)

## Java 中 Virtual Proxy 模式的實際應用

* 延遲初始化（Lazy Initialization）：只在真正需要時才建立物件。
* 資源管理（Resource Management）：只在有需求時才建立重量級物件，有效管理資源。
* 存取控制（Access Control）：加入邏輯，在將呼叫委派給實際物件之前先檢查條件。
* 效能最佳化（Performance Optimization）：快取取得或計算成本高昂的結果或狀態。
* 資料綁定與整合（Data Binding and Integration）：將整合與綁定流程延後到真正需要資料時才進行。
* 在 Java 中，`java.awt.Image` 類別使用虛擬代理來按需載入圖片。
* Hibernate ORM 框架使用代理來實作實體的延遲載入。

## Virtual Proxy 模式的優點與取捨

優點：

* 透過延後物件建立來減少記憶體使用量。
* 透過將繁重操作延後到需要時才進行，可以改善效能。

取捨：

* 為程式碼庫引入複雜性。
* 若處理不當，可能導致意外的行為，特別是在多執行緒環境中。

## 相關的 Java 設計模式

* [Proxy](https://java-design-patterns.com/patterns/proxy/)：Virtual Proxy 是 Proxy 模式的一種特定類型，專注於延遲初始化。
* [Lazy Loading](https://java-design-patterns.com/patterns/lazy-loading/)：直接相關，因為 Virtual Proxy 的核心想法就是延後物件建立。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：結構相似，但 Decorator 為物件加入行為，而代理則控制存取。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Effective Java](https://amzn.to/4cGk2Jz)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
