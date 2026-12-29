
package com.bachdb.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntryTest {

    @Test
    void shouldCreateSetEntry() {
        Entry entry = new Entry(Entry.Operation.SET, "name", "Vijit");

        assertEquals(Entry.Operation.SET, entry.getOperation());
        assertEquals("name", entry.getKey());
        assertEquals("Vijit", entry.getValue());
    }

    @Test
    void shouldCreateDeleteEntry() {
        Entry entry = new Entry(Entry.Operation.DELETE, "name", null);

        assertEquals(Entry.Operation.DELETE, entry.getOperation());
        assertEquals("name", entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    void shouldRejectSetWithNullValue() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Entry(Entry.Operation.SET, "name", null)
        );
    }

    @Test
    void shouldRejectEmptyKey() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Entry(Entry.Operation.SET, "", "Vijit")
        );
    }
}
