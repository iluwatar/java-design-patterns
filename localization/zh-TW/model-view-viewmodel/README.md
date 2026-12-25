---
title: "Java 中的 Model-View-ViewModel 模式：分離 UI 與邏輯，讓程式碼更乾淨"
shortTitle: Model-View-ViewModel
description: "認識 Java 中的 Model-View-ViewModel（MVVM）設計模式。了解它的好處、真實應用，以及它如何改善 UI 與業務邏輯的分離，打造可擴展且易維護的程式碼。"
category: Architectural
language: zh-TW
tag:
  - Architecture
  - Data binding
  - Decoupling
  - Presentation
  - Scalability
---

## 又稱為

* MVVM

## Model-View-ViewModel 設計模式的意圖

Java 中 Model-View-ViewModel（MVVM）模式的意圖，是將應用程式劃分為三個彼此連結的元件：Model、View 與 ViewModel，藉此在 UI 邏輯、呈現邏輯與業務邏輯之間提供清楚的[關注點分離](https://java-design-patterns.com/principles/#separation-of-concerns)。

## Model-View-ViewModel 模式的詳細說明與真實範例

真實範例

> 想像一個與 MVVM 模式類似的真實情境，就像籌辦一檔料理節目。在這個情境中：
>
> - **Model：** 代表食譜本身，包含烹調這道菜所需的食材與步驟。Model 純粹處理資料與備菜的規則，不關心這些資訊如何呈現給觀眾。
>
> - **View：** 就像料理節目拍攝的廚房布景，包含所有視覺元素，例如廚房的布局、食材的擺放位置與廚具。View 負責視覺呈現，以及觀眾如何看到烹調過程。
>
> - **ViewModel：** 就像料理節目的腳本，它解讀食譜（Model）並安排節目的流程。它告訴主廚（View）接下來要展示什麼、何時加入食材，以及如何回應替換食材這類變化。ViewModel 架起了食譜技術細節與主廚呈現之間的橋梁，確保觀眾能理解每一個步驟，而不必深入食譜本身的複雜內容。
>
> 在這個範例中，ViewModel 讓主廚能專注於烹調與和觀眾互動，而底層的食譜保持不變，促進了清楚的關注點分離。

簡單來說

> MVVM 設計模式將應用程式分離為三個不同的元件：Model，保存資料與業務邏輯；View，顯示使用者介面；以及 ViewModel，作為中介，將 Model 的資料綁定到 View。

Wikipedia 說

> Model–view–viewmodel（MVVM）是一種軟體架構模式，它讓圖形使用者介面（View）——不論是透過標記語言還是 GUI 程式碼——的開發，與業務邏輯或後端邏輯（Model）的開發分離，使 View 不依賴任何特定的 Model 平台。

架構圖

![Model-View-ViewModel 架構圖](./etc/mvvm-architecture-diagram.png)


## Java 中 Model-View-ViewModel 模式的程式範例

ViewModel 會保存業務邏輯，並將 Model 的資料公開給 View。

```java
public class BookViewModel {
  @WireVariable
  private List<Book> bookList;
  private Book selectedBook;
  private BookService bookService = new BookServiceImpl();
  
  public Book getSelectedBook() {
    return selectedBook;
  }

  @NotifyChange("selectedBook")
  public void setSelectedBook(Book selectedBook) {
    this.selectedBook = selectedBook;
  }

  public List<Book> getBookList() {
    return bookService.load();
  }
  
  /** Deleting a book.
   */
  @Command
  @NotifyChange({"selectedBook","bookList"})
  public void deleteBook() {
    if (selectedBook != null) {
      getBookList().remove(selectedBook);
      selectedBook = null;
    }
}
```

View 不會有任何邏輯，只有 UI 元素。

```xml
<zk>
<window title="List of Books" border="normal" width="600px" apply="org.zkoss.bind.BindComposer" viewModel="@id('vm') @init('com.iluwatar.model.view.viewmodel.BookViewModel')">
    <vbox hflex="true">
        <listbox model="@bind(vm.bookList)" selectedItem="@bind(vm.selectedBook)" height="400px" mold="paging">
            <listhead>
                <listheader label="Book Name"/>
                <listheader label="Author"/>               
            </listhead>
            <template name="model" var="book">
                <listitem >
                    <listcell label="@bind(book.name)"/>
                    <listcell label="@bind(book.author)"/>
                </listitem>
            </template>
        </listbox>
    </vbox>
    <toolbar>
        <button label="Delete" onClick="@command('deleteBook')" disabled="@load(empty vm.selectedBook)" />
    </toolbar>
    <hbox style="margin-top:20px" visible="@bind(not empty vm.selectedBook)">
		<vbox>
			<hlayout>
				Book Name : <label value="@bind(vm.selectedBook.name)" style="font-weight:bold"/>
			</hlayout>
			<hlayout>
				Book Author : <label value="@bind(vm.selectedBook.author)" style="font-weight:bold"/>
			</hlayout>
			<hlayout>
				Book Description : <label value="@bind(vm.selectedBook.description)" style="font-weight:bold"/>
			</hlayout>
		</vbox>
	</hbox>
</window>
</zk>
```

要部署這個範例，請進入 model-view-viewmodel 資料夾並執行：

* `mvn clean install`
* `mvn jetty:run -Djetty.http.port=9911`
* 開啟瀏覽器前往位址：http://localhost:9911/model-view-viewmodel/

## 何時在 Java 中使用 Model-View-ViewModel 模式

MVVM 適用於需要在使用者介面與底層業務邏輯之間清楚分離的應用程式，特別是在大型、資料驅動，且 UI 與業務邏輯會各自獨立變化的應用程式中。這使 Model-View-ViewModel 模式非常適合 Java 應用程式。

## Model-View-ViewModel 模式 Java 教學

* [Data Binding in Android (developer.android.com)](https://developer.android.com/codelabs/android-databinding#0)
* [Introduction to Model View View Model (MVVM) (GeeksforGeeks)](https://www.geeksforgeeks.org/introduction-to-model-view-view-model-mvvm/)
* [Patterns - WPF Apps With The Model-View-ViewModel Design Pattern (Microsoft)](https://docs.microsoft.com/en-us/archive/msdn-magazine/2009/february/patterns-wpf-apps-with-the-model-view-viewmodel-design-pattern)

## Model-View-ViewModel 模式在 Java 中的真實應用

* 廣泛用於桌面介面的 JavaFX 應用程式。
* 用於 Android 開發，搭配 DataBinding 與 LiveData 等函式庫實現反應式 UI 更新。
* ZK Framework [zkoss.org](https://www.zkoss.org/)
* KnockoutJS [knockoutjs.com](https://knockoutjs.com/)

## Model-View-ViewModel 模式的好處與取捨

好處：

* 由於業務邏輯與呈現邏輯解耦，可測試性提升。
* 維護與修改使用者介面更容易，且不會影響底層的資料模型。
* 若設計得夠通用，ViewModel 在不同 View 之間的再利用性更高。

取捨：

* 在較簡單的模式就足夠的小型應用程式中，複雜度會增加。
* 正確理解與套用此模式需要學習曲線。

## 相關的 Java 設計模式

* [MVC (Model-View-Controller)](https://java-design-patterns.com/patterns/model-view-controller/)：MVVM 可視為 MVC 的衍生模式，更強調綁定與解耦，其中 ViewModel 扮演中介的角色，與 MVC 中的 Controller 不同。
* [MVP (Model-View-Presenter)](https://java-design-patterns.com/patterns/model-view-presenter/)：與 MVVM 類似，但著重於由 Presenter 處理 UI 邏輯，使 MVVM 的 ViewModel 在直接操作 UI 方面更為被動。

## 參考資料與致謝

* [Android Programming: The Big Nerd Ranch Guide](https://amzn.to/3wBGG5o)
* [Pro JavaFX 8: A Definitive Guide to Building Desktop, Mobile, and Embedded Java Clients](https://amzn.to/4a8qcQ1)
