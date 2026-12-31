---
title: "Java 中的 Partial Response 模式：優化資料傳遞，打造高效 Web 服務"
shortTitle: Partial Response
description: "探索 API 的 Partial Response 設計模式，一種讓用戶端在資料一可用時就開始處理、藉此提升效能的策略。了解它如何改善擴展性並降低伺服器負載。"
category: Behavioral
language: zh-TW
tag:
  - API design
  - Asynchronous
  - Client-server
  - Decoupling
  - Performance
  - Scalability
  - Web development
---

## 別名

* Incremental Response
* Partial Result

## Partial Response 設計模式的意圖

讓應用程式能回傳部分回應給用戶端，改善感知效能，並讓用戶端在完整回應可用之前，就開始處理部分資料。

## Partial Response 模式的詳細說明與真實世界範例

真實世界範例

> 想像一家餐廳，顧客點了一套多道菜的餐點。餐廳不等待所有菜都準備好才上菜，而是每道菜一做好就端上桌。這讓顧客不必延遲就能開始享用餐點，改善用餐體驗，也讓廚房能逐道準備與上菜，優化工作流程。同樣地，在軟體中，Partial Response 設計模式在資料一可用時就傳送部分資料，讓用戶端能立即開始處理，改善整體效能與回應速度。

用白話來說

> Partial Response 設計模式讓系統在資料一可用時就把部分資料傳給用戶端，讓用戶端在收到完整回應之前，就能開始處理資料。

序列圖

![Partial Response 序列圖](./etc/partial-response-sequence-diagram.png)

## Java 中 Partial Response 模式的程式範例

Partial Response 設計模式讓用戶端指定它需要資源的哪些欄位。此模式有助於減少透過網路傳輸的資料量，並讓用戶端更早開始處理資料。

程式範例展示一個簡單的影片串流應用程式。

`Video` 類別代表一個具有多個欄位的影片物件。

```java
public class Video {
    private String id;
    private String title;
    private String description;
    private String url;

    // Getters and setters...
}
```

`FieldJsonMapper` 工具類別把影片物件轉換成 JSON，只包含所要求的欄位。`mapFields` 方法接收一個 `Video` 物件與一組欄位名稱。它建立一個只包含指定欄位的 JSON 物件。這裡使用 Jackson 函式庫的 `ObjectMapper` 來建立 JSON 物件。

```java
public class FieldJsonMapper {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static ObjectNode mapFields(Video video, Set<String> fields) {
        ObjectNode node = mapper.createObjectNode();

        if (fields.contains("id")) {
            node.put("id", video.getId());
        }
        if (fields.contains("title")) {
            node.put("title", video.getTitle());
        }
        if (fields.contains("description")) {
            node.put("description", video.getDescription());
        }
        if (fields.contains("url")) {
            node.put("url", video.getUrl());
        }

        return node;
    }
}
```

`VideoResource` 類別處理 HTTP 請求，只回傳所要求的影片資料欄位。

- `VideoResource` 類別是一個處理 HTTP GET 請求的 RESTful 資源。
- `getVideo` 方法依 ID 取得 `Video`，並處理 `fields` 查詢參數。
- 它把 `fields` 參數拆成一組欄位名稱，使用 `FieldJsonMapper` 只把這些欄位包含在回應中，並回傳部分 JSON 回應。

```java
@Path("/videos")
public class VideoResource {
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVideo(@PathParam("id") String id, @QueryParam("fields") String fieldsParam) {
        Video video = findVideoById(id); // Assume this method fetches the video by ID

        Set<String> fields = new HashSet<>(Arrays.asList(fieldsParam.split(",")));
        ObjectNode responseNode = FieldJsonMapper.mapFields(video, fields);

        return Response.ok(responseNode.toString()).build();
    }

    private Video findVideoById(String id) {
        // Dummy data for demonstration purposes
        Video video = new Video();
        video.setId(id);
        video.setTitle("Sample Video");
        video.setDescription("This is a sample video.");
        video.setUrl("http://example.com/sample-video");

        return video;
    }
}
```

`App` 類別初始化 Web 伺服器，並註冊 `VideoResource`。

- `App` 類別使用 Jersey 設定伺服器。
- 它註冊 `VideoResource` 類別，該類別將處理傳入的 HTTP 請求。
- 伺服器監聽 `http://localhost:8080/`。

```java
public class App {
    public static void main(String[] args) {
        ResourceConfig config = new ResourceConfig();
        config.register(VideoResource.class);
        SimpleContainerFactory.create("http://localhost:8080/", config);
    }
}
```

總結來說，在此範例中：

- `Video` 類別定義影片資料結構。
- `FieldJsonMapper` 類別協助建立只包含所要求欄位的 JSON 回應。
- `VideoResource` 類別處理用戶端請求，取得必要的影片資料，並依指定欄位回傳部分回應。
- `App` 類別設定並啟動 Web 伺服器。

透過實作 Partial Response 設計模式，用戶端可以只要求必要的資料，藉此提升效能並減少頻寬用量。

## 何時使用 Partial Response 模式

在以下情況使用 Partial Response 模式

* 處理大型資料集，或需要改善載入時間與效能的 API 時，使用 Partial Response 模式。
* 當用戶端在資料抵達時就開始處理、而不等待完整回應會比較有利時。
* 在不同用戶端可能需要不同資料子集的 API 中，讓它們指定自己需要的資料。

## Partial Response 模式在 Java 中的真實世界應用

此模式廣泛應用於

* 讓用戶端使用查詢參數指定想要欄位的 RESTful API。
* 串流大型資料集時，可立即傳送資料的初始部分（例如影片串流）。
* GraphQL 查詢，用戶端可以只要求回傳特定欄位。

## Partial Response 模式的優點與取捨

優點：

* 效能改善：讓用戶端在資料一開始抵達時就開始處理，減少等待時間。
* 資源優化：只傳送所需的資料，降低伺服器負載與頻寬用量。
* 擴展性：更有效率地處理大型資料集並降低逾時可能性，藉此提升系統擴展性。

取捨：

* 複雜度：增加用戶端與伺服器實作的複雜度，以正確處理部分回應。
* 錯誤處理：若只有部分資料正確收到，可能使錯誤處理與復原變得複雜。
* 狀態管理：需要謹慎管理狀態，特別是當部分回應要逐步處理時。

## 相關 Java 設計模式

* Asynchronous Messaging：常與非同步訊息模式一起使用，在不阻塞用戶端的情況下處理部分回應。
* [Caching](https://java-design-patterns.com/patterns/caching/)：可與快取模式結合，儲存部分回應並避免重複的資料傳輸。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：Proxy 可以攔截請求並管理部分回應，在用戶端與伺服器之間提供緩衝。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Designing Data-Intensive Applications: The Big Ideas Behind Reliable, Scalable, and Maintainable Systems](https://amzn.to/4dKEwBa)
* [RESTful Web APIs: Services for a Changing World](https://amzn.to/3wG4fu3)
