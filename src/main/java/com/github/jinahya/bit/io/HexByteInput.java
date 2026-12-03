package com.github.jinahya.bit.io;

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.Objects;

/**
 * A byte input that reads bytes from a {@link Readable} of hexadecimal digits, formatted with a {@link HexFormat}.
 *
 * <p>Each byte is read as the format's {@link HexFormat#prefix() prefix}, two hexadecimal digits, the high nibble
 * first, and the format's {@link HexFormat#suffix() suffix}; bytes after the first are preceded by the format's
 * {@link HexFormat#delimiter() delimiter}. That is, the characters are read as {@link HexFormat#parseHex(CharSequence)}
 * would parse them. Both lower case and upper case digits are accepted, regardless of the format's case.</p>
 *
 * <p>Characters are read from the readable only as many as each byte needs; no character is read ahead.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see HexByteOutput
 */
class HexByteInput
        extends ReadableByteInput {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance which reads bytes from specified readable of hexadecimal digits, formatted with specified
     * format.
     *
     * @param source the readable from which hexadecimal digits are read; must not be {@code null}.
     * @param format the format of the hexadecimal digits; must not be {@code null}.
     * @throws NullPointerException if either {@code source} or {@code format} is {@code null}.
     */
    HexByteInput(final Readable source, final HexFormat format) {
        super(source, Byte.BYTES);
        this.format = Objects.requireNonNull(format, "format is null");
        unitLength = format.prefix().length() + 2 + format.suffix().length();
    }

    /**
     * Creates a new instance which reads bytes from specified readable of plain hexadecimal digits, with no
     * delimiters, prefixes, or suffixes.
     *
     * @param source the readable from which hexadecimal digits are read; must not be {@code null}.
     * @throws NullPointerException if {@code source} is {@code null}.
     * @see HexFormat#of()
     */
    HexByteInput(final Readable source) {
        this(source, HexFormat.of());
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * {@inheritDoc} The {@code fill(ByteBuffer)} method of {@code HexByteInput} class reads the delimiter, unless it
     * is the first byte, and the prefix, the two hexadecimal digits, and the suffix of a single byte, and puts the
     * byte.
     *
     * @param buffer {@inheritDoc}
     * @throws EOFException if the readable reached its end, including in the middle of a byte.
     * @throws IOException  if the characters read do not match the format, or if an I/O error occurs.
     */
    @Override
    void fill(final ByteBuffer buffer) throws IOException {
        if (!first) {
            final String delimiter = format.delimiter();
            if (!delimiter.isEmpty()) {
                final CharSequence read = readChars(delimiter.length());
                if (CharSequence.compare(read, delimiter) != 0) {
                    throw new IOException("unexpected delimiter: '" + read + "'; expected: '" + delimiter + "'");
                }
            }
        }
        final CharSequence unit = readChars(unitLength);
        try {
            buffer.put(format.parseHex(unit));
        } catch (final IllegalArgumentException iae) {
            throw new IOException("malformed hexadecimal byte: '" + unit + "'", iae);
        }
        first = false;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final HexFormat format;

    private final int unitLength;

    private boolean first = true;
}
