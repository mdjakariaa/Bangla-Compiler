package compiler;

import compiler.ast.Program;
import compiler.codegen.CodeGenerationException;
import compiler.codegen.PythonCodeGenerator;
import compiler.error.ErrorReporter;
import compiler.error.ErrorType;
import compiler.lexer.Lexer;
import compiler.lexer.Token;
import compiler.parser.Parser;
import compiler.semantic.SemanticAnalyzer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Compiler {
    public CompilationResult compile(Path sourcePath, Path outputDirectory) {
        ErrorReporter errors = new ErrorReporter();

        if (sourcePath == null) {
            errors.report(ErrorType.FILE_INPUT, "Source path cannot be null.");
            return failure(errors);
        }
        Path fileName = sourcePath.getFileName();
        if (fileName == null) {
            errors.report(ErrorType.FILE_INPUT, "Source path does not name a file: " + sourcePath);
            return failure(errors);
        }
        if (!fileName.toString().endsWith(".bn")) {
            errors.report(ErrorType.FILE_INPUT,
                    "Source file must use the .bn extension: " + sourcePath);
            return failure(errors);
        }
        if (!Files.exists(sourcePath)) {
            errors.report(ErrorType.FILE_INPUT, "Source file does not exist: " + sourcePath);
            return failure(errors);
        }
        if (!Files.isRegularFile(sourcePath)) {
            errors.report(ErrorType.FILE_INPUT, "Source path is not a regular file: " + sourcePath);
            return failure(errors);
        }

        try {
            String source = Files.readString(sourcePath, StandardCharsets.UTF_8);
            return compileSource(source, fileName.toString(), outputDirectory);
        } catch (IOException ex) {
            errors.report(ErrorType.FILE_INPUT,
                    "Unable to read source file: " + safeMessage(ex));
            return failure(errors);
        } catch (RuntimeException ex) {
            errors.report(ErrorType.FILE_INPUT,
                    "Unexpected input handling problem: " + safeMessage(ex));
            return failure(errors);
        }
    }

    public CompilationResult compileSource(String source, String sourceName, Path outputDirectory) {
        ErrorReporter errors = new ErrorReporter();
        String safeSource = source == null ? "" : source;
        String safeName = sourceName == null || sourceName.isBlank() ? "program.bn" : sourceName;
        Path safeOutputDirectory = outputDirectory == null ? Path.of("generated") : outputDirectory;
        Path generatedFile = safeOutputDirectory.resolve(toPythonFileName(safeName));

        try {
            // Remove an old target with the same name first so a failed recompilation
            // never leaves a stale file that could be mistaken for fresh output.
            Files.deleteIfExists(generatedFile);

            Lexer lexer = new Lexer(safeSource, errors);
            List<Token> tokens = lexer.scanTokens();

            Parser parser = new Parser(tokens, errors);
            Program program = parser.parse();

            if (!errors.hasErrors()) {
                SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(errors);
                semanticAnalyzer.analyze(program);
            }

            if (errors.hasErrors()) {
                return failure(errors);
            }

            PythonCodeGenerator generator = new PythonCodeGenerator();
            String python = generator.generate(program);

            Files.createDirectories(safeOutputDirectory);
            Files.writeString(generatedFile, python, StandardCharsets.UTF_8);
            return new CompilationResult(true, generatedFile, errors.diagnostics());
        } catch (CodeGenerationException ex) {
            errors.report(ErrorType.CODE_GENERATION, safeMessage(ex));
            return failure(errors);
        } catch (IOException ex) {
            errors.report(ErrorType.CODE_GENERATION,
                    "Unable to write generated Python file: " + safeMessage(ex));
            return failure(errors);
        } catch (RuntimeException ex) {
            errors.report(ErrorType.CODE_GENERATION,
                    "Compiler handled an unexpected internal problem without crashing: " + safeMessage(ex));
            return failure(errors);
        }
    }

    private CompilationResult failure(ErrorReporter errors) {
        return new CompilationResult(false, null, errors.diagnostics());
    }

    private String toPythonFileName(String sourceName) {
        String base = sourceName.endsWith(".bn")
                ? sourceName.substring(0, sourceName.length() - 3)
                : sourceName;
        base = base.replaceAll("[^\\p{L}\\p{N}_-]", "_");
        if (base.isBlank()) {
            base = "program";
        }
        return base + ".py";
    }

    private String safeMessage(Exception ex) {
        String message = ex.getMessage();
        return message == null || message.isBlank() ? ex.getClass().getSimpleName() : message;
    }
}
