
package com.bachdb;

import com.bachdb.model.Entry;
import com.bachdb.storage.KeyValueStore;
import com.bachdb.storage.LogManager;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Database implements AutoCloseable {

    private final KeyValueStore store;
    private final LogManager logManager;

    public Database(Path logFilePath) throws IOException {

        this.store = new KeyValueStore();
        this.logManager = new LogManager(logFilePath);

        recover();
    }

    private void recover() throws IOException {

        List<Entry> entries = logManager.readAll();

        for (Entry entry : entries) {

            if (entry.getOperation() == Entry.Operation.SET) {
                store.set(entry.getKey(), entry.getValue());
            } else if (entry.getOperation() == Entry.Operation.DELETE) {
                store.delete(entry.getKey());
            }
        }
    }

    public void set(String key, String value) throws IOException {

        Entry entry = new Entry(
                Entry.Operation.SET,
                key,
                value);

        logManager.append(entry);
        store.set(key, value);
    }

    public String get(String key) {

        return store.get(key);
    }

    public void delete(String key) throws IOException {

        Entry entry = new Entry(
                Entry.Operation.DELETE,
                key,
                null);

        logManager.append(entry);
        store.delete(key);
    }

    @Override
    public void close() throws IOException {
        logManager.close();
    }
}
