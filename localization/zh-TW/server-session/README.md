---
title: "Java 中的 Server Session 模式：以更高的安全性管理使用者 session"
shortTitle: Server Session
description: "探索 Java 應用程式的 Server Session 模式。透過詳細範例與用途，學習此設計模式如何安全地管理使用者 session，並在多次用戶端請求之間維持狀態。"
category: Resource management
language: zh-TW
tag:
  - Client-server
  - Cookies
  - Session management 
  - State tracking
  - Web development
---

## 別名

* Server-Side Session Management（伺服器端 session 管理）

## Server Session 設計模式的意圖

運用 Java 的 Server Session 模式，在伺服器端有效管理使用者 session 資料，讓多次用戶端互動之間維持一致的狀態，同時提升安全性與使用者體驗。

## Server Session 模式的詳細說明與真實世界範例

真實世界範例

> 想像一間飯店，每位房客在入住時都會拿到一張專屬的房間房卡。就像飯店房卡儲存房客的個人偏好（例如偏好的室溫、叫早時間與迷你吧選擇）一樣，Java 的 Server Session 模式會把使用者偏好安全地儲存在伺服器端，確保個人化且安全的使用者體驗。每當房客使用飯店服務時，例如訂房間餐飲或使用健身房，系統就會利用房卡上的資訊擷取他們的偏好。飯店的中央伺服器維護這些偏好，確保房客入住期間獲得一致且個人化的服務。同樣地，Server Session 設計模式在伺服器上管理使用者資料，讓使用者在網頁應用程式的多次互動之間享有流暢的體驗。

白話說明

> Server Session 設計模式在伺服器上管理並儲存使用者 session 資料，以在網頁應用程式的多次用戶端請求之間維持狀態。

維基百科說

> session token 是由伺服器產生並傳送給用戶端的專屬識別碼，用來識別目前的互動 session。用戶端通常會把 token 儲存並以 HTTP cookie 形式傳送，和／或把它作為 GET 或 POST 查詢的參數傳送。使用 session token 的原因是用戶端只需要處理識別碼——所有 session 資料都儲存在伺服器上（通常在資料庫中，用戶端無法直接存取），並與該識別碼連結。

循序圖

![Server Session 循序圖](./etc/server-session-sequence-diagram.png)

## Java 中 Server Session 模式的程式範例

Server Session 設計模式是一種行為設計模式，把儲存 session 資料的責任交給伺服器端。此模式特別適用於 HTTP 等無狀態協定，因為在這類協定中，所有請求都是彼此獨立、與先前請求無關的事件。

在此模式中，當使用者登入時，會建立一個 session 識別碼，並儲存在清單中供後續請求使用。當使用者登出時，session 識別碼會連同相應的使用者 session 資料一起從清單中刪除。

讓我們來看 Server Session 設計模式的程式範例。

`main` 應用程式會啟動一台伺服器，並指派處理器來管理登入與登出請求。它也會啟動一個背景任務，檢查已過期的 session。

```java
public class App {

  private static Map<String, Integer> sessions = new HashMap<>();
  private static Map<String, Instant> sessionCreationTimes = new HashMap<>();
  private static final long SESSION_EXPIRATION_TIME = 10000;

  public static void main(String[] args) throws IOException {
    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

    server.createContext("/login", new LoginHandler(sessions, sessionCreationTimes));
    server.createContext("/logout", new LogoutHandler(sessions, sessionCreationTimes));

    server.start();

    sessionExpirationTask();
  }

  private static void sessionExpirationTask() {
    new Thread(() -> {
      while (true) {
        try {
          Thread.sleep(SESSION_EXPIRATION_TIME);
          Instant currentTime = Instant.now();
          synchronized (sessions) {
            synchronized (sessionCreationTimes) {
              Iterator<Map.Entry<String, Instant>> iterator =
                  sessionCreationTimes.entrySet().iterator();
              while (iterator.hasNext()) {
                Map.Entry<String, Instant> entry = iterator.next();
                if (entry.getValue().plusMillis(SESSION_EXPIRATION_TIME).isBefore(currentTime)) {
                  sessions.remove(entry.getKey());
                  iterator.remove();
                }
              }
            }
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    }).start();
  }
}
```

`LoginHandler` 負責處理登入請求。當使用者登入時，會建立一個 session 識別碼，並儲存在清單中供後續請求使用。

```java
public class LoginHandler {

  private Map<String, Integer> sessions;
  private Map<String, Instant> sessionCreationTimes;

  public LoginHandler(Map<String, Integer> sessions, Map<String, Instant> sessionCreationTimes) {
    this.sessions = sessions;
    this.sessionCreationTimes = sessionCreationTimes;
  }

  public void handle(HttpExchange exchange) {
    // Implementation of the handle method
  }
}
```

`LogoutHandler` 負責處理登出請求。當使用者登出時，session 識別碼會連同相應的使用者 session 資料一起從清單中刪除。

```java
public class LogoutHandler {

  private Map<String, Integer> sessions;
  private Map<String, Instant> sessionCreationTimes;

  public LogoutHandler(Map<String, Integer> sessions, Map<String, Instant> sessionCreationTimes) {
    this.sessions = sessions;
    this.sessionCreationTimes = sessionCreationTimes;
  }

  public void handle(HttpExchange exchange) {
    // Implementation of the handle method
  }
}
```

啟動 `App` 類別 `main` 方法的主控台輸出：

```
12:09:50.998 [Thread-1] INFO com.iluwatar.sessionserver.App -- Session expiration checker started...
12:09:50.998 [main] INFO com.iluwatar.sessionserver.App -- Server started. Listening on port 8080...
```

這是 Server Session 設計模式的基本範例。`LoginHandler` 與 `LogoutHandler` 類別中 `handle` 方法的實際實作，會取決於你的應用程式的具體需求。

## 何時在 Java 中使用 Server Session 模式

* 建構需要在多次請求之間維持使用者狀態資訊的網頁應用程式時使用。
* 適合需要追蹤使用者互動、偏好或驗證狀態的應用程式。
* 非常適合用戶端儲存不安全或不足的情境。

## Server Session 模式在 Java 中的真實世界應用

* 使用 HttpSession 進行 session 管理的 Java EE 應用程式。
* Spring Framework 的 `@SessionAttributes`，用來處理使用者 session 資料。
* Apache Tomcat 的 session 管理機制。

## Server Session 模式的優點與取捨

優點：

* 把狀態管理卸載到伺服器，簡化用戶端邏輯。
* 把敏感資訊儲存在伺服器端，提升安全性。
* 支援多步驟表單或購物車等複雜的狀態管理情境。

取捨：

* 儲存 session 資料會增加伺服器記憶體用量。
* 需要 session 管理邏輯來處理 session 逾時與資料持久化。
* 在高使用者並行量下可能出現擴展性問題。

## 相關的 Java 設計模式

* [State](https://java-design-patterns.com/patterns/state/)：管理特定狀態的行為，可在 session 管理中用來處理不同的使用者狀態。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：可用來為 session 資料存取加上一層控制。
* [Singleton](https://java-design-patterns.com/patterns/singleton/)：常用來建立 session 管理器的單一實例。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
