---
title: "Java 中的 Thread-Specific Storage 模式：隔離的執行緒本機資料管理"
shortTitle: Thread-Specific Storage
description: "透過實用範例、類別圖與實作細節，學習 Java 中的 Thread-Specific Storage 模式。了解如何
有效率地管理執行緒本機資料，提升並行性並
避免同步問題。"
category: Concurrency
language: zh-TW
tag:

- Concurrency   
- Multithreading
- Thread Safety
- Data Isolation
- Memory Management

---

## Thread-Specific Storage 設計模式的意圖

Thread-Specific Storage 模式確保每個執行緒都有自己隔離的共享資料實例，
透過消除同步的需要來防止並行問題。它使用
ThreadLocal 變數來儲存每個執行緒專屬的資料，以達成此目的。

## Thread-Specific Storage 模式的詳細說明與真實世界範例

### 真實世界範例

> 想像一個客服中心，
> 每位客服人員都有自己的筆記本，用來記錄他們目前正在協助的客戶資訊。
> 即使多位客服人員同時協助客戶，每位客服人員的筆記也與其他人的完全分開。
> 當一位客服人員完成一位客戶的服務並轉到下一位時，他們會使用一本全新的筆記本。
> 這種方法消除了客服人員協調筆記的需要，因為每位客服人員的筆記
> 對其目前的客戶互動而言是私密的。

### 簡單來說

> Thread-Specific Storage 為每個執行緒提供自己私有的資料副本，隔離執行緒
> 互動並避免同步機制的需要。

### 維基百科說

> 執行緒本機儲存（TLS）是一種電腦程式設計方法，使用執行緒本機的
> 靜態或全域記憶體。TLS 是當多個執行緒需要存取相同資料時，避免競爭條件的
> 常見技術。每個執行緒都有自己的一份資料副本，因此
> 不需要同步。

### 類別圖

![Thread-Specific Storage 類別圖](./etc/ThreadSpecificStorageUML.png)

## Java 中 Thread-Specific Storage 模式的程式範例

想像一個 Web 應用程式，需要在請求處理的不同階段追蹤目前使用者的上下文。

每個請求由獨立的執行緒處理，我們需要在沒有
同步額外負擔的情況下維護使用者專屬資訊。

Thread-Specific Storage 模式透過為每個執行緒提供自己的一份
使用者上下文資料副本，有效率地處理這件事。

```java
@Slf4j
public class APP {
  public static void main(String[] args) {
    // Simulate concurrent requests from multiple users
    for (int i = 1; i <= 5; i++) {
      // Simulate tokens for different users
      String token = "token::" + (i % 3 + 1); // 3 distinct users

      new Thread(() -> {
        // Simulate request processing flow
        RequestHandler handler = new RequestHandler(token);
        handler.process();
      }).start();

      // Slightly stagger request times
      try {
        Thread.sleep(50);
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
    }
  }
}
```

以下是請求處理器如何處理每個請求：

```java
@Slf4j
public class RequestHandler {
  private final String token;

  public RequestHandler(String token) {
    this.token = token;
  }

  public void process() {
    LOGGER.info("Start handling request with token: {}", token);

    try {
      // Step 1: Parse token to get userId
      Long userId = parseToken(token);

      // Step 2: Save userId in ThreadLocal storage
      UserContextProxy.set(new UserContext(userId));

      // Simulate delay between stages of request handling
      Thread.sleep(200);

      // Step 3: Retrieve userId later in the request flow
      Long retrievedId = UserContextProxy.get().getUserId();
      Random random = new Random();
      String accountInfo = retrievedId + "'s account: " + random.nextInt(400);
      LOGGER.info(accountInfo);

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } finally {
      // Step 4: Clear ThreadLocal to avoid potential memory leaks
      UserContextProxy.clear();
    }
  }
  
  // ... parseToken method implementation
}
```

UserContextProxy 作為 ThreadLocal 儲存的執行緒安全存取器：

```java
public class UserContextProxy {
  // Underlying TSObjectCollection (ThreadLocalMap) managed by JVM.
  // This ThreadLocal acts as the Key for the map.
  private static final ThreadLocal<UserContext> userContextHolder = new ThreadLocal<>();

  /**
   * Private constructor to prevent instantiation of this utility class.
   */
  private UserContextProxy() {}

  /** Set UserContext for the current thread */
  public static void set(UserContext context) {
    userContextHolder.set(context);
  }

  /** Get UserContext for the current thread */
  public static UserContext get() {
    return userContextHolder.get();
  }

  /** Clear UserContext to prevent potential memory leaks */
  public static void clear() {
    userContextHolder.remove();
  }
}
```

以下是範例主控台輸出：

```
Start handling request with token: token::1
Start handling request with token: token::2
Start handling request with token: token::3
Start handling request with token: token::1
1's account: 234
Start handling request with token: token::2
2's account: 157
3's account: 89
1's account: 342
2's account: 76
```

**注意：**由於此範例展示並行的執行緒執行，**實際輸出可能因執行而異**。執行順序與時機可能因執行緒排程、系統負載以及其他影響並行處理的因素而有所不同。然而，每個執行緒都會正確維護自己的使用者上下文，不受其他執行緒干擾。

## 何時在 Java 中使用 Thread-Specific Storage 模式

* 當你需要在沒有同步額外負擔的情況下維護每個執行緒的狀態時
* 對於在多個階段處理請求並需要在這些階段之間共享資料的應用程式
* 為了在使用 SimpleDateFormat 等非執行緒安全物件時避免並行問題
* 當實作需要在整個請求處理過程中都能存取的日誌或安全上下文時
* 為了在沒有資料損壞風險的情況下維護執行緒專屬的快取或計數器

## Thread-Specific Storage 模式 Java 教學

* [Thread-Specific Storage 模式教學（Baeldung）](https://www.baeldung.com/java-threadlocal)

## Thread-Specific Storage 模式在 Java 中的真實世界應用

* Servlet 容器使用 ThreadLocal 來維護目前的請求與回應物件
* Spring Framework 使用 ThreadLocal 來管理交易上下文與安全上下文
* 日誌框架使用 ThreadLocal 將日誌訊息與目前執行緒的上下文建立關聯
* 資料庫連線管理，其中每個執行緒需要自己的連線，或每個執行緒維護一個連線池
* Web 應用程式中的使用者工作階段管理，其中工作階段資料會跨多個層級存取

## Thread-Specific Storage 模式的優點與取捨

### 優點

* 消除同步機制的需要，提升效能
* 提供執行緒之間資料的完整隔離，防止並行問題
* 透過消除經由方法參數傳遞上下文物件的需要來簡化程式碼
* 讓非執行緒安全的類別能在多執行緒環境中安全使用
* 透過重複使用執行緒本機實例來減少物件建立的額外負擔

### 取捨

* 可能導致記憶體消耗增加，因為每個執行緒都維護自己的一份資料副本
* 需要謹慎清理以防止記憶體洩漏，尤其是在長時間執行的應用程式中
* 可能使除錯變得複雜，因為資料在執行緒之間不可見
* 在使用執行緒池且執行緒會被重複使用的環境中可能造成問題（先前任務的資料可能持續存在）

## 相關 Java 設計模式

* [Context Object Pattern](https://java-design-patterns.com/patterns/context-object/)：將
  請求專屬資訊封裝成上下文物件，可在元件之間傳遞。
* [Thread Pool Pattern](https://java-design-patterns.com/patterns/thread-pool-executor/)：
  維護一個工作執行緒池來並行執行任務，優化資源使用。
* [Singleton Pattern](https://java-design-patterns.com/patterns/singleton/)：確保類別只有
  一個實例並提供對它的全域存取，類似於 ThreadLocal 提供每個執行緒存取的方式。

## 參考資料與致謝

* [Pattern-Oriented Software Architecture, Volume 2: Patterns for Concurrent and Networked Objects](https://www.amazon.com/Pattern-Oriented-Software-Architecture-Concurrent-Networked/dp/0471606952)
* [ThreadLocal 的 Java 文件](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/lang/ThreadLocal.html)
* [Java Concurrency in Practice](https://jcip.net/)，作者 Brian Goetz
