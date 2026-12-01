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

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;

import static java.nio.ByteBuffer.allocate;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A class for unit-testing {@link ChannelByteOutput} class.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see ChannelByteInputTest
 */
public class ChannelByteOutputTest {

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Tests {@link ChannelByteOutput#write(int)} writing to a channel.
     *
     * @throws IOException if an I/O error occurs.
     */
    @Test
    public void writeToChannel() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final WritableByteChannel channel = Channels.newChannel(bytes);
        final ChannelByteOutput output = new ChannelByteOutput(channel, allocate(1));

        output.write(0x11); // buffers then drains immediately (capacity 1)
        output.write(0x22); // buffers then drains immediately (capacity 1)

        assertArrayEquals(new byte[]{0x11, 0x22}, bytes.toByteArray());
    }

    @Test
    public void constructorRejectsNullChannelAndBuffer() {
        assertThrows(NullPointerException.class, () -> new ChannelByteOutput(null, allocate(1)));
        assertThrows(NullPointerException.class, () -> new ChannelByteOutput(new BlackByteChannel(), null));
    }

    @Test
    public void constructorRejectsZeroCapacityBuffer() {
        assertThrows(IllegalArgumentException.class,
                     () -> new ChannelByteOutput(new BlackByteChannel(), allocate(0)));
    }

    @Test
    public void writeToChannelWithCapacity() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final WritableByteChannel channel = Channels.newChannel(bytes);
        final ChannelByteOutput output = new ChannelByteOutput(channel, 2);

        output.write(0x11);
        assertArrayEquals(new byte[0], bytes.toByteArray()); // buffered; not yet drained
        output.write(0x22);
        assertArrayEquals(new byte[]{0x11, 0x22}, bytes.toByteArray()); // full; drained
    }

    @Test
    public void constructorWithCapacityRejectsNullChannel() {
        assertThrows(NullPointerException.class, () -> new ChannelByteOutput(null, 1));
    }

    @Test
    public void constructorWithCapacityRejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new ChannelByteOutput(new BlackByteChannel(), 0));
        assertThrows(IllegalArgumentException.class, () -> new ChannelByteOutput(new BlackByteChannel(), -1));
    }
}
