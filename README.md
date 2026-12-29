# BachDB

**BachDB** is an educational relational database engine being built from scratch in Java. The project explores the internal components that make a database work, starting with persistent key-value storage and gradually progressing toward page-based storage, indexing, SQL execution, and transaction management.

The name *BachDB* is inspired by classical music.

> **Project status:** Early development — Phase 1 (Persistent Key-Value Storage).
>
> This is an ongoing learning project, not a production-ready database.

## Current implementation

The first milestone establishes a small persistent key-value store with three main components:

- **`Entry`** — represents a state-changing operation (`SET` or `DELETE`).
- **`LogManager`** — appends operations to a persistent log file and reads logged entries.
- **`KeyValueStore`** — maintains the latest key-value state in memory using a Java `HashMap`.
- **`Database`** — coordinates the in-memory store and log manager, exposes the database API, and rebuilds the in-memory state by replaying the log when the database is opened.

### Supported operations

| Operation | Behaviour |
|---|---|
| `SET(key, value)` | Appends a `SET` record to the log and updates the in-memory map. |
| `GET(key)` | Reads the current value from the in-memory map. Returns `null` when the key does not exist. |
| `DELETE(key)` | Appends a `DELETE` record to the log and removes the key from the in-memory map. |

Only state-changing operations (`SET` and `DELETE`) are written to the log. `GET` is a read operation and does not change persistent state.

## Architecture

```mermaid
flowchart TD
    A[Application] --> B[Database API]

    B -->|SET / DELETE| C[LogManager]
    B -->|SET / GET / DELETE| D[KeyValueStore]

    C --> E[(Append-only log file)]
    E -->|Read entries on startup| C
    C -->|Replay SET / DELETE entries| D

    D --> F[(In-memory HashMap)]
```

### Write flow

For a `SET` or `DELETE` operation:

1. The application calls the corresponding method on `Database`.
2. `Database` creates an `Entry` representing the operation.
3. `LogManager` appends the entry to the log file.
4. After the append succeeds, `Database` applies the operation to `KeyValueStore`.

Writing to the log before changing the in-memory state means a failed append does not leave the in-memory map updated while the persistent log remains unchanged.

### Read flow

A `GET` request is served directly by `KeyValueStore`. The log is not scanned for every read. This gives average-case constant-time lookup with a `HashMap`, rather than repeatedly scanning the operation history.

### Startup recovery flow

The in-memory map is volatile, so it starts empty whenever a new `Database` instance is created. The database reconstructs its current state by replaying the log in order:

```mermaid
flowchart TD
    A[Open Database] --> B[Create empty KeyValueStore]
    B --> C[Open LogManager]
    C --> D[Read log entries]
    D --> E{More entries?}
    E -->|Yes| F{Operation type}
    F -->|SET| G[Insert or update key in map]
    F -->|DELETE| H[Remove key from map]
    G --> E
    H --> E
    E -->|No| I[Database ready]
```

For example, replaying the following entries:

```text
SET|name|Vijit
SET|age|21
DELETE|age|
SET|age|22
```

reconstructs this in-memory state:

```text
name -> Vijit
age  -> 22
```

## Technology stack

- **Language:** Java 17
- **Build tool:** Apache Maven
- **Testing:** JUnit 5
- **File I/O:** Java NIO (`FileChannel`, `Files`, `Path`)
- **In-memory data structure:** `HashMap`

## Project structure

The current source layout is:

```text
BachDB/
├── data/
│   └── bachdb.log
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── bachdb/
│   │               ├── Database.java
│   │               ├── model/
│   │               │   └── Entry.java
│   │               └── storage/
│   │                   ├── KeyValueStore.java
│   │                   └── LogManager.java
│   └── test/
│       └── java/
│           └── com/
│               └── bachdb/
│                   ├── DatabaseTest.java
│                   ├── model/
│                   │   └── EntryTest.java
│                   └── storage/
│                       ├── KeyValueStoreTest.java
│                       └── LogManagerTest.java
├── pom.xml
└── README.md
```

The current development setup uses `data/bachdb.log` as its log file. `LogManager.readAll()` currently reads this hardcoded path, so the path passed to `Database` should remain `Path.of("data", "bachdb.log")` until path handling is made consistent across the writer and reader. The log file itself should generally not be committed to version control.

## Getting started

### Prerequisites

- JDK 17 or later
- Apache Maven 3.9 or later

Check the installed versions:

```bash
java -version
mvn -version
```

### Build and test

Clone the repository, enter the project directory, and run:

```bash
mvn clean test
```

To compile without running tests:

```bash
mvn clean compile
```

## Using the current API

The `Database` class is the entry point for the current key-value engine.

```java
import com.bachdb.Database;

import java.nio.file.Path;

public class Example {
    public static void main(String[] args) throws Exception {
        Path logPath = Path.of("data", "bachdb.log");

        try (Database db = new Database(logPath)) {
            db.set("name", "Vijit");
            db.set("city", "Gwalior");

            System.out.println(db.get("name")); // Vijit

            db.delete("city");
            System.out.println(db.get("city")); // null
        }
    }
}
```

`Database` implements `AutoCloseable`, so try-with-resources closes the underlying log file channel when the database is no longer in use.

## Log format

The current log uses a simple pipe-delimited, line-oriented representation:

```text
OPERATION|KEY|VALUE
```

Examples:

```text
SET|name|Vijit
DELETE|name|
```

A `DELETE` record has an empty value field. The reader preserves trailing empty fields while splitting each record, allowing it to distinguish the three fields.

To keep this initial format unambiguous, the current implementation rejects pipe characters and newline characters in fields. This is a deliberately simple first serialization format; a length-prefixed or otherwise escaped binary format can replace it in a later milestone.

## Tests

JUnit tests currently cover:

- Creation and validation of `SET` and `DELETE` entries.
- Appending individual and multiple entries to the log.
- Reading and reconstructing entries from the log.
- Basic in-memory `SET`, `GET`, and `DELETE` behaviour.
- Database-level operations and recovery after closing and reopening the database.

Run the full test suite with:

```bash
mvn clean test
```

## Development roadmap

BachDB is being developed incrementally. The planned milestones are:

- [x] **Phase 1 — Persistent Key-Value Storage:** in-memory map, `SET`/`GET`/`DELETE`, append-only log, serialization, and startup log replay.
- [ ] **Phase 2 — Page-Based Storage Engine:** fixed-size 4096-byte pages, page abstraction, record serialization, slotted pages, and page allocation.
- [ ] **Phase 3 — B+ Tree Indexing:** search, insertion, node splitting, deletion, rebalancing, and range scans.
- [ ] **Phase 4 — SQL Parser and Execution Engine:** tokenizer, parser, AST, basic SQL statements, and query execution.
- [ ] **Phase 5 — Transactions and Crash Recovery:** transaction management, write-ahead logging, commit/rollback, recovery, and concurrency control.
- [ ] **Phase 6 — Buffer Pool and Query Optimization:** page cache, replacement policy, dirty-page management, and basic query optimization.
- [ ] **Phase 7 — Benchmarking and Optimization:** storage and query benchmarks, profiling, and comparison with SQLite.

The roadmap describes intended work; unchecked items are not implemented yet.

## Current limitations

This implementation is intentionally small and should not be treated as production-ready. Current limitations include:

- The complete log is replayed during startup; recovery time therefore grows with log size.
- The log is append-only and does not yet support checkpointing or compaction.
- The current text format restricts characters that can appear in keys and values.
- Crash consistency, explicit durability guarantees, and handling of incomplete trailing records need further work.
- The log path is currently hardcoded in the reader as `data/bachdb.log`; configurable path handling still needs to be made consistent between log writes and reads.
- There is no transaction isolation, concurrent access control, SQL layer, page manager, or index yet.
- The current `HashMap` is an in-memory state representation; it is not itself the page-based storage engine planned for later phases.

## Project direction

The goal of BachDB is to understand and implement database internals rather than wrap an existing database. Each milestone will build on the previous one, keeping the implementation small enough to reason about while introducing the core ideas behind relational database systems.
