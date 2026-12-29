
package com.bachdb.storage;

import com.bachdb.model.Entry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LogManagerTest {

    private final Path logFile = Path.of("data", "bachdb.log");

    @BeforeEach
    void cleanLogFile() throws IOException {
        Files.deleteIfExists(logFile);
    }

    @Test
    void shouldAppendEntryToLogFile() throws IOException {

        try (LogManager logManager = new LogManager(logFile)) {

            Entry entry = new Entry(
                    Entry.Operation.SET,
                    "name",
                    "Vijit");

            logManager.append(entry);
        }

        String content = Files.readString(logFile);

        assertEquals("SET|name|Vijit\n", content);
    }

    @Test
    void shouldAppendMultipleEntries() throws IOException {

        try (LogManager logManager = new LogManager(logFile)) {

            logManager.append(
                    new Entry(Entry.Operation.SET, "name", "Vijit"));

            logManager.append(
                    new Entry(Entry.Operation.DELETE, "name", null));
        }

        String content = Files.readString(logFile);

        assertEquals(
                "SET|name|Vijit\nDELETE|name|\n",
                content);
    }

    @Test
    void shouldReadAllEntries() throws IOException {

        try (LogManager logManager = new LogManager(logFile)) {

            logManager.append(
                    new Entry(Entry.Operation.SET, "name", "Vijit"));

            logManager.append(
                    new Entry(Entry.Operation.SET, "age", "21"));

            logManager.append(
                    new Entry(Entry.Operation.DELETE, "age", null));

            List<Entry> entries = logManager.readAll();

            assertEquals(3, entries.size());

            assertEquals("name", entries.get(0).getKey());
            assertEquals("Vijit", entries.get(0).getValue());

            assertEquals("age", entries.get(1).getKey());
            assertEquals("21", entries.get(1).getValue());

            assertEquals(Entry.Operation.DELETE,
                    entries.get(2).getOperation());

            assertNull(entries.get(2).getValue());
        }
    }

    @Test
    void shouldReadEntriesAfterReopeningLogFile() throws IOException {

        // First instance: write entries
        try (LogManager logManager = new LogManager(logFile)) {

            logManager.append(
                    new Entry(Entry.Operation.SET, "name", "Vijit"));

            logManager.append(
                    new Entry(Entry.Operation.SET, "age", "21"));
        }

        // Second instance: reopen the same file
        try (LogManager logManager = new LogManager(logFile)) {

            List<Entry> entries = logManager.readAll();

            assertEquals(2, entries.size());

            assertEquals("name", entries.get(0).getKey());
            assertEquals("Vijit", entries.get(0).getValue());

            assertEquals("age", entries.get(1).getKey());
            assertEquals("21", entries.get(1).getValue());
        }
    }

}
