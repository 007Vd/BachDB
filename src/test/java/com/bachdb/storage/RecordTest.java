
package com.bachdb.storage;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.*;

class RecordTest {

    @Test
    void shouldSerializeSetRecord() {
        Record record = Record.set("composer", "Bach");

        byte[] data = record.serialize();

        Record restored = Record.deserialize(
                ByteBuffer.wrap(data)
        );

        assertEquals(Record.Operation.SET, restored.getOperation());
        assertEquals("composer", restored.getKey());
        assertEquals("Bach", restored.getValue());
    }

    @Test
    void shouldSerializeDeleteRecord() {
        Record record = Record.delete("composer");

        byte[] data = record.serialize();

        Record restored = Record.deserialize(
                ByteBuffer.wrap(data)
        );

        assertEquals(Record.Operation.DELETE, restored.getOperation());
        assertEquals("composer", restored.getKey());
        assertNull(restored.getValue());
    }

    @Test
    void shouldSupportEmptySetValue() {
        Record record = Record.set("key", "");

        Record restored = Record.deserialize(
                ByteBuffer.wrap(record.serialize())
        );

        assertEquals("", restored.getValue());
    }

    @Test
    void shouldSupportUnicode() {
        Record record = Record.set("composer", "बाख");

        Record restored = Record.deserialize(
                ByteBuffer.wrap(record.serialize())
        );

        assertEquals("बाख", restored.getValue());
    }

    @Test
    void shouldSupportSpecialCharacters() {
        Record record = Record.set("key|1", "value\nwith|symbols");

        Record restored = Record.deserialize(
                ByteBuffer.wrap(record.serialize())
        );

        assertEquals("key|1", restored.getKey());
        assertEquals("value\nwith|symbols", restored.getValue());
    }

    @Test
    void shouldRejectNullKey() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Record.set(null, "value")
        );
    }

    @Test
    void shouldRejectEmptyKey() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Record.set("", "value")
        );
    }

    @Test
    void shouldRejectNullSetValue() {
        assertThrows(
                NullPointerException.class,
                () -> Record.set("key", null)
        );
    }

    @Test
    void shouldRejectInsufficientBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(2);

        assertThrows(
                IllegalArgumentException.class,
                () -> Record.deserialize(buffer)
        );
    }

    @Test
    void shouldRejectInvalidOperation() {
        ByteBuffer buffer = ByteBuffer.allocate(10);

        buffer.put((byte) 99);
        buffer.putInt(1);
        buffer.putInt(0);
        buffer.put((byte) 'a');
        buffer.flip();

        assertThrows(
                IllegalArgumentException.class,
                () -> Record.deserialize(buffer)
        );
    }
}
