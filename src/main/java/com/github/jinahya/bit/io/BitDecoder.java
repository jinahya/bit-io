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
 * An interface for decoding a value of a specific type from a {@link BitInput}.
 *
 * <p>A decoder is the unit of <em>deserialization</em>: it knows how to reconstruct one value of type {@code T} from
 * the bit stream. Implement it (as a named class, since this library targets Java 1.6 and has no lambdas) and invoke
 * {@link #read(BitInput)} with the bit input to decode from.</p>
 *
 * <p>This interface is the decoder-named counterpart of {@link BitReader}, which serves the same role and is what
 * {@link BitInput#readObject(BitReader)} currently accepts.</p>
 *
 * @param <T> value type parameter
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see BitEncoder
 * @see BitReader
 * @see BitCodec
 */
@FunctionalInterface
interface BitDecoder<T> {

    /**
     * Decodes a value from specified bit input.
     *
     * @param input the bit input from which the value is decoded; must not be {@code null}.
     * @return a value decoded from {@code input}; may be {@code null} only when this decoder explicitly supports it.
     * @throws IOException if an I/O error occurs.
     * @see BitEncoder#write(BitOutput, Object)
     */
    T read(BitInput input) throws IOException;
}
