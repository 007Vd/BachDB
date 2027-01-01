
package com.bachdb.storage;

import java.nio.ByteBuffer;

public class Page {

    public static final int PAGE_SIZE = 4096;

    private final int pageId;
    private final byte[] data;

    public Page(int pageId) {

        if (pageId < 0) {
            throw new IllegalArgumentException(
                    "Page ID cannot be negative"
            );
        }

        this.pageId = pageId;
        this.data = new byte[PAGE_SIZE];
    }

    public int getPageId() {
        return pageId;
    }

    public byte[] getData() {
        return data;
    }

    public ByteBuffer getBuffer() {
        return ByteBuffer.wrap(data);
    }
}
