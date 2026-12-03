package com.github.jinahya.bit.io;

import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.nio.ByteBuffer;

/**
 * A byte input that reads bytes from a {@link Reader}. Each {@code char} read from the reader is decomposed into two
 * bytes, the high byte first; i.e., the reader's characters are taken as <em>UTF-16BE</em> code units.
 *
 * <p>Characters are read from the reader one at a time, only when both bytes of the previous character have been
 * read; no character is read ahead.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see WriterByteOutput
 */
class ReaderByteInput
        extends AbstractByteInput<Reader> {

    /**
     * Creates a new instance which reads bytes from specified reader.
     *
     * @param source the reader from which characters are read; must not be {@code null}.
     * @throws NullPointerException if {@code source} is {@code null}.
     */
    public ReaderByteInput(final Reader source) {
        super(source);
        delegate = new BufferByteInput(ByteBuffer.allocate(Character.BYTES));
        delegate.source.position(delegate.source.limit()); // start drained
    }

    // -----------------------------------------------------------------------------------------------------------------
    /**
     * {@inheritDoc} The {@code read()} method of {@code ReaderByteInput} class returns the pending low byte of the
     * last character, if any; otherwise, reads a new character from the reader and returns its high byte.
     *
     * @return {@inheritDoc}
     * @throws EOFException if the reader reached its end.
     * @throws IOException  if an I/O error occurs.
     */
    @Override
    public int read() throws IOException {
        if (delegate.source.hasRemaining()) {
            return delegate.read();
        }
        final var value = source.read();
        if (value == -1) {
            throw new EOFException("reached to an end-of-stream");
        }
        delegate.source.clear();
        delegate.source.putChar((char) value).flip(); // high byte first
        return delegate.read();
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final BufferByteInput delegate;
}
