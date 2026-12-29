---
title: "Java 中的 Dynamic Proxy 模式：促進無縫的物件攔截"
shortTitle: Dynamic Proxy
description: "探索 Java 中的 Dynamic Proxy 模式，一種彈性的執行期機制，用於建立能增強功能並控制物件存取的 proxy。透過真實世界範例與詳細說明來學習。"
category: Structural
language: zh-TW
tag:
  - Decoupling
  - Dynamic typing
  - Enhancement
  - Extensibility
  - Proxy
  - Runtime
---

## 又稱為

* Runtime Proxy（執行期 Proxy）

## Dynamic Proxy 設計模式的意圖

提供一種彈性的 proxy 機制，能在執行期為各種介面動態建立 proxy，讓物件的存取能受到控制，或增強其功能。

## Dynamic Proxy 模式的詳細說明與真實世界範例

真實世界範例

> Mockito 是熱門的 Java mocking framework，它運用 dynamic proxy 來建立供測試用的 mock 物件。Mock 物件模仿真實物件的行為，讓開發者能隔離元件並在單元測試中驗證互動。想像一個情境：某個 service 類別依賴外部元件，例如資料庫存取物件（DAO）。在測試中不與真實的 DAO 互動，而是由 Mockito 動態產生一個 proxy，攔截方法呼叫並回傳預先定義的值。這讓單元測試能聚焦進行，不需要真實的資料庫連線。

用白話來說

> Java 中的 Dynamic Proxy 模式是 proxy 的一種專門形式，作為攔截與操控方法呼叫的彈性且動態的方法。運用 dynamic proxy，開發者能在不修改原始類別程式碼的情況下實作額外功能。這在需要增強既有功能的情境中特別有用。

Wikipedia 說

> dynamic proxy 類別是一個實作了執行期指定之介面清單的類別，使得透過其中一個介面對該類別實例所做的方法呼叫，會被編碼並經由統一介面分派給另一個物件。因此，dynamic proxy 類別可用來為一組介面建立型別安全的 proxy 物件，而不需要預先產生 proxy 類別，例如使用編譯期工具。對 dynamic proxy 類別實例的方法呼叫會分派到該實例 invocation handler 中的單一方法，並以識別被呼叫方法的 _java.lang.reflect.Method_ 物件，以及包含引數的 _Object_ 型別陣列來編碼。

循序圖

![Dynamic Proxy 循序圖](./etc/dynamic-proxy-sequence-diagram.png)

## Java Dynamic Proxy 模式的程式範例

這個範例示範在 Java 中使用 Dynamic Proxy 模式，透過介面存取公開的假 API [JSONPlaceholder](https://jsonplaceholder.typicode.com) 上的 `Album` 資源。

在這個示範中，Dynamic Proxy 模式運用 Java Reflection，幫助我們透過介面執行商業邏輯，而不必明確實作該介面。

`App` 類別為 `AlbumService` 介面設定 dynamic proxy，並示範如何使用該 proxy 進行 API 呼叫。

```java
@Slf4j
public class App {

    static final String REST_API_URL = "https://jsonplaceholder.typicode.com";
    private AlbumService albumServiceProxy;

    public static void main(String[] args) {
        App app = new App();
        app.createDynamicProxy();
        app.callMethods();
    }

    public void createDynamicProxy() {
        AlbumInvocationHandler handler = new AlbumInvocationHandler(REST_API_URL, HttpClient.newHttpClient());
        albumServiceProxy = (AlbumService) Proxy.newProxyInstance(
                App.class.getClassLoader(), new Class<?>[]{AlbumService.class}, handler);
    }

    public void callMethods() {
        var albums = albumServiceProxy.readAlbums();
        albums.forEach(album -> LOGGER.info("{}", album));

        var album = albumServiceProxy.readAlbum(17);
        LOGGER.info("{}", album);

        var newAlbum = albumServiceProxy.createAlbum(Album.builder().title("Big World").userId(3).build());
        LOGGER.info("{}", newAlbum);

        var editAlbum = albumServiceProxy.updateAlbum(17, Album.builder().title("Green Valley").userId(3).build());
        LOGGER.info("{}", editAlbum);

        var removedAlbum = albumServiceProxy.deleteAlbum(17);
        LOGGER.info("{}", removedAlbum);
    }
}
```

* `createDynamicProxy` 方法使用 `Proxy.newProxyInstance` 為 `AlbumService` 介面建立新的 dynamic proxy。
* `callMethods` 方法示範使用 dynamic proxy 進行各種 API 呼叫。

`AlbumService` 介面定義了可被動態 proxy 的 API 操作。它使用自訂 annotation 來指定 HTTP 方法與路徑。

```java
public interface AlbumService {
    @Get("/albums")
    List<Album> readAlbums();

    @Get("/albums/{albumId}")
    Album readAlbum(@Path("albumId") Integer albumId);

    @Post("/albums")
    Album createAlbum(@Body Album album);

    @Put("/albums/{albumId}")
    Album updateAlbum(@Path("albumId") Integer albumId, @Body Album album);

    @Delete("/albums/{albumId}")
    Album deleteAlbum(@Path("albumId") Integer albumId);
}
```

* 像 `@Get` 與 `@Post` 這樣的 annotation 表示每個方法的 HTTP 方法與路徑。
* 這些 annotation 由 `TinyRestClient` 用來建構適當的 HTTP 請求。

`AlbumInvocationHandler` 類別是攔截對 proxy 的方法呼叫，並將其委派給 `TinyRestClient` 的地方。

```java
@Slf4j
public class AlbumInvocationHandler implements InvocationHandler {

    private TinyRestClient restClient;

    public AlbumInvocationHandler(String baseUrl, HttpClient httpClient) {
        this.restClient = new TinyRestClient(baseUrl, httpClient);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        LOGGER.info("===== Calling the method {}.{}()",
                method.getDeclaringClass().getSimpleName(), method.getName());
        return restClient.send(method, args);
    }
}
```

* 實作 `InvocationHandler`，它要求定義 `invoke` 方法。
* 每當 proxy 上的方法被呼叫時，`invoke` 方法就會被呼叫。它將呼叫委派給 `TinyRestClient`，並傳入該方法及其引數。

`TinyRestClient` 根據 annotation 與方法細節，處理 HTTP 請求的建構與傳送。

```java
@Slf4j
public class TinyRestClient {
    private String baseUrl;
    private HttpClient httpClient;

    public TinyRestClient(String baseUrl, HttpClient httpClient) {
        this.baseUrl = baseUrl;
        this.httpClient = httpClient;
    }

    public Object send(Method method, Object[] args) throws IOException, InterruptedException {
        var url = baseUrl + buildUrl(method, args);
        var httpRequest = HttpRequest.newBuilder().uri(URI.create(url)).build();
        var httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        return getResponse(method, httpResponse);
    }

    private String buildUrl(Method method, Object[] args) {
        // 簡化的 URL 建構邏輯
        return "/albums";
    }

    private Object getResponse(Method method, HttpResponse<String> httpResponse) {
        // 簡化的回應處理邏輯
        return httpResponse.body();
    }
}
```

* 這個類別使用 Java 的 `HttpClient` 傳送 HTTP 請求。
* `send` 方法使用方法 annotation 中的細節建構 `HttpRequest`，不過這裡做了簡化，以聚焦於 dynamic proxy 機制。
* 回應以簡單字串的形式回傳，示範與 API 的基本互動。

執行範例會產生以下主控台輸出，展示 API 呼叫與回應。請參閱上方的 `App` 類別與 `main` 方法。

```
16:05:41.964 [main] INFO com.iluwatar.dynamicproxy.AlbumInvocationHandler -- ===== Calling the method AlbumService.readAlbums()
16:05:42.409 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=1, title=quidem molestiae enim, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=2, title=sunt qui excepturi placeat culpa, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=3, title=omnis laborum odio, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=4, title=non esse culpa molestiae omnis sed optio, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=5, title=eaque aut omnis a, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=6, title=natus impedit quibusdam illo est, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=7, title=quibusdam autem aliquid et et quia, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=8, title=qui fuga est a eum, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=9, title=saepe unde necessitatibus rem, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=10, title=distinctio laborum qui, userId=1)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=11, title=quam nostrum impedit mollitia quod et dolor, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=12, title=consequatur autem doloribus natus consectetur, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=13, title=ab rerum non rerum consequatur ut ea unde, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=14, title=ducimus molestias eos animi atque nihil, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=15, title=ut pariatur rerum ipsum natus repellendus praesentium, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=16, title=voluptatem aut maxime inventore autem magnam atque repellat, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=17, title=aut minima voluptatem ut velit, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=18, title=nesciunt quia et doloremque, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=19, title=velit pariatur quaerat similique libero omnis quia, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=20, title=voluptas rerum iure ut enim, userId=2)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=21, title=repudiandae voluptatem optio est consequatur rem in temporibus et, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=22, title=et rem non provident vel ut, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=23, title=incidunt quisquam hic adipisci sequi, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=24, title=dolores ut et facere placeat, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=25, title=vero maxime id possimus sunt neque et consequatur, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=26, title=quibusdam saepe ipsa vel harum, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=27, title=id non nostrum expedita, userId=3)
16:05:42.410 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=28, title=omnis neque exercitationem sed dolor atque maxime aut cum, userId=3)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=29, title=inventore ut quasi magnam itaque est fugit, userId=3)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=30, title=tempora assumenda et similique odit distinctio error, userId=3)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=31, title=adipisci laborum fuga laboriosam, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=32, title=reiciendis dolores a ut qui debitis non quo labore, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=33, title=iste eos nostrum, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=34, title=cumque voluptatibus rerum architecto blanditiis, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=35, title=et impedit nisi quae magni necessitatibus sed aut pariatur, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=36, title=nihil cupiditate voluptate neque, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=37, title=est placeat dicta ut nisi rerum iste, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=38, title=unde a sequi id, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=39, title=ratione porro illum labore eum aperiam sed, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=40, title=voluptas neque et sint aut quo odit, userId=4)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=41, title=ea voluptates maiores eos accusantium officiis tempore mollitia consequatur, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=42, title=tenetur explicabo ea, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=43, title=aperiam doloremque nihil, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=44, title=sapiente cum numquam officia consequatur vel natus quos suscipit, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=45, title=tenetur quos ea unde est enim corrupti qui, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=46, title=molestiae voluptate non, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=47, title=temporibus molestiae aut, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=48, title=modi consequatur culpa aut quam soluta alias perspiciatis laudantium, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=49, title=ut aut vero repudiandae voluptas ullam voluptas at consequatur, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=50, title=sed qui sed quas sit ducimus dolor, userId=5)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=51, title=odit laboriosam sint quia cupiditate animi quis, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=52, title=necessitatibus quas et sunt at voluptatem, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=53, title=est vel sequi voluptatem nemo quam molestiae modi enim, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=54, title=aut non illo amet perferendis, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=55, title=qui culpa itaque omnis in nesciunt architecto error, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=56, title=omnis qui maiores tempora officiis omnis rerum sed repellat, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=57, title=libero excepturi voluptatem est architecto quae voluptatum officia tempora, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=58, title=nulla illo consequatur aspernatur veritatis aut error delectus et, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=59, title=eligendi similique provident nihil, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=60, title=omnis mollitia sunt aliquid eum consequatur fugit minus laudantium, userId=6)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=61, title=delectus iusto et, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=62, title=eos ea non recusandae iste ut quasi, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=63, title=velit est quam, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=64, title=autem voluptatem amet iure quae, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=65, title=voluptates delectus iure iste qui, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=66, title=velit sed quia dolor dolores delectus, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=67, title=ad voluptas nostrum et nihil, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=68, title=qui quasi nihil aut voluptatum sit dolore minima, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=69, title=qui aut est, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=70, title=et deleniti unde, userId=7)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=71, title=et vel corporis, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=72, title=unde exercitationem ut, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=73, title=quos omnis officia, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=74, title=quia est eius vitae dolor, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=75, title=aut quia expedita non, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=76, title=dolorem magnam facere itaque ut reprehenderit tenetur corrupti, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=77, title=cupiditate sapiente maiores iusto ducimus cum excepturi veritatis quia, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=78, title=est minima eius possimus ea ratione velit et, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=79, title=ipsa quae voluptas natus ut suscipit soluta quia quidem, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=80, title=id nihil reprehenderit, userId=8)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=81, title=quibusdam sapiente et, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=82, title=recusandae consequatur vel amet unde, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=83, title=aperiam odio fugiat, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=84, title=est et at eos expedita, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=85, title=qui voluptatem consequatur aut ab quis temporibus praesentium, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=86, title=eligendi mollitia alias aspernatur vel ut iusto, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=87, title=aut aut architecto, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=88, title=quas perspiciatis optio, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=89, title=sit optio id voluptatem est eum et, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=90, title=est vel dignissimos, userId=9)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=91, title=repellendus praesentium debitis officiis, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=92, title=incidunt et et eligendi assumenda soluta quia recusandae, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=93, title=nisi qui dolores perspiciatis, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=94, title=quisquam a dolores et earum vitae, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=95, title=consectetur vel rerum qui aperiam modi eos aspernatur ipsa, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=96, title=unde et ut molestiae est molestias voluptatem sint, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=97, title=est quod aut, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=98, title=omnis quia possimus nesciunt deleniti assumenda sed autem, userId=10)
16:05:42.411 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=99, title=consectetur ut id impedit dolores sit ad ex aut, userId=10)
16:05:42.412 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=100, title=enim repellat iste, userId=10)
16:05:42.412 [main] INFO com.iluwatar.dynamicproxy.AlbumInvocationHandler -- ===== Calling the method AlbumService.readAlbum()
16:05:42.741 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=17, title=aut minima voluptatem ut velit, userId=2)
16:05:42.741 [main] INFO com.iluwatar.dynamicproxy.AlbumInvocationHandler -- ===== Calling the method AlbumService.createAlbum()
16:05:43.073 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=101, title=Big World, userId=3)
16:05:43.073 [main] INFO com.iluwatar.dynamicproxy.AlbumInvocationHandler -- ===== Calling the method AlbumService.updateAlbum()
16:05:43.220 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=17, title=Green Valley, userId=3)
16:05:43.220 [main] INFO com.iluwatar.dynamicproxy.AlbumInvocationHandler -- ===== Calling the method AlbumService.deleteAlbum()
16:05:43.357 [main] INFO com.iluwatar.dynamicproxy.App -- Album(id=null, title=null, userId=null)
```

## 何時在 Java 中使用 Dynamic Proxy 模式

當你需要在不修改現有程式碼的情況下擴充或增強現有功能時，就應該使用 dynamic proxy。以下是一些使用範例：

* 你想在執行期攔截對物件方法的呼叫，以進行 logging、transaction 管理或安全檢查等處理。
* 你需要在執行期為一個或多個介面動態建立 proxy 物件，而不必為每個介面明確撰寫程式碼。
* 你希望透過彈性的 proxy 機制，將 client 與真實物件解耦，從而簡化複雜系統。

## Dynamic Proxy 模式的 Java 教學

* [Java 中的 Dynamic Proxy（CodeGym）](https://codegym.cc/groups/posts/208-dynamic-proxies)
* [Java Dynamic Proxy 入門（Xperti）](https://xperti.io/blogs/java-dynamic-proxies-introduction/)
* [Java 中的 Dynamic Proxy（Baeldung）](https://www.baeldung.com/java-dynamic-proxies)
* [Java Dynamic Proxy 入門（KapreSoft）](https://www.kapresoft.com/java/2023/12/27/intro-to-java-proxies.html)
* [深入探索 Java 中的 Dynamic Proxy：完整指南（Medium）](https://naveen-metta.medium.com/exploring-the-depths-of-dynamic-proxy-in-java-a-comprehensive-guide-f34fb45b38a3)

## Dynamic Proxy 模式在 Java 中的真實世界應用

許多 framework 與函式庫使用 dynamic proxy 來實作其功能：

* Java 的 `java.lang.reflect.Proxy` 類別是內建的 dynamic proxy 機制。
* [Spring Framework](https://docs.spring.io/spring-framework/reference/core/aop.html)，用於 aspect-oriented programming。
* [Hibernate](https://hibernate.org/orm/)，用於資料 lazy loading。
* [Mockito](https://site.mockito.org/)，用於在測試中 mock 物件。
* [Cleverclient](https://github.com/sashirestela/cleverclient)，用於透過帶 annotation 的介面呼叫 http endpoint。
* Java Reflection API：Java 內建對 dynamic proxy 的支援，使用 java.lang.reflect.Proxy 與 java.lang.reflect.InvocationHandler。
* Framework：在 Spring 等 Java framework 中廣泛用於 AOP（Aspect-Oriented Programming），以處理 transaction、安全、logging 等。
* Middleware：在 middleware service 中，用於透明地加入 load balancing 與存取控制等服務。

## Dynamic Proxy 模式的優點與取捨

優點：

* 提升程式碼彈性：Java 中的 dynamic proxy 提供高度彈性，讓開發者能建立多用途且可適應的應用程式。運用 dynamic proxy，軟體工程師能在執行期修改方法的行為，這在需要增強或操控類別行為、又不改變其原始碼的情境中特別有用。這種彈性對於需要動態回應不同條件，或需要與介面可能隨時間改變的系統整合的應用程式而言，至關重要。
* 簡化複雜操作：Dynamic proxy 擅長簡化複雜操作，特別是在 logging、transaction 管理與安全等 cross-cutting concerns 方面。透過攔截方法呼叫，dynamic proxy 能在各種方法與類別間統一套用特定操作，從而減少重複程式碼的需要。這項能力在大型應用程式中特別有價值，因為這類 cross-cutting concerns 在其中相當普遍。例如，在多個方法間加入 logging 或授權檢查，只需在 invocation handler 中實作一次這些功能，而不必逐一修改每個方法。
* 提升程式碼可維護性：可維護性是使用 dynamic proxy 的關鍵優勢。它們透過將核心商業邏輯與 cross-cutting concerns 分離，促進更乾淨、更有組織的程式碼。這種關注點分離不僅讓程式碼庫更容易理解，也更容易測試與除錯。當商業邏輯與 logging 或 transaction 處理等 aspect 解耦時，這些方面的任何變更都不會影響應用的核心功能。因此，應用程式變得更穩健、更容易維護與更新，這在需求與技術不斷演進的快速軟體開發環境中至關重要。
* 關注點分離：透過將 client 程式碼與方法呼叫的實際處理解耦，促進關注點分離。

取捨：

* 效能開銷：使用 reflection 與透過 proxy 進行方法呼叫可能會引入延遲，特別是在效能關鍵的應用程式中。這種開銷在大多數情況下可能微不足道，但在方法呼叫頻率高的情境中就會變得顯著。
* 除錯複雜度：由於 dynamic proxy 引入了額外的抽象層，追蹤與除錯問題可能更具挑戰性。透過 proxy 追蹤執行流程可能很困難，特別是涉及多個 proxy 時。
* 僅限於以介面為基礎的程式設計：它們只能 proxy 介面，不能 proxy 類別。這項限制需要仔細的設計考量，特別是在以類別為基礎的 proxy 更為合適的情境中。
* 需要更高程度的專業知識：開發者通常不喜歡「魔法程式碼」——也就是以不透明或過於複雜的方式運作的程式碼。不熟悉 proxy 模式或 reflection 的人可能會覺得程式碼庫更難理解與維護，進而可能導致錯誤或誤用這項功能。這種複雜度可能被視為一種「魔法」，掩蓋了底層流程，讓程式碼較不直觀，也更難除錯或擴充。因此，雖然 dynamic proxy 很強大，但使用時應謹慎，並徹底理解其內部運作方式。

## 相關的 Java 設計模式

* [Proxy](https://java-design-patterns.com/patterns/proxy)：Dynamic Proxy 的靜態對應版本，其中 proxy 是明確撰寫出來的。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：結構類似，同樣提供額外功能，但沒有 dynamic proxy 能處理任何介面的能力。
* [Facade](https://java-design-patterns.com/patterns/facade/)：簡化複雜系統的介面，不是透過 dynamic proxy，而是透過單一的簡化介面。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3U0d8Gm)
* [Java Reflection in Action](https://amzn.to/3TVpe3t)
* [Pro Spring 6: An In-Depth Guide to the Spring Framework](https://amzn.to/43Zs2Bx)
* [Dynamic Proxy Classes - Oracle](https://docs.oracle.com/javase/8/docs/technotes/guides/reflection/proxy.html)
