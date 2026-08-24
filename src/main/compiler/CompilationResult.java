package compiler;

import compiler.error.CompilerDiagnostic;

import java.nio.file.Path;
import java.util.List;

public record CompilationResult(
        boolean success,
        Path generatedFile,
        List<CompilerDiagnostic> diagnostics
) {
    public CompilationResult {
        diagnostics = diagnostics == null ? List.of() : List.copyOf(diagnostics);
        if (!success) {
            generatedFile = null;
        }
    }
}
