package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.NullTerminatedStringType;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public class NullTerminatedStringSerializer extends Serializer<String> {
    private int length;

    public NullTerminatedStringSerializer(BinssContext context, Class<String> clazz, Annotations annotations) {
        super(clazz);
        NullTerminatedStringType stringType = annotations.getAnnotationByClass(NullTerminatedStringType.class)
                .orElseThrow(() -> new SerializationException("No NullTerminatedStringType annotation found"));
        length = stringType.value();
    }

    @Override
    public String read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        return is.readNullTerminatedString(length);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, String obj) throws IOException, SerializationException {
        os.writeNullTerminatedString(obj, length);
    }
}
