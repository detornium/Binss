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

package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.RawData;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

import static com.detornium.binss.annotations.RawData.NO_REFERENCE;
import static com.detornium.binss.annotations.RawData.VALUE_NOT_SET;

public class RawDataSerializer extends AbstractSerializer<byte[]> {
    private static final int BUFFER_SIZE = 1024;

    private final RawData rawData;

    public RawDataSerializer(BinssContext context, AnnotatedClass<byte[]> annotatedClass) {
        super(annotatedClass.getType());

        rawData = annotatedClass.getAnnotationByClass(RawData.class)
                .orElseThrow(() -> new RuntimeException("No RawData annotation found"));
    }

    @Override
    public byte[] read(DeserializationContext context, BinaryInputStream is) throws IOException {
        Optional<Integer> optionalLength = determineLength(context);

        if (optionalLength.isPresent()) {
            int dataLength = optionalLength.get();
            byte[] result = new byte[dataLength];
            int bytesRead = is.read(result);

            if (bytesRead != dataLength) {
                throw new SerializationException("Expected to read %d bytes, but got %d".formatted(dataLength, bytesRead));
            }

            return result;
        } else {
            return readUnknownLength(is);
        }
    }

    private byte[] readUnknownLength(BinaryInputStream is) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] elements = new byte[BUFFER_SIZE];

        int bytesRead = 0;
        while ((bytesRead = is.read(elements)) != -1) {
            byteArrayOutputStream.write(elements, 0, bytesRead);
        }

        return byteArrayOutputStream.toByteArray();
    }

    private Optional<Integer> determineLength(DeserializationContext context) {
        if (rawData.length() > -1) {
            return Optional.of(rawData.length());
        } else if (rawData.lengthRef().isBlank()) {
            return Optional.empty();
        } else {
            return context.getReferenceValue(rawData.lengthRef(), Integer.class);
        }
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, byte[] obj) throws IOException {
        int objLength = obj == null ? 0 : obj.length;
        int length = rawData.length();

        if (length != VALUE_NOT_SET && objLength != length) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (!NO_REFERENCE.equals(rawData.lengthRef())) {
            context.provideReferenceValue(rawData.lengthRef(), objLength);
        }

        if (objLength > 0) {
            os.write(obj, 0, objLength);
        }
    }
}
