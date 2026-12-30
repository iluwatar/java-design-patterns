---
title: "Java 微服務自我註冊模式：使用 Spring Boot 與 Eureka"
shortTitle: Microservices Pattern - Self-Registration
description: "使用 Spring Boot 與 Eureka 動態註冊與探索 Java 微服務，實現具韌性、可擴展的通訊。"
category: Service Discovery
language: zh-TW
tag:
    - Microservices
    - Self-Registration
    - Service Discovery
    - Eureka
    - Spring Boot
    - Spring Cloud
    - Java
    - Dynamic Configuration
    - Resilience 
---

## 微服務自我註冊模式的意圖

自我註冊模式的意圖是讓微服務在啟動時自動向中央註冊中心（如 Eureka）宣告其存在與位置，簡化服務探索，並讓其他服務無需手動設定或硬編碼位址即可找到它們並與之通訊。這能促進動態且具韌性的微服務架構。

## 專案內容

此專案使用 Java、Spring Boot（3.4.4 版）與 Eureka 進行服務探索，示範微服務自我註冊模式。它由三個主要元件組成：一個 Eureka Server，以及兩個簡單的微服務——Greeting Service 與 Context Service，它們會探索彼此並互相通訊。

### 專案結構
* **`eureka-server`：** 中央服務註冊中心，微服務在此註冊自己。
* **`greeting-service`：** 提供問候語的簡單微服務。
* **`context-service`：** 使用 Greeting Service 的問候語並加上上下文的微服務。

 **Eureka Server** 扮演探索服務的角色。微服務向 Eureka Server 註冊自己，並提供其網路位置。

    package com.example.eurekaserver;
    
    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;
    import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
    
    @SpringBootApplication
    @EnableEurekaServer
    public class EurekaServerApplication {
    
        public static void main(String[] args) {
            SpringApplication.run(EurekaServerApplication.class, args);
        }
    }

 **Greeting Service** 是一個簡單的微服務，公開一個取得問候語的端點。

    package com.example.greetingservice;

    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;
    import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
    
    @SpringBootApplication
    @EnableDiscoveryClient
    public class GreetingServiceApplication {
    
        public static void main(String[] args) {
            SpringApplication.run(GreetingServiceApplication.class, args);
        }
    }

 Greeting Controller 
    
    package com.example.greetingservice.controller;

    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RestController;
    
    @RestController
    public class GreetingController {
    
        @GetMapping("/greeting")
        public String getGreeting() {
            return "Hello";
        }
    }

**Context Service** 使用 OpenFeign 使用 Greeting Service 的問候語，並加上上下文資訊。

    package com.example.contextservice;
    
    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;
    import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
    import org.springframework.cloud.openfeign.EnableFeignClients;
    
    @SpringBootApplication
    @EnableDiscoveryClient
    @EnableFeignClients
    public class ContextServiceApplication {
    
        public static void main(String[] args) {
            SpringApplication.run(ContextServiceApplication.class, args);
        }
    }

 Feign Client：Spring Cloud OpenFeign 是一個宣告式 HTTP 用戶端，讓在 Spring Cloud 應用程式中使用 RESTful Web 服務變得更容易。你不必撰寫發送 HTTP 請求的樣板程式碼，只需以註解宣告描述你想使用的 Web 服務的介面即可。

    package com.example.contextservice.client;

    import org.springframework.cloud.openfeign.FeignClient;
    import org.springframework.web.bind.annotation.GetMapping;
    
    @FeignClient(name = "greeting-service")
    public interface GreetingServiceClient {
    
        @GetMapping("/greeting")
        String getGreeting();
    }

 Context Controller

    package com.example.contextservice.controller;
    
    import com.example.contextservice.client.GreetingServiceClient;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RestController;
    
    @RestController
    public class ContextController {
    
        @Autowired
        private GreetingServiceClient greetingServiceClient;
    
        @Value("${user.region}")
        private String userRegion;
    
        @GetMapping("/context")
        public String getContext() {
            String greeting = greetingServiceClient.getGreeting();
            return "The Greeting Service says: " + greeting + " from " + userRegion + "!";
        }
    }

 1. Greeting Service 與 Context Service 都在啟動時使用 _@EnableDiscoveryClient_ 註解向 Eureka Server 註冊自己。
 2. 標有 _@EnableFeignClients_ 的 Context Service 使用帶有 _@FeignClient(name = "greeting-service")_ 的 GreetingServiceClient 介面，宣告它要與 Eureka 中名為 "greeting-service" 的服務通訊。
 3. 當存取 Context Service 的 /context 端點時，它會呼叫 GreetingServiceClient 的 _getGreeting()_ 方法。
 4. OpenFeign 利用來自 Eureka 的服務探索資訊，解析出一個可用 Greeting Service 實例的網路位置，並向其 /greeting 端點發送 HTTP GET 請求。
 5. Greeting Service 回應 "Hello"，接著 Context Service 將設定好的 user.region 加到回應中。

 此專案利用作為相依套件引入的 Spring Boot Actuator，為每個微服務提供健康檢查端點。這些端點（例如 /actuator/health）可供 Eureka Server 監控已註冊實例的健康狀態。

## 使用此專案的步驟

先決條件：
 - Java Development Kit (JDK)：確保你已安裝相容的 JDK（最好是 Java 17 或更新版本，因為 Spring Boot 3.x 需要它）。
 - Maven 或 Gradle：你需要安裝 Maven（若你在 Spring Initializr 設定時選了 Maven）或 Gradle（若你選了 Gradle）。
 - IDE（選用但建議）：IntelliJ IDEA、Eclipse 或 Spring Tool Suite (STS) 能讓你更容易處理此專案。
 - 網頁瀏覽器：你需要網頁瀏覽器來存取 Eureka 儀表板與微服務端點。

步驟：
 - 你需要個別建置每個微服務。在終端機或命令提示字元中前往每個專案的根目錄，並執行適當的建置指令：
   _cd eurekaserver
   mvn clean install
   cd ../greetingservice
   mvn clean install
   cd ../contextservice
   mvn clean install_
步驟：
 - 在終端機或命令提示字元中前往 eurekaserver 專案的根目錄
   _mvn spring-boot:run_
 - 等待 Eureka Server 應用程式啟動。你應該會在主控台看到日誌，指出它已在連接埠 8761 上啟動（依設定）。
 - 開啟網頁瀏覽器並前往 http://localhost:8761/。你應該會看到 Eureka Server 儀表板。起初，已註冊實例的清單會是空的。
步驟：
 - 執行 Greeting Service
   - 開啟新的終端機或命令提示字元。
   - 前往 greetingservice 專案的根目錄。 
   - 執行 Spring Boot 應用程式：_mvn spring-boot:run_
   - 等待 Greeting Service 啟動。你應該會看到指出它已向 Eureka Server 註冊的日誌。
   - 回到瀏覽器中的 Eureka Server 儀表板（http://localhost:8761/）。你現在應該會在 "Instances currently registered with Eureka" 下看到 GREETINGSERVICE。其狀態應為 "UP"。
步驟：
 - 執行 Context Service
   - 開啟新的終端機或命令提示字元。
   - 前往 contextservice 專案的根目錄。
   - 執行 Spring Boot 應用程式：_mvn spring-boot:run_
   - 等待 Context Service 啟動。你應該會看到指出它已向 Eureka Server 註冊的日誌。
   - 回到瀏覽器中的 Eureka Server 儀表板（http://localhost:8761/）。你現在應該會在 "Instances currently registered with Eureka" 下看到 CONTEXTSERVICE。其狀態應為 "UP"。
步驟：
   - 直接測試 Greeting Service：開啟網頁瀏覽器並前往 http://localhost:8081/greeting。你應該會看到輸出：Hello。
   - 測試 Context Service（它會呼叫 Greeting Service）：開啟網頁瀏覽器並前往 http://localhost:8082/context。你應該會看到輸出：The Greeting Service says: Hello from Chennai, Tamil Nadu, India!。這確認 Context Service 已透過 Eureka 成功探索並呼叫 Greeting Service。

選用：檢查健康端點

你也可以使用 Spring Boot Actuator 驗證每個服務的健康狀態：
 - Greeting Service 健康狀態：http://localhost:8081/actuator/health （應回傳 {"status":"UP"}）
 - Context Service 健康狀態：http://localhost:8082/actuator/health （應回傳 {"status":"UP"}）
 - Eureka Server 健康狀態：http://localhost:8761/actuator/health （應回傳 {"status":"UP"}）

## 何時使用微服務自我註冊模式

 - **動態環境：** 當你的微服務經常部署、擴展或縮減，或其網路位置（IP 位址與連接埠）經常變更時。這在雲端或容器化環境（如 Docker 與 Kubernetes）中很常見。
 - **大量服務：** 隨著系統中微服務數量成長，手動管理其設定與相依性會變得複雜且容易出錯。自我註冊能自動化此流程。
 - **需要自動服務**探索：當服務需要找到彼此並互相通訊，而不硬編碼網路位置時。這能帶來更大的彈性並降低耦合。
 - **實作負載平衡：** Eureka 等服務註冊中心通常與負載平衡器整合，讓它們能自動將流量分散到已註冊的可用服務實例。
 - **提升系統韌性：** 若某個服務實例故障，註冊中心最終會（透過心跳或健康檢查）更新，其他服務便能探索並與其餘健康的實例通訊。
 - **DevOps 自動化：** 此模式與 DevOps 實務契合，能讓微服務的部署與管理更自動化。

## 自我註冊模式的真實世界應用

 - 電子商務平台有許多獨立服務，負責產品目錄、訂單處理、付款、運送等。自我註冊讓這些服務能在系統於尖峰負載擴展或部署新功能時，動態探索彼此並互相通訊。
 - 串流服務依賴許多微服務來處理使用者驗證、內容傳遞網路（CDN）、推薦引擎、計費系統等。自我註冊幫助這些服務適應不斷變化的使用者需求與基礎設施變更。
 - 社群媒體：這些平台使用微服務來管理使用者個人資料、時間軸、訊息、廣告等。自我註冊讓這些服務能獨立擴展，並處理它們面臨的龐大流量。

## 優點 

 - 微服務能動態找到彼此並互相通訊，無需事先知道彼此的確切網路位址。這在 IP 位址與連接埠可能經常變更的動態環境中至關重要。
 - 降低在每個微服務中手動設定服務位置的需要。每當另一個服務的位置變更時，服務不必更新。
 - 擴展或縮減微服務變得更容易。新實例會自動向服務註冊中心註冊自己，讓其他服務無需手動介入即可立即探索到它們。
 - 若某個服務實例故障，它最終會停止向註冊中心發送心跳並被移除。消費者接著能探索並連接到其他健康的實例，提升系統整體韌性。
 - 服務之間的耦合較不緊密，因為它們不直接相依於其他服務的實體位置。這讓部署與更新更有彈性。
 - 服務註冊中心通常與負載平衡器整合。當新的服務實例註冊時，負載平衡器能自動將它納入可用實例池，有效分散流量。
 - 微服務可部署到不同環境（開發、測試、正式），而探索機制無需重大變更，只要它們設定為連接到該環境適當的服務註冊中心即可。

## 取捨

 - 引入服務註冊中心會為系統增加另一個需要設定、管理和監控的元件。這會增加基礎設施的整體複雜度。
 - 服務註冊中心本身成為關鍵元件。若服務註冊中心無法使用，可能會中斷微服務之間的通訊。因此，服務註冊中心的高可用性至關重要。
 - 微服務需要與服務註冊中心通訊，以進行註冊、發送心跳與查詢其他服務。這可能導致網路流量增加。
 - 微服務實例啟動與它在服務註冊中心完全註冊並可被探索之間，可能會有短暫延遲。這需要納入考量，尤其是在擴展事件期間。
 - 你需要考慮微服務在啟動時若無法向服務註冊中心註冊，該如何運作。健全的錯誤處理與重試機制通常是必要的。
 - 微服務需要引入並設定用戶端函式庫（如 Eureka Discovery Client）來與服務註冊中心互動。這會為你的應用程式程式碼增加一項相依性。
 - 在分散式服務註冊中心中，確保所有節點間註冊資料的一致性可能是一項挑戰。不同註冊中心可能有不同的一致性模型（例如最終一致性）。

## 參考資料

 - 微服務模式：https://microservices.io/
 - Eureka 文件：https://github.com/Netflix/eureka | https://spring.io/projects/spring-cloud-netflix 
 - Spring Boot 文件：https://spring.io/projects/spring-boot
 - Spring Cloud OpenFeign 文件：https://spring.io/projects/spring-cloud-openfeign
 - Spring Boot Actuator 文件：https://www.baeldung.com/spring-boot-actuators