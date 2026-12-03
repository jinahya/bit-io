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

import java.io.IOException;

/**
 * An interface for encoding a value of a specific type to a {@link BitOutput}.
 *
 * <p>An encoder is the unit of <em>serialization</em>: it knows how to encode one value of type {@code T} onto the
 * bit stream. Implement it (as a named class, since this library targets Java 1.6 and has no lambdas) and invoke
 * {@link #write(BitOutput, Object)} with the bit output to encode to.</p>
 *
 * <p>This interface is the encoder-named counterpart of {@link BitWriter}, which serves the same role and is what
 * {@link BitOutput#writeObject(BitWriter, Object)} currently accepts.</p>
 *
 * @param <T> value type parameter
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see BitDecoder
 * @see BitWriter
 * @see BitCodec
 */
@FunctionalInterface
interface BitEncoder<T> {

    /**
     * Encodes specified value to specified bit output.
     *
     * @param output the bit output to which the value is encoded; must not be {@code null}.
     * @param value  the value to encode; {@code null} is accepted only when this encoder explicitly supports it.
     * @throws IOException if an I/O error occurs.
     * @see BitDecoder#read(BitInput)
     */
    void write(BitOutput output, T value) throws IOException;
}
