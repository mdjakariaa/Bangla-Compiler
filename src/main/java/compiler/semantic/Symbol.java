package compiler.semantic;

public record Symbol(String name, DataType type, int declarationLine, int declarationColumn) {
    public Symbol {
        if (name == null || name.isBlank() || type == null) {
            throw new IllegalArgumentException("Symbol requires a name and type.");
        }
    }
}
