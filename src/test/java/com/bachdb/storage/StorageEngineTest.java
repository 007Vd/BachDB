
package com.bachdb.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class StorageEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldStoreAndRetrieveRecord() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("composer", "Bach");

            assertEquals("Bach", engine.get("composer"));
        }
    }

    @Test
    void shouldReturnNullForMissingKey() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            assertNull(engine.get("missing"));
        }
    }

    @Test
    void shouldStoreMultipleRecords() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("composer1", "Bach");
            engine.set("composer2", "Mozart");
            engine.set("composer3", "Beethoven");

            assertEquals("Bach", engine.get("composer1"));
            assertEquals("Mozart", engine.get("composer2"));
            assertEquals("Beethoven", engine.get("composer3"));
        }
    }

    @Test
    void shouldOverwriteExistingKey() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("composer", "Bach");
            engine.set("composer", "Mozart");

            assertEquals("Mozart", engine.get("composer"));
        }
    }

    @Test
    void shouldRecoverRecordsAfterRestart() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("composer", "Bach");
            engine.set("city", "Gwalior");
        }

        try (StorageEngine engine = new StorageEngine(file)) {
            assertEquals("Bach", engine.get("composer"));
            assertEquals("Gwalior", engine.get("city"));
        }
    }

    @Test
    void shouldRecoverLatestValueAfterRestart() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("composer", "Bach");
            engine.set("composer", "Mozart");
        }

        try (StorageEngine engine = new StorageEngine(file)) {
            assertEquals("Mozart", engine.get("composer"));
        }
    }

    @Test
    void shouldAllocateAnotherPageWhenCurrentPageIsFull()
            throws IOException {

        Path file = tempDir.resolve("bachdb.data");

        String largeValue = "x".repeat(3000);

        try (StorageEngine engine = new StorageEngine(file)) {
            engine.set("first", largeValue);
            engine.set("second", largeValue);

            assertEquals(largeValue, engine.get("first"));
            assertEquals(largeValue, engine.get("second"));
        }

        assertEquals(
                Page.PAGE_SIZE * 2L,
                java.nio.file.Files.size(file));
    }

    @Test
    void shouldDeleteRecord() throws IOException {

        Path file = tempDir.resolve("delete.db");

        try (StorageEngine engine = new StorageEngine(file)) {

            engine.set("composer", "Bach");

            engine.delete("composer");

            assertNull(engine.get("composer"));
        }
    }

    @Test
    void shouldRecoverDeletedRecordAfterRestart() throws IOException {

        Path file = tempDir.resolve("delete-recovery.db");

        try (StorageEngine engine = new StorageEngine(file)) {

            engine.set("composer", "Bach");
            engine.delete("composer");
        }

        try (StorageEngine engine = new StorageEngine(file)) {

            assertNull(engine.get("composer"));
        }
    }

    @Test
    void shouldAllowSettingDeletedKeyAgain() throws IOException {

        Path file = tempDir.resolve("delete-reinsert.db");

        try (StorageEngine engine = new StorageEngine(file)) {

            engine.set("composer", "Bach");
            engine.delete("composer");

            engine.set("composer", "Mozart");

            assertEquals("Mozart", engine.get("composer"));
        }
    }

    @Test
    void shouldPreserveReinsertedValueAfterRestart() throws IOException {

        Path file = tempDir.resolve("delete-reinsert-recovery.db");

        try (StorageEngine engine = new StorageEngine(file)) {

            engine.set("composer", "Bach");
            engine.delete("composer");
            engine.set("composer", "Mozart");
        }

        try (StorageEngine engine = new StorageEngine(file)) {

            assertEquals("Mozart", engine.get("composer"));
        }
    }

}
