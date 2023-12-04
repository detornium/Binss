package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.Offset;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.util.Optional;

public class OffsetSerializer<T> extends AbstractDelegateSerializer<T> {
    private final Offset offset;

    public OffsetSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(context, annotatedClass, Offset.class);

        offset = annotatedClass.getAnnotationByClass(Offset.class)
                .orElseThrow(() -> new SerializationException("Offset annotation not found"));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        int offsetValue = context.getReferenceValue(offset.ref(), Integer.class)
                .or(() -> Optional.of(offset.value()))
                .orElseThrow(() -> new SerializationException("Offset value not found"));

        long skipCount = offsetValue - is.getCurrentOffset();
        if (skipCount < 0) {
            throw new SerializationException("Negative offset value");
        }

        while (skipCount > 0) {
            long skipped = is.skip(skipCount);
            if (skipped == 0) {
                throw new SerializationException("Skip operation has failed");
            }
            skipCount -= skipped;
        }

        return super.read(context, is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        context.provideReferenceValue(offset.ref(), os.getCurrentOffset());
        super.write(context, os, obj);
    }
}
