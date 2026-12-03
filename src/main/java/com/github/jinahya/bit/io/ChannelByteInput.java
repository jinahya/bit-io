package com.github.jinahya.bit.io;

/*-
 * #%L
 * bit-io
 * %%
 * Copyright (C) 2014 - 2019 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.Objects;

/**
 * A byte input which reads bytes from a readable byte channel. Bytes are read through an internal
 * {@link java.nio.ByteBuffer} which is recharged from the channel whenever it drains.
 *
 * <p>The channel is expected to be in blocking mode. A channel read which reads no bytes is retried, without any pause
 * or limit, until at least one byte is read or the end of the channel is reached; hence a non-blocking channel makes
 * {@link #read()} busy-wait.</p>
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see ChannelByteOutput
 */
class ChannelByteInput
        extends AbstractByteInput<ReadableByteChannel> {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance with specified channel and buffer. The {@code buffer}'s position and limit are reset so
     * that it starts <em>drained</em> (no {@link ByteBuffer#hasRemaining() remaining}); only its
     * {@link ByteBuffer#capacity() capacity} matters.
     *
     * @implNote Each {@link ReadableByteChannel#read(ByteBuffer) channel read} transfers at most the buffer's
     *         {@link ByteBuffer#capacity() capacity} bytes, so a small capacity costs throughput; with a capacity
     *         of {@code 1}, every byte takes its own channel read.
     * @param source the channel from which bytes are read; must not be {@code null}.
     * @param buffer a byte buffer for reading bytes from the {@code channel}; must not be {@code null} and must have a
     *               non-zero {@link ByteBuffer#capacity() capacity}.
     * @throws NullPointerException     if {@code source} or {@code buffer} is {@code null}.
     * @throws IllegalArgumentException if {@code buffer}'s {@link ByteBuffer#capacity() capacity} is zero.
     */
    ChannelByteInput(final ReadableByteChannel source, final ByteBuffer buffer) {
        super(source);
        Objects.requireNonNull(buffer, "buffer is null");
        if (buffer.capacity() == 0) {
            throw new IllegalArgumentException("buffer.capacity is zero");
        }
        buffer.position(buffer.limit()); // start drained so the first read() charges from the channel
        this.buffered = new BufferByteInput(buffer);
    }

    /**
     * Creates a new instance with specified channel and a newly {@link ByteBuffer#allocate(int) allocated} buffer of
     * specified capacity.
     *
     * @implNote Each {@link ReadableByteChannel#read(ByteBuffer) channel read} transfers at most {@code capacity}
     *         bytes, so a small capacity costs throughput; with a capacity of {@code 1}, every byte takes its own
     *         channel read.
     * @param source   the channel from which bytes are read; must not be {@code null}.
     * @param capacity the capacity of the internal buffer; must be positive.
     * @throws NullPointerException     if {@code source} is {@code null}.
     * @throws IllegalArgumentException if {@code capacity} is not positive.
     * @see #ChannelByteInput(ReadableByteChannel, ByteBuffer)
     */
    public ChannelByteInput(final ReadableByteChannel source, final int capacity) {
        this(source, ByteBuffer.allocate(_Utils.requireValidBufferCapacity(capacity)));
    }

    // -----------------------------------------------------------------------------------------------------------------
    @Override
    public String toString() {
        return super.toString() + "{"
               + "buffered=" + buffered
               + "}";
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * {@inheritDoc} The {@code read()} method of {@code ChannelByteInput} class, if required, charges the
     * {@link #buffered}'s buffer from the {@link #source channel} and returns the result of its
     * {@link BufferByteInput#read()}.
     *
     * @return {@inheritDoc}
     * @throws IOException {@inheritDoc}
     * @see ChannelByteOutput#write(int)
     */
    @Override
    public int read() throws IOException {
        if (!buffered.source.hasRemaining()) {
            for (buffered.source.clear(); buffered.source.position() == 0; ) {
                if (source.read(buffered.source) == -1) {
                    buffered.source.flip(); // leave drained (nothing read) so that a subsequent read() re-probes
                    throw new EOFException("end of channel reached");
                }
            }
            buffered.source.flip();
        }
        return buffered.read();
    }

    // -------------------------------------------------------------------------------------------------------- buffered

    /**
     * The buffer-backed byte input read from after its buffer is charged from the {@link #source channel}.
     */
    private final BufferByteInput buffered;
}
