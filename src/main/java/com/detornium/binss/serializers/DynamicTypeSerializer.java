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
import com.detornium.binss.annotations.DynamicType;
import com.detornium.binss.expressions.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class DynamicTypeSerializer<T> extends AbstractSerializer<T> {

    private final List<ConditionSerializer<T>> conditionalSerializers;

    public DynamicTypeSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        DynamicType dynamicType = annotatedClass.getAnnotationByClass(DynamicType.class)
                .orElseThrow(() -> new RuntimeException("No DynamicType annotation found"));

        DynamicType.Selector[] selectors = dynamicType.value();

        if (selectors.length == 0) {
            throw new SerializationException("No selectors found");
        }

        try {
            conditionalSerializers = new ArrayList<>();
            for (var selector : selectors) {

                if (!annotatedClass.getType().isAssignableFrom(selector.type())) {
                    throw new SerializationException(String.format("Incompatible types %s and %s", selector.type(), annotatedClass.getType()));
                }

                var expression = ExpressionParser.parse(selector.condition().value());
                var serializer = (Serializer<T>) context.getSerializerProvider().provide(new AnnotatedClass<>(selector.type()));
                conditionalSerializers.add(new ConditionSerializer<>(expression, serializer));
            }

        } catch (ParseException e) {
            throw new SerializationException(e);
        }
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        return getSerializer(context::getReferenceValue).read(context, is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        getSerializer(context::getReferenceValue).write(context, os, obj);
    }

    private Serializer<T> getSerializer(Function<String, Object> referenceValueProvider) {
        var evaluationContext = new ResolverBasedExpressionEvaluationContext(referenceValueProvider);
        return conditionalSerializers.stream().filter(cs -> checkCondition(cs.getCondition(), evaluationContext)).findFirst()
                .orElseThrow(() -> new SerializationException("No matching condition found")).getSerializer();
    }

    private boolean checkCondition(Expression conditionExpression, ExpressionEvaluationContext evaluationContext) {
        var evaluationResult = conditionExpression.evaluate(evaluationContext);
        if (evaluationResult instanceof Boolean booleanEvaluationResult) {
            return booleanEvaluationResult;
        } else {
            throw new SerializationException("Condition expression must evaluate to boolean");
        }
    }

    private static class ConditionSerializer<T> {
        private final Expression condition;
        private final Serializer<T> serializer;

        public ConditionSerializer(Expression condition, Serializer<T> serializer) {
            this.condition = condition;
            this.serializer = serializer;
        }

        public Expression getCondition() {
            return condition;
        }

        public Serializer<T> getSerializer() {
            return serializer;
        }
    }
}
