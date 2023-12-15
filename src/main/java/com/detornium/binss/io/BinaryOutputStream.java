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
        if (str != null) {
            int lenToCopy = str.length() >= len ? len - 1 : str.length();
            System.arraycopy(str.getBytes(), 0, buffer, 0, lenToCopy);
            buffer[lenToCopy] = 0;
        }
        write(buffer);
    }

    public final void writeUnsignedByte(int b) throws IOException {
        write(b);
    }

    public final void writeByte(byte b) throws IOException {
        write(b);
    }

    public final void writeUnsignedShort(int s) throws IOException {
        writeShort((short) s);
    }

    public final void writeShort(short s) throws IOException {
        writeBuffer[0] = (byte) (s & 0xFF);
        writeBuffer[1] = (byte) ((s >> 8) & 0xFF);
        write(writeBuffer, 0, Short.BYTES);
    }

    public final void writeUnsignedInt(long i) throws IOException {
        writeInt((int) i);
    }

    public final void writeInt(int i) throws IOException {
        writeBuffer[0] = (byte) (i & 0xFF);
        writeBuffer[1] = (byte) ((i >> 8) & 0xFF);
        writeBuffer[2] = (byte) ((i >> 16) & 0xFF);
        writeBuffer[3] = (byte) ((i >> 24) & 0xFF);
        write(writeBuffer, 0, Integer.BYTES);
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

    public final void writeFloat(float f) throws IOException {
        writeInt(Float.floatToIntBits(f));
    }

    public final void writeDouble(double d) throws IOException {
        writeLong(Double.doubleToLongBits(d));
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