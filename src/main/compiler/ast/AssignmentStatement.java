package compiler.ast;

public record AssignmentStatement(
        String name,
        Expression value,
        int line,
        int column
) implements Statement {
    public AssignmentStatement {
        if (name == null || name.isBlank() || value == null) {
            throw new IllegalArgumentException("Assignment requires a name and value.");
        }
    }
}
