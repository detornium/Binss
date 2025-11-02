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

package com.detornium.binss.expressions;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.*;

public class ExpressionTest {

    @Test
    public void testMathExpression() {
        // (((4 + 4) / 2) * 3) - 3 = 9

        Integer expected = 9;
        Expression add = Expression.math(Expression.numberConstant("4"), Expression.numberConstant("4"), Expression.MathOperator.ADD);
        Expression div = Expression.math(add, Expression.numberConstant("2"), Expression.MathOperator.DIVIDE);
        Expression mul = Expression.math(div, Expression.numberConstant("3"), Expression.MathOperator.MULTIPLY);
        Expression sub = Expression.math(mul, Expression.numberConstant("3"), Expression.MathOperator.SUBTRACT);

        Expression expression = sub;

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());
        Object actual = expression.evaluate(context);

        assertEquals(expected, actual);
    }

    @Test
    public void testIntegerWidening() {
        // 3L(Long) + 2147483647(Integer.MAX_VALUE) = 2147483650(Long)
        Long expected = 2147483650L;
        Expression add = Expression.math(Expression.numberConstant("3L"), Expression.numberConstant("2147483647"), Expression.MathOperator.ADD);

        Expression expression = add;

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());
        Object actual = expression.evaluate(context);

        assertNotNull(actual);
        assertEquals(Long.class, actual.getClass());
        assertEquals(expected, actual);
    }

    @Test
    public void testFloatWidening() {
        // 3f(Float) + 3.0(Double) = 6.0(Double)
        Double expected = 6.0;
        Expression add = Expression.math(Expression.numberConstant("3f"), Expression.numberConstant("3.0"), Expression.MathOperator.ADD);

        Expression expression = add;

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());
        Object actual = expression.evaluate(context);

        assertNotNull(actual);
        assertEquals(Double.class, actual.getClass());
        assertEquals(expected, actual);
    }

    @Test
    public void testDivideFloatByInteger() {
        // 3.0f / 2 = 1.5f
        Float expected = 1.5f;

        Expression div = Expression.math(Expression.numberConstant("3.0f"), Expression.numberConstant("2"), Expression.MathOperator.DIVIDE);

        Expression expression = div;

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());
        Object actual = expression.evaluate(context);

        assertNotNull(actual);
        assertEquals(Float.class, actual.getClass());
        assertEquals(expected, actual);
    }

    @Test
    public void testVariable() {
        Integer expected = 7;
        Map<String, Object> variables = Map.of("a", 5, "b", 5, "c", 3);
        Expression add = Expression.math(Expression.variable("a"), Expression.variable("b"), Expression.MathOperator.ADD);
        Expression sub = Expression.math(add, Expression.variable("c"), Expression.MathOperator.SUBTRACT);

        Expression expression = sub;

        ExpressionEvaluationContext context = mapContext(variables);
        Object actual = expression.evaluate(context);

        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testEnumVariableEquals() {
        Map<String, Object> variables = Map.of("a", TestEnum.B);

        Expression expression = Expression.compare(Expression.variable("a"), Expression.stringConstant("B"), Expression.CompareOperator.EQUALS);
        ExpressionEvaluationContext context = mapContext(variables);
        Object actual = expression.evaluate(context);

        assertNotNull(actual);
        assertThat(actual, instanceOf(Boolean.class));
        assertTrue((Boolean) actual);
    }

    public enum TestEnum {
        A, B
    }

    @Test
    public void testComparison() {
        Expression eq = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.EQUALS);
        Expression neq = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.NOT_EQUALS);
        Expression gt = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.GREATER_THAN);
        Expression gte = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.GREATER_THAN_OR_EQUALS);
        Expression lt = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.LESS_THAN);
        Expression lte = Expression.compare(Expression.numberConstant("5"), Expression.numberConstant("5"), Expression.CompareOperator.LESS_THAN_OR_EQUALS);

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());

        assertTrue((Boolean) eq.evaluate(context));
        assertFalse((Boolean) neq.evaluate(context));
        assertFalse((Boolean) gt.evaluate(context));
        assertTrue((Boolean) gte.evaluate(context));
        assertFalse((Boolean) lt.evaluate(context));
        assertTrue((Boolean) lte.evaluate(context));
    }

    @Test
    public void testNullComparison() {
        Expression eq = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.EQUALS);
        Expression neq = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.NOT_EQUALS);
        Expression gt = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.GREATER_THAN);
        Expression gte = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.GREATER_THAN_OR_EQUALS);
        Expression lt = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.LESS_THAN);
        Expression lte = Expression.compare(Expression.numberConstant("5"), Expression.nullConstant(), Expression.CompareOperator.LESS_THAN_OR_EQUALS);

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());

        assertFalse((Boolean) eq.evaluate(context));
        assertTrue((Boolean) neq.evaluate(context));
        assertThrows(NullPointerException.class, () -> gt.evaluate(context));
        assertThrows(NullPointerException.class, () -> gte.evaluate(context));
        assertThrows(NullPointerException.class, () -> lt.evaluate(context));
        assertThrows(NullPointerException.class, () -> lte.evaluate(context));
    }

    @Test
    public void testLogicalOp() {
        Expression and = Expression.logical(Expression.boolConstant("true"), Expression.boolConstant("false"), Expression.LogicalOperator.AND);
        Expression or = Expression.logical(Expression.boolConstant("true"), Expression.boolConstant("false"), Expression.LogicalOperator.OR);
        Expression not = Expression.not(Expression.boolConstant("true"));

        ExpressionEvaluationContext context = mapContext(Collections.emptyMap());

        assertFalse((Boolean) and.evaluate(context));
        assertTrue((Boolean) or.evaluate(context));
        assertFalse((Boolean) not.evaluate(context));
    }

    private ExpressionEvaluationContext mapContext(Map<String, Object> map) {
        return new ResolverBasedExpressionEvaluationContext(map::get);
    }
}

