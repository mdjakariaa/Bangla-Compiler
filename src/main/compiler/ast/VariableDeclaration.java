package compiler.ast;

public record VariableDeclaration(
        TypeName declaredType,
        String name,
        Expression initializer,
        int line,
        int column
) implements Statement {
    public VariableDeclaration {
        if (declaredType == null) {
            throw new IllegalArgumentException("Declared type cannot be null.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variable name cannot be blank.");
        }
    }
}
