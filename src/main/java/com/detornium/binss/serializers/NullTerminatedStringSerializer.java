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
import com.detornium.binss.annotations.NullTerminatedStringType;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public class NullTerminatedStringSerializer extends AbstractSerializer<String> {
    private final int length;

    public NullTerminatedStringSerializer(BinssContext context, AnnotatedClass<String> annotatedClass) {
        super(annotatedClass.getType());
        NullTerminatedStringType stringType = annotatedClass.getAnnotationByClass(NullTerminatedStringType.class)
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
