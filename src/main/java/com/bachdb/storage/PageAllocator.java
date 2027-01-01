
package com.bachdb.storage;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.BitSet;
import java.util.Objects;

public class PageAllocator {

    private final Path filePath;
    private final BitSet allocatedPages;

    public PageAllocator(Path filePath) throws IOException {
        this.filePath = Objects.requireNonNull(filePath);
        this.allocatedPages = new BitSet();

        initializeFromDisk();
    }

    private void initializeFromDisk() throws IOException {
        if (!Files.exists(filePath)) {
            return;
        }

        long fileSize = Files.size(filePath);

        if (fileSize % Page.PAGE_SIZE != 0) {
            throw new IOException(
                    "Database file size is not aligned to page size"
            );
        }

        int pageCount = Math.toIntExact(
                fileSize / Page.PAGE_SIZE
        );

        allocatedPages.set(0, pageCount);
    }

    public int allocatePage() {
        int pageId = allocatedPages.nextClearBit(0);
        allocatedPages.set(pageId);

        return pageId;
    }

    public void freePage(int pageId) {
        if (pageId < 0 || !allocatedPages.get(pageId)) {
            throw new IllegalArgumentException(
                    "Page is not allocated: " + pageId
            );
        }

        allocatedPages.clear(pageId);
    }

    public boolean isAllocated(int pageId) {
        if (pageId < 0) {
            return false;
        }

        return allocatedPages.get(pageId);
    }

    public int getAllocatedPageCount() {
        return allocatedPages.cardinality();
    }
}
