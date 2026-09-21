package compiler.ast;

public record PrintStatement(Expression expression, int line, int column) implements Statement {
    public PrintStatement {
        if (expression == null) {
            throw new IllegalArgumentException("Print expression cannot be null.");
        }
    }
}
