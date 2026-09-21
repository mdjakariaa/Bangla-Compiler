package compiler;

import compiler.ast.Program;
import compiler.codegen.CodeGenerationException;
import compiler.codegen.PythonCodeGenerator;
import compiler.error.ErrorReporter;
import compiler.lexer.Lexer;
import compiler.parser.Parser;
import compiler.semantic.SemanticAnalyzer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeGeneratorTest {
    @Test
    void generatesParenthesizedPythonExpressionsWithIntegerDivision() throws Exception {
        String python = generate("""
                সংখ্যা ক = 8;
                সংখ্যা খ = 3;
                দেখাও ক + খ * 2;
                দেখাও ক / খ;
                """);

        assertTrue(python.contains("(_v0 + (_v1 * 2))"));
        assertTrue(python.contains("(_v0 // _v1)"));
    }

    @Test
    void generatesIfElseAndWhileWithIndentation() throws Exception {
        String python = generate("""
                সংখ্যা ক = 0;
                যতক্ষণ (ক < 2) { ক = ক + 1; }
                যদি (ক == 2) { দেখাও ক; } নাহলে { দেখাও 0; }
                """);

        assertTrue(python.contains("while (_v0 < 2):"));
        assertTrue(python.contains("if (_v0 == 2):"));
        assertTrue(python.contains("else:"));
        assertTrue(python.contains("    _v0 = (_v0 + 1)"));
    }

    @Test
    void mapsBanglaIdentifiersToSafeTargetNames() throws Exception {
        String python = generate("সংখ্যা যোগফল = 5;\nদেখাও যোগফল;");

        assertTrue(python.contains("_v0 = 5"));
        assertTrue(python.contains("print(_v0)"));
        assertFalse(python.contains("যোগফল"));
    }

    private String generate(String source) throws CodeGenerationException {
        ErrorReporter errors = new ErrorReporter();
        Program program = new Parser(new Lexer(source, errors).scanTokens(), errors).parse();
        if (!errors.hasErrors()) {
            new SemanticAnalyzer(errors).analyze(program);
        }
        assertFalse(errors.hasErrors(), () -> "Unexpected compiler errors: " + errors.diagnostics());
        return new PythonCodeGenerator().generate(program);
    }
}
