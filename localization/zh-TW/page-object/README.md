---
title: "Java 中的 Page Object 模式：精簡 UI 測試以提升可維護性"
shortTitle: Page Object
description: "探索 Java 的 Page Object 設計模式。了解如何實作、使用與最佳化這個模式，以提升 Java 應用程式的程式碼可維護性與測試自動化。"
category: Testing
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Decoupling
  - Encapsulation
  - Testing
  - Web development
---

## 別名

* Page Object Model (POM)

## Page Object 設計模式的意圖

Java 的 Page Object 模式旨在建立網頁 UI 元素的模型，以改善測試自動化程式碼的可維護性與可讀性。

## Page Object 模式的詳細說明與真實世界範例

真實世界範例

> 想像一間大型企業辦公室，接待人員把訪客引導到適當的部門。接待人員是所有來訪者的單一聯絡點，簡化在建築物內導引的流程。每個部門都給接待人員具體指示，說明如何把訪客引導到他們的辦公室。
>
> 在這個類比中，接待人員就像測試框架中的 Page Object。接待人員把辦公室格局的複雜性從訪客面前抽象化，就像 Page Object 把與網頁元素互動的細節從測試腳本中抽象化一樣。當辦公室格局改變時，只需要更新接待人員的指示，不需要改變引導訪客的方式；同樣地，當網頁 UI 改變時，只需要更新 Page Object，不需要改測試腳本。

用白話來說

> Page Object 設計模式為網頁建立抽象層，封裝其元素與互動，以簡化並維護自動化 UI 測試腳本。

selenium.dev 說

> 在你的網頁應用程式 UI 中，有一些區域是測試會與之互動的。Page Object 只把這些區域模型化為測試程式碼中的物件。這減少重複程式碼的量，也意味著如果 UI 改變，只需要在一個地方套用修正。
>
> Page Object 是一種在測試自動化中廣受歡迎的設計模式，用來提升測試維護並減少程式碼重複。page object 是一個物件導向類別，作為你受測應用程式（AUT）某個頁面的介面。測試在需要與該頁面的 UI 互動時，就使用這個 page object 類別的方法。好處是如果該頁面的 UI 改變，測試本身不需要改變，只需要改變 page object 內的程式碼。於是，支援新 UI 的所有變更都集中在一個地方。

心智圖

![Page Object 心智圖](./etc/page-object-mind-map.png)

流程圖

![Page Object 流程圖](./etc/page-object-flowchart.png)

## Java 中 Page Object 模式的程式範例

Page Object 設計模式是測試自動化中廣受歡迎的設計模式。它有助於提升測試維護並減少程式碼重複。page object 是一個物件導向類別，作為你受測應用程式（Application Under Test，AUT）某個頁面的介面。測試在需要與該頁面的 UI 互動時，就使用這個 page object 類別的方法。好處是如果該頁面的 UI 改變，測試本身不需要改變，只需要改變 page object 內的程式碼。於是，支援新 UI 的所有變更都集中在一個地方。

讓我們看一個在 Java 中使用 Selenium 的登入頁面 Page Object 模式簡單程式範例：

```java
public class LoginPage {
    private final WebDriver driver;

    // Web elements on the login page
    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // Methods to interact with the login page

    public void enterUsername(String username) {
        WebElement usernameElement = driver.findElement(usernameInput);
        usernameElement.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement passwordElement = driver.findElement(passwordInput);
        passwordElement.sendKeys(password);
    }

    public void clickLoginButton() {
        WebElement loginButtonElement = driver.findElement(loginButton);
        loginButtonElement.click();
    }

    // Other methods specific to the login page if needed
}
```

在這個範例中，`LoginPage` 類別代表網頁應用程式的登入頁面。它封裝頁面上的網頁元素，並提供與這些元素互動的方法。實際的 Selenium WebDriver 實例傳入建構子，讓這些方法能在網頁上執行動作。

這個 Page Object 可以在測試腳本中使用，與登入頁面互動，而不在測試程式碼中暴露頁面結構的細節，促進可維護性與可重用性。

## 何時使用 Page Object 模式

在以下情況使用 Page Object 模式

* 為網頁應用程式自動化 UI 測試。
* 你想把 UI 動作與測試邏輯分離。
* 提升測試程式碼可讀性並減少重複。
* 簡化網頁 UI 改變時的維護。

## Page Object 模式在 Java 中的真實世界應用

* 網頁應用程式的 Selenium WebDriver 測試。
* Java 的自動化 UI 測試框架。
* TestNG 與 JUnit 等廣受歡迎的測試自動化框架。

## Page Object 模式的優點與取捨

優點：

* 封裝：把頁面元素與動作和測試腳本隔離。
* 程式碼簡化：減少程式碼重複並提升可讀性。
* 可維護性：UI 改變時容易更新，因為變更侷限在 page object 內。
* 抽象：測試腳本專注於使用者做什麼，而不是動作如何在 UI 上執行。

取捨：

* 初期設定：需要額外心力設計與實作 page object。
* 複雜度：過度使用可能導致有許多 page object 與方法的複雜結構。

## 相關 Java 設計模式

* [Decorator](https://java-design-patterns.com/patterns/decorator/)：可與 Page Object 並用，動態為物件加入額外職責。
* [Facade](https://java-design-patterns.com/patterns/facade/)：兩者都為複雜子系統提供簡化介面。Page Object 抽象化 UI 的複雜性。
* [Proxy](https://java-design-patterns.com/patterns/proxy/)：作為替代者或佔位者，也可用於 page object 的延遲初始化。

## 參考資料與致謝

* [Continuous Delivery: Reliable Software Releases through Build, Test, and Deployment Automation](https://amzn.to/4bjhTSK)
* [Selenium Design Patterns and Best Practices](https://amzn.to/4aofYv8)
* [Selenium Testing Tools Cookbook](https://amzn.to/3K1QxEN)
* [Page Object（Martin Fowler）](http://martinfowler.com/bliki/PageObject.html)
* [Page Objects（Selenium）](https://github.com/SeleniumHQ/selenium/wiki/PageObjects)
