package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.Condition;
import com.detornium.binss.expressions.Expression;
import com.detornium.binss.expressions.ExpressionParser;
import com.detornium.binss.expressions.ParseException;
import com.detornium.binss.expressions.ResolverBasedExpressionEvaluationContext;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.util.function.Function;

public class ConditionalSerializer<T> extends AbstractDelegateSerializer<T> {

    private final Expression expression;

    public ConditionalSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(context, annotatedClass, Condition.class);

        if (annotatedClass.getType().isPrimitive()) {
            throw new SerializationException("Condition cannot be used with primitive types");
        }

        Condition condition = annotatedClass.getAnnotationByClass(Condition.class).orElseThrow(() ->
                new IllegalStateException("Condition annotation is not present"));

        try {
            expression = ExpressionParser.parse(condition.value());
        } catch (ParseException e) {
            throw new SerializationException("Failed to parse condition expression", e);
        }
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        if (isConditionMet(expression, context::getReferenceValue)) {
            return super.read(context, is);
        }
        return null;
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        if (isConditionMet(expression, context::getReferenceValue)) {
            super.write(context, os, obj);
        }
    }

    private boolean isConditionMet(Expression conditionExpression, Function<String, Object> variableResolver) {
        var evaluationContext = new ResolverBasedExpressionEvaluationContext(variableResolver);
        var evaluationResult = conditionExpression.evaluate(evaluationContext);
        if (evaluationResult instanceof Boolean booleanEvaluationResult) {
            return booleanEvaluationResult;
        } else {
            throw new SerializationException("Condition expression must evaluate to boolean");
        }
    }
}
