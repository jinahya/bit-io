package com.github.jinahya.bit.io;

/*-
 * #%L
 * bit-io
 * %%
 * Copyright (C) 2014 - 2026 Jinahya, Inc.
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

import java.io.IOException;
import java.util.Objects;

/**
 * An interface that both reads and writes values of a specific type; a {@link BitReader} and a {@link BitWriter} for
 * the same wire format.
 *
 * <p>Implementations should round-trip: a value written with {@link #write(BitOutput, Object)} must be read back by
 * {@link #read(BitInput)} as a value equal to the original. This also applies to {@code null}; a codec accepts
 * {@code null} only when both sides support it (e.g. when built from a {@link BitReaders#nullable(BitReader) nullable}
 * reader and a {@link BitWriters#nullable(BitWriter) nullable} writer).</p>
 *
 * <p>This interface is not a functional interface, since it declares two abstract methods. Use
 * {@link #of(BitReader, BitWriter)} to combine an existing reader and writer.</p>
 *
 * @param <T> value type parameter
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see BitReader
 * @see BitWriter
 */
public interface BitCodec<T>
        extends BitReader<T>, BitWriter<T> {

    /**
     * Returns a new codec that reads with specified reader and writes with specified writer.
     *
     * <p>The returned codec does not verify that {@code reader} and {@code writer} round-trip; the caller is
     * responsible for pairing them.</p>
     *
     * @param reader the reader to delegate reads to; must not be {@code null}.
     * @param writer the writer to delegate writes to; must not be {@code null}.
     * @param <T>    value type parameter
     * @return a new codec combining {@code reader} and {@code writer}.
     * @throws NullPointerException if either {@code reader} or {@code writer} is {@code null}.
     */
    static <T> BitCodec<T> of(final BitReader<? extends T> reader, final BitWriter<? super T> writer) {
        Objects.requireNonNull(reader, "reader is null");
        Objects.requireNonNull(writer, "writer is null");
        return new BitCodec<T>() { // @formatter:off
            @Override
            public T read(final BitInput input) throws IOException {
                Objects.requireNonNull(input, "input is null");
                return reader.read(input);
            }
            @Override
            public void write(final BitOutput output, final T value) throws IOException {
                Objects.requireNonNull(output, "output is null");
                writer.write(output, value);
            } // @formatter:on
        };
    }
}
