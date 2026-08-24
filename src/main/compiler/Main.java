package compiler;

import compiler.error.CompilerDiagnostic;

import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printUsage();
            return;
        }

        final Path source;
        final Path outputDirectory;
        try {
            source = Path.of(args[0]);
            outputDirectory = args.length == 2 ? Path.of(args[1]) : Path.of("generated");
        } catch (RuntimeException ex) {
            System.err.println("File/Input Error: Invalid path argument.");
            return;
        }

        Compiler compiler = new Compiler();
        CompilationResult result = compiler.compile(source, outputDirectory);

        if (!result.success()) {
            System.err.println("Compilation failed with " + result.diagnostics().size() + " error(s):");
            for (CompilerDiagnostic diagnostic : result.diagnostics()) {
                System.err.println(diagnostic);
            }
            return;
        }

        System.out.println("Compilation successful.");
        System.out.println("Generated: " + result.generatedFile());
    }

    private static void printUsage() {
        System.out.println("Ankur Bangla Compiler");
        System.out.println("Usage: java -jar target/ankur-compiler-1.0.0.jar <source.bn> [output-directory]");
        System.out.println("Example: java -jar target/ankur-compiler-1.0.0.jar examples/complete.bn");
    }
}
