
package com.bachdb.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeyValueStoreTest {

    private KeyValueStore store;

    @BeforeEach
    void setUp() {
        store = new KeyValueStore();
    }

    @Test
    void shouldStoreAndRetrieveValue() {

        store.set("name", "Vijit");

        assertEquals("Vijit", store.get("name"));
    }

    @Test
    void shouldReturnNullForNonExistentKey() {

        assertNull(store.get("unknown"));
    }

    @Test
    void shouldUpdateExistingValue() {

        store.set("age", "21");
        store.set("age", "22");

        assertEquals("22", store.get("age"));
    }

    @Test
    void shouldDeleteKey() {

        store.set("name", "Vijit");
        store.delete("name");

        assertNull(store.get("name"));
    }

    @Test
    void shouldNotAcceptNullKey() {

        assertThrows(
                IllegalArgumentException.class,
                () -> store.set(null, "value")
        );
    }

    @Test
    void shouldNotAcceptNullValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> store.set("name", null)
        );
    }
}
