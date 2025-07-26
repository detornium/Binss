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
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.expressions.Expression;
import com.detornium.binss.expressions.ExpressionEvaluationContext;
import com.detornium.binss.expressions.ExpressionParser;
import com.detornium.binss.expressions.ParseException;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public abstract class AbstractSequenceSerializer<T> extends AbstractSerializer<T> {

    private final SequenceLength sequenceLength;
    private final Expression lengthExpression;

    public AbstractSequenceSerializer(AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        sequenceLength = annotatedClass.getAnnotationByClass(SequenceLength.class).orElse(null);

        try {
            lengthExpression = sequenceLength != null && !sequenceLength.expression().isBlank() ? ExpressionParser.parse(sequenceLength.expression()) : null;
        } catch (ParseException e) {
            throw new SerializationException(e);
        }
    }

    protected SequenceLength getSequenceLength() {
        return sequenceLength;
    }

    @Override
    public final T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        Integer length = null;
        if (sequenceLength != null && sequenceLength.value() != VALUE_NOT_SET) {
            length = sequenceLength.value();
        } else if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            length = context.getReferenceValue(sequenceLength.ref(), Integer.class).orElse(null);
        } else {
            length = computeLength(context::getReferenceValue);
        }

        return readSequence(context, is, length);
    }

    protected abstract T readSequence(DeserializationContext context, BinaryInputStream is, Integer length) throws IOException;

    @Override
    public final void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        int actualLength = obj == null ? 0 : writeSequence(context, os, obj);

        int givenLength = sequenceLength == null ? VALUE_NOT_SET : sequenceLength.value();
        if (givenLength != VALUE_NOT_SET && actualLength != givenLength) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (lengthExpression != null && computeLength(context::getReferenceValue) != actualLength) {
            throw new SerializationException("Actual array length doesn't match with computed length");
        }

        if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            context.provideReferenceValue(sequenceLength.ref(), actualLength);
        }
    }

    protected abstract int writeSequence(SerializationContext context, BinaryOutputStream os, T obj) throws IOException;

    Integer computeLength(ExpressionEvaluationContext evaluationContext) {
        Integer result = null;
        if (lengthExpression != null) {
            if (lengthExpression.evaluate(evaluationContext) instanceof Number length) {
                result = length.intValue();
            } else {
                throw new SerializationException("Sequence length expression must evaluate to number");
            }
        }
        return result;
    }
}
