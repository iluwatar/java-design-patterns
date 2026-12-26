---
title: "Java 的 Page Controller 模式：集中處理網頁邏輯，讓設計更乾淨"
shortTitle: Page Controller
description: "透過詳細範例探索 Java 的 Page Controller 設計模式。了解它如何處理 Web 應用程式的請求，並改善架構的組織方式。"
category: Architectural
language: zh-TW
tags:
  - API design
  - Business
  - Client-server
  - Decoupling
  - Enterprise patterns
  - Layered architecture
  - Presentation
  - Web development
---

## Page Controller 設計模式的意圖

Page Controller 模式旨在處理 Web 應用程式中針對特定頁面或動作的請求，處理輸入，並決定用來呈現回應的適當檢視（view）。

## Page Controller 模式的詳細說明與真實世界範例

真實世界範例

> 想像一間大型百貨公司，裡面有多個專門櫃位：顧客服務、退換貨、電子產品和服飾。每個櫃位都有一位專責人員，處理該部門的特定工作。
>
> 在這個比喻中，百貨公司就是 Web 應用程式，而每個專門櫃位代表一個 Page Controller。顧客服務櫃位（Page Controller）處理顧客的詢問，退換貨櫃位處理退貨與換貨，電子產品櫃位協助處理電子商品，服飾櫃位則管理與服飾相關的請求。每個櫃位獨立運作，滿足各自部門的特定需求，就像每個 Page Controller 處理 Web 應用程式中針對特定頁面或動作的請求一樣。

簡單來說

> Page Controller 模式處理 Java Web 應用程式中針對特定頁面或動作的請求，處理輸入、執行商業邏輯，並決定用來呈現回應的適當檢視，從而改善回應處理與系統架構。

架構圖

![Page Controller 架構圖](./etc/page-controller-architecture-diagram.png)

## Java 中 Page Controller 模式的程式範例

Page Controller 設計模式是一種用於 Web 開發的模式，網站的每個頁面都關聯到一個稱為控制器（controller）的類別或函式。控制器處理該頁面的 HTTP 請求，並決定要使用哪個模型（model）與檢視。它主要用於 MVC（Model-View-No-Controller）架構中，Java 的 Page Controller 模式能與現有的企業框架無縫整合。

在提供的程式碼中，我們有一個使用 Java Spring Boot 實作 Page Controller 模式的範例。讓我們拆解來看：

1. **SignupController**：這是註冊頁面的 Page Controller。它處理「/signup」路徑的 HTTP GET 與 POST 請求。GET 請求回傳註冊頁面，POST 請求則處理註冊表單並重新導向到使用者頁面。

```java
@Controller
@Component
public class SignupController {
  SignupView view = new SignupView();

  @GetMapping("/signup")
  public String getSignup() {
    return view.display();
  }

  @PostMapping("/signup")
  public String create(SignupModel form, RedirectAttributes redirectAttributes) {
    redirectAttributes.addAttribute("name", form.getName());
    redirectAttributes.addAttribute("email", form.getEmail());
    redirectAttributes.addFlashAttribute("userInfo", form);
    return view.redirect(form);
  }
}
```

2. **UserController**：這是另一個 Page Controller，這次是使用者頁面的。它處理「/user」路徑的 HTTP GET 請求，回傳使用者頁面。

```java
@Slf4j
@Controller
public class UserController {
  UserView view = new UserView();

  @GetMapping("/user")
  public String getUserPath(SignupModel form, Model model) {
    model.addAttribute("name", form.getName());
    model.addAttribute("email", form.getEmail());
    return view.display(form);
  }
}
```

3. **SignupModel 與 UserModel**：這些是控制器使用的資料模型。它們保存要顯示在頁面上的資料。

```java
@Component
@Getter
@Setter
public class SignupModel {
  private String name;
  private String email;
  private String password;
}

@Getter
@Setter
public class UserModel {
  private String name;
  private String email;
}
```

4. **SignupView 與 UserView**：這些是控制器使用的檢視。它們決定資料如何呈現給使用者。

```java
@Slf4j
public class SignupView {
  public String display() {
    return "/signup";
  }

  public String redirect(SignupModel form) {
    return "redirect:/user";
  }
}

@Slf4j
public class UserView {
  public String display(SignupModel user) {
    return "/user";
  }
}
```

在這個範例中，控制器（`SignupController` 與 `UserController`）就是 Page Controller。它們處理各自頁面的 HTTP 請求，並決定要使用哪個模型與檢視。模型（`SignupModel` 與 `UserModel`）保存頁面的資料，檢視（`SignupView` 與 `UserView`）則決定這些資料如何呈現。這種關注點分離讓程式碼更容易管理與維護。

## 何時在 Java 中使用 Page Controller 模式

* 開發 Web 應用程式，且每個頁面或動作都需要特定處理時。
* 希望將請求處理邏輯與檢視呈現邏輯分離時。
* 在不同層（控制器、檢視）之間需要清楚的關注點分離的情境中。

## Java 中 Page Controller 模式的真實世界應用

* Spring MVC（Java）
* Apache Struts
* JSF（JavaServer Faces）

## Page Controller 模式的優點與取捨

優點：

* [關注點分離](https://java-design-patterns.com/principles/#separation-of-concerns)：清楚地將控制器邏輯與檢視分離，讓應用程式更容易管理與維護。
* 可重用性：共通邏輯可以在多個控制器之間重用，減少程式碼重複。
* 可測試性：控制器可以獨立於檢視進行測試，提升單元測試覆蓋率。

取捨：

* 複雜度：可能增加應用程式結構的複雜度，需要仔細的組織與文件說明。
* 額外負擔：由於額外的抽象層與處理，可能帶來效能負擔。

## 相關的 Java 設計模式

* [Front Controller](https://java-design-patterns.com/patterns/front-controller/)：經常與 Page Controller 一起使用，處理身分驗證與記錄等共通的前處理邏輯。
* View Helper：與 Page Controller 並行運作，協助準備檢視，通常處理格式化與其他呈現邏輯。
* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：Page Controller 是 MVC 架構的基本組成部分，扮演控制器的角色。

## 參考資料與致謝

* [Core J2EE Patterns: Best Practices and Design Strategies](https://amzn.to/4cAbDap)
* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Page Controller (Martin Fowler)](https://www.martinfowler.com/eaaCatalog/pageController.html)
