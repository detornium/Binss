/*
 * Copyright 2025 Taras Semaniv
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.detornium.binss.io;

import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.LinkedList;

public class BinaryOutputStream extends FilterOutputStream {
    private long offset;
    protected OutputStream originalOut;
    private final byte[] writeBuffer = new byte[8];

    private final LinkedList<SubStream> subStreams = new LinkedList<>();

    public BinaryOutputStream(OutputStream out, long startOffset) {
        this(out);
        this.offset = startOffset;
    }

    public BinaryOutputStream(OutputStream out) {
        super(out);
        this.originalOut = out;
    }

    public synchronized void write(int b) throws IOException {
        out.write(b);
        incrementOffset(1);
    }

    public synchronized void write(byte b[], int off, int len)
            throws IOException {
        out.write(b, off, len);
        incrementOffset(len);
    }

    public final void writeBoolean(boolean v) throws IOException {
        write(v ? 1 : 0);
    }

    /**
     * Writes null terminated string to output
     *
     * @param str string to write
     * @param len number of bytes to reserve for string
     * @throws IOException if IO error occurs
     */
    public final void writeNullTerminatedString(String str, int len) throws IOException {
        byte[] buffer = new byte[len];
        setNullTerminatedStringInBuffer(buffer, 0, str, len);
        write(buffer);
    }

    public final void writeNullTerminatedStrings(String[] strings, int len) throws IOException {
        byte[] buffer = new byte[len * strings.length];

        for (int idx = 0; idx < strings.length; idx++) {
            int offset = idx * len;
            setNullTerminatedStringInBuffer(buffer, offset, strings[idx], len);
        }

        write(buffer);
    }

    private void setNullTerminatedStringInBuffer(byte[] buffer, int offset, String str, int len) {
        if (str != null) {
            int lenToCopy = str.length() >= len ? len - 1 : str.length();
            System.arraycopy(str.getBytes(), 0, buffer, offset, lenToCopy);
        }
    }

    public final void writeUnsignedByte(int b) throws IOException {
        write(b);
    }

    public final void writeUnsignedBytes(int[] bytes) throws IOException {
        byte[] buffer = new byte[bytes.length];

        for (int idx = 0; idx < bytes.length; idx++) {
            buffer[idx] = (byte) bytes[idx];
        }

        write(buffer);
    }

    public final void writeUnsignedBytesBoxed(Integer[] bytes) throws IOException {
        byte[] buffer = new byte[bytes.length];

        for (int idx = 0; idx < bytes.length; idx++) {
            buffer[idx] = (byte) bytes[idx].intValue();
        }

        write(buffer);
    }

    public final void writeByte(byte b) throws IOException {
        write(b);
    }

    public final void writeBytes(byte[] bytes) throws IOException {
        write(bytes);
    }

    public final void writeBytesBoxed(Byte[] bytes) throws IOException {
        byte[] buffer = new byte[bytes.length];

        for (int idx = 0; idx < bytes.length; idx++) {
            buffer[idx] = bytes[idx];
        }

        write(buffer);
    }

    public final void writeUnsignedShort(int s) throws IOException {
        writeShort((short) s);
    }

    public final void writeUnsignedShorts(int[] shorts) throws IOException {
        byte[] buffer = new byte[shorts.length * Short.BYTES];

        for (int idx = 0; idx < shorts.length; idx++) {
            setShortInBuffer(buffer, idx * Short.BYTES, (short) shorts[idx]);
        }

        write(buffer);
    }

    public final void writeUnsignedShortsBoxed(Integer[] shorts) throws IOException {
        byte[] buffer = new byte[shorts.length * Short.BYTES];

        for (int idx = 0; idx < shorts.length; idx++) {
            setShortInBuffer(buffer, idx * Short.BYTES, (short) shorts[idx].intValue()); // TODO: check if this is correct
        }

        write(buffer);
    }

    public final void writeShort(short s) throws IOException {
        writeBuffer[0] = (byte) (s & 0xFF);
        writeBuffer[1] = (byte) ((s >> 8) & 0xFF);
        write(writeBuffer, 0, Short.BYTES);
    }

    public final void writeShorts(short[] shorts) throws IOException {
        byte[] buffer = new byte[shorts.length * Short.BYTES];

        for (int idx = 0; idx < shorts.length; idx++) {
            setShortInBuffer(buffer, idx * Short.BYTES, shorts[idx]);
        }

        write(buffer);
    }

    public final void writeShortsBoxed(Short[] shorts) throws IOException {
        byte[] buffer = new byte[shorts.length * Short.BYTES];

        for (int idx = 0; idx < shorts.length; idx++) {
            setShortInBuffer(buffer, idx * Short.BYTES, shorts[idx]);
        }

        write(buffer);
    }

    private void setShortInBuffer(byte[] buffer, int offset, short value) {
        buffer[offset] = (byte) (value & 0xFF);
        buffer[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }

    public final void writeUnsignedInt(long i) throws IOException {
        writeInt((int) i);
    }

    public final void writeUnsignedInts(long[] ints) throws IOException {
        byte[] buffer = new byte[ints.length * Integer.BYTES];

        for (int idx = 0; idx < ints.length; idx++) {
            setIntInBuffer(buffer, idx * Integer.BYTES, (int) ints[idx]);
        }

        write(buffer);
    }

    public final void writeUnsignedIntsBoxed(Long[] ints) throws IOException {
        byte[] buffer = new byte[ints.length * Integer.BYTES];

        for (int idx = 0; idx < ints.length; idx++) {
            setIntInBuffer(buffer, idx * Integer.BYTES, (int) ints[idx].longValue()); // TODO: check if this is correct
        }

        write(buffer);
    }

    public final void writeInt(int i) throws IOException {
        writeBuffer[0] = (byte) (i & 0xFF);
        writeBuffer[1] = (byte) ((i >> 8) & 0xFF);
        writeBuffer[2] = (byte) ((i >> 16) & 0xFF);
        writeBuffer[3] = (byte) ((i >> 24) & 0xFF);
        write(writeBuffer, 0, Integer.BYTES);
    }

    public final void writeInts(int[] ints) throws IOException {
        byte[] buffer = new byte[ints.length * Integer.BYTES];

        for (int idx = 0; idx < ints.length; idx++) {
            setIntInBuffer(buffer, idx * Integer.BYTES, ints[idx]);
        }

        write(buffer);
    }

    public final void writeIntsBoxed(Integer[] ints) throws IOException {
        byte[] buffer = new byte[ints.length * Integer.BYTES];

        for (int idx = 0; idx < ints.length; idx++) {
            setIntInBuffer(buffer, idx * Integer.BYTES, ints[idx]);
        }

        write(buffer);
    }

    private void setIntInBuffer(byte[] buffer, int offset, int value) {
        buffer[offset] = (byte) (value & 0xFF);
        buffer[offset + 1] = (byte) ((value >> 8) & 0xFF);
        buffer[offset + 2] = (byte) ((value >> 16) & 0xFF);
        buffer[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    public final void writeLong(long l) throws IOException {
        writeBuffer[0] = (byte) (l & 0xFF);
        writeBuffer[1] = (byte) ((l >> 8) & 0xFF);
        writeBuffer[2] = (byte) ((l >> 16) & 0xFF);
        writeBuffer[3] = (byte) ((l >> 24) & 0xFF);
        writeBuffer[4] = (byte) ((l >> 32) & 0xFF);
        writeBuffer[5] = (byte) ((l >> 40) & 0xFF);
        writeBuffer[6] = (byte) ((l >> 48) & 0xFF);
        writeBuffer[7] = (byte) ((l >> 56) & 0xFF);
        write(writeBuffer, 0, Long.BYTES);
    }

    public final void writeLongs(long[] longs) throws IOException {
        byte[] buffer = new byte[longs.length * Long.BYTES];

        for (int idx = 0; idx < longs.length; idx++) {
            setLongInBuffer(buffer, idx * Long.BYTES, longs[idx]);
        }

        write(buffer);
    }

    public final void writeLongsBoxed(Long[] longs) throws IOException {
        byte[] buffer = new byte[longs.length * Long.BYTES];

        for (int idx = 0; idx < longs.length; idx++) {
            setLongInBuffer(buffer, idx * Long.BYTES, longs[idx]);
        }

        write(buffer);
    }

    private void setLongInBuffer(byte[] buffer, int offset, long value) {
        buffer[offset] = (byte) (value & 0xFF);
        buffer[offset + 1] = (byte) ((value >> 8) & 0xFF);
        buffer[offset + 2] = (byte) ((value >> 16) & 0xFF);
        buffer[offset + 3] = (byte) ((value >> 24) & 0xFF);
        buffer[offset + 4] = (byte) ((value >> 32) & 0xFF);
        buffer[offset + 5] = (byte) ((value >> 40) & 0xFF);
        buffer[offset + 6] = (byte) ((value >> 48) & 0xFF);
        buffer[offset + 7] = (byte) ((value >> 56) & 0xFF);
    }

    public final void writeFloat(float f) throws IOException {
        writeInt(Float.floatToIntBits(f));
    }

    public final void writeFloats(float[] floats) throws IOException {
        byte[] buffer = new byte[floats.length * Float.BYTES];

        for (int idx = 0; idx < floats.length; idx++) {
            setIntInBuffer(buffer, idx * Float.BYTES, Float.floatToIntBits(floats[idx]));
        }

        write(buffer);
    }

    public final void writeFloatsBoxed(Float[] floats) throws IOException {
        byte[] buffer = new byte[floats.length * Float.BYTES];

        for (int idx = 0; idx < floats.length; idx++) {
            setIntInBuffer(buffer, idx * Float.BYTES, Float.floatToIntBits(floats[idx]));
        }

        write(buffer);
    }

    public final void writeDouble(double d) throws IOException {
        writeLong(Double.doubleToLongBits(d));
    }

    public final void writeDoubles(double[] doubles) throws IOException {
        byte[] buffer = new byte[doubles.length * Double.BYTES];

        for (int idx = 0; idx < doubles.length; idx++) {
            setLongInBuffer(buffer, idx * Double.BYTES, Double.doubleToLongBits(doubles[idx]));
        }

        write(buffer);
    }

    public final void writeDoublesBoxed(Double[] doubles) throws IOException {
        byte[] buffer = new byte[doubles.length * Double.BYTES];

        for (int idx = 0; idx < doubles.length; idx++) {
            setLongInBuffer(buffer, idx * Double.BYTES, Double.doubleToLongBits(doubles[idx]));
        }

        write(buffer);
    }

    public synchronized BinaryOutputStream writeDeferred(final long bytesCount) throws IOException {
        incrementOffset(bytesCount);
        if (!subStreams.isEmpty()) {
            out.close(); // current out pointing to the tail sub stream
        }

        SubStream defferedSubStream = new SubStream(bytesCount, this::compact);
        SubStream tailSubStream = new SubStream();

        subStreams.add(defferedSubStream);
        subStreams.add(tailSubStream);

        out = tailSubStream;

        return new BinaryOutputStream(defferedSubStream);
    }

    private void compact() throws IOException {
        Iterator<SubStream> subStreamIterator = subStreams.iterator();
        while (subStreamIterator.hasNext()) {
            SubStream subStream = subStreamIterator.next();
            if (subStream.isClosed() || !subStreamIterator.hasNext()) {
                subStream.writeTo(originalOut);
                subStreamIterator.remove();
            } else {
                break;
            }
        }

        if (subStreams.isEmpty()) {
            out = originalOut; // switch to original stream
        }
    }

    private void incrementOffset(long increment) {
        offset += increment;
    }

    public long getCurrentOffset() {
        return offset;
    }

    private static class SubStream extends ByteArrayOutputStream {
        private Long expectedSize = null;
        private boolean closed = false;
        private CloseHandler onClose = null;

        private SubStream() {
        }

        private SubStream(Long expectedSize, CloseHandler onClose) {
            this.expectedSize = expectedSize;
            this.onClose = onClose;
        }

        @Override
        public void close() throws IOException {
            super.close();
            if (expectedSize != null && expectedSize != size()) {
                throw new IOException("Bytes written count doesn't match with reserved bytes count. Expected:%d Actual:%s".formatted(expectedSize, size()));
            }
            closed = true;
            if (onClose != null) {
                onClose.fire();
            }
        }

        private boolean isClosed() {
            return closed;
        }

        @FunctionalInterface
        private interface CloseHandler {
            void fire() throws IOException;
        }

    }
}