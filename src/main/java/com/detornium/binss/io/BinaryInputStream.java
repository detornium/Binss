package com.detornium.binss.io;

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class BinaryInputStream extends FilterInputStream {
    private static final int EOF = -1;

    private long offset = 0;
    private long marked;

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
        if (bytesCount == EOF) {
            throw new EOFException();
        }
        offset += bytesCount;
        return bytesCount;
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
        read(readBuffer);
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
        return (short) (read() | read() << 8);
    }

    public int readUnsignedShort() throws IOException {
        return read() | read() << 8;
    }

    public int readInt() throws IOException {
        return ((int) (read() | read() << 8)) | (((int) (read() | read() << 8)) << 16);
    }

    public long readUnsignedInt() throws IOException {
        return ((long) (read() | read() << 8)) | (((long) (read() | read() << 8)) << 16);
    }

    public long readLong() throws IOException {
        return (read() & 0xFFL) |
                ((read() & 0xFFL) << 8) |
                ((read() & 0xFFL) << 16) |
                ((read() & 0xFFL) << 24) |
                ((read() & 0xFFL) << 32) |
                ((read() & 0xFFL) << 40) |
                ((read() & 0xFFL) << 48) |
                ((read() & 0xFFL) << 56);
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