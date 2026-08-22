package compiler.ast;

import compiler.lexer.TokenType;

public record BinaryExpression(
        Expression left,
        TokenType operator,
        Expression right,
        int line,
        int column
) implements Expression {
    public BinaryExpression {
        if (left == null || right == null || operator == null) {
            throw new IllegalArgumentException("Binary expression parts cannot be null.");
        }
    }
}
