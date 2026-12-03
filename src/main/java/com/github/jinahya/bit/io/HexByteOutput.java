package com.github.jinahya.bit.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.Objects;

/**
 * A byte output that writes bytes to an {@link Appendable} as hexadecimal digits, formatted with a {@link HexFormat}.
 *
 * <p>Each byte is appended as the format's {@link HexFormat#prefix() prefix}, two hexadecimal digits, in the format's
 * {@link HexFormat#isUpperCase() case}, the high nibble first, and the format's {@link HexFormat#suffix() suffix};
 * bytes after the first are preceded by the format's {@link HexFormat#delimiter() delimiter}. That is, the appended
 * characters are what {@link HexFormat#formatHex(byte[])} would format for all the bytes written.</p>
 *
 * <p>Unlike {@link AppendableByteOutput}'s default mapping, every byte is appended as soon as it is written; no byte
 * is held pending.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see HexByteInput
 */
class HexByteOutput
        extends AppendableByteOutput {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance which writes bytes to specified appendable as hexadecimal digits, formatted with
     * specified format.
     *
     * @param target the appendable to which hexadecimal digits are appended; must not be {@code null}.
     * @param format the format of the hexadecimal digits; must not be {@code null}.
     * @throws NullPointerException if either {@code target} or {@code format} is {@code null}.
     */
    HexByteOutput(final Appendable target, final HexFormat format) {
        super(target, Byte.BYTES);
        this.format = Objects.requireNonNull(format, "format is null");
    }

    /**
     * Creates a new instance which writes bytes to specified appendable as plain lower case hexadecimal digits, with
     * no delimiters, prefixes, or suffixes.
     *
     * @param target the appendable to which hexadecimal digits are appended; must not be {@code null}.
     * @throws NullPointerException if {@code target} is {@code null}.
     * @see HexFormat#of()
     */
    HexByteOutput(final Appendable target) {
        this(target, HexFormat.of());
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * {@inheritDoc} The {@code drain(ByteBuffer)} method of {@code HexByteOutput} class appends the delimiter, unless
     * it is the first byte, and the prefix, the two hexadecimal digits, and the suffix of a single byte.
     *
     * @param buffer {@inheritDoc}
     * @throws IOException {@inheritDoc}
     */
    @Override
    void drain(final ByteBuffer buffer) throws IOException {
        try {
            if (!first) {
                target.append(format.delimiter());
            }
            final int offset = buffer.arrayOffset();
            format.formatHex(target, buffer.array(), offset + buffer.position(), offset + buffer.limit());
        } catch (final UncheckedIOException uioe) {
            throw uioe.getCause();
        }
        buffer.position(buffer.limit());
        first = false;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private final HexFormat format;

    private boolean first = true;
}
