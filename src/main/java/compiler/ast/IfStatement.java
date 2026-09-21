package compiler.ast;

public record IfStatement(
        Expression condition,
        BlockStatement thenBranch,
        BlockStatement elseBranch,
        int line,
        int column
) implements Statement {
    public IfStatement {
        if (condition == null || thenBranch == null) {
            throw new IllegalArgumentException("If statement requires condition and then branch.");
        }
    }
}
