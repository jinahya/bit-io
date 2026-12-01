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

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests {@link BitCodec}.
 */
class BitCodecTest {

    private static final BitReader<Integer> INT12_READER = input -> input.readInt(true, 12);

    private static final BitWriter<Integer> INT12_WRITER = (output, value) -> output.writeInt(true, 12, value);

    private static <T> byte[] write(final BitWriter<? super T> writer, final T value) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final BitOutput output = BitOutputs.from(bytes);
        output.writeObject(writer, value);
        output.align(1);
        return bytes.toByteArray();
    }

    private static <T> T read(final BitReader<? extends T> reader, final byte[] bytes) throws IOException {
        return BitInputs.from(new ByteArrayInputStream(bytes)).readObject(reader);
    }

    @Test
    void of_roundTrips() throws IOException {
        final BitCodec<Integer> codec = BitCodec.of(INT12_READER, INT12_WRITER);
        for (final int value : new int[]{0, 1, 2047, 4095}) {
            assertEquals(Integer.valueOf(value), read(codec, write(codec, value)));
        }
    }

    @Test
    void of_isInterchangeableWithDelegates() throws IOException {
        final BitCodec<Integer> codec = BitCodec.of(INT12_READER, INT12_WRITER);
        assertEquals(Integer.valueOf(1234), read(INT12_READER, write(codec, 1234)));
        assertEquals(Integer.valueOf(1234), read(codec, write(INT12_WRITER, 1234)));
    }

    @Test
    void of_acceptsWildcardDelegates() throws IOException {
        // a BitWriter<Number> is a BitWriter<? super Integer>
        final BitWriter<Number> writer = (output, value) -> output.writeInt(true, 12, value.intValue());
        final BitCodec<Integer> codec = BitCodec.of(INT12_READER, writer);
        assertEquals(Integer.valueOf(42), read(codec, write(codec, 42)));
    }

    @Test
    void of_roundTripsNullWithNullableDelegates() throws IOException {
        final BitCodec<Integer> codec = BitCodec.of(BitReaders.nullable(INT12_READER),
                                                    BitWriters.nullable(INT12_WRITER));
        assertNull(read(codec, write(codec, null)));
        assertEquals(Integer.valueOf(7), read(codec, write(codec, 7)));
    }

    @Test
    void of_throwsNullPointerException_whenReaderIsNull() {
        assertThrows(NullPointerException.class, () -> BitCodec.of(null, INT12_WRITER));
    }

    @Test
    void of_throwsNullPointerException_whenWriterIsNull() {
        assertThrows(NullPointerException.class, () -> BitCodec.of(INT12_READER, null));
    }

    @Test
    void read_throwsNullPointerException_whenInputIsNull() {
        final BitCodec<Integer> codec = BitCodec.of(INT12_READER, INT12_WRITER);
        assertThrows(NullPointerException.class, () -> codec.read(null));
    }

    @Test
    void write_throwsNullPointerException_whenOutputIsNull() {
        final BitCodec<Integer> codec = BitCodec.of(INT12_READER, INT12_WRITER);
        assertThrows(NullPointerException.class, () -> codec.write(null, 1));
    }
}
