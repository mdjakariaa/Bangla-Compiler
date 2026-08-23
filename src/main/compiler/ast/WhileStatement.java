package compiler.ast;

public record WhileStatement(
        Expression condition,
        BlockStatement body,
        int line,
        int column
) implements Statement {
    public WhileStatement {
        if (condition == null || body == null) {
            throw new IllegalArgumentException("While statement requires condition and body.");
        }
    }
}
