

# BachDB

**BachDB** is a relational database engine being built from scratch in Java. The project explores database internals, progressing from persistent key-value storage to page-based storage, indexing, SQL execution, and transaction management.

> **Project status:** Phase 1 completed. Phase 2 completed and integrated. Phase 3 — B+ Tree Indexing — is next.
>
> This is an ongoing learning project, not a production-ready database.

## Current Implementation

### Phase 1 — Persistent Key-Value Storage

The first milestone implements a persistent key-value store with four main components:

- **`Entry`** — represents state-changing operations (`SET` and `DELETE`).
- **`LogManager`** — appends operations to a persistent log file and reads logged entries.
- **`KeyValueStore`** — maintains the current key-value state in memory using a Java `HashMap`.
- **`Database` (original implementation)** — coordinates the store and log manager, exposes the database API, and reconstructs state by replaying the log during startup.

**Supported operations**

| Operation | Behaviour |
|---|---|
| `SET(key, value)` | Appends an operation to the log and updates the in-memory map. |
| `GET(key)` | Retrieves the current value from memory. Returns `null` if the key does not exist. |
| `DELETE(key)` | Appends a deletion operation to the log and removes the key from memory. |

Only state-changing operations are persisted. `GET` does not modify the database.

The original Phase 1 implementation and its tests are retained in the project.

### Phase 2 — Page-Based Storage Engine

Phase 2 replaces the active database storage path with a page-based storage engine.

The implementation consists of:

- **`Page`** — represents a fixed-size 4096-byte storage page.
- **`PageManager`** — reads and writes pages using Java NIO `FileChannel`.
- **`Record`** — serializes and deserializes key-value records into binary form using `ByteBuffer` and UTF-8 encoding. Supports `SET` and `DELETE` operations.
- **`SlottedPage`** — stores multiple records inside a page using a header, slot directory, and record data area.
- **`PageAllocator`** — allocates page IDs, tracks allocated pages, and supports freeing and reusing page IDs.
- **`StorageEngine`** — coordinates page allocation, record storage, retrieval, deletion, and index reconstruction during startup.
- **`Database`** — provides the public API and delegates database operations to `StorageEngine`.

**Supported operations**

| Operation | Behaviour |
|---|---|
| `SET(key, value)` | Serializes and stores a record on a page and updates the in-memory index. |
| `GET(key)` | Uses the in-memory index to locate and retrieve the stored record. |
| `DELETE(key)` | Appends a deletion tombstone and removes the key from the active index. |

The storage engine reconstructs its in-memory index by scanning stored pages during startup. Deletion tombstones ensure that deleted keys remain deleted after restarting the database.

## Architecture

### Active Architecture — Phase 2

```mermaid
flowchart TD
    A[Application] --> B[Database API]

    B --> C[StorageEngine]

    C --> D[In-Memory HashMap Index]
    C --> E[PageAllocator]
    C --> F[PageManager]

    F --> G[Page]
    G --> H[SlottedPage]
    H --> I[Record]

    F --> J[(Database File)]

    J -->|Read pages during startup| C
    C -->|Rebuild index| D
```

### Storage Operation Flow

```mermaid
flowchart TD
    A[Database API] --> B[StorageEngine]
    B --> C{Operation}

    C -->|SET| D[Serialize Record]
    D --> E[Find page with free space]
    E --> F[Insert into SlottedPage]
    F --> G[Write page to disk]
    G --> H[Update HashMap Index]

    C -->|GET| I[Lookup key in HashMap]
    I --> J[Read corresponding page]
    J --> K[Retrieve record]

    C -->|DELETE| L[Append DELETE tombstone]
    L --> M[Write page to disk]
    M --> N[Remove key from index]
```

### Startup Recovery

```mermaid
flowchart TD
    A[Open Database File] --> B[Initialize PageManager]
    B --> C[Initialize PageAllocator]
    C --> D[Scan Existing Pages]
    D --> E[Read Records in Slot Order]
    E --> F{Record Operation}

    F -->|SET| G[Insert or Update Index Entry]
    F -->|DELETE| H[Remove Index Entry]

    G --> I{More Records?}
    H --> I
    I -->|Yes| E
    I -->|No| J[Database Ready]
```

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

### Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.bachdb.App"
```

The application uses the database file:

```text
data/bachdb.db
```

## Database API

The public `Database` API provides a simple interface over the integrated storage engine.

```java
package com.bachdb;

import java.io.IOException;
import java.nio.file.Path;

public class Example {

    public static void main(String[] args) {

        Path databasePath = Path.of("data", "bachdb.db");

        try (Database db = new Database(databasePath)) {

            db.set("composer", "Johann Sebastian Bach");
            db.set("period", "Baroque");

            System.out.println(db.get("composer"));

            db.delete("period");

            System.out.println(db.get("period"));
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
```

Expected output:

```text
Johann Sebastian Bach
null
```

## Storage Design

### Page

Each page has a fixed size of 4096 bytes and provides a byte-array-backed `ByteBuffer` for accessing its contents.

### PageManager

Uses positional file operations to read and write pages at offsets calculated from their page IDs:

\[
\text{offset} = \text{pageId} \times 4096
\]

### Record

Records are serialized into binary form using the following layout:

| Field | Size |
|---|---:|
| Operation | 1 byte |
| Key length | 4 bytes |
| Value length | 4 bytes |
| Key | Variable |
| Value | Variable |

Both key and value strings are encoded using UTF-8. A `DELETE` record contains no value.

### SlottedPage

A slotted page organises records within a fixed-size page using:

- A 12-byte header containing slot count and free-space boundaries.
- An 8-byte slot entry containing the record offset and length.
- A record data region that grows backward from the end of the page.

This allows records to be retrieved through their slot IDs without sequentially scanning preceding records.

### PageAllocator

Tracks page allocation using an in-memory `BitSet`. It identifies existing pages from the database file size and allocates available page IDs.

It supports freeing and reusing page IDs within the allocator's lifetime. Persistent allocation metadata has not yet been implemented.

### StorageEngine

The storage engine coordinates the page-based components.

Its responsibilities include:

- Storing serialized records in slotted pages.
- Finding available space in existing pages.
- Allocating new pages when necessary.
- Maintaining an in-memory `HashMap` index mapping keys to record locations.
- Retrieving records using their indexed locations.
- Handling deletion through tombstone records.
- Rebuilding the index by scanning pages during startup.

The current index is rebuilt from disk on every startup. It is not yet a persistent or ordered index.


## Current Limitations

- The active index is an in-memory `HashMap`, rebuilt by scanning the database file during startup.
- B+ Tree indexing and range queries are not yet implemented.
- Page allocation metadata is maintained in memory and is not persisted independently.
- Deleted and updated records remain on disk; compaction and space reclamation are not implemented.
- The storage engine does not yet provide transactional guarantees or complete crash recovery.
- Page writes do not yet have a complete durability protocol.
- Concurrent access and locking are not implemented.
- SQL parsing and execution are not implemented.

The original Phase 1 log-based classes remain in the codebase as a separate implementation. The active `Database` API uses the Phase 2 `StorageEngine`.

## Project Direction

BachDB is being developed incrementally to understand and implement the internal mechanisms of relational database systems.

With persistent page-based storage integrated, the next objective is to implement a B+ Tree index. This will replace the current linear index-reconstruction and hash-based lookup approach with an ordered tree structure, laying the groundwork for efficient point lookups, range queries, and eventually SQL query execution.

