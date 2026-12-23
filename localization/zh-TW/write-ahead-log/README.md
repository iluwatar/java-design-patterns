---
title: "Java Write-Ahead Log (WAL) Pattern：確保資料持久性與當機復原"
shortTitle: Write-Ahead Log
description: "了解 Java 中的 Write-Ahead Log (WAL) 設計模式。探索僅附加日誌如何保證資料庫引擎與分散式系統中的資料持久性與快速當機復原。"
category: Data Access
language: zh-TW
tag:
  - Data access
  - Storage
  - Fault tolerance
  - Transactions
  - Performance
---

## 別名

* Append-Only Log
* Redo Log
* Journaling

## Write-Ahead Log Pattern 的意圖

Write-Ahead Log (WAL) 設計模式確保資料庫引擎、分散式共識協定與交易系統中的資料持久性與系統可復原性。它強制執行嚴格的操作順序：任何狀態變更（例如新增、更新、刪除）都必須先循序寫入穩定儲存（磁碟）上的僅附加日誌檔，然後才能套用到主要資料庫狀態或記憶體中的儲存結構。

## Write-Ahead Log Pattern 的詳細說明與真實世界範例

真實世界範例

> 想像一位會計師管理公司的帳簿。在修改主要的財務彙總資產負債表之前，會計師立即將每一筆傳入交易逐行記錄到一本循序的實體日誌簿中。若中午停電或彙總資產負債表損壞，會計師可以重新打開實體日誌簿，從頭重播每一筆記錄的項目，並完美地重新計算最終財務狀態。

用白話來說

> Write-Ahead Log 透過在更新記憶體中的儲存之前，先將變更寫入快速的僅附加磁碟日誌檔，保證在系統突然當機期間不會遺失任何狀態變更。

Wikipedia 說

> 在電腦科學中，write-ahead logging (WAL) 是一系列在資料庫系統中提供原子性與持久性（ACID 屬性的其中兩項）的技術。在使用 WAL 的系統中，所有修改都會先寫入日誌，然後才被套用。通常 redo 與 undo 資訊都儲存在日誌中。

類別圖

```mermaid
classDiagram
    class OperationType {
        <<enumeration>>
        SET
        DELETE
        CHECKPOINT
    }

    class LogEntry {
        -long sequenceNumber
        -OperationType type
        -String key
        -String value
        +toLogString() String
        +fromLogString(String line)$ LogEntry
    }

    class WriteAheadLog {
        -File logFile
        -AtomicLong sequenceNumberCounter
        +append(OperationType type, String key, String value) LogEntry
        +readAll() List~LogEntry~
        +clear() void
    }

    class DatabaseStore {
        -WriteAheadLog wal
        -Map~String, String~ memTable
        +put(String key, String value) void
        +delete(String key) void
        +get(String key) String
        +checkpoint() void
        +simulateCrash() void
        +recover() void
    }

    DatabaseStore --> WriteAheadLog
    WriteAheadLog --> LogEntry
    LogEntry --> OperationType
```

## Java Write-Ahead Log Pattern 的程式範例

`WriteAheadLog` 類別管理對磁碟的僅附加循序寫入：

```java
public class WriteAheadLog {
  private final File logFile;
  private final AtomicLong sequenceNumberCounter = new AtomicLong(0);

  public synchronized LogEntry append(OperationType type, String key, String value) throws IOException {
    long nextSeq = sequenceNumberCounter.incrementAndGet();
    LogEntry entry = new LogEntry(nextSeq, type, key, value);

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
      writer.write(entry.toLogString());
      writer.newLine();
      writer.flush();
    }
    return entry;
  }
}
```

`DatabaseStore` 類別協調在修改其記憶體中的 `MemTable` 之前先寫入日誌：

```java
public class DatabaseStore {
  private final WriteAheadLog wal;
  private final Map<String, String> memTable = new HashMap<>();

  public synchronized void put(String key, String value) throws IOException {
    wal.append(OperationType.SET, key, value);
    memTable.put(key, value);
  }

  public synchronized void delete(String key) throws IOException {
    wal.append(OperationType.DELETE, key, null);
    memTable.remove(key);
  }

  public synchronized void recover() {
    memTable.clear();
    List<LogEntry> entries = wal.readAll();
    for (LogEntry entry : entries) {
      if (entry.getType() == OperationType.SET) {
        memTable.put(entry.getKey(), entry.getValue());
      } else if (entry.getType() == OperationType.DELETE) {
        memTable.remove(entry.getKey());
      }
    }
  }
}
```

`App` 類別示範初始化、寫入、當機模擬與 WAL 復原：

```java
@Slf4j
public class App {
  public static void main(String[] args) {
    try {
      File logFile = File.createTempFile("wal_demo", ".log");
      WriteAheadLog wal = new WriteAheadLog(logFile);
      DatabaseStore store = new DatabaseStore(wal);

      store.put("user:101", "Alice");
      store.put("user:102", "Bob");
      store.delete("user:103");

      // Simulating system crash where in-memory state is lost
      store.simulateCrash();

      // System reboot & recovery from WAL log replay
      store.recover();

      LOGGER.info("MemTable post recovery: {}", store.getMemTableSnapshot());
    } catch (IOException e) {
      LOGGER.error("Error running WAL demo", e);
    }
  }
}
```

程式輸出：

```text
15:45:00.100 [main] INFO com.iluwatar.writeaheadlog.App -- === 1. Initializing Storage Engine with WAL ===
15:45:00.105 [main] INFO com.iluwatar.writeaheadlog.WriteAheadLog -- WAL Entry appended & flushed to disk: LogEntry(sequenceNumber=1, type=SET, key=user:101, value=Alice)
15:45:00.106 [main] INFO com.iluwatar.writeaheadlog.DatabaseStore -- Applied SET operation to MemTable: user:101 = Alice
15:45:00.107 [main] INFO com.iluwatar.writeaheadlog.App -- === 3. Simulating Unexpected System Crash ===
15:45:00.108 [main] INFO com.iluwatar.writeaheadlog.DatabaseStore -- !!! SIMULATED SYSTEM CRASH: In-memory MemTable has been wiped !!!
15:45:00.109 [main] INFO com.iluwatar.writeaheadlog.App -- === 4. System Restart & Recovery from WAL ===
15:45:00.110 [main] INFO com.iluwatar.writeaheadlog.DatabaseStore -- Starting recovery process from WAL...
15:45:00.112 [main] INFO com.iluwatar.writeaheadlog.DatabaseStore -- Recovery completed. Replayed 5 log entries into MemTable.
15:45:00.113 [main] INFO com.iluwatar.writeaheadlog.App -- MemTable snapshot post recovery: {user:101=Alice, user:102=Bob Smith}
```

## 何時在 Java 中使用 Write-Ahead Log Pattern

* 建構需要 ACID 持久性保證的儲存引擎或鍵值資料儲存。
* 實作容錯的分散式共識協定（例如 Raft、Paxos）。
* 隨機磁碟 I/O 成本高昂的系統架構，允許循序的僅附加寫入以達到最大吞吐量。
* 需要在故障後可重播的訊息 broker 或事件串流。

## Java Write-Ahead Log Pattern 的真實世界應用

* **PostgreSQL / MySQL (InnoDB)：** 使用 WAL / Redo Log 進行當機復原與複寫。
* **SQLite：** Write-Ahead Logging 模式用於並行與原子提交。
* **Apache Cassandra / RocksDB：** 在更新 MemTable 之前，將變更附加到 CommitLog / WAL。
* **Apache Kafka / Raft：** 在分散式節點之間進行日誌複寫，以達成共識與狀態機複寫。

## Write-Ahead Log Pattern 的效益與取捨

效益：

* **高效能：** 循序磁碟寫入明顯比隨機磁碟更新快（例如直接更新 B-Tree）。
* **持久性與容錯：** 保證在系統突然當機期間，不會遺失任何已提交的交易。
* **復原簡單：** 重播有序的日誌記錄能確定性地還原確切的最後已知狀態。

取捨：

* **儲存負擔：** 日誌檔會隨時間增長，需要定期 checkpoint 與日誌截斷。
* **復原時間：** 沒有 checkpoint 的大型日誌檔可能導致啟動/復原時間緩慢。

## 相關 Java 設計模式

* [Event Sourcing](https://java-design-patterns.com/patterns/event-sourcing/)：將狀態變更擷取為一連串事件，類似於日誌重播。
* [Command](https://java-design-patterns.com/patterns/command/)：將請求封裝為物件，這些物件可以序列化為 WAL 項目。
* [Memento](https://java-design-patterns.com/patterns/memento/)：儲存狀態快照（checkpoint）以截斷日誌。

## 參考資料與致謝

* [Designing Data-Intensive Applications (Martin Kleppmann)](https://www.oreilly.com/library/view/designing-data-intensive-applications/9781491903063/)
* [PostgreSQL Documentation: Write-Ahead Logging (WAL)](https://www.postgresql.org/docs/current/wal-intro.html)
* [Raft Consensus Algorithm Paper](https://raft.github.io/)
