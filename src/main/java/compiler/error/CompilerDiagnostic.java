package compiler.error;

public record CompilerDiagnostic(ErrorType type, int line, int column, String message) {
    public CompilerDiagnostic {
        if (type == null) {
            throw new IllegalArgumentException("Diagnostic type cannot be null.");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Diagnostic message cannot be blank.");
        }
    }

    @Override
    public String toString() {
        if (line > 0 && column > 0) {
            return "%s [line %d, column %d]: %s"
                    .formatted(type.displayName(), line, column, message);
        }
        return "%s: %s".formatted(type.displayName(), message);
    }
}
