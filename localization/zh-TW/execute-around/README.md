---
title: "Java 的 Execute Around 模式：封裝執行前與執行後的步驟"
shortTitle: Execute Around
description: "透過詳細說明、實際範例與最佳實務，探索 Java 中的 Execute Around 模式。學習如何實作這個設計模式，以簡化資源管理。"
category: Behavioral
language: zh-TW
tag:
  - Closure
  - Code simplification
  - Encapsulation
  - Functional decomposition
  - Resource management
head:
  - - meta
    - name: keywords
      content:
---

## 又稱為

* Around Method Pattern（環繞方法模式）
* Resource Block Management（資源區塊管理）

## Execute Around 設計模式的意圖

實際的商業應用程式經常需要在商業方法呼叫之前與之後執行必要的操作。Java 中的 Execute Around 模式提供了一種封裝這些操作的方式，提升程式碼的可讀性與可重用性。

## 以實際範例詳細說明 Execute Around 模式

實際範例

> Execute Around 模式的實際比喻可以在租車的使用中找到。當你租一輛車時，租車公司會為你處理所有的準備工作（清潔車輛、加滿油、確保車況良好）與清理工作（辦理還車、檢查車輛是否有損壞、必要時重新加油）。身為顧客，你只需將車輛用於你的目的，不必擔心準備與清理。這種將主要操作周圍重複性任務抽象化的模式，與軟體中的 Execute Around 模式相似，其中資源的準備與清理由一個可重用的方法處理，讓主要邏輯能夠無縫執行。

簡單來說

> Execute Around 慣用法處理商業方法之前與之後的樣板程式碼。

[Stack Overflow](https://stackoverflow.com/questions/341971/what-is-the-execute-around-idiom) 的說法

> 基本上，這是一種模式，你撰寫一個方法來做那些總是需要做的事，例如資源配置與清理，並讓呼叫者傳入「我們想用這個資源做什麼」。

流程圖

![Execute Around 流程圖](./etc/execute-around-flowchart.png)

## Java 中 Execute Around 模式的程式範例

Execute Around 模式是一種在 Java 程式設計中廣泛使用的設計模式，用於管理資源的配置與釋放。它確保重要的準備與清理操作能在核心商業操作周圍可靠地執行。這個模式特別適用於資源管理，例如在 Java 應用程式中處理檔案、資料庫或網路連線。

需要提供一個類別來將文字字串寫入檔案。為了讓使用者方便，服務類別會自動開啟與關閉檔案。使用者只需指定什麼內容寫入哪個檔案。

`SimpleFileWriter` 類別實作了 Execute Around 慣用法。它接受 `FileWriterAction` 作為建構子引數，讓使用者指定什麼內容寫入檔案。

```java

@FunctionalInterface
public interface FileWriterAction {
    void writeFile(FileWriter writer) throws IOException;
}

@Slf4j
public class SimpleFileWriter {
    public SimpleFileWriter(String filename, FileWriterAction action) throws IOException {
        LOGGER.info("Opening the file");
        try (var writer = new FileWriter(filename)) {
            LOGGER.info("Executing the action");
            action.writeFile(writer);
            LOGGER.info("Closing the file");
        }
    }
}
```

以下程式碼示範如何使用 `SimpleFileWriter`。在寫入完成後，使用 `Scanner` 來印出檔案內容。

```java
  public static void main(String[] args) throws IOException {

    // create the file writer and execute the custom action
    FileWriterAction writeHello = writer -> writer.write("Gandalf was here");
    new SimpleFileWriter("testfile.txt", writeHello);

    // print the file contents
    try (var scanner = new Scanner(new File("testfile.txt"))) {
        while (scanner.hasNextLine()) {
            LOGGER.info(scanner.nextLine());
        }
    }
}
```

以下是主控台輸出。

```
21:18:07.185 [main] INFO com.iluwatar.execute.around.SimpleFileWriter - Opening the file
21:18:07.188 [main] INFO com.iluwatar.execute.around.SimpleFileWriter - Executing the action
21:18:07.189 [main] INFO com.iluwatar.execute.around.SimpleFileWriter - Closing the file
21:18:07.199 [main] INFO com.iluwatar.execute.around.App - Gandalf was here
```

## 何時在 Java 中使用 Execute Around 模式

何時在 Java 中使用 Execute Around 模式：

* 適用於需要重複進行準備與清理活動的情境，特別是在資源管理方面（例如檔案、網路連線、資料庫工作階段）。
* 非常適合確保在面對例外時能正確處理與清理資源，確保資源不會洩漏。
* 適用於任何 Java 應用程式，其中相同的準備與收尾步驟會圍繞著不同的核心功能執行。

## Java 中 Execute Around 模式的實際應用

在實際的 Java 應用程式中，Execute Around 模式應用於以下情境：

* Java 的 try-with-resources 陳述式，它確保資源在執行後被關閉，無論是否拋出例外。
* 像 Spring 這樣的框架，用於管理資料庫交易，其中會根據執行結果執行預先定義的清理或回復操作。

## Execute Around 模式的優點與取捨

在 Java 中實作 Execute Around 模式有幾個優點與取捨。

優點：

* 透過抽象化例行的準備與清理任務，減少樣板程式碼。
* 透過將商業邏輯與資源管理分離，提升程式碼的清晰度與可維護性。
* 透過自動處理資源清理（即使在錯誤情況下），確保穩健性。

取捨：

* 引入額外的抽象層，這可能增加複雜度，並對某些開發者而言遮蔽控制流程。
* 可能需要對 Java 中的閉包與函數式介面有更深入的理解。

## 相關的 Java 設計模式

* [Template Method](https://java-design-patterns.com/patterns/template-method/)：概念相似，但不同之處在於它使用繼承與抽象類別，而 Execute Around 通常使用介面與 lambda。
* [Decorator](https://java-design-patterns.com/patterns/decorator/)：同樣有在核心元件周圍加入功能的概念；可以擴充以動態地包裝額外的行為。

## 參考資料與致謝

* [Effective Java](https://amzn.to/4aDdWbs)
* [Java Design Patterns: A Hands-On Experience with Real-World Examples](https://amzn.to/3vUGApm)
* [Functional Programming in Java](https://amzn.to/3JUIc5Q)
