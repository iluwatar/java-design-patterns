---
title: "Java 中的 Tolerant Reader 模式：提升 API 韌性與相容性"
shortTitle: Tolerant Reader
description: "了解 Tolerant Reader 模式如何透過忽略無法辨識的資料，提升 API 的韌性，確保向後相容並實現無縫整合。透過範例與最佳實務，學習如何實作這種穩健的通訊機制。"
category: Resilience
language: zh-TW
tag:
  - API design
  - Decoupling
  - Fault tolerance
  - Integration
---

## 又稱為

* Lenient Consumer

## Tolerant Reader 設計模式的意圖

Tolerant Reader 模式透過有策略地忽略無法辨識的元素，提升系統面對資料結構變更時的韌性，促進穩健的 API 設計。

## 以實際範例詳細說明 Tolerant Reader 模式

實際範例

> 想像一個將信件與包裹遞送給收件人的郵政系統。在這個系統中，無論信封或包裹上可能有額外的資訊或貼紙，郵務人員都會遞送郵件。如果包裹上有郵政系統無法辨識的額外標籤或指示，郵務人員會忽略這些內容，只專注於地址等必要資訊。這種做法確保即使寄件人使用不同的格式或包含不必要的細節，遞送流程仍能正常運作；這就如同軟體中的 Tolerant Reader 模式，透過忽略無法辨識的資料元素來維持功能與相容性。

簡單來說

> 利用 Tolerant Reader 模式，在服務之間建立穩健且具韌性的通訊，確保資料相容性與整合。

[Robustness Principle](https://java-design-patterns.com/principles/#robustness-principle) 說道

> 對自己所做的事要保守，對從他人那裡接受的事物要寬容。

循序圖

![Tolerant Reader 循序圖](./etc/tolerant-reader-sequence-diagram.png)

## Java 中 Tolerant Reader 模式的程式範例

我們將 `RainbowFish` 物件持久化到檔案中，之後需要將它們還原。問題在於 `RainbowFish` 資料結構有版本之分，並且會隨時間演進。新版的 `RainbowFish` 也需要能夠還原舊版本。

以下是具版本之分的 `RainbowFish`。請注意，第二個版本引入了額外的屬性。

```java
@Getter
@RequiredArgsConstructor
public class RainbowFish implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final int age;
    private final int lengthMeters;
    private final int weightTons;
}
```

```java
@Getter
public class RainbowFishV2 extends RainbowFish {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean sleeping;
    private boolean hungry;
    private boolean angry;

    public RainbowFishV2(String name, int age, int lengthMeters, int weightTons) {
        super(name, age, lengthMeters, weightTons);
    }

    public RainbowFishV2(String name, int age, int lengthMeters, int weightTons, boolean sleeping,
                         boolean hungry, boolean angry) {
        this(name, age, lengthMeters, weightTons);
        this.sleeping = sleeping;
        this.hungry = hungry;
        this.angry = angry;
    }
}
```

接著我們引入 `RainbowFishSerializer`。這個類別實作了 Tolerant Reader 模式。

```java
@NoArgsConstructor
public final class RainbowFishSerializer {

    public static void writeV1(RainbowFish rainbowFish, String filename) throws IOException {
        var map = Map.of(
                "name", rainbowFish.getName(),
                "age", String.format("%d", rainbowFish.getAge()),
                "lengthMeters", String.format("%d", rainbowFish.getLengthMeters()),
                "weightTons", String.format("%d", rainbowFish.getWeightTons())
        );

        try (var fileOut = new FileOutputStream(filename);
             var objOut = new ObjectOutputStream(fileOut)) {
            objOut.writeObject(map);
        }
    }

    public static void writeV2(RainbowFishV2 rainbowFish, String filename) throws IOException {
        var map = Map.of(
                "name", rainbowFish.getName(),
                "age", String.format("%d", rainbowFish.getAge()),
                "lengthMeters", String.format("%d", rainbowFish.getLengthMeters()),
                "weightTons", String.format("%d", rainbowFish.getWeightTons()),
                "angry", Boolean.toString(rainbowFish.getAngry()),
                "hungry", Boolean.toString(rainbowFish.getHungry()),
                "sleeping", Boolean.toString(rainbowFish.getSleeping())
        );

        try (var fileOut = new FileOutputStream(filename);
             var objOut = new ObjectOutputStream(fileOut)) {
            objOut.writeObject(map);
        }
    }

    public static RainbowFish readV1(String filename) throws IOException, ClassNotFoundException {
        Map<String, String> map;

        try (var fileIn = new FileInputStream(filename);
             var objIn = new ObjectInputStream(fileIn)) {
            map = (Map<String, String>) objIn.readObject();
        }

        return new RainbowFish(
                map.get("name"),
                Integer.parseInt(map.get("age")),
                Integer.parseInt(map.get("lengthMeters")),
                Integer.parseInt(map.get("weightTons"))
        );
    }
}
```

最後，以下是完整範例的實際運作。

```java
public static void main(String[] args) throws IOException, ClassNotFoundException {
    // Write V1
    var fishV1 = new RainbowFish("Zed", 10, 11, 12);
    LOGGER.info("fishV1 name={} age={} length={} weight={}", fishV1.getName(),
            fishV1.getAge(), fishV1.getLengthMeters(), fishV1.getWeightTons());
    RainbowFishSerializer.writeV1(fishV1, "fish1.out");
    // Read V1
    var deserializedRainbowFishV1 = RainbowFishSerializer.readV1("fish1.out");
    LOGGER.info("deserializedFishV1 name={} age={} length={} weight={}",
            deserializedRainbowFishV1.getName(), deserializedRainbowFishV1.getAge(),
            deserializedRainbowFishV1.getLengthMeters(), deserializedRainbowFishV1.getWeightTons());
    // Write V2
    var fishV2 = new RainbowFishV2("Scar", 5, 12, 15, true, true, true);
    LOGGER.info(
            "fishV2 name={} age={} length={} weight={} sleeping={} hungry={} angry={}",
            fishV2.getName(), fishV2.getAge(), fishV2.getLengthMeters(), fishV2.getWeightTons(),
            fishV2.isHungry(), fishV2.isAngry(), fishV2.isSleeping());
    RainbowFishSerializer.writeV2(fishV2, "fish2.out");
    // Read V2 with V1 method
    var deserializedFishV2 = RainbowFishSerializer.readV1("fish2.out");
    LOGGER.info("deserializedFishV2 name={} age={} length={} weight={}",
            deserializedFishV2.getName(), deserializedFishV2.getAge(),
            deserializedFishV2.getLengthMeters(), deserializedFishV2.getWeightTons());
}
```

程式輸出：

```
15:38:00.602 [main] INFO com.iluwatar.tolerantreader.App -- fishV1 name=Zed age=10 length=11 weight=12
15:38:00.618 [main] INFO com.iluwatar.tolerantreader.App -- deserializedFishV1 name=Zed age=10 length=11 weight=12
15:38:00.618 [main] INFO com.iluwatar.tolerantreader.App -- fishV2 name=Scar age=5 length=12 weight=15 sleeping=true hungry=true angry=true
15:38:00.619 [main] INFO com.iluwatar.tolerantreader.App -- deserializedFishV2 name=Scar age=5 length=12 weight=15
```

## 何時在 Java 中使用 Tolerant Reader 模式

* 當你的系統從不斷演進的外部來源取用資料時，套用 Tolerant Reader 模式，以維持效率與資料完整性。
* 適用於 API 設計中需要向後相容的情況。
* 適合不同系統交換資料並各自獨立演進的整合情境。

## Tolerant Reader 模式在 Java 中的實際應用

* 會跳過未知元素的 JSON 或 XML 解析器。
* 在微服務架構中與多個服務版本互動的 API 用戶端。

## Tolerant Reader 模式的優點與取捨

優點：

* 提升系統的穩健性與彈性。
* 允許分散式系統中的生產者與消費者各自獨立演進。
* 透過實現向後相容，簡化版本管理。

取捨：

* 如果重要資料被忽略，可能導致無聲的失敗。
* 由於資料缺失或無法辨識，可能使除錯與問題追蹤變得複雜。

## 相關的 Java 設計模式

* [Adapter](https://java-design-patterns.com/patterns/adapter/)：兩種模式都處理資料轉換與整合，但 Adapter 模式專注於轉換介面，而 Tolerant Reader 專注於忽略無法辨識的資料。
* [Facade](https://java-design-patterns.com/patterns/facade/)：簡化與複雜系統的互動，類似於 Tolerant Reader 透過忽略無關資料來簡化資料取用。
* [Strategy](https://java-design-patterns.com/patterns/strategy/)：可與 Tolerant Reader 結合使用，動態切換不同的資料處理策略。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Patterns of Enterprise Application Architecture](https://amzn.to/3WfKBPR)
* [Service Design Patterns: Fundamental Design Solutions for SOAP/WSDL and RESTful Web Services](https://amzn.to/4dNIfOx)
* [Tolerant Reader (Martin Fowler)](http://martinfowler.com/bliki/TolerantReader.html)
