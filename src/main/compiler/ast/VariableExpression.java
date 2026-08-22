package compiler.ast;

public record VariableExpression(String name, int line, int column) implements Expression {
    public VariableExpression {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variable name cannot be blank.");
        }
    }
}
