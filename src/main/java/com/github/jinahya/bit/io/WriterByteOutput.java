package com.github.jinahya.bit.io;

import java.io.IOException;
import java.io.Writer;
import java.nio.ByteBuffer;

/**
 * A byte output that writes bytes to a {@link Writer}. Every two bytes written are composed into a single
 * {@code char}, the first byte as its high byte; i.e., the writer receives the bytes as <em>UTF-16BE</em> code units.
 *
 * <p>A character is written to the writer only when both of its bytes have been written. A trailing odd byte is
 * held pending and is <strong>never</strong> written on its own; callers should keep the total number of bytes even,
 * e.g. by finishing with {@link BitOutput#align(int) align(2)}. This class does not flush the writer.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see ReaderByteInput
 */
class WriterByteOutput
        extends AbstractByteOutput<Writer> {

    /**
     * Creates a new instance which writes bytes to specified writer.
     *
     * @param target the writer to which characters are written; must not be {@code null}.
     * @throws NullPointerException if {@code target} is {@code null}.
     */
    public WriterByteOutput(final Writer target) {
        super(target);
        delegate = new BufferByteOutput(ByteBuffer.allocate(Character.BYTES));
    }

    // -----------------------------------------------------------------------------------------------------------------
    /**
     * {@inheritDoc} The {@code write(int)} method of {@code WriterByteOutput} class holds the byte as the high byte of
     * a pending character, or, if a high byte is already pending, writes the character composed of both bytes to the
     * writer.
     *
     * @param value {@inheritDoc}
     * @throws IOException {@inheritDoc}
     */
    @Override
    public void write(final int value) throws IOException {
        delegate.write(value);
        if (delegate.target.hasRemaining()) {
            return; // the low byte is yet to come
        }
        delegate.target.flip();
        target.write(delegate.target.getChar()); // high byte first
        delegate.target.clear();
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final BufferByteOutput delegate;
}
