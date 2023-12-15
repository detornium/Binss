package com.detornium.binss.io;

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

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

    private void readToBuffer(int len) throws IOException {
        if (read(readBuffer, 0, len) < len) {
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
        byte[] readBuffer = new byte[len];
        if (read(readBuffer) < len) {
            throw new EOFException();
        }

        int i = 0;
        while (readBuffer[i] != 0) {
            i++;
        }
        return new String(readBuffer, 0, i);
    }

    public byte readByte() throws IOException {
        return (byte) read();
    }

    public int readUnsignedByte() throws IOException {
        return read();
    }

    public short readShort() throws IOException {
        readToBuffer(Short.BYTES);
        return (short) ((readBuffer[1] & 0xFF) << 8 | (readBuffer[0] & 0xFF));
    }

    public int readUnsignedShort() throws IOException {
        return Short.toUnsignedInt(readShort());
    }

    public int readInt() throws IOException {
        readToBuffer(Integer.BYTES);
        return (readBuffer[3] & 0xFF) << 24 | (readBuffer[2] & 0xFF) << 16 | (readBuffer[1] & 0xFF) << 8 | (readBuffer[0] & 0xFF);
    }

    public long readUnsignedInt() throws IOException {
        return Integer.toUnsignedLong(readInt());
    }

    public long readLong() throws IOException {
        readToBuffer(Long.BYTES);
        return (readBuffer[0] & 0xFFL) |
                ((readBuffer[1] & 0xFFL) << 8) |
                ((readBuffer[2] & 0xFFL) << 16) |
                ((readBuffer[3] & 0xFFL) << 24) |
                ((readBuffer[4] & 0xFFL) << 32) |
                ((readBuffer[5] & 0xFFL) << 40) |
                ((readBuffer[6] & 0xFFL) << 48) |
                ((readBuffer[7] & 0xFFL) << 56);
    }

    public float readFloat() throws IOException {
        return Float.intBitsToFloat(readInt());
    }

    public double readDouble() throws IOException {
        return Double.longBitsToDouble(readLong());
    }

    public long getCurrentOffset() {
        return offset;
    }
}