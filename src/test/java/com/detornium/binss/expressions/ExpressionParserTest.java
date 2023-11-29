package com.detornium.binss.expressions;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpressionParserTest {

    @Test
    public void testBasicParse() throws ParseException {
        String expression = "1 + 2 - 5 == 1 - 3";
        Boolean expected = 1 + 2 - 5 == 1 - 3;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testVariable() throws ParseException {
        String expression = "a == 1";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.singletonMap("a", 1))));
    }

    @Test
    public void testVariableWithNestedProperty() throws ParseException {
        String expression = "a.b == 1";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);
        Map<String, Object> variables = new HashMap<>();
        variables.put("a.b", 1);
        assertEquals(expected, result.evaluate(mapContext(variables)));
    }

    @Test
    public void testIncorrectNestedProperties() {
        assertThrows(ParseException.class, () -> ExpressionParser.parse("a..b == 1"));
        assertThrows(ParseException.class, () -> ExpressionParser.parse("a.b. == 1"));
        assertThrows(ParseException.class, () -> ExpressionParser.parse("a. == 1"));
        assertThrows(ParseException.class, () -> ExpressionParser.parse("a.1 == 1"));
    }

    @Test
    public void testNullCompareExpression() throws ParseException {
        String expression = "a == null";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testStringConstant() throws ParseException {
        String expression = "a == 'te\\'st' && b == \"te\\\"st\"";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);

        Map<String, Object> variables = new HashMap<>();
        variables.put("a", "te'st");
        variables.put("b", "te\"st");

        assertEquals(expected, result.evaluate(mapContext(variables)));
    }

    @Test
    public void testFloatingPoint() throws ParseException {
        String expression = "1.1f + 2.0f - 3.0f";
        Float expected = 1.1f + 2.0f - 3.0f;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testLogicalAnd() throws ParseException {
        String expression = "a == 1 && b == 2";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);
        Map<String, Object> variables = new HashMap<>();
        variables.put("a", 1);
        variables.put("b", 2);
        assertEquals(expected, result.evaluate(mapContext(variables)));
    }

    @Test
    public void testLogicalOr() throws ParseException {
        String expression = "a == 1 || b == 2";
        Boolean expected = true;
        Expression result = ExpressionParser.parse(expression);
        Map<String, Object> variables = new HashMap<>();
        variables.put("a", 1);
        variables.put("b", 2);
        assertEquals(expected, result.evaluate(mapContext(variables)));
    }

    @Test
    public void testNumberMinusSign() throws ParseException {
        String expression = "1 == 2 + -1";
        Boolean expected = 1 == 2 + -1;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testMathAndLogicalOperatorsPrecedence() throws ParseException {
        String expression = "1 + 2 * 3 == 7 && 1 + 2 * 3 == 6";
        Boolean expected = 1 + 2 * 3 == 7 && 1 + 2 * 3 == 6;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testTrueFalseLiterals() throws ParseException {
        String expression = "true && false";
        Boolean expected = true && false;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testGroups() throws ParseException {
        String expression = "(1 + 2) * 3 == 9";
        Boolean expected = (1 + 2) * 3 == 9;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testNotOperator() throws ParseException {
        String expression = "1 == 1 && !(1 == 2) && !false";
        Boolean expected = 1 == 1 && !(1 == 2) && !false;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testComplexMathExpression() throws ParseException {
        String expression = "1 + 2 * 3 / 4 % 5 - 6";
        Integer expected = 1 + 2 * 3 / 4 % 5 - 6;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testNotEquals() throws ParseException {
        String expression = "1 != 2";
        Boolean expected = 1 != 2;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testAllComparisonOperators() throws ParseException {
        String expression = "1 < 2 && 1 <= 2 && 2 > 1 && 2 >= 1";
        Boolean expected = 1 < 2 && 1 <= 2 && 2 > 1 && 2 >= 1;
        Expression result = ExpressionParser.parse(expression);
        assertEquals(expected, result.evaluate(mapContext(Collections.emptyMap())));
    }

    @Test
    public void testIncorrectExpression() {
        String expression = "1 + 2 * 3 / 4 % 5 - 6 +";
        assertThrows(ParseException.class, () -> ExpressionParser.parse(expression));
    }

    @Test
    public void testEmptyExpression() {
        String expression = "";
        assertThrows(ParseException.class, () -> ExpressionParser.parse(expression));
    }

    private ExpressionEvaluationContext mapContext(Map<String, Object> map) {
        return new ResolverBasedExpressionEvaluationContext(map::get);
    }
}
