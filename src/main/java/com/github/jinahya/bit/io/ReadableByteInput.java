package com.github.jinahya.bit.io;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;

/**
 * A byte input that reads bytes from a {@link Readable}, such as a {@link java.io.Reader} or a {@link CharBuffer}.
 *
 * <p>Bytes are read through an internal buffer of a fixed capacity, which is {@link #fill(ByteBuffer) filled} from
 * the readable, by a mapping between characters and bytes, only when all of its bytes have been read. By default, each
 * {@code char} read from the readable is decomposed into two bytes, the high byte first; i.e., the readable's
 * characters are taken as <em>UTF-16BE</em> code units. Subclasses, in this package, may apply another mapping by
 * overriding {@link #fill(ByteBuffer)} with a matching capacity, reading characters with {@link #readChars(int)}.</p>
 *
 * <p>Characters are read from the readable only as many as each {@link #fill(ByteBuffer) fill} needs; no character is
 * read ahead.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see AppendableByteOutput
 */
class ReadableByteInput
        extends AbstractByteInput<Readable> {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance which reads bytes from specified readable through a buffer of specified capacity.
     *
     * @param source   the readable from which characters are read; must not be {@code null}.
     * @param capacity the capacity of the internal buffer; must be positive.
     * @throws NullPointerException     if {@code source} is {@code null}.
     * @throws IllegalArgumentException if {@code capacity} is not positive.
     */
    ReadableByteInput(final Readable source, final int capacity) {
        super(source);
        delegate = new BufferByteInput(ByteBuffer.allocate(_Utils.requireValidBufferCapacity(capacity)));
        delegate.source.position(delegate.source.limit()); // start drained
    }

    /**
     * Creates a new instance which reads bytes from specified readable, taking each character as two bytes.
     *
     * @param source the readable from which characters are read; must not be {@code null}.
     * @throws NullPointerException if {@code source} is {@code null}.
     */
    ReadableByteInput(final Readable source) {
        this(source, Character.BYTES);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * {@inheritDoc} The {@code read()} method of {@code ReadableByteInput} class returns the next byte of the internal
     * buffer, {@link #fill(ByteBuffer) filling} the buffer first if all of its bytes have been read.
     *
     * @return {@inheritDoc}
     * @throws EOFException if the readable reached its end.
     * @throws IOException  if an I/O error occurs.
     */
    @Override
    public final int read() throws IOException {
        if (!delegate.source.hasRemaining()) {
            delegate.source.clear();
            fill(delegate.source);
            delegate.source.flip();
            if (!delegate.source.hasRemaining()) {
                throw new IllegalStateException("no bytes filled");
            }
        }
        return delegate.read();
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Reads characters from the readable and puts the bytes they map to into specified buffer. The
     * {@code fill(ByteBuffer)} method of {@code ReadableByteInput} class reads a single {@code char} and puts its two
     * bytes, the high byte first.
     *
     * <p>An overriding method should put at least one byte, and at most the buffer's
     * {@link ByteBuffer#remaining() remaining} bytes, or throw an {@link EOFException} when the readable reached its
     * end.</p>
     *
     * @param buffer the {@link ByteBuffer#clear() cleared} internal buffer into which bytes are put.
     * @throws EOFException if the readable reached its end.
     * @throws IOException  if an I/O error occurs.
     * @see #readChars(int)
     */
    void fill(final ByteBuffer buffer) throws IOException {
        buffer.putChar(readChars(1).get()); // high byte first
    }

    /**
     * Reads exactly specified number of characters from the readable.
     *
     * <p>The readable is read repeatedly until {@code count} characters are read, since a
     * {@link Readable#read(CharBuffer) read} may read fewer characters than requested. A read which reads no
     * characters is retried, without any pause or limit.</p>
     *
     * @param count the number of characters to read; must be positive.
     * @return a char buffer, owned by this input and reused by subsequent calls, whose {@code count} characters, from
     *         its position to its limit, are the characters read.
     * @throws EOFException if the readable reached its end before {@code count} characters are read.
     * @throws IOException  if an I/O error occurs.
     */
    final CharBuffer readChars(final int count) throws IOException {
        if (chars == null || chars.capacity() < count) {
            chars = CharBuffer.allocate(_Utils.requireValidBufferCapacity(count));
        }
        chars.clear().limit(count);
        while (chars.hasRemaining()) {
            if (source.read(chars) == -1) {
                throw new EOFException("reached to an end-of-stream");
            }
        }
        return chars.flip();
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final BufferByteInput delegate;

    private CharBuffer chars;
}
