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

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class BinaryInputStream extends FilterInputStream {
    private static final int EOF = -1;

    private long offset = 0;
    private long marked;
    private final byte[] readBuffer = new byte[8];

    public BinaryInputStream(InputStream in) {
        super(in);
    }

    @Override
    public int read() throws IOException {
        int result = super.read();
        if (result == EOF) {
            throw new EOFException();
        }
        offset++;
        return result;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int bytesCount = super.read(b, off, len);
        if (bytesCount > 0) {
            offset += bytesCount;
        }
        return bytesCount;
    }

    private void readToBuffer(byte[] buffer, int len) throws IOException {
        if (read(buffer, 0, len) < len) {
            throw new EOFException();
        }
    }

    @Override
    public long skip(long n) throws IOException {
        long bytesSkipped = super.skip(n);
        offset += bytesSkipped;
        return bytesSkipped;
    }

    @Override
    public synchronized void mark(int readlimit) {
        super.mark(readlimit);
        marked = offset;
    }

    @Override
    public synchronized void reset() throws IOException {
        super.reset();
        offset = marked;
    }

    public final String readNullTerminatedString(int len) throws IOException {
        byte[] buffer = new byte[len];
        readToBuffer(buffer, len);
        return nullTerminatedStringFromBuffer(buffer, 0, len);
    }

    public String[] readNullTerminatedStrings(int len, int count) throws IOException {
        String[] result = new String[count];

        byte[] buffer = new byte[len * count];
        readToBuffer(buffer, buffer.length);

        for (int idx = 0; idx < count; idx++) {
            int offset = idx * len;
            result[idx] = nullTerminatedStringFromBuffer(buffer, offset, len);
        }
        return result;
    }

    private String nullTerminatedStringFromBuffer(byte[] buffer, int offset, int len) {
        int i;
        for (i = 0; i < len && buffer[offset + i] != 0; i++) {
        }
        return new String(buffer, offset, i);
    }

    public byte readByte() throws IOException {
        return (byte) read();
    }

    public byte[] readBytes(int len) throws IOException {
        byte[] result = new byte[len];
        readToBuffer(result, len);
        return result;
    }

    public Byte[] readBoxedBytes(int len) throws IOException {
        byte[] buffer = new byte[len];
        readToBuffer(buffer, len);

        Byte[] result = new Byte[len];
        for (int i = 0; i < len; i++) {
            result[i] = buffer[i];
        }
        return result;
    }

    public int readUnsignedByte() throws IOException {
        return read();
    }

    public int[] readUnsignedBytes(int len) throws IOException {
        byte[] buffer = new byte[len];
        readToBuffer(buffer, len);

        int[] result = new int[len];
        for (int i = 0; i < len; i++) {
            result[i] = Byte.toUnsignedInt(buffer[i]);
        }

        return result;
    }

    public Integer[] readBoxedUnsignedBytes(int len) throws IOException {
        byte[] buffer = new byte[len];
        readToBuffer(buffer, len);

        Integer[] result = new Integer[len];
        for (int i = 0; i < len; i++) {
            result[i] = Byte.toUnsignedInt(buffer[i]);
        }

        return result;
    }

    public short readShort() throws IOException {
        readToBuffer(readBuffer, Short.BYTES);
        return (short) ((readBuffer[1] & 0xFF) << 8
                | (readBuffer[0] & 0xFF));
    }

    public short[] readShorts(int len) throws IOException {
        byte[] buffer = new byte[len * Short.BYTES];
        readToBuffer(buffer, buffer.length);

        short[] result = new short[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Short.BYTES;
            result[i] = shortFromBuffer(buffer, offset);
        }

        return result;
    }

    public Short[] readBoxedShorts(int len) throws IOException {
        byte[] buffer = new byte[len * Short.BYTES];
        readToBuffer(buffer, buffer.length);

        Short[] result = new Short[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Short.BYTES;
            result[i] = shortFromBuffer(buffer, offset);
        }

        return result;
    }

    public int readUnsignedShort() throws IOException {
        return Short.toUnsignedInt(readShort());
    }

    public int[] readUnsignedShorts(int len) throws IOException {
        byte[] buffer = new byte[len * Short.BYTES];
        readToBuffer(buffer, buffer.length);

        int[] result = new int[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Short.BYTES;
            result[i] = Short.toUnsignedInt(shortFromBuffer(buffer, offset));
        }

        return result;
    }

    public Integer[] readBoxedUnsignedShorts(int len) throws IOException {
        byte[] buffer = new byte[len * Short.BYTES];
        readToBuffer(buffer, buffer.length);

        Integer[] result = new Integer[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Short.BYTES;
            result[i] = Short.toUnsignedInt(shortFromBuffer(buffer, offset));
        }

        return result;
    }

    private short shortFromBuffer(byte[] buffer, int offset) {
        return (short) ((buffer[offset + 1] & 0xFF) << 8 |
                (buffer[offset] & 0xFF));
    }

    public int readInt() throws IOException {
        readToBuffer(readBuffer, Integer.BYTES);
        return (readBuffer[3] & 0xFF) << 24 |
                (readBuffer[2] & 0xFF) << 16 |
                (readBuffer[1] & 0xFF) << 8 |
                (readBuffer[0] & 0xFF);
    }

    public int[] readInts(int len) throws IOException {
        byte[] buffer = new byte[len * Integer.BYTES];
        readToBuffer(buffer, buffer.length);

        int[] result = new int[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Integer.BYTES;
            result[i] = intFromBuffer(buffer, offset);
        }

        return result;
    }

    public Integer[] readBoxedInts(int len) throws IOException {
        byte[] buffer = new byte[len * Integer.BYTES];
        readToBuffer(buffer, buffer.length);

        Integer[] result = new Integer[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Integer.BYTES;
            result[i] = intFromBuffer(buffer, offset);
        }

        return result;
    }

    public long readUnsignedInt() throws IOException {
        return Integer.toUnsignedLong(readInt());
    }

    public long[] readUnsignedInts(int len) throws IOException {
        byte[] buffer = new byte[len * Integer.BYTES];
        readToBuffer(buffer, buffer.length);

        long[] result = new long[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Integer.BYTES;
            result[i] = Integer.toUnsignedLong(intFromBuffer(buffer, offset));
        }

        return result;
    }

    public Long[] readBoxedUnsignedInts(int len) throws IOException {
        byte[] buffer = new byte[len * Integer.BYTES];
        readToBuffer(buffer, buffer.length);

        Long[] result = new Long[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Integer.BYTES;
            result[i] = Integer.toUnsignedLong(intFromBuffer(buffer, offset));
        }

        return result;
    }

    int intFromBuffer(byte[] buffer, int offset) {
        return (buffer[offset + 3] & 0xFF) << 24 | (buffer[offset + 2] & 0xFF) << 16 | (buffer[offset + 1] & 0xFF) << 8 | (buffer[offset] & 0xFF);
    }

    public long readLong() throws IOException {
        readToBuffer(readBuffer, Long.BYTES);
        return (readBuffer[0] & 0xFFL) |
                ((readBuffer[1] & 0xFFL) << 8) |
                ((readBuffer[2] & 0xFFL) << 16) |
                ((readBuffer[3] & 0xFFL) << 24) |
                ((readBuffer[4] & 0xFFL) << 32) |
                ((readBuffer[5] & 0xFFL) << 40) |
                ((readBuffer[6] & 0xFFL) << 48) |
                ((readBuffer[7] & 0xFFL) << 56);
    }

    public long[] readLongs(int len) throws IOException {
        byte[] buffer = new byte[len * Long.BYTES];
        readToBuffer(buffer, buffer.length);

        long[] result = new long[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Long.BYTES;
            result[i] = longFromBuffer(buffer, offset);
        }

        return result;
    }

    public Long[] readBoxedLongs(int len) throws IOException {
        byte[] buffer = new byte[len * Long.BYTES];
        readToBuffer(buffer, buffer.length);

        Long[] result = new Long[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Long.BYTES;
            result[i] = longFromBuffer(buffer, offset);
        }

        return result;
    }

    private long longFromBuffer(byte[] buffer, int offset) {
        return (buffer[offset] & 0xFFL) |
                ((buffer[offset + 1] & 0xFFL) << 8) |
                ((buffer[offset + 2] & 0xFFL) << 16) |
                ((buffer[offset + 3] & 0xFFL) << 24) |
                ((buffer[offset + 4] & 0xFFL) << 32) |
                ((buffer[offset + 5] & 0xFFL) << 40) |
                ((buffer[offset + 6] & 0xFFL) << 48) |
                ((buffer[offset + 7] & 0xFFL) << 56);
    }

    public float readFloat() throws IOException {
        return Float.intBitsToFloat(readInt());
    }

    public float[] readFloats(int len) throws IOException {
        byte[] buffer = new byte[len * Float.BYTES];
        readToBuffer(buffer, buffer.length);

        float[] result = new float[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Float.BYTES;
            result[i] = Float.intBitsToFloat(intFromBuffer(buffer, offset));
        }

        return result;
    }

    public Float[] readBoxedFloats(int len) throws IOException {
        byte[] buffer = new byte[len * Float.BYTES];
        readToBuffer(buffer, buffer.length);

        Float[] result = new Float[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Float.BYTES;
            result[i] = Float.intBitsToFloat(intFromBuffer(buffer, offset));
        }

        return result;
    }

    public double readDouble() throws IOException {
        return Double.longBitsToDouble(readLong());
    }

    public double[] readDoubles(int len) throws IOException {
        byte[] buffer = new byte[len * Double.BYTES];
        readToBuffer(buffer, buffer.length);

        double[] result = new double[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Double.BYTES;
            result[i] = Double.longBitsToDouble(longFromBuffer(buffer, offset));
        }

        return result;
    }

    public Double[] readBoxedDoubles(int len) throws IOException {
        byte[] buffer = new byte[len * Double.BYTES];
        readToBuffer(buffer, buffer.length);

        Double[] result = new Double[len];
        for (int i = 0; i < len; i++) {
            int offset = i * Double.BYTES;
            result[i] = Double.longBitsToDouble(longFromBuffer(buffer, offset));
        }

        return result;
    }

    public long getCurrentOffset() {
        return offset;
    }
}