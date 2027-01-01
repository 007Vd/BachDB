
package com.bachdb.storage;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class Record {

    private final int id;
    private final String value;

    public Record(int id, String value) {

        if (id < 0) {
            throw new IllegalArgumentException(
                    "Record ID cannot be negative"
            );
        }

        this.id = id;
        this.value = Objects.requireNonNull(
                value,
                "Record value cannot be null"
        );
    }

    public int getId() {
        return id;
    }

    public String getValue() {
        return value;
    }

    public byte[] serialize() {

        byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);

        ByteBuffer buffer = ByteBuffer.allocate(
                Integer.BYTES * 2 + valueBytes.length
        );

        buffer.putInt(id);
        buffer.putInt(valueBytes.length);
        buffer.put(valueBytes);

        return buffer.array();
    }

    public static Record deserialize(ByteBuffer buffer) {

        if (buffer.remaining() < Integer.BYTES * 2) {
            throw new IllegalArgumentException(
                    "Insufficient bytes to deserialize record"
            );
        }

        int id = buffer.getInt();
        int length = buffer.getInt();

        if (id < 0 || length < 0 || length > buffer.remaining()) {
            throw new IllegalArgumentException(
                    "Invalid serialized record"
            );
        }

        byte[] valueBytes = new byte[length];

        buffer.get(valueBytes);

        String value = new String(
                valueBytes,
                StandardCharsets.UTF_8
        );

        return new Record(id, value);
    }
}
