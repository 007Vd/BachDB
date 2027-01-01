
package com.bachdb.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PageAllocatorTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldAllocatePagesSequentially() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        PageAllocator allocator = new PageAllocator(file);

        assertEquals(0, allocator.allocatePage());
        assertEquals(1, allocator.allocatePage());
        assertEquals(2, allocator.allocatePage());
    }

    @Test
    void shouldReuseFreedPage() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        PageAllocator allocator = new PageAllocator(file);

        int first = allocator.allocatePage();
        int second = allocator.allocatePage();

        allocator.freePage(first);

        assertEquals(first, allocator.allocatePage());
        assertTrue(allocator.isAllocated(second));
    }

    @Test
    void shouldRejectFreeingUnallocatedPage() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        PageAllocator allocator = new PageAllocator(file);

        assertThrows(
                IllegalArgumentException.class,
                () -> allocator.freePage(0)
        );
    }

    @Test
    void shouldRecoverExistingPagesFromDisk() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        // Simulate a file containing three complete pages.
        Files.write(file, new byte[Page.PAGE_SIZE * 3]);

        PageAllocator allocator = new PageAllocator(file);

        assertTrue(allocator.isAllocated(0));
        assertTrue(allocator.isAllocated(1));
        assertTrue(allocator.isAllocated(2));

        assertEquals(3, allocator.getAllocatedPageCount());
        assertEquals(3, allocator.allocatePage());
    }

    @Test
    void shouldRejectMisalignedFileSize() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        Files.write(file, new byte[Page.PAGE_SIZE + 10]);

        assertThrows(
                IOException.class,
                () -> new PageAllocator(file)
        );
    }

    @Test
    void shouldReturnFalseForNegativePageId() throws IOException {
        Path file = tempDir.resolve("bachdb.data");

        PageAllocator allocator = new PageAllocator(file);

        assertFalse(allocator.isAllocated(-1));
    }
}
