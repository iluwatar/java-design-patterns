---
title: "Java 中的 Monostate 模式：以類別層級狀態達成 Singleton 行為"
shortTitle: Monostate
description: "了解 Monostate 設計模式在 Java 中如何運作。探索它的優點、實作細節與使用情境。非常適合確保多個類別實例之間共享狀態。"
category: Creational
language: zh-TW
tag:
  - Encapsulation
  - Instantiation
  - Object composition
  - Persistence
  - Polymorphism
---

## 別名

* Borg

## Monostate 設計模式的意圖

Monostate 模式是物件導向設計中達成類似 Singleton 行為的另一種做法，能確保 Java 應用程式中的共享狀態。它強制一種獨特的行為：一個類別的所有實例都共享同一份狀態。與 Singleton 模式將類別限制為單一實例不同，Monostate 允許多個實例存在，但確保它們全都擁有共享的狀態。

## Monostate 模式的詳細說明與真實世界範例

真實世界範例

> 想像一座圖書館，裡面有多個櫃檯，讀者可以在這些櫃檯存取圖書館的目錄。雖然每個櫃檯看起來各自獨立，但對目錄所做的任何變更（例如新增或移除一本書）都會立即反映在所有櫃檯上。這樣的安排確保無論讀者使用哪個櫃檯，看到的都是完全相同、最新的目錄，就像 Monostate 模式在 Java 中於所有實例之間維護共享狀態一樣。這與 Monostate 模式類似：一個類別的多個實例共享同一份狀態，確保所有實例之間的資料一致。

用白話來說

> Monostate 讓一個類別的多個實例透過一個共同的共享結構來管理狀態，從而共享同一份狀態。這確保了所有實例之間的狀態一致，同時維持它們是獨立物件的表象。

wiki.c2.com 的說法

> Monostate 是一種「概念上的 singleton」——monostate 的所有資料成員都是 static，因此 monostate 的所有實例都使用同一份（static）資料。使用 monostate 的應用程式可以建立任意數量的實例，因為每個實例都使用同一份資料。

流程圖

![Monostate 流程圖](./etc/monostate-flowchart.png)

## Java 中 Monostate 模式的程式範例

Java 中的 Monostate 模式確保一個類別的所有實例共享同一份狀態，是維持資料一致性的絕佳 Singleton 替代方案。這是透過在類別中使用 static 欄位來達成的。對這些欄位所做的任何變更都會反映在該類別的所有實例上。當你想避免全域變數、卻仍需要在多個實例之間共享狀態時，這個模式就很有用。

讓我們來看看 `monostate` 模組中的 `LoadBalancer` 類別：

```java
public class LoadBalancer {
    private static List<Server> servers = new ArrayList<>();
    private static int nextServerIndex = 0;

    public LoadBalancer() {
        // Initialize servers
        servers.add(new Server("192.168.0.1", 8080, 1));
        servers.add(new Server("192.168.0.2", 8080, 2));
        servers.add(new Server("192.168.0.3", 8080, 3));
    }

    public void serverRequest(Request request) {
        Server server = servers.get(nextServerIndex);
        server.serve(request);
        nextServerIndex = (nextServerIndex + 1) % servers.size();
    }
}
```

在這個類別中，`servers` 與 `nextServerIndex` 是 static 欄位。這表示它們在 `LoadBalancer` 的所有實例之間共享。`serverRequest` 方法用來服務一個請求，然後將 `nextServerIndex` 更新為清單中的下一台伺服器。

現在，讓我們看看它在實務上如何運作：

```java
public class App {
    public static void main(String[] args) {
        LoadBalancer loadBalancer1 = new LoadBalancer();
        LoadBalancer loadBalancer2 = new LoadBalancer();

        // Both instances share the same state
        loadBalancer1.serverRequest(new Request("Hello"));  // Server 1 serves the request
        loadBalancer2.serverRequest(new Request("Hello World"));  // Server 2 serves the request
    }
}
```

在這個範例中，我們建立了兩個 `LoadBalancer` 實例：`loadBalancer1` 與 `loadBalancer2`。它們共享同一份狀態。當我們透過 `loadBalancer1` 發出請求時，請求由第一台伺服器服務。當我們透過 `loadBalancer2` 發出請求時，請求由第二台伺服器服務，而不是第一台，因為 `nextServerIndex` 已被 `loadBalancer1` 更新。這展示了 Monostate 模式的實際運作。

## 何時在 Java 中使用 Monostate 模式

在以下情況於 Java 設計模式中使用 Monostate 模式：

1. **實例之間共享狀態：** 一個類別的所有實例必須共享同一份狀態。某個實例中的變更應反映在所有實例上。與傳統的 Singleton 模式相比，Monostate 提供了更大的彈性。

2. **透明的使用方式：** 與使用上可能較不透明的 Singleton 不同，Monostate 提供了一種更透明的實例間狀態共享方式。用戶端與 Monostate 類別的實例互動時，就像與一般實例互動一樣，不會察覺背後的共享狀態。

3. **子類別的彈性：** 在透過子類別擴充行為方面，Monostate 相較於 Singleton 具有優勢。Monostate 類別的子類別可以引入額外行為或修改既有行為，同時仍與基礎類別的實例共享同一份狀態。這讓應用程式的不同部分能擁有動態且多樣的行為，同時維持共享狀態。

4. **避免全域變數：** 當你想避免全域變數、卻仍需要在多個實例之間共享狀態時，這個模式就適用。

5. **與既有系統整合：** Monostate 更容易整合進那些預期與實例而非單一全域實例互動的既有系統。當重構程式碼以使用共享狀態時，這能帶來更平順的過渡。

6. **一致的設定或狀態管理：** 在需要在應用程式不同部分之間維持一致的設定管理或狀態管理的情境中，Monostate 提供了一種確保系統各部分保持同步的模式。

## Java 中 Monostate 模式的真實世界應用

* 需要被應用程式各個部分共享與存取的設定。
* 狀態需要在不同消費者之間保持一致的資源池。

## Monostate 模式的優點與取捨

優點：

* 提供共享狀態，同時不限制建立多個實例。
* 確保實例之間資料的一致性。

取捨：

* 可能因共享狀態而導致隱藏的相依性，使系統更難理解與除錯。
* 降低了讓實例擁有各自獨立狀態的彈性。

## 相關的 Java 設計模式

* [Singleton](https://java-design-patterns.com/patterns/singleton/)：Singleton 與 Monostate 模式都確保單一共享狀態，但 Java 中的 Monostate 模式允許多個實例擁有同一份狀態，使其成為一種獨特的物件導向設計做法。
* [Flyweight](https://java-design-patterns.com/patterns/flyweight/)：Flyweight 共享狀態以減少記憶體用量，類似於 Monostate 在實例之間共享狀態。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
