
package com.bachdb.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlottedPageTest {

    @Test
    void shouldInitializeEmptyPage() {
        Page page = new Page(0);
        SlottedPage slottedPage = new SlottedPage(page);

        assertEquals(0, slottedPage.getSlotCount());
        assertEquals(4084, slottedPage.getFreeSpace());
    }

    @Test
    void shouldInsertAndRetrieveRecord() {
        Page page = new Page(0);
        SlottedPage slottedPage = new SlottedPage(page);

        Record record = Record.set("composer", "Bach");

        int slotId = slottedPage.insertRecord(record);

        Record retrieved = slottedPage.getRecord(slotId);

        assertEquals("composer", retrieved.getKey());
        assertEquals("Bach", retrieved.getValue());
    }

    @Test
    void shouldInsertMultipleRecords() {
        Page page = new Page(0);
        SlottedPage slottedPage = new SlottedPage(page);

        slottedPage.insertRecord( Record.set("composer1", "Bach"));
        slottedPage.insertRecord( Record.set("composer2", "Mozart"));
        slottedPage.insertRecord( Record.set("composer3", "Beethoven"));

        assertEquals(3, slottedPage.getSlotCount());

        assertEquals(
                "Bach",
                slottedPage.getRecord(0).getValue()
        );

        assertEquals(
                "Mozart",
                slottedPage.getRecord(1).getValue()
        );

        assertEquals(
                "Beethoven",
                slottedPage.getRecord(2).getValue()
        );
    }

    @Test
    void shouldRejectInvalidSlotId() {
        Page page = new Page(0);
        SlottedPage slottedPage = new SlottedPage(page);

        assertThrows(
                IllegalArgumentException.class,
                () -> slottedPage.getRecord(0)
        );
    }

    @Test
    void shouldPreserveRecordsWhenReopened() {
        Page page = new Page(0);

        SlottedPage first = new SlottedPage(page);

        first.insertRecord(Record.set("composer1", "Bach"));
        first.insertRecord(Record.set("composer2", "Mozart"));

        SlottedPage reopened = new SlottedPage(page);

        assertEquals(2, reopened.getSlotCount());

        assertEquals(
                "Bach",
                reopened.getRecord(0).getValue()
        );

        assertEquals(
                "Mozart",
                reopened.getRecord(1).getValue()
        );
    }

    @Test
    void shouldRejectNullRecord() {
        Page page = new Page(0);
        SlottedPage slottedPage = new SlottedPage(page);

        assertThrows(
                NullPointerException.class,
                () -> slottedPage.insertRecord(null)
        );
    }
}
