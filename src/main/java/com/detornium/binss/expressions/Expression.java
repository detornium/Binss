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

import java.util.function.Function;

public abstract class Expression {

    public abstract Object evaluate(ExpressionEvaluationContext context);

    public static Expression variable(String variableName) {
        return new Variable(variableName);
    }

    public static Expression numberConstant(String value) {
        return new NumberConstant(value);
    }

    public static Expression stringConstant(String value) {
        return new StringConstant(value);
    }

    public static Expression boolConstant(String value) {
        return new BooleanConstant(value);
    }

    public static Expression nullConstant() {
        return new NullConstant();
    }

    public static Expression compare(Expression left, Expression right, CompareOperator operator) {
        return new CompareExpression(left, right, operator);
    }

    public static Expression math(Expression left, Expression right, MathOperator operator) {
        return new MathExpression(left, right, operator);
    }

    public static Expression logical(Expression left, Expression right, LogicalOperator operator) {
        return new LogicalExpression(left, right, operator);
    }

    public static Expression not(Expression expression) {
        return new NotExpression(expression);
    }

    private static class CompareExpression extends Expression {
        private Expression left;
        private Expression right;
        private CompareOperator operator;

        public CompareExpression(Expression left, Expression right, CompareOperator operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            Object leftValue = left.evaluate(context);
            Object rightValue = right.evaluate(context);

            int compareResult;
            if ((leftValue == null || rightValue == null) && (operator != CompareOperator.EQUALS && operator != CompareOperator.NOT_EQUALS)) {
                throw new NullPointerException(String.format("Cannot compare %s and %s", leftValue, rightValue));
            }

            if (leftValue instanceof Enum<?> leftEnum) {
                leftValue = leftEnum.name();
            }

            if (rightValue instanceof Enum<?> rightEnum) {
                rightValue = rightEnum.name();
            }

            if (leftValue == null || rightValue == null) {
                compareResult = leftValue == null && rightValue == null ? 0 : 1;
            } else if (leftValue instanceof Boolean leftBoolean && rightValue instanceof Boolean rightBoolean) {
                compareResult = Boolean.compare(leftBoolean, rightBoolean);
            } else if (leftValue instanceof Number leftNumber && rightValue instanceof Number rightNumber) {
                compareResult = compareNumbers(leftNumber, rightNumber);
            } else if (leftValue instanceof String leftString && rightValue instanceof String rightString) {
                compareResult = compareStrings(leftString, rightString);
            } else {
                throw new IllegalArgumentException(String.format("Cannot compare %s and %s", leftValue, rightValue));
            }

            return switch (operator) {
                case EQUALS -> compareResult == 0;
                case NOT_EQUALS -> compareResult != 0;
                case LESS_THAN -> compareResult < 0;
                case LESS_THAN_OR_EQUALS -> compareResult <= 0;
                case GREATER_THAN -> compareResult > 0;
                case GREATER_THAN_OR_EQUALS -> compareResult >= 0;
            };
        }

        private int compareNumbers(Number left, Number right) {
            return Double.compare(left.doubleValue(), right.doubleValue());
        }

        private int compareStrings(String left, String right) {
            return left.compareTo(right);
        }
    }

    private static class MathExpression extends Expression {
        private Expression left;
        private Expression right;
        private MathOperator operator;

        public MathExpression(Expression left, Expression right, MathOperator operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            Object leftValue = left.evaluate(context);
            Object rightValue = right.evaluate(context);


            if (leftValue instanceof Number leftNumber && rightValue instanceof Number rightNumber) {
                Type commonType = findWiderNumberType(leftNumber, rightNumber);

                return switch (commonType) {
                    case DOUBLE -> performOperation(leftNumber.doubleValue(), rightNumber.doubleValue());
                    case FLOAT -> performOperation(leftNumber.floatValue(), rightNumber.floatValue());
                    case LONG -> performOperation(leftNumber.longValue(), rightNumber.longValue());
                    case INTEGER -> performOperation(leftNumber.intValue(), rightNumber.intValue());
                };
            } else {
                throw new IllegalArgumentException(String.format("Cannot perform math operation on %s and %s", leftValue, rightValue));
            }
        }

        private Number performOperation(double left, double right) {
            return switch (operator) {
                case ADD -> left + right;
                case SUBTRACT -> left - right;
                case MULTIPLY -> left * right;
                case DIVIDE -> left / right;
                case MODULO -> left % right;
            };
        }

        private Number performOperation(float left, float right) {
            return switch (operator) {
                case ADD -> left + right;
                case SUBTRACT -> left - right;
                case MULTIPLY -> left * right;
                case DIVIDE -> left / right;
                case MODULO -> left % right;
            };
        }

        private Number performOperation(long left, long right) {
            return switch (operator) {
                case ADD -> left + right;
                case SUBTRACT -> left - right;
                case MULTIPLY -> left * right;
                case DIVIDE -> left / right;
                case MODULO -> left % right;
            };
        }

        private Number performOperation(int left, int right) {
            return switch (operator) {
                case ADD -> left + right;
                case SUBTRACT -> left - right;
                case MULTIPLY -> left * right;
                case DIVIDE -> left / right;
                case MODULO -> left % right;
            };
        }

        private Type findWiderNumberType(Number left, Number right) {
            if (left instanceof Double || right instanceof Double) {
                return Type.DOUBLE;
            } else if (left instanceof Float || right instanceof Float) {
                return Type.FLOAT;
            } else if (left instanceof Long || right instanceof Long) {
                return Type.LONG;
            } else {
                return Type.INTEGER;
            }
        }

        private enum Type {
            DOUBLE,
            FLOAT,
            LONG,
            INTEGER
        }
    }

    private static class Variable extends Expression {
        private String variableName;

        public Variable(String variableName) {
            this.variableName = variableName;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            return context.resolveVariable(variableName);
        }
    }

    private static class NumberConstant extends Expression {
        private String value;

        public NumberConstant(String value) {
            this.value = value;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            Function<String, Object> parseFunction = value.contains(".")
                    ? value.endsWith("f") || value.endsWith("F") ? Float::parseFloat : Double::parseDouble
                    : value.endsWith("l") || value.endsWith("L") ? Long::parseLong : Integer::parseInt;

            return parseFunction.apply(value.replaceAll("(f|F|l|L)", ""));
        }
    }

    private static class StringConstant extends Expression {
        private String value;

        public StringConstant(String value) {
            this.value = value;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            return value;
        }
    }

    private static class BooleanConstant extends Expression {
        private String value;

        public BooleanConstant(String value) {
            this.value = value;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            return Boolean.parseBoolean(value);
        }
    }

    private static class NullConstant extends Expression {
        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            return null;
        }
    }

    private static class LogicalExpression extends Expression {
        private Expression left;
        private Expression right;
        private LogicalOperator operator;

        public LogicalExpression(Expression left, Expression right, LogicalOperator operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            Object leftValue = left.evaluate(context);
            Object rightValue = right.evaluate(context);

            if (leftValue instanceof Boolean leftBoolean && rightValue instanceof Boolean rightBoolean) {
                return switch (operator) {
                    case AND -> leftBoolean && rightBoolean;
                    case OR -> leftBoolean || rightBoolean;
                };
            } else {
                throw new IllegalArgumentException(String.format("Cannot perform logical operation on %s and %s", leftValue, rightValue));
            }
        }
    }

    public static class NotExpression extends Expression {
        private Expression expression;

        public NotExpression(Expression expression) {
            this.expression = expression;
        }

        @Override
        public Object evaluate(ExpressionEvaluationContext context) {
            Object value = expression.evaluate(context);

            if (value instanceof Boolean booleanValue) {
                return !booleanValue;
            } else {
                throw new IllegalArgumentException(String.format("Cannot perform logical operation on %s", value));
            }
        }
    }

    public enum CompareOperator {
        EQUALS,
        NOT_EQUALS,
        LESS_THAN,
        LESS_THAN_OR_EQUALS,
        GREATER_THAN,
        GREATER_THAN_OR_EQUALS
    }

    public enum MathOperator {
        ADD,
        SUBTRACT,
        MULTIPLY,
        DIVIDE,
        MODULO
    }

    public enum LogicalOperator {
        AND,
        OR
    }
}
