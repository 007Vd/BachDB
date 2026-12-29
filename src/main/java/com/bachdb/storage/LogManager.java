
package com.bachdb.storage;

import com.bachdb.model.Entry;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.Files;
import java.util.*;

public class LogManager implements AutoCloseable {

    private final FileChannel channel;

    public LogManager(Path logFilePath) throws IOException {

        this.channel = FileChannel.open(
                logFilePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND);
    }

    public void append(Entry entry) throws IOException {

        Objects.requireNonNull(entry, "Entry cannot be null");

        String key = entry.getKey();
        String value = entry.getValue();

        validateField(key);

        if (value != null) {
            validateField(value);
        }

        String serializedEntry = entry.getOperation().name() + "|" +
                key + "|" +
                (value == null ? "" : value) + "\n";

        ByteBuffer buffer = ByteBuffer.wrap(
                serializedEntry.getBytes(StandardCharsets.UTF_8));

        while (buffer.hasRemaining()) {
            channel.write(buffer);
        }
    }

    private void validateField(String field) {
        if (field.contains("|") ||
                field.contains("\n") ||
                field.contains("\r")) {

            throw new IllegalArgumentException(
                    "Log fields cannot contain delimiters or newlines");
        }
    }

    public List<Entry> readAll() throws IOException {

        List<Entry> entries = new ArrayList<>();

        Path logFilePath = Path.of("data", "bachdb.log");

        if (!Files.exists(logFilePath)) {
            return entries;
        }

        List<String> lines = Files.readAllLines(
                logFilePath,
                StandardCharsets.UTF_8);

        for (String line : lines) {

            String[] parts = line.split("\\|", -1);

            if (parts.length != 3) {
                throw new IOException("Invalid log entry: " + line);
            }

            Entry.Operation operation;

            try {
                operation = Entry.Operation.valueOf(parts[0]);
            } catch (IllegalArgumentException e) {
                throw new IOException("Unknown operation: " + parts[0], e);
            }

            String key = parts[1];
            String value = parts[2];

            if (operation == Entry.Operation.DELETE) {
                value = null;
            }

            try {
                entries.add(new Entry(operation, key, value));
            } catch (IllegalArgumentException e) {
                throw new IOException("Invalid log entry: " + line, e);
            }
        }

        return entries;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
