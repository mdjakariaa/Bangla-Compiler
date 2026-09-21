package compiler.error;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ErrorReporter {
    private final List<CompilerDiagnostic> diagnostics = new ArrayList<>();

    public void report(ErrorType type, int line, int column, String message) {
        diagnostics.add(new CompilerDiagnostic(type, line, column, message));
    }

    public void report(ErrorType type, String message) {
        report(type, 0, 0, message);
    }

    public boolean hasErrors() {
        return !diagnostics.isEmpty();
    }

    public int count() {
        return diagnostics.size();
    }

    public List<CompilerDiagnostic> diagnostics() {
        return Collections.unmodifiableList(diagnostics);
    }

    public void printTo(PrintStream stream) {
        for (CompilerDiagnostic diagnostic : diagnostics) {
            stream.println(diagnostic);
        }
    }
}
