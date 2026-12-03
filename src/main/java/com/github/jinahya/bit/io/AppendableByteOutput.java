package com.github.jinahya.bit.io;

import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * A byte output that writes bytes to an {@link Appendable}, such as a {@link java.io.Writer}, a {@link StringBuilder},
 * or a {@link java.nio.CharBuffer}.
 *
 * <p>Bytes are written into an internal buffer of a fixed capacity, which is {@link #drain(ByteBuffer) drained} to the
 * appendable, by a mapping between bytes and characters, whenever it becomes full. By default, every two bytes written
 * are composed into a single {@code char}, the first byte as its high byte; i.e., the appendable receives the bytes as
 * <em>UTF-16BE</em> code units. Subclasses, in this package, may apply another mapping by overriding
 * {@link #drain(ByteBuffer)} with a matching capacity.</p>
 *
 * <p>Bytes are passed to the appendable only in full buffers. Trailing bytes which do not fill the buffer are held
 * pending and are <strong>never</strong> written on their own; callers should keep the total number of bytes a
 * multiple of the capacity, e.g. by finishing with {@link BitOutput#align(int) align(2)} for the default mapping. This
 * class does not flush the appendable.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see ReadableByteInput
 */
class AppendableByteOutput
        extends AbstractByteOutput<Appendable> {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance which writes bytes to specified appendable through a buffer of specified capacity.
     *
     * @param target   the appendable to which characters are appended; must not be {@code null}.
     * @param capacity the capacity of the internal buffer; must be positive.
     * @throws NullPointerException     if {@code target} is {@code null}.
     * @throws IllegalArgumentException if {@code capacity} is not positive.
     */
    AppendableByteOutput(final Appendable target, final int capacity) {
        super(target);
        delegate = new BufferByteOutput(ByteBuffer.allocate(_Utils.requireValidBufferCapacity(capacity)));
    }

    /**
     * Creates a new instance which writes bytes to specified appendable, taking every two bytes as a character.
     *
     * @param target the appendable to which characters are appended; must not be {@code null}.
     * @throws NullPointerException if {@code target} is {@code null}.
     */
    AppendableByteOutput(final Appendable target) {
        this(target, Character.BYTES);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * {@inheritDoc} The {@code write(int)} method of {@code AppendableByteOutput} class puts the byte into the internal
     * buffer, and {@link #drain(ByteBuffer) drains} the buffer to the appendable if it becomes full.
     *
     * @param value {@inheritDoc}
     * @throws IOException {@inheritDoc}
     */
    @Override
    public final void write(final int value) throws IOException {
        delegate.write(value);
        if (delegate.target.hasRemaining()) {
            return; // the buffer is yet to be full
        }
        delegate.target.flip();
        drain(delegate.target);
        delegate.target.clear();
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Gets all bytes of specified full buffer and appends the characters they map to to the appendable. The
     * {@code drain(ByteBuffer)} method of {@code AppendableByteOutput} class gets two bytes as a single {@code char},
     * the first byte as its high byte, and appends it.
     *
     * @param buffer the {@link ByteBuffer#flip() flipped}, full, internal buffer from which bytes are got.
     * @throws IOException if an I/O error occurs.
     */
    void drain(final ByteBuffer buffer) throws IOException {
        target.append(buffer.getChar()); // high byte first
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final BufferByteOutput delegate;
}
