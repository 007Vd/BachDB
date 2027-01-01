
package com.bachdb;

import com.bachdb.storage.StorageEngine;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class Database implements AutoCloseable {

    private final StorageEngine storageEngine;

    public Database(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "Database file path cannot be null");

        this.storageEngine = new StorageEngine(filePath);
    }

    public void set(String key, String value) throws IOException {
        storageEngine.set(key, value);
    }

    public String get(String key) throws IOException {
        return storageEngine.get(key);
    }

    public void delete(String key) throws IOException {
        storageEngine.delete(key);
    }

    @Override
    public void close() throws IOException {
        storageEngine.close();
    }
}
