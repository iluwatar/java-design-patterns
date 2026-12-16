---
title: "Java 中介者模式：簡化複雜系統中的物件溝通"
shortTitle: 中介者
description: "了解中介者設計模式如何透過集中式中介者降低 Java 物件溝通的複雜度並提升系統可維護性，並探索範例與實作。"
category: Behavioral
language: zh-TW
tag:
  - Decoupling
  - Gang of Four
  - Messaging
  - Object composition
---

## 又稱為

* 控制器

## 中介者設計模式的目的

中介者設計模式旨在降低系統中多個物件或類別之間溝通的複雜度。它提供一個集中式的中介者類別來處理不同類別之間的互動，從而減少它們彼此之間的直接相依。

## 中介者模式的詳細說明與真實世界範例

真實世界範例

> 想像繁忙機場的空中交通管制系統，航管人員扮演中介者的角色。在這個情境中，許多飛機希望起飛、降落或在機場空域中航行。每位飛行員不直接與其他每位飛行員溝通（那可能造成混亂與潛在事故），所有溝通都經由航管人員。航管人員接收請求、處理請求，並給每位飛行員清楚、有條理的指示。這種集中式系統降低了溝通的複雜度，並確保機場運作管理的安全與效率。這與軟體中的中介者設計模式類似：由一個中央中介者類別處理並協調不同物件或系統之間的互動。

簡單來說

> 中介者迫使一組類別的溝通都經由一個中介物件流動，從而將它們解耦。

維基百科指出

> 在軟體工程中，中介者模式定義了一個物件，封裝一組物件如何互動。由於它能改變程式的執行行為，這個模式被視為行為型模式。在物件導向程式設計中，程式通常由許多類別組成。商業邏輯與運算分散在這些類別之間。然而，隨著程式加入更多類別，尤其是在維護和／或重構期間，這些類別之間的溝通問題可能變得更複雜。這使程式更難閱讀與維護。此外，修改程式也可能變得困難，因為任何變更都可能影響其他幾個類別的程式碼。使用中介者模式時，物件之間的溝通被封裝在中介者物件內。物件不再直接互相溝通，而是透過中介者溝通。這減少了溝通物件之間的相依，從而降低耦合。

循序圖

![中介者循序圖](./etc/mediator-sequence-diagram.png)

## Java 中介者模式的程式範例

在本範例中，中介者封裝了一組物件如何互動。它們不直接互相參照，而是使用中介者介面。

隊伍成員 `Rogue`、`Wizard`、`Hobbit` 與 `Hunter` 都繼承實作 `PartyMember` 介面的 `PartyMemberBase`。

```java
public interface PartyMember {

  void joinedParty(Party party);

  void partyAction(Action action);

  void act(Action action);
}

@Slf4j
public abstract class PartyMemberBase implements PartyMember {

  protected Party party;

  @Override
  public void joinedParty(Party party) {
    LOGGER.info("{} joins the party", this);
    this.party = party;
  }

  @Override
  public void partyAction(Action action) {
    LOGGER.info("{} {}", this, action.getDescription());
  }

  @Override
  public void act(Action action) {
    if (party != null) {
      LOGGER.info("{} {}", this, action);
      party.act(this, action);
    }
  }

  @Override
  public abstract String toString();
}

public class Rogue extends PartyMemberBase {

  @Override
  public String toString() {
    return "Rogue";
  }
}

// Wizard、Hobbit 與 Hunter 的實作方式類似
```

我們的中介者系統由 `Party` 介面及其實作組成。

```java
public interface Party {

  void addMember(PartyMember member);

  void act(PartyMember actor, Action action);
}

public class PartyImpl implements Party {

  private final List<PartyMember> members;

  public PartyImpl() {
    members = new ArrayList<>();
  }

  @Override
  public void act(PartyMember actor, Action action) {
    for (var member : members) {
      if (!member.equals(actor)) {
        member.partyAction(action);
      }
    }
  }

  @Override
  public void addMember(PartyMember member) {
    members.add(member);
    member.joinedParty(this);
  }
}
```

以下是展示中介者模式運作的範例。

```java
public static void main(String[] args) {

    // create party and members
    Party party = new PartyImpl();
    var hobbit = new Hobbit();
    var wizard = new Wizard();
    var rogue = new Rogue();
    var hunter = new Hunter();

    // add party members
    party.addMember(hobbit);
    party.addMember(wizard);
    party.addMember(rogue);
    party.addMember(hunter);

    // perform actions -> the other party members
    // are notified by the party
    hobbit.act(Action.ENEMY);
    wizard.act(Action.TALE);
    rogue.act(Action.GOLD);
    hunter.act(Action.HUNT);
}
```

以下是執行範例的主控台輸出。

```
14:05:15.081 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hobbit joins the party
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Wizard joins the party
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Rogue joins the party
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hunter joins the party
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hobbit spotted enemies
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Wizard runs for cover
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Rogue runs for cover
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hunter runs for cover
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Wizard tells a tale
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hobbit comes to listen
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Rogue comes to listen
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hunter comes to listen
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Rogue found gold
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hobbit takes his share of the gold
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Wizard takes his share of the gold
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hunter takes his share of the gold
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hunter hunted a rabbit
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Hobbit arrives for dinner
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Wizard arrives for dinner
14:05:15.083 [main] INFO com.iluwatar.mediator.PartyMemberBase -- Rogue arrives for dinner
```

## 何時在 Java 中使用中介者模式

在以下情況使用中介者模式

* 一組物件以定義明確但複雜的方式溝通，產生的相互相依缺乏結構且難以理解
* 重用某個物件很困難，因為它參照並與許多其他物件溝通
* 分散在數個類別之間的行為應該能在不大量建立子類別的情況下客製化

## 中介者模式的實際應用

* All scheduleXXX() methods of [java.util.Timer](http://docs.oracle.com/javase/8/docs/api/java/util/Timer.html)
* [java.util.concurrent.Executor#execute()](http://docs.oracle.com/javase/8/docs/api/java/util/concurrent/Executor.html#execute-java.lang.Runnable-)
* submit() and invokeXXX() methods of [java.util.concurrent.ExecutorService](http://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ExecutorService.html)
* scheduleXXX() methods of [java.util.concurrent.ScheduledExecutorService](http://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ScheduledExecutorService.html)
* [java.lang.reflect.Method#invoke()](http://docs.oracle.com/javase/8/docs/api/java/lang/reflect/Method.html#invoke-java.lang.Object-java.lang.Object...-)
* Java Message Service（JMS）使用中介者處理用戶端與伺服器之間的訊息交換。
* JavaBeans 屬性變更支援類別（java.beans.PropertyChangeSupport）扮演中介者，處理 bean 之間關於屬性變更的溝通。

## 中介者模式的優點與取捨

優點：

* 降低程式元件之間的耦合，促進更好的組織與更容易的維護。
* 集中控制。中介者模式集中控制邏輯，使其更容易理解與管理。

取捨：

* 中介者可能成為與系統中所有類別耦合的上帝物件，承擔過多責任與複雜度。

## 相關 Java 設計模式

* [觀察者](https://java-design-patterns.com/patterns/observer/)：經常一起使用，中介者模式可以使用觀察者模式通知各種物件狀態變更。中介者實際上扮演由觀察者管理的溝通管道。
* [外觀](https://java-design-patterns.com/patterns/facade/)：中介者簡化元件之間的溝通，類似外觀簡化子系統介面，但中介者的同事物件可以回傳溝通給中介者。
* [命令](https://java-design-patterns.com/patterns/command/)：命令在派送給接收者時可以經由中介，將請求封裝為物件。

## 參考資料與致謝

* [Design Patterns: Elements of Reusable Object-Oriented Software](https://amzn.to/3w0pvKI)
* [Head First Design Patterns: Building Extensible and Maintainable Object-Oriented Software](https://amzn.to/49NGldq)
