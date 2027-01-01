---
title: "Java 中的 Service Stub 模式：以 Stub 實作簡化測試"
shortTitle: Service Stub
description: "以情感分析範例探索 Java 中的 Service Stub 設計模式。了解 stub 實作如何提供虛擬服務，以利測試與開發。"
category: Testing
language: zh-TW
tag:
    - API design
    - Decoupling
    - Integration
    - Microservices
    - Testing
---

## 又稱為

* Service Mock
* Test Double

## Service Stub 模式的意圖

提供遠端或外部服務的輕量、簡化實作，以利在隔離環境中進行測試。

## Service Stub 模式的詳細說明與真實世界範例

真實世界範例

> Service Stub 模式在真實世界中的類比，可以是訓練飛行員用的飛行模擬器。飛行員不會直接用真實飛機學飛——那既昂貴、危險，又往往不切實際——而是先在模擬器中練習。這個模擬器提供預先定義、逼真的情境與反應，讓飛行員能安全、反覆且可預測地訓練，不必面對實際飛行操作的複雜性與風險。同樣地，Service Stub 在測試時為外部服務提供受控、可預測的回應，簡化並加速軟體開發與測試流程。

白話來說

> 使用假的服務回傳可預測的結果，不必依賴外部系統。

Wikipedia 說

> test stub 是測試時用來隔離行為的虛擬元件。

循序圖

![Service Stub 循序圖](./etc/service-stub-sequence-diagram.png)

## Java 中 Service Stub 模式的程式範例

我們用一個簡單的情感分析範例示範 Service Stub 模式。為了清楚說明，我們定義共同介面 `SentimentAnalysisServer`，並建立兩個不同的實作：

**RealSentimentAnalysisServer**：代表緩慢、逼真的情感分析服務，回傳隨機的情感結果，以模擬外部的複雜性與延遲。

**StubSentimentAnalysisServer**：根據簡單的關鍵字比對提供快速、確定性的結果，適合在沒有外部相依的情況下進行隔離測試。

### 逐步範例實作

首先，定義兩個實作都會使用的共同介面：

```java
public interface SentimentAnalysisServer {
    String analyzeSentiment(String text);
}
```

接著，我們建立一個模擬緩慢外部服務的逼真實作。它會引入 5 秒的延遲，並回傳隨機的情感結果（`Positive`、`Negative` 或 `Neutral`）。為了彈性與更容易測試，它允許注入自訂的情感供應者：

```java
public class RealSentimentAnalysisServer implements SentimentAnalysisServer {
    
    private final Supplier<Integer> sentimentSupplier;

    public RealSentimentAnalysisServer(Supplier<Integer> sentimentSupplier) {
        this.sentimentSupplier = sentimentSupplier;
    }

    public RealSentimentAnalysisServer() {
        this(() -> new Random().nextInt(3));
    }

    @Override
    public String analyzeSentiment(String text) {
        int sentiment = sentimentSupplier.get();
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return sentiment == 0 ? "Positive" : sentiment == 1 ? "Negative" : "Neutral";
    }
}
```

然後，我們提供一個專為測試目的設計的簡化 stub 實作。它根據簡單的關鍵字偵測立即回傳可預測的結果。這讓測試能快速且一致地執行，不必依賴外部因素：

```java
public class StubSentimentAnalysisServer implements SentimentAnalysisServer {

  @Override
  public String analyzeSentiment(String text) {
    if (text.toLowerCase().contains("good")) {
      return "Positive";
    }
    else if (text.toLowerCase().contains("bad")) {
      return "Negative";
    }
    else {
      return "Neutral";
    }
  }
}
```

最後，這是主應用程式邏輯，示範如何在實務中使用這兩個實作。請注意真實實作與 stub 實作之間顯著的效能差異：

```java
@Slf4j
  public static void main(String[] args) {
  LOGGER.info("Setting up the real sentiment analysis server.");
  RealSentimentAnalysisServer realSentimentAnalysisServer = new RealSentimentAnalysisServer();
  String text = "This movie is soso";
  LOGGER.info("Analyzing input: {}", text);
  String sentiment = realSentimentAnalysisServer.analyzeSentiment(text);
  LOGGER.info("The sentiment is: {}", sentiment);

    LOGGER.info("Setting up the stub sentiment analysis server.");
    StubSentimentAnalysisServer stubSentimentAnalysisServer = new StubSentimentAnalysisServer();
    text = "This movie is so bad";
    LOGGER.info("Analyzing input: {}", text);
    sentiment = stubSentimentAnalysisServer.analyzeSentiment(text);
    LOGGER.info("The sentiment is: {}", sentiment);
  }
```

總之，實作 Service Stub 涉及為實際的外部服務（`RealSentimentAnalysisServer`）建立簡化的替代品（`StubSentimentAnalysisServer`）。這種做法讓你的測試能快速且一致地執行，將它們與外部的複雜性與不可預測性隔離開來。

## 何時在 Java 中使用 Service Stub 模式

* 測試具有外部或第三方服務相依的系統時。
* 在整合測試中，將受測服務與網路或外部相依隔離時。
* 開發期間實際服務無法使用或不可靠時。
* 避免呼叫較慢的外部系統以加速測試時。

## Java 中 Service Stub 模式的真實世界應用

* WireMock：廣泛用於 Java 測試，以 stub 以 HTTP 為基礎的外部服務。
* Mockito：允許在單元測試中為相依建立輕量 stub。
* Spring Cloud Contract：為微服務架構中的服務提供契約與 stub 伺服器。

## Service Stub 模式的優點與取捨

優點：

* 消除對外部系統的相依，簡化測試。
* 移除外部網路呼叫的延遲，加速測試流程。
* 允許一致、可重複且可預測的測試情境。
* 支援平行執行測試，提升整體開發生產力。

取捨：

* Stub 需要定期更新，以反映實際外部服務的變更。
* 若 stub 無法準確代表外部系統的行為，可能帶來虛假的信心。
* 可能增加 stub 設定額外的負擔與維護成本。

## 相關的 Java 設計模式

* [Adapter](https://java-design-patterns.com/patterns/adapter/)：Service Stub 有時會實作 Adapter 介面，以在測試環境中模仿外部相依。
* Mock Object：與 Service Stub 類似，但 Mock Object 通常會明確驗證互動，而 Service Stub 主要提供預先定義的回應，不做驗證。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：Service Stub 與 Proxy 都引入中介物件來控制對實際元件的存取或通訊，不過 Proxy 通常管理存取控制與通訊，而 Service Stub 專門以隔離測試為目的。

## 參考資料與致謝

* [Continuous Delivery: Reliable Software Releases through Build, Test, and Deployment Automation](https://amzn.to/4bjhTSK)
* [Growing Object-Oriented Software, Guided by Tests](https://amzn.to/4dGfIuk)
* [Mocks Aren't Stubs (Martin Fowler)](https://martinfowler.com/articles/mocksArentStubs.html)
* [xUnit Test Patterns: Refactoring Test Code](https://amzn.to/4dHGDpm)
