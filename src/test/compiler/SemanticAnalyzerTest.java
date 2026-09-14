package compiler;

import compiler.ast.Program;
import compiler.error.ErrorReporter;
import compiler.lexer.Lexer;
import compiler.parser.Parser;
import compiler.semantic.SemanticAnalyzer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SemanticAnalyzerTest {
    @Test
    void acceptsCorrectIntegerAndBooleanUsage() {
        ErrorReporter errors = analyze("""
                সংখ্যা ক = 10;
                সত্যমিথ্যা ঠিক = ক > 5;
                যদি (ঠিক) { দেখাও ক; }
                """);
        assertFalse(errors.hasErrors());
    }

    @Test
    void rejectsUseOfUndeclaredVariable() {
        ErrorReporter errors = analyze("দেখাও অজানা;");
        assertContains(errors, "not declared");
    }

    @Test
    void rejectsWrongAssignmentType() {
        ErrorReporter errors = analyze("""
                সংখ্যা ক = 1;
                সত্যমিথ্যা ঠিক = সত্য;
                ক = ঠিক;
                """);
        assertContains(errors, "NUMBER but BOOLEAN was assigned");
    }

    @Test
    void rejectsDuplicateDeclaration() {
        ErrorReporter errors = analyze("সংখ্যা ক = 1;\nসংখ্যা ক = 2;");
        assertContains(errors, "already declared");
    }

    @Test
    void rejectsBooleanArithmetic() {
        ErrorReporter errors = analyze("""
                সত্যমিথ্যা ঠিক = সত্য;
                সংখ্যা ক = ঠিক + 1;
                """);
        assertContains(errors, "requires NUMBER operands");
    }

    @Test
    void rejectsNonBooleanIfAndWhileConditions() {
        ErrorReporter errors = analyze("""
                সংখ্যা ক = 1;
                যদি (ক) { দেখাও ক; }
                যতক্ষণ (1) { ক = ক + 1; }
                """);
        assertContains(errors, "IF condition must be BOOLEAN");
        assertContains(errors, "WHILE condition must be BOOLEAN");
    }

    @Test
    void rejectsInvalidRelationalComparisonTypes() {
        ErrorReporter errors = analyze("""
                সত্যমিথ্যা ক = সত্য;
                সত্যমিথ্যা খ = মিথ্যা;
                সত্যমিথ্যা ফল = ক < খ;
                """);
        assertContains(errors, "Relational operator '<' requires NUMBER operands");
    }

    private ErrorReporter analyze(String source) {
        ErrorReporter errors = new ErrorReporter();
        Program program = new Parser(new Lexer(source, errors).scanTokens(), errors).parse();
        if (!errors.hasErrors()) {
            new SemanticAnalyzer(errors).analyze(program);
        }
        return errors;
    }

    private void assertContains(ErrorReporter errors, String text) {
        assertTrue(errors.diagnostics().stream().anyMatch(d -> d.message().contains(text)),
                () -> "Expected a diagnostic containing: " + text + " but got " + errors.diagnostics());
    }
}
