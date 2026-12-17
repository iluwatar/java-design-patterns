---
title: "Java 備忘錄模式：保存物件狀態以支援復原操作"
shortTitle: 備忘錄
description: "了解如何在 Java 中實作備忘錄設計模式，在不破壞封裝的情況下擷取並還原物件狀態。非常適合應用程式的復原功能。"
category: Behavioral
language: zh-TW
tag:
  - Encapsulation
  - Gang of Four
  - Memory management
  - Object composition
  - State tracking
  - Undo
---

## 又稱為

* 快照
* 權杖

## 備忘錄設計模式的目的

Java 中的備忘錄設計模式讓開發者能在不破壞封裝的情況下，擷取並還原物件的內部狀態。

## 備忘錄模式的詳細說明與真實世界範例

真實世界範例

> 文字編輯器應用程式可以利用 Java 中的備忘錄設計模式來啟用復原與重做功能。每次變更時都將文件的目前狀態擷取為一個備忘錄，應用程式就能輕鬆將文件還原到任何先前狀態。快照儲存在歷史清單中。當使用者點擊復原按鈕時，編輯器會將文件還原到最近一個備忘錄所保存的狀態。這個過程讓使用者能回到文件的先前版本，而不暴露或改變編輯器的內部資料結構。

簡單來說

> 備忘錄模式擷取物件的內部狀態，讓物件在任何時間點都容易儲存與還原。

維基百科指出

> 備忘錄模式是一種軟體設計模式，提供將物件還原到先前狀態的能力（透過回復來復原）。

循序圖

![備忘錄循序圖](./etc/memento-sequence-diagram.png)

## Java 備忘錄模式的程式範例

在我們的占星應用程式中，我們使用備忘錄模式擷取並還原星體物件的狀態。每個狀態都保存為一個備忘錄，讓我們能依需要回到先前狀態。

首先定義我們能處理的星體類型。

```java
public enum StarType {
  SUN("sun"),
  RED_GIANT("red giant"),
  WHITE_DWARF("white dwarf"),
  SUPERNOVA("supernova"),
  DEAD("dead star");
  // ...
}
```

接著直接看核心部分。以下是 `Star` 類別，以及我們需要操作的備忘錄。請特別注意 `getMemento` 與 `setMemento` 方法。

```java
public interface StarMemento {
}

public class Star {

    private StarType type;
    private int ageYears;
    private int massTons;

    public Star(StarType startType, int startAge, int startMass) {
        this.type = startType;
        this.ageYears = startAge;
        this.massTons = startMass;
    }

    public void timePasses() {
        ageYears *= 2;
        massTons *= 8;
        switch (type) {
            case RED_GIANT -> type = StarType.WHITE_DWARF;
            case SUN -> type = StarType.RED_GIANT;
            case SUPERNOVA -> type = StarType.DEAD;
            case WHITE_DWARF -> type = StarType.SUPERNOVA;
            case DEAD -> {
                ageYears *= 2;
                massTons = 0;
            }
            default -> {
            }
        }
    }

    StarMemento getMemento() {
        var state = new StarMementoInternal();
        state.setAgeYears(ageYears);
        state.setMassTons(massTons);
        state.setType(type);
        return state;
    }

    void setMemento(StarMemento memento) {
        var state = (StarMementoInternal) memento;
        this.type = state.getType();
        this.ageYears = state.getAgeYears();
        this.massTons = state.getMassTons();
    }

    @Override
    public String toString() {
        return String.format("%s age: %d years mass: %d tons", type.toString(), ageYears, massTons);
    }

    private static class StarMementoInternal implements StarMemento {

        private StarType type;
        private int ageYears;
        private int massTons;

        // setter 與 getter ->
        // ...
    }
}
```

最後，以下是我們如何使用備忘錄儲存與還原星體狀態。

```java
public static void main(String[] args) {
    var states = new Stack<StarMemento>();

    var star = new Star(StarType.SUN, 10000000, 500000);
    LOGGER.info(star.toString());
    states.add(star.getMemento());
    star.timePasses();
    LOGGER.info(star.toString());
    states.add(star.getMemento());
    star.timePasses();
    LOGGER.info(star.toString());
    states.add(star.getMemento());
    star.timePasses();
    LOGGER.info(star.toString());
    states.add(star.getMemento());
    star.timePasses();
    LOGGER.info(star.toString());
    while (!states.isEmpty()) {
        star.setMemento(states.pop());
        LOGGER.info(star.toString());
    }
}
```

程式輸出：

```
14:09:15.878 [main] INFO com.iluwatar.memento.App -- sun age: 10000000 years mass: 500000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- red giant age: 20000000 years mass: 4000000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- white dwarf age: 40000000 years mass: 32000000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- supernova age: 80000000 years mass: 256000000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- dead star age: 160000000 years mass: 2048000000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- supernova age: 80000000 years mass: 256000000 tons
14:09:15.880 [main] INFO com.iluwatar.memento.App -- white dwarf age: 40000000 years mass: 32000000 tons
14:09:15.881 [main] INFO com.iluwatar.memento.App -- red giant age: 20000000 years mass: 4000000 tons
14:09:15.881 [main] INFO com.iluwatar.memento.App -- sun age: 10000000 years mass: 500000 tons
```

## 何時在 Java 中使用備忘錄模式

在以下情況使用備忘錄模式

* 你需要在 Java 中擷取物件的狀態並在之後還原，而不暴露其內部結構。這對維持封裝與簡化物件狀態管理至關重要。
* 直接取得狀態的介面會暴露實作細節並破壞物件的封裝。

## 備忘錄模式的實際應用

備忘錄模式用於各種 Java 應用程式，包括可以回到先前狀態的 java.util.Date 與 java.util.Calendar 類別。它也常見於文字編輯器與圖形編輯器的復原機制。

## 備忘錄模式的優點與取捨

優點：

* 保存封裝邊界。
* 簡化原發者（originator），使其不需要直接管理版本歷史或復原功能。

取捨：

* 如果保存大量狀態，記憶體成本可能很高。
* 必須謹慎管理備忘錄的生命週期，以避免記憶體洩漏。

## 相關 Java 設計模式

* [命令](https://java-design-patterns.com/patterns/command/)：經常一起使用；命令將復原操作所需的狀態儲存在備忘錄中。
* [原型](https://java-design-patterns.com/patterns/prototype/)：備忘錄可以使用原型方式儲存狀態。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
