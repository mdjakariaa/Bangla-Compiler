package compiler.ast;

public record LiteralExpression(Object value, TypeName literalType, int line, int column)
        implements Expression {
    public LiteralExpression {
        if (literalType == null) {
            throw new IllegalArgumentException("Literal type cannot be null.");
        }
    }
}
