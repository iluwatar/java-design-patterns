---
title: "Java Retry Pattern：以自適應重試打造容錯系統"
shortTitle: Retry
description: "探索 Java 中的 Retry pattern，打造穩健的軟體設計。學習如何透過透明地重試涉及外部通訊（例如網路請求）的操作，實作容錯並提升應用程式可靠性。"
category: Resilience
language: zh-TW
tag:
  - Fault tolerance
  - Performance
  - Retry
  - Resilience
---

## 別名

* Retry Logic
* Retry Mechanism

## Retry 設計模式的意圖

Java 中的 Retry pattern 會透明地重試某些涉及與外部資源通訊（特別是透過網路）的操作，讓呼叫端程式碼與重試的實作細節隔離開來。它對於開發能優雅處理暫時性故障的韌性軟體系統至關重要。

## Retry Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像你是一位宅配員，正在把包裹送到客戶家中。你按了門鈴，卻沒有人應門。你沒有立刻離開，而是等幾分鐘再試一次，並重複這個過程幾次。這就像軟體中的 Retry pattern：系統會重試失敗的操作（例如發出網路請求）一定的次數，最後才放棄，希望問題（例如暫時性的網路異常）能獲得解決，操作也能成功。

用白話來說

> Retry pattern 會透明地重試透過網路失敗的操作。

[Microsoft 文件](https://docs.microsoft.com/en-us/azure/architecture/patterns/retry) 說

> 讓應用程式在嘗試連接服務或網路資源時，能透過透明地重試失敗的操作，處理暫時性故障。這能提升應用程式的穩定性。

流程圖

![Retry flowchart](./etc/retry-flowchart.png)

## Java Retry Pattern 的程式範例

Retry 設計模式是一種韌性模式，讓應用程式能透明地多次嘗試執行操作，期望最終能成功。當應用程式要連接網路服務或遠端資源時，這個模式特別有用，因為這類情境常會出現暫時性故障。

首先，我們有一個 `BusinessOperation` 介面，代表一項可以執行、且可能拋出 `BusinessException` 的操作。

```java
public interface BusinessOperation<T> {
  T perform() throws BusinessException;
}
```

接著，我們有一個實作此介面的 `FindCustomer` 類別。這個類別模擬一個不穩定的服務，會間歇性地拋出 `BusinessException` 而失敗，最後才回傳客戶的 ID。

```java
public final class FindCustomer implements BusinessOperation<String> {
  @Override
  public String perform() throws BusinessException {
    // ...
  }
}
```

`Retry` 類別是實作 Retry pattern 的地方。它接受一個 `BusinessOperation` 和嘗試次數，並會持續嘗試執行該操作，直到成功或達到最大嘗試次數為止。

```java
public final class Retry<T> implements BusinessOperation<T> {
    
    private final BusinessOperation<T> op;
    private final int maxAttempts;
    private final long delay;
    private final AtomicInteger attempts;
    private final Predicate<Exception> test;
    private final List<Exception> errors;

    @SafeVarargs
    public Retry(
            BusinessOperation<T> op,
            int maxAttempts,
            long delay,
            Predicate<Exception>... ignoreTests
    ) {
        this.op = op;
        this.maxAttempts = maxAttempts;
        this.delay = delay;
        this.attempts = new AtomicInteger();
        this.test = Arrays.stream(ignoreTests).reduce(Predicate::or).orElse(e -> false);
        this.errors = new ArrayList<>();
    }

    public List<Exception> errors() {
        return Collections.unmodifiableList(this.errors);
    }

    public int attempts() {
        return this.attempts.intValue();
    }

    @Override
    public T perform() throws BusinessException {
        do {
            try {
                return this.op.perform();
            } catch (BusinessException e) {
                this.errors.add(e);

                if (this.attempts.incrementAndGet() >= this.maxAttempts || !this.test.test(e)) {
                    throw e;
                }

                try {
                    Thread.sleep(this.delay);
                } catch (InterruptedException f) {
                    //ignore
                }
            }
        } while (true);
    }
}
```

在這個類別中，`perform` 方法會嘗試執行操作。如果操作拋出例外，它會檢查該例外是否可復原，以及是否尚未達到最大嘗試次數。如果兩個條件都成立，它會等待指定的延遲時間，然後再試一次。如果例外不可復原，或已達到最大嘗試次數，它就會重新拋出該例外。

最後，以下是驅動 retry pattern 範例的 `App` 類別。

```java
public final class App {
    
  private static final Logger LOG = LoggerFactory.getLogger(App.class);
  public static final String NOT_FOUND = "not found";
  private static BusinessOperation<String> op;

  public static void main(String[] args) throws Exception {
    noErrors();
    errorNoRetry();
    errorWithRetry();
    errorWithRetryExponentialBackoff();
  }

  private static void noErrors() throws Exception {
    op = new FindCustomer("123");
    op.perform();
    LOG.info("Sometimes the operation executes with no errors.");
  }

  private static void errorNoRetry() throws Exception {
    op = new FindCustomer("123", new CustomerNotFoundException(NOT_FOUND));
    try {
      op.perform();
    } catch (CustomerNotFoundException e) {
      LOG.info("Yet the operation will throw an error every once in a while.");
    }
  }

  private static void errorWithRetry() throws Exception {
    final var retry = new Retry<>(
        new FindCustomer("123", new CustomerNotFoundException(NOT_FOUND)),
        3,  //3 attempts
        100, //100 ms delay between attempts
        e -> CustomerNotFoundException.class.isAssignableFrom(e.getClass())
    );
    op = retry;
    final var customerId = op.perform();
    LOG.info(String.format(
        "However, retrying the operation while ignoring a recoverable error will eventually yield "
            + "the result %s after a number of attempts %s", customerId, retry.attempts()
    ));
  }

  private static void errorWithRetryExponentialBackoff() throws Exception {
    final var retry = new RetryExponentialBackoff<>(
        new FindCustomer("123", new CustomerNotFoundException(NOT_FOUND)),
        6,  //6 attempts
        30000, //30 s max delay between attempts
        e -> CustomerNotFoundException.class.isAssignableFrom(e.getClass())
    );
    op = retry;
    final var customerId = op.perform();
    LOG.info(String.format(
        "However, retrying the operation while ignoring a recoverable error will eventually yield "
            + "the result %s after a number of attempts %s", customerId, retry.attempts()
    ));
  }
}
```

執行這段程式會產生以下主控台輸出。

```
10:12:19.573 [main] INFO com.iluwatar.retry.App -- Sometimes the operation executes with no errors.
10:12:19.575 [main] INFO com.iluwatar.retry.App -- Yet the operation will throw an error every once in a while.
10:12:19.682 [main] INFO com.iluwatar.retry.App -- However, retrying the operation while ignoring a recoverable error will eventually yield the result 123 after a number of attempts 1
10:12:22.297 [main] INFO com.iluwatar.retry.App -- However, retrying the operation while ignoring a recoverable error will eventually yield the result 123 after a number of attempts 1
```

如此一來，Retry pattern 讓應用程式能優雅地處理暫時性故障，提升其韌性與可靠性。

## 何時在 Java 中使用 Retry Pattern

套用 Retry pattern 在以下情況特別有效

* 當操作可能暫時性失敗時，例如網路呼叫、資料庫連線，或與外部服務整合。
* 在暫時性故障發生機率很高、但重試成本很低的情境中。

## Retry Pattern 在 Java 中的真實世界應用

* 在網路通訊函式庫中處理暫時性故障。
* 資料庫連線函式庫，用來管理暫時性的中斷或逾時。
* 與可能暫時無法使用的第三方服務互動的 API。

## Retry Pattern 的優點與取捨

優點：

* 提升應用程式的穩健性與容錯能力。
* 能大幅降低暫時性故障的影響。

取捨：

* 重試可能會帶來延遲。
* 若管理不當，可能導致資源耗盡。
* 需要仔細設定重試參數，以免讓問題惡化。

## 相關的 Java 設計模式

* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)：用於在達到故障門檻後停止對外部服務的請求流，防止系統過載。

## 參考資料與致謝

* [Cloud Design Patterns: Prescriptive Architecture Guidance for Cloud Applications](https://amzn.to/4dLvowg)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Java Concurrency in Practice](https://amzn.to/4aRMruW)
* [Release It!: Design and Deploy Production-Ready Software](https://amzn.to/3UPwmPh)
* [Retry pattern (Microsoft)](https://docs.microsoft.com/en-us/azure/architecture/patterns/retry)
