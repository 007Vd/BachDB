
package com.bachdb;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldStoreAndRetrieveValue() throws IOException {

        Path file = tempDir.resolve("database.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");

            assertEquals("Bach", database.get("composer"));
        }
    }

    @Test
    void shouldReturnNullForMissingKey() throws IOException {

        Path file = tempDir.resolve("missing.db");

        try (Database database = new Database(file)) {
            assertNull(database.get("unknown"));
        }
    }

    @Test
    void shouldDeleteValue() throws IOException {

        Path file = tempDir.resolve("delete.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");
            database.delete("composer");

            assertNull(database.get("composer"));
        }
    }

    @Test
    void shouldPersistValueAfterRestart() throws IOException {

        Path file = tempDir.resolve("persistence.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");
        }

        try (Database database = new Database(file)) {
            assertEquals("Bach", database.get("composer"));
        }
    }

    @Test
    void shouldPersistDeletionAfterRestart() throws IOException {

        Path file = tempDir.resolve("delete-recovery.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");
            database.delete("composer");
        }

        try (Database database = new Database(file)) {
            assertNull(database.get("composer"));
        }
    }

    @Test
    void shouldPersistUpdatedValueAfterRestart() throws IOException {

        Path file = tempDir.resolve("update.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");
            database.set("composer", "Mozart");
        }

        try (Database database = new Database(file)) {
            assertEquals("Mozart", database.get("composer"));
        }
    }

    @Test
    void shouldPersistReinsertedValueAfterDeletion() throws IOException {

        Path file = tempDir.resolve("reinsert.db");

        try (Database database = new Database(file)) {
            database.set("composer", "Bach");
            database.delete("composer");
            database.set("composer", "Beethoven");
        }

        try (Database database = new Database(file)) {
            assertEquals("Beethoven", database.get("composer"));
        }
    }
}
