package com.detornium.binss.expressions;

import java.util.function.Function;

public class ResolverBasedExpressionEvaluationContext implements ExpressionEvaluationContext {
    private final Function<String, Object> variableResolver;

    public ResolverBasedExpressionEvaluationContext(final Function<String, Object> variableResolver) {
        this.variableResolver = variableResolver;
    }

    @Override
    public Object resolveVariable(final String name) {
        return variableResolver.apply(name);
    }
}
