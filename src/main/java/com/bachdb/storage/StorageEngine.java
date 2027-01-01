
package com.bachdb.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class StorageEngine implements AutoCloseable {

    private final PageManager pageManager;
    private final PageAllocator pageAllocator;

    private final Map<String, RecordLocation> index;

    private int pageCount;

    public StorageEngine(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "File path cannot be null");

        this.pageManager = new PageManager(filePath);
        this.pageAllocator = new PageAllocator(filePath);
        this.index = new HashMap<>();

        this.pageCount = Math.toIntExact(
                Files.size(filePath) / Page.PAGE_SIZE);

        recoverIndex();
    }

    private void recoverIndex() throws IOException {

        for (int pageId = 0; pageId < pageCount; pageId++) {

            Page page = pageManager.readPage(pageId);
            SlottedPage slottedPage = new SlottedPage(page);

            for (int slotId = 0; slotId < slottedPage.getSlotCount(); slotId++) {

                Record record = slottedPage.getRecord(slotId);

                if (record.getOperation() == Record.Operation.SET) {

                    index.put(
                            record.getKey(),
                            new RecordLocation(pageId, slotId));

                } else if (record.getOperation() == Record.Operation.DELETE) {

                    index.remove(record.getKey());
                }
            }
        }
    }

    public void set(String key, String value) throws IOException {

        Record record = Record.set(key, value);

        RecordLocation location = appendRecord(record);

        index.put(key, location);
    }

    public String get(String key) throws IOException {

        Objects.requireNonNull(key, "Key cannot be null");

        RecordLocation location = index.get(key);

        if (location == null) {
            return null;
        }

        Page page = pageManager.readPage(location.pageId);
        SlottedPage slottedPage = new SlottedPage(page);

        Record record = slottedPage.getRecord(location.slotId);

        return record.getValue();
    }

    @Override
    public void close() throws IOException {
        pageManager.close();
    }

    private RecordLocation appendRecord(Record record) throws IOException {

        for (int pageId = 0; pageId < pageCount; pageId++) {

            Page page = pageManager.readPage(pageId);
            SlottedPage slottedPage = new SlottedPage(page);

            int requiredSpace = record.serialize().length + 8;

            if (slottedPage.getFreeSpace() >= requiredSpace) {

                int slotId = slottedPage.insertRecord(record);

                pageManager.writePage(page);

                return new RecordLocation(pageId, slotId);
            }
        }

        int newPageId = pageAllocator.allocatePage();

        if (newPageId != pageCount) {
            throw new IllegalStateException(
                    "Unexpected page allocation: " + newPageId);
        }

        Page newPage = new Page(newPageId);
        SlottedPage slottedPage = new SlottedPage(newPage);

        int slotId = slottedPage.insertRecord(record);

        pageManager.writePage(newPage);

        pageCount++;

        return new RecordLocation(newPageId, slotId);
    }

    public void delete(String key) throws IOException {

        Objects.requireNonNull(key, "Key cannot be null");

        if (!index.containsKey(key)) {
            return;
        }

        Record tombstone = Record.delete(key);

        appendRecord(tombstone);

        index.remove(key);
    }

    private static class RecordLocation {

        private final int pageId;
        private final int slotId;

        private RecordLocation(int pageId, int slotId) {
            this.pageId = pageId;
            this.slotId = slotId;
        }
    }

}
