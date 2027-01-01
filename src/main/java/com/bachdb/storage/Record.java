
package com.bachdb.storage;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class Record {

    public enum Operation {
        SET,
        DELETE
    }

    private final Operation operation;
    private final String key;
    private final String value;

    private Record(Operation operation, String key, String value) {
        this.operation = Objects.requireNonNull(operation);

        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException(
                    "Record key cannot be null or empty"
            );
        }

        this.key = key;

        if (operation == Operation.SET) {
            this.value = Objects.requireNonNull(
                    value,
                    "SET record value cannot be null"
            );
        } else {
            this.value = null;
        }
    }

    public static Record set(String key, String value) {
        return new Record(Operation.SET, key, value);
    }

    public static Record delete(String key) {
        return new Record(Operation.DELETE, key, null);
    }

    public Operation getOperation() {
        return operation;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public byte[] serialize() {

        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);

        byte[] valueBytes = operation == Operation.SET
                ? value.getBytes(StandardCharsets.UTF_8)
                : new byte[0];

        ByteBuffer buffer = ByteBuffer.allocate(
                1 + Integer.BYTES * 2
                        + keyBytes.length
                        + valueBytes.length
        );

        buffer.put((byte) operation.ordinal());
        buffer.putInt(keyBytes.length);
        buffer.putInt(valueBytes.length);

        buffer.put(keyBytes);
        buffer.put(valueBytes);

        return buffer.array();
    }

    public static Record deserialize(ByteBuffer buffer) {

        if (buffer.remaining() < 1 + Integer.BYTES * 2) {
            throw new IllegalArgumentException(
                    "Insufficient bytes to deserialize record"
            );
        }

        int operationCode = Byte.toUnsignedInt(buffer.get());

        if (operationCode >= Operation.values().length) {
            throw new IllegalArgumentException(
                    "Invalid record operation"
            );
        }

        Operation operation = Operation.values()[operationCode];

        int keyLength = buffer.getInt();
        int valueLength = buffer.getInt();

        if (keyLength <= 0
                || valueLength < 0
                || (long) keyLength + valueLength > buffer.remaining()) {
            throw new IllegalArgumentException(
                    "Invalid serialized record"
            );
        }

        if (operation == Operation.DELETE && valueLength != 0) {
            throw new IllegalArgumentException(
                    "DELETE record cannot contain a value"
            );
        }

        if (operation == Operation.SET && valueLength < 0) {
            throw new IllegalArgumentException(
                    "Invalid SET record value length"
            );
        }

        byte[] keyBytes = new byte[keyLength];
        byte[] valueBytes = new byte[valueLength];

        buffer.get(keyBytes);
        buffer.get(valueBytes);

        String key = new String(keyBytes, StandardCharsets.UTF_8);

        if (operation == Operation.DELETE) {
            return Record.delete(key);
        }

        String value = new String(
                valueBytes,
                StandardCharsets.UTF_8
        );

        return Record.set(key, value);
    }
}
