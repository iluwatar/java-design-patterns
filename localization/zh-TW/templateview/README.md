---
title: "Java 中的 Template View 模式：簡化動態網頁呈現"
shortTitle: Template View
description: "了解 Java 中的 Template View 設計模式，它透過分離靜態與動態內容來簡化網頁呈現。非常適合打造可重用且易於維護之 UI 元件的開發者。"
category: Behavioral
language: zh-TW
tag:
  - Abstraction
  - Code simplification
  - Decoupling
  - Extensibility
  - Gang of Four
  - Inheritance
  - Polymorphism
  - Reusability
---

## Template View 設計模式的意圖

將網頁（或檢視）的結構與靜態部分，與其動態內容分離。Template View 確保版面一致，同時允許不同類型的檢視保有彈性。

## Template View 模式的詳細說明與真實世界範例

真實世界範例

> 想像一個部落格網站，每篇貼文頁面都遵循相同的版面，包含頁首、頁尾與主要內容區。頁首與頁尾保持一致，而主要內容則因每篇部落格貼文而不同。Template View 模式將共用的版面（頁首與頁尾）封裝在基底類別中，同時將主要內容的呈現委派給子類別。

簡單來說

> Template View 模式提供一種在基底類別中定義一致版面的方式，同時讓子類別實作不同檢視的特定動態內容。

維基百科說

> Template View 雖然不是經典的 Gang of Four 模式，但與 Template Method 模式非常接近，只是專門應用於呈現網頁或檢視。它定義了呈現的骨架，將動態部分委派給子類別，同時保持結構一致。

流程圖

![Template View 模式流程圖](./etc/template-view-flowchart.png)

## Java 中 Template View 模式的程式範例

我們的範例涉及呈現不同類型的檢視（`HomePageView` 與 `ContactPageView`），它們具有由頁首、動態內容與頁尾組成的共通結構。

### 抽象基底類別：TemplateView

`TemplateView` 類別定義了呈現檢視的骨架。子類別提供呈現動態內容的實作。

```java
@Slf4j
public abstract class TemplateView {

  public final void render() {
    printHeader();
    renderDynamicContent();
    printFooter();
  }

  protected void printHeader() {
    LOGGER.info("Rendering header...");
  }

  protected abstract void renderDynamicContent();

  protected void printFooter() {
    LOGGER.info("Rendering footer...");
  }
}
```
### 具體類別：HomePageView
```java
@Slf4j
public class HomePageView extends TemplateView {

  @Override
  protected void renderDynamicContent() {
    LOGGER.info("Welcome to the Home Page!");
  }
}
```
### 具體類別：ContactPageView
```java
@Slf4j
public class ContactPageView extends TemplateView {

  @Override
  protected void renderDynamicContent() {
    LOGGER.info("Contact us at: contact@example.com");
  }
}
```
### 應用程式類別：App
`App` 類別示範如何使用 Template View 模式呈現不同的檢視。
```java
@Slf4j
public class App {

  public static void main(String[] args) {
    TemplateView homePage = new HomePageView();
    LOGGER.info("Rendering HomePage:");
    homePage.render();

    TemplateView contactPage = new ContactPageView();
    LOGGER.info("\nRendering ContactPage:");
    contactPage.render();
  }
}
```
## 程式輸出
```lessRendering HomePage:
Rendering header...
Welcome to the Home Page!
Rendering footer...

Rendering ContactPage:
Rendering header...
Contact us at: contact@example.com
Rendering footer...
```
## 何時在 Java 中使用 Template View 模式
- 當你想強制檢視呈現採用一致的結構，同時允許動態內容保有彈性時。
- 當你需要將靜態版面（頁首、頁尾）與檢視的動態部分（主要內容）分離時。
- 為了提升程式碼可重用性，並減少呈現邏輯中的重複。

## Template View 模式的優點與取捨
**優點：**
- 程式碼可重用性：將共用的版面邏輯集中在基底類別中。
- 可維護性：減少重複，讓更新更容易。
- 彈性：允許子類別自訂動態內容。

**取捨：**
- 類別數量增加：需要為每種類型的檢視建立獨立的類別。
- 設計額外負擔：對於檢視很少的簡單應用程式來說，可能過於複雜。

## 相關 Java 設計模式
- [Template Method](https://java-design-patterns.com/patterns/template-method/)：一種類似的模式，專注於定義骨架演算法，允許子類別實作特定步驟。
- [Strategy Pattern](https://java-design-patterns.com/patterns/strategy/)：提供在執行時期選擇動態行為的彈性，而不是將行為寫死在子類別中。
- [Decorator Pattern](https://java-design-patterns.com/patterns/decorator/)：可與 Template View 互補，動態地為檢視新增職責。

## Template View 模式的真實世界應用
- Spring MVC 與 Django 等 Web 框架使用此概念來一致地呈現檢視。
- WordPress 等 CMS 平台在佈景主題範本中遵循此模式，將版面與內容分離。

## 參考資料與致謝
- [Effective Java](https://amzn.to/4cGk2Jz)
- [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
- [Refactoring to Patterns](https://amzn.to/3VOO4F5)
- [Template Method Pattern](https://refactoring.guru/design-patterns/template-method)
- [Basics of Django: Model-View-Template (MVT) Architecture](https://angelogentileiii.medium.com/basics-of-django-model-view-template-mvt-architecture-8585aecffbf6)
