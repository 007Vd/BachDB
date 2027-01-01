
package com.bachdb.storage;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.*;

class RecordTest {

    @Test
    void shouldSerializeRecord() {

        Record record = new Record(1, "Vijit");

        byte[] data = record.serialize();

        assertEquals(13, data.length);

        ByteBuffer buffer = ByteBuffer.wrap(data);

        assertEquals(1, buffer.getInt());
        assertEquals(5, buffer.getInt());
    }

    @Test
    void shouldDeserializeRecord() {

        Record original = new Record(1, "Vijit");

        byte[] data = original.serialize();

        Record restored = Record.deserialize(
                ByteBuffer.wrap(data)
        );

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getValue(), restored.getValue());
    }

    @Test
    void shouldHandleEmptyString() {

        Record original = new Record(1, "");

        Record restored = Record.deserialize(
                ByteBuffer.wrap(original.serialize())
        );

        assertEquals(1, restored.getId());
        assertEquals("", restored.getValue());
    }

    @Test
    void shouldHandleUnicodeCharacters() {

        Record original = new Record(1, "Gwalior 🚀");

        Record restored = Record.deserialize(
                ByteBuffer.wrap(original.serialize())
        );

        assertEquals(original.getValue(), restored.getValue());
    }

    @Test
    void shouldRejectNegativeId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Record(-1, "Vijit")
        );
    }

    @Test
    void shouldRejectNullValue() {

        assertThrows(
                NullPointerException.class,
                () -> new Record(1, null)
        );
    }

    @Test
    void shouldRejectInsufficientBytes() {

        ByteBuffer buffer = ByteBuffer.allocate(4);

        assertThrows(
                IllegalArgumentException.class,
                () -> Record.deserialize(buffer)
        );
    }
}
