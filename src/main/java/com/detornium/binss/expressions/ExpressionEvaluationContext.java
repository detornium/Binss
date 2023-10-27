package com.detornium.binss.expressions;

public interface ExpressionEvaluationContext {

    Object resolveVariable(String variableName);
}
