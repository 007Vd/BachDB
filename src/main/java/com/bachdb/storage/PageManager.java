
package com.bachdb.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public class PageManager implements AutoCloseable {

    private final FileChannel channel;

    public PageManager(Path filePath) throws IOException {

        this.channel = FileChannel.open(
                filePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.READ,
                StandardOpenOption.WRITE
        );
    }

    public void writePage(Page page) throws IOException {

        Objects.requireNonNull(page, "Page cannot be null");

        long offset = (long) page.getPageId() * Page.PAGE_SIZE;

        ByteBuffer buffer = ByteBuffer.wrap(page.getData());

        while (buffer.hasRemaining()) {

            int bytesWritten = channel.write(buffer, offset);

            if (bytesWritten <= 0) {
                throw new IOException("Unable to write page");
            }

            offset += bytesWritten;
        }
    }

    public Page readPage(int pageId) throws IOException {

        if (pageId < 0) {
            throw new IllegalArgumentException(
                    "Page ID cannot be negative"
            );
        }

        long offset = (long) pageId * Page.PAGE_SIZE;

        if (channel.size() < offset + Page.PAGE_SIZE) {
            throw new IOException("Page does not exist: " + pageId);
        }

        Page page = new Page(pageId);

        ByteBuffer buffer = ByteBuffer.wrap(page.getData());

        while (buffer.hasRemaining()) {

            int bytesRead = channel.read(buffer, offset);

            if (bytesRead <= 0) {
                throw new IOException("Unable to read complete page");
            }

            offset += bytesRead;
        }

        return page;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
