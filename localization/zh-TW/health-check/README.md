---
title: "Java Health Check Pattern：監控系統健康以維持最佳運作"
shortTitle: Health Check
description: "了解 Java 中的 Health Check pattern，這是監控系統健康、確保微服務與分散式系統可靠性的重要設計。探索範例、應用與效益。"
category: Behavioral
language: zh-TW
tag:
  - Fault tolerance
  - Microservices
  - Monitoring
  - System health
---

## 別名

* Health Monitoring
* Service Health Check

## Health Check 設計模式的意圖

Java 中的 Health Check pattern 旨在主動監控個別軟體元件或服務的健康狀況，讓人能快速找出並修復在微服務架構中可能影響整體系統功能的問題。

## Health Check Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一家醫院使用病患監控系統來確保病患健康。每台監控裝置會定期檢查病患的生命徵象，並回報給中央系統。同樣地，在以 Java 為基礎的軟體系統中，Health Check pattern 讓每個服務定期向中央監控系統回報狀態。若任何裝置偵測到生命徵象異常，就會觸發警報，要求立即醫療處置。同樣地，在軟體中，Health Check pattern 讓每個服務定期向中央監控系統回報狀態。若發現某個服務不健康，系統可以採取矯正措施，例如通知管理員、重新啟動服務，或將流量導向健康的實例，藉此確保持續且可靠的運作。

用白話來說

> Health Check Pattern 就像微服務架構中服務的定期健檢。它有助於及早發現問題，並確保服務健康且可用。

循序圖

![Health Check 循序圖](./etc/health-check-sequence-diagram.png)

## Java Health Check Pattern 的程式範例

Health Check 設計模式在分散式系統中特別有用，因為個別元件的健康狀況可能影響整體系統的健康。使用 Spring Boot Actuator，開發者可以輕鬆在 Java 應用程式中實作健康檢查。

在提供的程式碼中，我們可以在 `App` 類別以及 Spring Boot Actuator 的使用方式裡，看到 Health Check pattern 的範例。

`App` 類別是應用程式的進入點。它啟動一個 Spring Boot 應用程式，該應用程式透過 Spring Boot Actuator 內建了健康檢查功能。

```java
@EnableCaching
@EnableScheduling
@SpringBootApplication
public class App {
  public static void main(String[] args) {
    SpringApplication.run(App.class, args);
  }
}
```

Spring Boot Actuator 透過 `/actuator/health` 端點提供數種內建健康檢查。例如，它可以檢查資料庫連線狀態、磁碟空間，以及其他重要的系統參數。你也可以視需要加入自訂健康檢查。

若要加入自訂健康檢查，你可以建立一個實作 `HealthIndicator` 介面並覆寫其 `health` 方法的類別。範例如下：

```java
@Component
public class CustomHealthCheck implements HealthIndicator {
    @Override
    public Health health() {
        int errorCode = check(); // perform some specific health check
        if (errorCode != 0) {
            return Health.down()
              .withDetail("Error Code", errorCode).build();
        }
        return Health.up().build();
    }
     
    public int check() {
        // Our logic to check health
        return 0;
    }
}
```

在這個範例中，`check` 方法包含健康檢查的邏輯。若健康檢查失敗，它會回傳非零的錯誤碼，而 `health` 方法會以該錯誤碼建立 `DOWN` 健康狀態。若健康檢查通過，則回傳 `UP` 健康狀態。

這是 Health Check pattern 的基本範例，健康檢查內建於系統中，且能輕鬆存取與監控。

## 何時在 Java 中使用 Health Check Pattern

* 建構 Java 微服務或分散式系統，且監控每個服務的健康狀況至關重要時使用。
* 適合自動化系統需要判定服務運作狀態，以執行負載平衡、故障轉移或復原操作的情境。

## Java Health Check Pattern 的真實世界應用

Java 中 Health Check pattern 的已知用途包括

* Kubernetes 的 liveness 與 readiness probe
* AWS elastic load balancing 健康檢查
* Spring Boot Actuator 整合

## Health Check Pattern 的效益與取捨

效益：

* 透過及早偵測故障，提升系統可靠性。
* 允許自動或手動復原流程，增強系統可用性。
* 提供系統健康的清楚可見性，簡化維護與維運。

取捨：

* 實作與維護健康檢查機制會帶來額外負擔。
* 處理健康狀態回報中的偽陽性與偽陰性，可能增加複雜度。

## 相關 Java 設計模式

* [Circuit Breaker](https://java-design-patterns.com/patterns/circuit-breaker/)：兩種模式都提升系統韌性；Health Check 監控健康狀態，Circuit Breaker 則保護系統免於反覆故障。
* [Observer](https://java-design-patterns.com/patterns/observer/)：Health Check 可視為 Observer pattern 的特定使用情境，其中被觀察的主體是系統的健康狀況。

## 參考資料與致謝

* [Microservices Patterns: With examples in Java](https://amzn.to/3UyWD5O)
* [Release It! Design and Deploy Production-Ready Software](https://amzn.to/3Uul4kF)
* [Pattern: Health Check API (Microservices.io)](https://microservices.io/patterns/observability/health-check-api.html)
