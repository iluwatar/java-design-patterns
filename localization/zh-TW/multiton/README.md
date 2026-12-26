---
title: "Java 中的 Multiton 模式：掌握進階的 Singleton 變體"
shortTitle: Multiton
description: "學習 Java 中的 Multiton 模式如何確保具名的唯一實例，並提供全域存取點。探索實作技巧與程式碼範例。"
category: Creational
language: zh-TW
tag:
  - Decoupling
  - Instantiation
  - Object composition
---

## 又稱為

* Singleton 的註冊表（Registry of Singletons）

## Multiton 設計模式的意圖

Java 中的 Multiton 模式確保一個類別只有具名的唯一實例，並提供存取它們的全域存取點。每個具名實例都透過一個唯一的鍵來存取，使它成為 Java 設計模式中不可或缺的一部分。

## Multiton 模式的詳細說明與真實世界範例

真實世界範例

> Multiton 模式的一個真實世界範例，是大型辦公室中的印表機管理系統。在這個情境中，辦公室有多台印表機，每台服務不同的部門。系統不是在每次收到列印請求時都建立一個新的印表機物件，而是使用 Multiton 模式，確保每個部門恰好有一個印表機實例。當列印請求來自某個特定部門時，系統會檢查印表機實例的註冊表，並取出該部門現有的印表機。如果該部門還沒有印表機，系統就會建立一台、將它註冊，然後回傳它。這能確保印表機資源得到有效管理，並避免為同一個部門不必要地建立多個印表機實例。

簡單來說

> Multiton 模式是 Singleton 模式的延伸，它提供了一種擁有具名唯一實例對照表（map）的方式，而不是只有單一實例。這使它成為有效管理具名實例的寶貴 Java 設計模式。

維基百科的說法

> 在軟體工程中，multiton 模式是一種將 singleton 模式一般化的設計模式。Singleton 只允許建立一個類別的一個實例，而 multiton 模式則允許受控地建立多個實例，並透過一個 map 來管理它們。

流程圖

![Multiton 流程圖](./etc/multiton-flowchart.png)

## Java 中 Multiton 模式的程式範例

在這篇教學中，我們將探索如何在 Java 中實作 Multiton 模式，涵蓋它的結構、好處，並提供程式碼範例。遵循這些實作技巧，你將能有效運用這個 Java 設計模式。

戒靈（Nazgûl），又稱為 ringwraiths 或九騎士（the Nine Riders），是索倫（Sauron）最可怕的僕人。根據定義，他們永遠有九位。

`Nazgul` 是 multiton 類別。

```java
public enum NazgulName {

    KHAMUL, MURAZOR, DWAR, JI_INDUR, AKHORAHIL, HOARMURATH, ADUNAPHEL, REN, UVATHA
}

public final class Nazgul {

    private static final Map<NazgulName, Nazgul> nazguls;

    @Getter
    private final NazgulName name;

    static {
        nazguls = new ConcurrentHashMap<>();
        nazguls.put(NazgulName.KHAMUL, new Nazgul(NazgulName.KHAMUL));
        nazguls.put(NazgulName.MURAZOR, new Nazgul(NazgulName.MURAZOR));
        nazguls.put(NazgulName.DWAR, new Nazgul(NazgulName.DWAR));
        nazguls.put(NazgulName.JI_INDUR, new Nazgul(NazgulName.JI_INDUR));
        nazguls.put(NazgulName.AKHORAHIL, new Nazgul(NazgulName.AKHORAHIL));
        nazguls.put(NazgulName.HOARMURATH, new Nazgul(NazgulName.HOARMURATH));
        nazguls.put(NazgulName.ADUNAPHEL, new Nazgul(NazgulName.ADUNAPHEL));
        nazguls.put(NazgulName.REN, new Nazgul(NazgulName.REN));
        nazguls.put(NazgulName.UVATHA, new Nazgul(NazgulName.UVATHA));
    }

    private Nazgul(NazgulName name) {
        this.name = name;
    }

    public static Nazgul getInstance(NazgulName name) {
        return nazguls.get(name);
    }
}
```

以下是我們存取 `Nazgul` 實例的方式。

```java
  public static void main(String[] args) {
    // eagerly initialized multiton
    LOGGER.info("Printing out eagerly initialized multiton contents");
    LOGGER.info("KHAMUL={}", Nazgul.getInstance(NazgulName.KHAMUL));
    LOGGER.info("MURAZOR={}", Nazgul.getInstance(NazgulName.MURAZOR));
    LOGGER.info("DWAR={}", Nazgul.getInstance(NazgulName.DWAR));
    LOGGER.info("JI_INDUR={}", Nazgul.getInstance(NazgulName.JI_INDUR));
    LOGGER.info("AKHORAHIL={}", Nazgul.getInstance(NazgulName.AKHORAHIL));
    LOGGER.info("HOARMURATH={}", Nazgul.getInstance(NazgulName.HOARMURATH));
    LOGGER.info("ADUNAPHEL={}", Nazgul.getInstance(NazgulName.ADUNAPHEL));
    LOGGER.info("REN={}", Nazgul.getInstance(NazgulName.REN));
    LOGGER.info("UVATHA={}", Nazgul.getInstance(NazgulName.UVATHA));

    // enum multiton
    LOGGER.info("Printing out enum-based multiton contents");
    LOGGER.info("KHAMUL={}", NazgulEnum.KHAMUL);
    LOGGER.info("MURAZOR={}", NazgulEnum.MURAZOR);
    LOGGER.info("DWAR={}", NazgulEnum.DWAR);
    LOGGER.info("JI_INDUR={}", NazgulEnum.JI_INDUR);
    LOGGER.info("AKHORAHIL={}", NazgulEnum.AKHORAHIL);
    LOGGER.info("HOARMURATH={}", NazgulEnum.HOARMURATH);
    LOGGER.info("ADUNAPHEL={}", NazgulEnum.ADUNAPHEL);
    LOGGER.info("REN={}", NazgulEnum.REN);
    LOGGER.info("UVATHA={}", NazgulEnum.UVATHA);
}
```

程式輸出：

```
15:16:10.597 [main] INFO com.iluwatar.multiton.App -- Printing out eagerly initialized multiton contents
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- KHAMUL=com.iluwatar.multiton.Nazgul@4141d797
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- MURAZOR=com.iluwatar.multiton.Nazgul@38cccef
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- DWAR=com.iluwatar.multiton.Nazgul@5679c6c6
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- JI_INDUR=com.iluwatar.multiton.Nazgul@27ddd392
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- AKHORAHIL=com.iluwatar.multiton.Nazgul@19e1023e
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- HOARMURATH=com.iluwatar.multiton.Nazgul@7cef4e59
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- ADUNAPHEL=com.iluwatar.multiton.Nazgul@64b8f8f4
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- REN=com.iluwatar.multiton.Nazgul@2db0f6b2
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- UVATHA=com.iluwatar.multiton.Nazgul@3cd1f1c8
15:16:10.600 [main] INFO com.iluwatar.multiton.App -- Printing out enum-based multiton contents
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- KHAMUL=KHAMUL
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- MURAZOR=MURAZOR
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- DWAR=DWAR
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- JI_INDUR=JI_INDUR
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- AKHORAHIL=AKHORAHIL
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- HOARMURATH=HOARMURATH
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- ADUNAPHEL=ADUNAPHEL
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- REN=REN
15:16:10.601 [main] INFO com.iluwatar.multiton.App -- UVATHA=UVATHA
```

## 何時在 Java 中使用 Multiton 模式

Java 中 Multiton 模式的使用情境

* 一個類別必須有具名實例，但每個唯一的鍵只能有一個實例。
* 需要全域存取這些實例，但不希望使用全域變數。
* 你想管理依鍵分類的共享資源。

## Java 中 Multiton 模式的真實世界應用

* 管理不同情境下的資料庫連線。
* 應用程式中不同環境的設定。

## Multiton 模式的好處與取捨

好處：

* 確保依鍵受控地存取實例。
* 透過將實例管理封裝在模式內，減少全域狀態的使用。

取捨：

* 如果管理不當，多個實例會增加記憶體用量。
* 如果實作時沒有考量執行緒安全，可能會產生並行方面的問題。

## 相關的 Java 設計模式

* [Singleton](https://java-design-patterns.com/patterns/singleton/)：Multiton 可以視為 Singleton 模式的延伸；Singleton 只允許一個類別有一個實例，Multiton 則允許每個鍵有一個實例。
* [Factory Method](https://java-design-patterns.com/patterns/factory-method/)：Multiton 使用一個方法來建立或取出實例，類似 Factory Method 控制物件建立的方式。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
