---
title: "Java Microservices Distributed Tracing Pattern：提升服務通訊的可見性"
shortTitle: Microservices Distributed Tracing
description: "了解 Distributed Tracing pattern 如何提升微服務間服務通訊的可見性。探索其效益、實作範例與最佳實踐。"
category: Architectural
language: zh-TW
tag:
    - Cloud distributed
    - Microservices
    - Resilience
    - Observability
    - Scalability
    - System health
---

## Microservices Distributed Tracing 設計模式的意圖

提供一種機制，在分散式系統中追蹤並關聯請求穿越多個微服務的過程，實現端到端可見性並讓除錯更容易。

## 別名

* Distributed Request Tracing
* End-to-End Microservice Tracing

## Microservices Distributed Tracing Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一個線上餐點外送平台，其中一個微服務處理使用者訂單，另一個管理餐廳菜單，還有一個協調外送員指派。當使用者下單時，請求會依序穿越這三個服務。透過實作分散式追蹤，每個服務都會在自己的日誌上附上追蹤識別碼。這讓維運團隊能跟隨單一訂單穿越整個流程的旅程，找出沿途的任何延遲，並快速找出哪個服務造成瓶頸或發生錯誤。

用白話來說

> 分散式追蹤讓你能跟隨一個請求穿越它互動的所有服務的旅程，提供系統效能的洞見並協助除錯。

維基百科說

> 軟體工程中的追蹤（tracing）是指擷取並記錄軟體程式執行資訊的過程。這類資訊通常由程式設計師用於除錯目的，此外，視追蹤日誌所含資訊的類型與詳細程度而定，也會由經驗豐富的系統管理員或技術支援人員以及軟體監控工具用來診斷軟體的常見問題。

循序圖

![Microservices Distributed Tracing 循序圖](./etc/microservices-distributed-tracing-sequence-diagram.png)

## Java Microservices Distributed Tracing 的程式範例

這個實作展示電子商務平台的 `OrderService` 如何與 `PaymentService` 和 `ProductService` 互動。當顧客下單時，`OrderService` 會呼叫 `PaymentService` 處理付款，並呼叫 `ProductService` 檢查商品庫存。透過加入分散式追蹤儀器化（通常經由 Spring Cloud Sleuth 或 OpenTelemetry 等函式庫），每個服務都會把追蹤上下文附加到外送請求與日誌上。接著可以在 Zipkin 介面（或其他追蹤工具，例如 Jaeger）中查看這些日誌，觀察請求的完整流程，並快速找出跨多個服務的效能瓶頸或故障。

以下是 `Order microservice` 的實作。

```java
@Slf4j
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(final OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping("/order")
    public ResponseEntity<String> processOrder(@RequestBody(required = false) String request) {
        LOGGER.info("Received order request: {}", request);
        var result = orderService.processOrder();
        LOGGER.info("Order processed result: {}", result);
        return ResponseEntity.ok(result);
    }
}
```
```java
@Slf4j
@Service
public class OrderService {

    private final RestTemplateBuilder restTemplateBuilder;

    public OrderService(final RestTemplateBuilder restTemplateBuilder) {
        this.restTemplateBuilder = restTemplateBuilder;
    }

    public String processOrder() {
        if (validateProduct() && processPayment()) {
            return "Order processed successfully";
        }
        return "Order processing failed";
    }
    
    Boolean validateProduct() {
        try {
            ResponseEntity<Boolean> productValidationResult = restTemplateBuilder
                    .build()
                    .postForEntity("http://localhost:30302/product/validate", "validating product",
                            Boolean.class);
            LOGGER.info("Product validation result: {}", productValidationResult.getBody());
            return productValidationResult.getBody();
        } catch (ResourceAccessException | HttpClientErrorException e) {
            LOGGER.error("Error communicating with product service: {}", e.getMessage());
            return false;
        }
    }

    Boolean processPayment() {
        try {
            ResponseEntity<Boolean> paymentProcessResult = restTemplateBuilder
                    .build()
                    .postForEntity("http://localhost:30301/payment/process", "processing payment",
                            Boolean.class);
            LOGGER.info("Payment processing result: {}", paymentProcessResult.getBody());
            return paymentProcessResult.getBody();
        } catch (ResourceAccessException | HttpClientErrorException e) {
            LOGGER.error("Error communicating with payment service: {}", e.getMessage());
            return false;
        }
    }
}
```

以下是 `Payment microservice` 的實作。

```java

@Slf4j
@RestController
public class PaymentController {

    @PostMapping("/payment/process")
    public ResponseEntity<Boolean> payment(@RequestBody(required = false) String request) {
        LOGGER.info("Received payment request: {}", request);
        boolean result = true;
        LOGGER.info("Payment result: {}", result);
        return ResponseEntity.ok(result);
    }
}
```

以下是 `Product microservice` 的實作。

```java
/**
 * Controller for handling product validation requests.
 */
@Slf4j
@RestController
public class ProductController {

    /**
     * Validates the product based on the request.
     *
     * @param request the request body containing product information (can be null)
     * @return ResponseEntity containing the validation result (true)
     */
    @PostMapping("/product/validate")
    public ResponseEntity<Boolean> validateProduct(@RequestBody(required = false) String request) {
        LOGGER.info("Received product validation request: {}", request);
        boolean result = true;
        LOGGER.info("Product validation result: {}", result);
        return ResponseEntity.ok(result);
    }
}
```

在這個範例中，每個微服務通常會配置追蹤函式庫（例如 Sleuth 或 OpenTelemetry）。追蹤上下文經由 HTTP 標頭傳播，讓每個服務呼叫的日誌與指標能被分組在一起，並在 Zipkin 或其他相容工具中視覺化。這確保了對每個請求旅程的完整端到端可見性。

## 何時在 Java 中使用 Microservices Distributed Tracing Pattern

* 當多個服務構成單一使用者請求路徑，且除錯故障需要在跨服務邊界的可見性時。
* 當在多服務環境中，監控或診斷效能瓶頸至關重要時。
* 當需要關聯來自獨立服務的日誌與指標，以了解整體系統健康時。

## Microservices Distributed Tracing Pattern Java 教學

* [Spring Boot - Tracing (Spring)](https://docs.spring.io/spring-boot/reference/actuator/tracing.html)
* [Reactive Observability (Spring Academy)](https://spring.academy/guides/microservices-observability-reactive-spring-boot-3)
* [Spring Cloud – Tracing Services with Zipkin (Baeldung)](https://dzone.com/articles/getting-started-with-spring-cloud-gateway)

## Java Microservices Distributed Tracing Pattern 的真實世界應用

* OpenTelemetry，用於 Java 服務中的追蹤儀器化。
* Spring Cloud Sleuth，用於 Spring Boot 微服務中的自動追蹤。
* Jaeger 與 Zipkin，用於收集並視覺化 Java 系統中的分散式追蹤。

## Microservices Distributed Tracing Pattern 的效益與取捨

效益：

* 集中洞見跨服務的請求路徑，縮短診斷問題的時間。
* 提升的可觀測性讓人能主動找出系統瓶頸。
* 協助除錯與排查複雜系統的問題。

取捨：

* 因追蹤資料而為每個請求增加額外負擔。
* 需要額外基礎設施（例如 Zipkin、Jaeger）來收集與視覺化追蹤。
* 在大規模系統中管理起來可能變得複雜。

## 相關 Java 設計模式

* [API Gateway Microservice](https://java-design-patterns.com/patterns/microservices-api-gateway/)：作為微服務的進入點，並可把追蹤資訊傳播給下游服務。
* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)：分散式追蹤可與 Circuit Breaker pattern 一起使用，以監控並優雅地處理故障，防止微服務中的連鎖故障。
* [Log Aggregation Microservice](https://java-design-patterns.com/patterns/microservices-log-aggregation/)：分散式追蹤與日誌彙總配合得很好，能提供全面的可觀測性與問題排查能力。
* [Saga](https://java-design-patterns.com/patterns/saga/)：編排分散式交易，而這類交易受益於用追蹤識別碼關聯跨服務的步驟。

## 參考資料與致謝

* [Building Microservices](https://amzn.to/3UACtrU)
* [Distributed tracing (microservices.io)](https://microservices.io/patterns/observability/distributed-tracing.html)
* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
* [Release It! Design and Deploy Production-Ready Software](https://amzn.to/3Uul4kF)
