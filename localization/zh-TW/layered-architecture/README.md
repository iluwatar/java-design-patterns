---
title: "Java Layered Architecture Pattern：打造可擴展且易維護的應用程式"
shortTitle: Layered Architecture
description: "探索 Java 中的 Layered Architecture 設計模式。了解其效益、真實世界範例、使用情境，以及它如何提升企業應用程式的可維護性與可擴展性。"
category: Architectural
language: zh-TW
tag:
  - Abstraction
  - Decoupling
  - Enterprise patterns
  - Layered architecture
  - Scalability
---

## 別名

* N-Tier Architecture

## Layered Architecture 設計模式的意圖

Layered Architecture 設計模式有助於將應用程式組織成不同抽象層級的子任務群組，讓每一層都能獨立開發與維護。

## Layered Architecture Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像建造一棟現代高層建築，這就像在軟體開發中使用 Layered Architecture 設計模式。此模式讓每一層軟體，例如資料層、服務層與展示層，在保持獨立性的同時支援無縫互動，提升可維護性與可擴展性。正如建築分為地基、結構樓層、住宅樓層與屋頂等層次，各有特定功能，並以不同材料與技術建造，軟體應用程式也可以用類似方式組織。
>
> 在這個比喻中，地基代表資料層，負責管理資料庫操作。結構樓層類似服務層，包含業務邏輯與規則。住宅樓層對應展示層，處理使用者介面與互動。最後，屋頂可視為 API 層，讓外部系統能與應用程式溝通。
>
> 正如建築的每一層樓都是為了支撐上下層而建造，每一層軟體在保持一定獨立性的同時，也支援與相鄰層的無縫互動。這種結構讓維護與更新變得容易，例如翻新室內（展示層）而不影響底層結構（業務邏輯與資料層）。

用白話來說

> Layered Architecture pattern 將軟體組織成階層式的任務群組，每組封裝在不同的層中並彼此互動，讓維護、可擴展性與清楚的關注點分離更容易達成。

維基百科說

> 在軟體工程中，多層架構（通常稱為 n-tier 架構）或多層次架構是一種主從式架構，其中展示、應用程式處理與資料管理功能在物理上是分離的。

架構圖

![Layered Architecture 架構圖](./etc/layered-architecture-diagram.png)

## Java Layered Architecture Pattern 的程式範例

在資料層，我們放蛋糕的組成元件。`Cake` 由層與配料組成。

```java
@Entity
public class Cake {
  @Id
  @GeneratedValue
  private Long id;
  @OneToOne(cascade = CascadeType.REMOVE)
  private CakeTopping topping;
  @OneToMany(cascade = CascadeType.REMOVE, fetch = FetchType.EAGER)
  private Set<CakeLayer> layers;
}
```

服務層提供 `CakeBakingService`，方便存取蛋糕的各個面向。

```java
public interface CakeBakingService {
  void bakeNewCake(CakeInfo cakeInfo) throws CakeBakingException;
  List<CakeInfo> getAllCakes();
  void saveNewTopping(CakeToppingInfo toppingInfo);
  List<CakeToppingInfo> getAvailableToppings();
  void saveNewLayer(CakeLayerInfo layerInfo);
  List<CakeLayerInfo> getAvailableLayers();
}
```

在最上層，我們有負責渲染蛋糕的 `View`。

```java
public interface View {
  void render();
}
@Slf4j
public class CakeViewImpl implements View {
  private final CakeBakingService cakeBakingService;
  public CakeViewImpl(CakeBakingService cakeBakingService) {
    this.cakeBakingService = cakeBakingService;
  }
  public void render() {
    cakeBakingService.getAllCakes().forEach(cake -> LOGGER.info(cake.toString()));
  }
}
```

## 何時在 Java 中使用 Layered Architecture Pattern

此模式適合組織能劃分為多個群組的應用程式，其中每個群組都有特定角色或責任。它常見於企業應用程式，能簡化相依性、提升可維護性，並支援擴展與技術棧分離。

在以下情況使用 Layers 架構

* 你想清楚地將軟體責任劃分到程式的不同部分。
* 你想防止變更擴散到整個應用程式。
* 你想讓應用程式更易維護與測試。

## Java Layered Architecture Pattern 的真實世界應用

* 展示層、業務邏輯層與資料存取層明確分離的 Web 應用程式。
* 核心功能與介面應用程式及資料庫隔離的企業系統。

## Layered Architecture Pattern 的效益與取捨

效益

* 透過關注點分離提升可管理性
* 更容易更新或修改某一層而不影響其他層
* 促進功能重用。

取捨

* 層間互動可能帶來效能負擔
* 層管理的複雜度
* 設計有效層劃分的挑戰。

## 相關 Java 設計模式

* [Model-View-Controller](https://java-design-patterns.com/patterns/model-view-controller/)：透過將應用程式分為輸入、處理與輸出，共享關注點分離。Layered Architecture 通常在其展示層內實作 MVC。
* Service-Oriented Architecture (SOA)：兩種模式都強調模組化，但 SOA 更著重於可在不同系統間重用的分散式服務。

## 參考資料與致謝

* [Clean Architecture: A Craftsman's Guide to Software Structure and Design](https://amzn.to/3UoKkaR)
* [Java Design Pattern Essentials](https://amzn.to/4drLhHU)
* [Pattern-Oriented Software Architecture Volume 1: A System of Patterns](https://amzn.to/3xZ1ELU)
