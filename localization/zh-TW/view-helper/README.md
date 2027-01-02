---
title: "Java 中的 View Helper 模式：簡化 MVC 應用程式中的呈現邏輯"
shortTitle: View Helper
description: "探索 Java 中的 View Helper 設計模式，這是一項強大的技術，可在以 MVC 為基礎的 Web 應用程式中，將與檢視相關的邏輯與商業邏輯分離。此模式透過將複雜的 UI 操作委派給可重用的輔助元件，提升可維護性、可重用性與可測試性。非常適合希望讓檢視保持乾淨、專注於呈現的開發者。"
category: Architectural
language: zh-TW
tag:
    - Architecture
    - Presentation
    - Decoupling
    - Code reuse
---

## View Helper 設計模式的意圖
View Helper 設計模式透過將複雜的 UI 任務——例如格式化或條件式顯示——委派給可重用的輔助元件，將呈現邏輯從檢視中分離出來。這能讓檢視保持乾淨、促進重用，並符合 MVC 將檢視與商業邏輯的關注點分離的原則。

## 詳細說明與真實世界類比
真實世界範例
> 想像你正在為一場商業簡報製作投影片。你專注於安排投影片、選擇版面配置，以及講述故事。但對於調整圖片大小、格式化圖表，或將資料轉換成視覺形式等任務，你會使用能自動化這些部分的工具或範本。
>
> 在這個類比中，你就是檢視（view），而工具／範本就是輔助者（helper）。它們在幕後處理繁重的工作，讓你能專注於呈現。同樣地，在 View Helper 模式中，檢視將邏輯繁重的任務——例如格式化或條件式顯示資料——委派給輔助類別，讓檢視層保持乾淨並專注於呈現。

### 簡單來說
> View Helper 模式的重點是透過將任何邏輯——例如格式化、計算或決策——移到獨立的輔助類別中，讓你的 UI 程式碼保持乾淨。與其把所有邏輯塞進 HTML 或範本檔案，不如將它委派給輔助者，讓檢視只專注於顯示最終結果。

### 循序圖
![View Helper 循序圖](etc/view-helper-sequence-diagram.png)

## Java 中 View Helper 模式的程式範例
原始領域物件
```java
public record Product(String name, BigDecimal price, LocalDate releaseDate, boolean discounted) {}
```

用於顯示的檢視模型物件
```java
public record ProductViewModel(String name, String price, String releasedDate) {}
```

View Helper 將資料格式化以供顯示
```java
class ProductViewHelper implements ViewHelper<Product, ProductViewModel> {
  
  private static final String DISCOUNT_TAG = " (ON SALE)";
  
  public ProductViewModel prepare(Product product) {
    var displayName = product.name() + (product.discounted() ? DISCOUNT_TAG : "");
    var priceWithCurrency = NumberFormat.getCurrencyInstance(US).format(product.price());
    var formattedDate = product.releaseDate().format(ISO_DATE);

    return new ProductViewModel(displayName, priceWithCurrency, formattedDate);
  }
}
```

檢視呈現格式化後的資料
```java
public class ConsoleProductView implements View<ProductViewModel> {
  
  @Override
  public void render(ProductViewModel productViewModel) {
    LOGGER.info(productViewModel.toString());
  }
}
```
`App.java` 類別模擬 View Helper 模式在真實應用程式中的運作方式。它從一個包含未格式化資料的原始 `Product` 物件開始。
接著它會：
1. 初始化一個輔助者（`ProductViewHelper`），將產品資料格式化以供顯示。
1. 建立一個檢視（`ConsoleProductView`）來呈現格式化後的資料。
1. 使用一個控制器（`ProductController`）來協調原始資料、輔助邏輯與檢視呈現之間的流程。

最後，它透過將產品傳給控制器來模擬使用者請求，控制器使用輔助者準備檢視模型，並使用檢視將其顯示出來。這展現了資料、呈現邏輯與呈現之間乾淨的分離。

## 何時在 Java 中使用 View Helper 模式
當你的檢視層開始包含格式化資料、套用條件式樣式，或為了顯示而轉換領域物件等邏輯時，使用 View Helper 模式。它特別適用於 MVC 架構，讓你能讓檢視保持乾淨並專注於呈現，同時將不簡單的呈現邏輯委派給可重用的輔助類別。此模式有助於提升應用程式 UI 層的可維護性、可測試性與關注點分離。

## View Helper 模式在 Java 中的真實世界應用
View Helper 模式廣泛用於遵循 MVC 架構的 Web 框架中。在以 Java 為基礎的 Web 應用程式（例如 JSP、Spring MVC）中，常見做法是使用輔助類別或工具方法，在呈現檢視之前格式化日期、貨幣，或套用條件邏輯。Thymeleaf 或 JSF 等技術通常依賴自訂標籤或運算式輔助者來達到相同效果。

## 優點與取捨
優點：
* 關注點分離：透過將邏輯移到專門的輔助者中，讓檢視範本保持乾淨。
* 可重用性：常見的格式化與顯示邏輯可以在多個檢視之間重複使用。
* 可維護性提升：更容易更新呈現邏輯，而不必碰觸檢視。
* 可測試性：輔助者可以獨立於 UI 層進行單元測試。

取捨：
* 複雜度增加：引入額外的類別，對於非常簡單的檢視可能顯得不必要。
* 過度使用風險：過度使用輔助者可能讓邏輯分散在許多檔案中，使行為更難追蹤。
* 緊密耦合風險：如果設計不夠謹慎，輔助者可能與特定檢視或資料格式緊密耦合。

## 相關的 Java 設計模式
* [Model-View-Controller (MVC)](https://java-design-patterns.com/patterns/model-view-controller/)：View Helper 透過將邏輯從檢視卸載到輔助類別，支援 MVC 中的檢視（View）層。
* [Template Method](https://java-design-patterns.com/patterns/template-method/)：可以組織呈現或資料轉換的步驟，由輔助者處理特定的格式化任務。
* [Data Transfer Object (DTO)](https://java-design-patterns.com/patterns/data-transfer-object/)：當傳輸需要在顯示前格式化的原始資料時，常與 View Helper 一起使用。

## 參考資料與致謝
* [Core J2EE Patterns: View Helper.](https://www.oracle.com/java/technologies/viewhelper.html)
