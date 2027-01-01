
package com.bachdb.storage;

import java.nio.ByteBuffer;
import java.util.Objects;

public class SlottedPage {

    private static final int HEADER_SIZE = 12;
    private static final int SLOT_SIZE = 8;

    private static final int SLOT_COUNT_OFFSET = 0;
    private static final int FREE_SPACE_START_OFFSET = 4;
    private static final int FREE_SPACE_END_OFFSET = 8;

    private final Page page;
    private final ByteBuffer buffer;

    public SlottedPage(Page page) {
        this.page = Objects.requireNonNull(page);
        this.buffer = page.getBuffer();

        int slotCount = buffer.getInt(SLOT_COUNT_OFFSET);
        int freeStart = buffer.getInt(FREE_SPACE_START_OFFSET);
        int freeEnd = buffer.getInt(FREE_SPACE_END_OFFSET);

        // Initialize a new, empty page.
        if (slotCount == 0 && freeStart == 0 && freeEnd == 0) {
            buffer.putInt(SLOT_COUNT_OFFSET, 0);
            buffer.putInt(
                    FREE_SPACE_START_OFFSET,
                    HEADER_SIZE
            );
            buffer.putInt(
                    FREE_SPACE_END_OFFSET,
                    Page.PAGE_SIZE
            );
        } else {
            validateHeader(slotCount, freeStart, freeEnd);
        }
    }

    private void validateHeader(
            int slotCount,
            int freeStart,
            int freeEnd
    ) {
        if (slotCount < 0
                || freeStart != HEADER_SIZE + slotCount * SLOT_SIZE
                || freeEnd < freeStart
                || freeEnd > Page.PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Corrupted slotted page header"
            );
        }
    }

    public int insertRecord(Record record) {
        Objects.requireNonNull(record, "Record cannot be null");

        byte[] recordBytes = record.serialize();

        int slotCount = buffer.getInt(SLOT_COUNT_OFFSET);
        int freeStart = buffer.getInt(FREE_SPACE_START_OFFSET);
        int freeEnd = buffer.getInt(FREE_SPACE_END_OFFSET);

        int requiredSpace = SLOT_SIZE + recordBytes.length;

        if (freeEnd - freeStart < requiredSpace) {
            throw new IllegalStateException(
                    "Not enough space in page"
            );
        }

        // Store record data from the end backwards.
        int recordOffset = freeEnd - recordBytes.length;

        buffer.position(recordOffset);
        buffer.put(recordBytes);

        // Add a slot containing the record's location.
        int slotOffset = HEADER_SIZE + slotCount * SLOT_SIZE;

        buffer.putInt(slotOffset, recordOffset);
        buffer.putInt(slotOffset + Integer.BYTES, recordBytes.length);

        // Update page metadata.
        buffer.putInt(SLOT_COUNT_OFFSET, slotCount + 1);
        buffer.putInt(
                FREE_SPACE_START_OFFSET,
                freeStart + SLOT_SIZE
        );
        buffer.putInt(FREE_SPACE_END_OFFSET, recordOffset);

        return slotCount;
    }

    public Record getRecord(int slotId) {
        int slotCount = buffer.getInt(SLOT_COUNT_OFFSET);

        if (slotId < 0 || slotId >= slotCount) {
            throw new IllegalArgumentException(
                    "Invalid slot ID: " + slotId
            );
        }

        int slotOffset = HEADER_SIZE + slotId * SLOT_SIZE;

        int recordOffset = buffer.getInt(slotOffset);
        int recordLength = buffer.getInt(
                slotOffset + Integer.BYTES
        );

        ByteBuffer recordBuffer = ByteBuffer.wrap(
                page.getData(),
                recordOffset,
                recordLength
        );

        return Record.deserialize(recordBuffer);
    }

    public int getSlotCount() {
        return buffer.getInt(SLOT_COUNT_OFFSET);
    }

    public int getFreeSpace() {
        int freeStart = buffer.getInt(FREE_SPACE_START_OFFSET);
        int freeEnd = buffer.getInt(FREE_SPACE_END_OFFSET);

        return freeEnd - freeStart;
    }
}
