# BachDB

**BachDB** is a relational database engine being built from scratch in Java. The project explores database internals, progressing from persistent key-value storage to page-based storage, indexing, SQL execution, and transaction management.

> **Project status:** Phase 1 completed. Phase 2 components implemented; integration of Phase 1 and Phase 2 is pending.
>
> This is an ongoing learning project, not a production-ready database.

## Current Implementation

### Phase 1 — Persistent Key-Value Storage

The first milestone implements a persistent key-value store with four main components:

- **`Entry`** — represents state-changing operations (`SET` and `DELETE`).
- **`LogManager`** — appends operations to a persistent log file and reads logged entries.
- **`KeyValueStore`** — maintains the current key-value state in memory using a Java `HashMap`.
- **`Database`** — coordinates the store and log manager, exposes the database API, and reconstructs state by replaying the log during startup.

**Supported operations**

| Operation         | Behaviour                                                                          |
| ----------------- | ---------------------------------------------------------------------------------- |
| `SET(key, value)` | Appends an operation to the log and updates the in-memory map.                     |
| `GET(key)`        | Retrieves the current value from memory. Returns `null` if the key does not exist. |
| `DELETE(key)`     | Appends a deletion operation to the log and removes the key from memory.           |

Only state-changing operations are persisted. `GET` does not modify the database.

### Phase 2 — Page-Based Storage

The second milestone introduces fixed-size pages and the components required to organise records on disk.

The following components have been implemented:

- **`Page`** — represents a fixed-size 4096-byte storage page.
- **`PageManager`** — reads and writes pages using Java NIO `FileChannel`.
- **`Record`** — serializes and deserializes records using `ByteBuffer` and UTF-8 encoding.
- **`SlottedPage`** — stores multiple records inside a page using a header, slot directory, and record data area.
- **`PageAllocator`** — allocates page IDs, tracks allocated pages, and reuses freed page IDs.

These components have individual implementations and tests. They have not yet been integrated with the Phase 1 `Database` API.

## Architecture

### Phase 1 — Key-Value Storage

```mermaid
flowchart TD
    A[Application] --> B[Database API]

    B -->|SET / DELETE| C[LogManager]
    B -->|SET / GET / DELETE| D[KeyValueStore]

    C --> E[(Append-only log file)]
    E -->|Replay on startup| C
    C -->|Apply operations| D

    D --> F[(In-memory HashMap)]
```

### Phase 2 — Page-Based Storage

```mermaid
flowchart TD
    A[PageManager] --> B[Page]
    B --> C[SlottedPage]
    C --> D[Record]

    E[PageAllocator] --> A
    E --> C

    A --> F[(Data file)]
```

The two architectures currently represent separate implementations. Their integration is the next development task.

## Technology Stack

- **Language:** Java 17
- **Build tool:** Apache Maven
- **Testing:** JUnit 5
- **File I/O:** Java NIO (`FileChannel`, `Files`, `Path`)
- **Binary data handling:** `ByteBuffer`
- **In-memory data structures:** `HashMap`, `BitSet`



## Getting Started

### Prerequisites

- JDK 17 or later
- Apache Maven 3.9 or later

Check installed versions:

```bash
java -version
mvn -version
```

### Build and Test

Run the complete test suite:

```bash
mvn clean test
```

Compile without running tests:

```bash
mvn clean compile
```

## Phase 1 — Current API

The existing `Database` API supports key-value operations:

```java
import com.bachdb.Database;
import java.nio.file.Path;

public class Example {
    public static void main(String[] args) throws Exception {
        Path logPath = Path.of("data", "bachdb.log");

        try (Database db = new Database(logPath)) {
            db.set("name", "Vijit");
            db.set("city", "Gwalior");

            System.out.println(db.get("name"));

            db.delete("city");
            System.out.println(db.get("city"));
        }
    }
}
```

## Phase 2 — Storage Design

### Page

Each page has a fixed size of 4096 bytes and provides a byte-array-backed `ByteBuffer` for accessing its contents.

### PageManager

Uses positional file operations to read and write pages at offsets calculated from their page IDs:

[
\text{offset} = \text{pageId} \times 4096
]

### Record

Records are serialized into binary form using:

| Field        |     Size |
| ------------ | -------: |
| Record ID    |  4 bytes |
| Value length |  4 bytes |
| Value        | Variable |

The value is encoded using UTF-8.

### SlottedPage

A slotted page organises records within a fixed-size page using:

- A 12-byte header containing slot count and free-space boundaries.
- An 8-byte slot entry containing the record offset and length.
- A record data region that grows backward from the end of the page.

This allows records to be retrieved through their slot IDs without sequentially scanning preceding records.

### PageAllocator

Tracks page allocation using an in-memory `BitSet`. It identifies existing pages from the data file size, allocates available page IDs, and supports freeing and reusing page IDs.

Persistent allocation metadata has not yet been implemented.

## Development Roadmap

- [x] **Phase 1 — Persistent Key-Value Storage**

  - In-memory key-value store.
  - `SET`, `GET`, and `DELETE`.
  - Append-only log persistence.
  - Serialization and deserialization.
  - Startup recovery through log replay.

- [x] **Phase 2 — Page-Based Storage Components**

  - Fixed-size 4096-byte pages.
  - Page abstraction and page manager.
  - Record serialization and deserialization.
  - Slotted pages.
  - Basic page allocation and reuse.

- [ ] **Phase 2 Integration — Storage Engine**

  - Adapt records to represent Phase 1 key-value data.
  - Build a storage engine around the page components.
  - Implement persistent key-value insertion and retrieval.
  - Implement deletion.
  - Integrate the new storage engine with `Database`.
  - Verify persistence across restarts.
  - Preserve existing Phase 1 functionality.

- [ ] **Phase 3 — B+ Tree Indexing**

  - B+ Tree implementation.
  - Search and insertion.
  - Node splitting and merging.
  - Deletion and rebalancing.
  - Range queries and index scans.

- [ ] **Phase 4 — SQL Parser and Execution Engine**

  - Lexer and tokenizer.
  - Parser and abstract syntax tree.
  - `CREATE TABLE`.
  - `INSERT`, `SELECT`, `UPDATE`, and `DELETE`.
  - `WHERE` and `ORDER BY`.
  - Query execution.

- [ ] **Phase 5 — Transactions and Crash Recovery**

  - Transaction manager.
  - Write-Ahead Logging.
  - Commit and rollback.
  - Undo/redo recovery.
  - Concurrency control.

- [ ] **Phase 6 — Buffer Pool and Query Optimization**

  - Buffer pool and page cache.
  - LRU replacement.
  - Dirty-page management.
  - Sequential scans and index scans.
  - Basic query optimization.

- [ ] **Phase 7 — Benchmarking and Optimization**

  - Insert throughput.
  - Point and range query performance.
  - Sequential scan performance.
  - Memory and disk usage.
  - Comparison with SQLite.
  - Performance optimization.

## Current Limitations

- Phase 1 and Phase 2 are not yet integrated.
- The current `Record` representation uses an integer ID and string value, rather than the key-value representation used by Phase 1.
- Page allocation metadata is currently maintained in memory and does not persist across restarts.
- The Phase 1 log uses a simple pipe-delimited text format.
- Log compaction and checkpointing are not implemented.
- The page storage components do not yet provide a complete database-level persistence and recovery mechanism.
- Transactions, concurrency control, indexing, and SQL execution have not been implemented.

## Project Direction

BachDB is being developed incrementally to understand and implement the internal mechanisms of relational database systems.

The immediate objective is to integrate the persistent key-value functionality from Phase 1 with the page-based storage components from Phase 2. Subsequent milestones will build on this integrated storage foundation.
