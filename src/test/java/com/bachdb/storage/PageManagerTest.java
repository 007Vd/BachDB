
package com.bachdb.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PageManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteAndReadPage() throws IOException {

        Path file = tempDir.resolve("bachdb.db");

        try (PageManager manager = new PageManager(file)) {

            Page page = new Page(0);

            ByteBuffer buffer = page.getBuffer();
            buffer.putInt(100);
            buffer.putDouble(99.5);

            manager.writePage(page);

            Page loadedPage = manager.readPage(0);

            ByteBuffer readBuffer = loadedPage.getBuffer();

            assertEquals(100, readBuffer.getInt());
            assertEquals(99.5, readBuffer.getDouble());
        }
    }

    @Test
    void shouldSupportMultiplePages() throws IOException {

        Path file = tempDir.resolve("bachdb.db");

        try (PageManager manager = new PageManager(file)) {

            Page page0 = new Page(0);
            Page page1 = new Page(1);

            page0.getBuffer().putInt(111);
            page1.getBuffer().putInt(222);

            manager.writePage(page0);
            manager.writePage(page1);

            assertEquals(
                    111,
                    manager.readPage(0).getBuffer().getInt()
            );

            assertEquals(
                    222,
                    manager.readPage(1).getBuffer().getInt()
            );
        }
    }

    @Test
    void shouldRejectReadingNonExistentPage() throws IOException {

        Path file = tempDir.resolve("bachdb.db");

        try (PageManager manager = new PageManager(file)) {

            assertThrows(
                    IOException.class,
                    () -> manager.readPage(0)
            );
        }
    }

    @Test
    void shouldRejectNegativePageId() throws IOException {

        Path file = tempDir.resolve("bachdb.db");

        try (PageManager manager = new PageManager(file)) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.readPage(-1)
            );
        }
    }

    @Test
    void shouldPersistPageAfterReopeningFile() throws IOException {

        Path file = tempDir.resolve("bachdb.db");

        try (PageManager manager = new PageManager(file)) {

            Page page = new Page(0);
            page.getBuffer().putInt(500);

            manager.writePage(page);
        }

        try (PageManager manager = new PageManager(file)) {

            Page loadedPage = manager.readPage(0);

            assertEquals(
                    500,
                    loadedPage.getBuffer().getInt()
            );
        }
    }
}
