
package com.bachdb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    private final Path logFile = Path.of("data", "bachdb.log");

    @BeforeEach
    void cleanLogFile() throws IOException {
        Files.deleteIfExists(logFile);
    }

    @Test
    void shouldSetAndGetValue() throws IOException {

        try (Database db = new Database(logFile)) {

            db.set("name", "Vijit");

            assertEquals("Vijit", db.get("name"));
        }
    }

    @Test
    void shouldDeleteValue() throws IOException {

        try (Database db = new Database(logFile)) {

            db.set("name", "Vijit");
            db.delete("name");

            assertNull(db.get("name"));
        }
    }

    @Test
    void shouldRecoverDataAfterReopeningDatabase() throws IOException {

        // First database instance
        try (Database db = new Database(logFile)) {

            db.set("name", "Vijit");
            db.set("age", "21");
        }

        // Second database instance
        try (Database db = new Database(logFile)) {

            assertEquals("Vijit", db.get("name"));
            assertEquals("21", db.get("age"));
        }
    }

    @Test
    void shouldRecoverDeletedEntriesCorrectly() throws IOException {

        try (Database db = new Database(logFile)) {

            db.set("name", "Vijit");
            db.delete("name");
        }

        try (Database db = new Database(logFile)) {

            assertNull(db.get("name"));
        }
    }
}
