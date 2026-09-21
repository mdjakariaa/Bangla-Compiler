package compiler.ast;

import compiler.lexer.TokenType;

public record UnaryExpression(
        TokenType operator,
        Expression operand,
        int line,
        int column
) implements Expression {
    public UnaryExpression {
        if (operator == null || operand == null) {
            throw new IllegalArgumentException("Unary expression parts cannot be null.");
        }
    }
}
