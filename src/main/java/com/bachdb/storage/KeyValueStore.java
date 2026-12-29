
package com.bachdb.storage;

import java.util.HashMap;
import java.util.Map;

public class KeyValueStore {

    private final Map<String, String> store;

    public KeyValueStore() {
        this.store = new HashMap<>();
    }

    public void set(String key, String value) {

        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }

        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        store.put(key, value);
    }

    public String get(String key) {

        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }

        return store.get(key);
    }

    public void delete(String key) {

        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }

        store.remove(key);
    }
}
