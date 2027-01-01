
package com.bachdb.storage;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.*;

class PageTest {

    @Test
    void shouldCreatePageWithCorrectSize() {

        Page page = new Page(0);

        assertEquals(Page.PAGE_SIZE, page.getData().length);
    }

    @Test
    void shouldAssignCorrectPageId() {

        Page page = new Page(5);

        assertEquals(5, page.getPageId());
    }

    @Test
    void shouldInitializePageWithZeroes() {

        Page page = new Page(0);

        for (byte b : page.getData()) {
            assertEquals(0, b);
        }
    }

    @Test
    void shouldRejectNegativePageId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Page(-1)
        );
    }

    @Test
    void shouldReadAndWriteUsingByteBuffer() {

        Page page = new Page(0);

        ByteBuffer buffer = page.getBuffer();

        buffer.putInt(100);
        buffer.putDouble(99.5);

        buffer.flip();

        assertEquals(100, buffer.getInt());
        assertEquals(99.5, buffer.getDouble());
    }
}
