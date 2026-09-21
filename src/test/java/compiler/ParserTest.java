package compiler;

import compiler.ast.BinaryExpression;
import compiler.ast.PrintStatement;
import compiler.ast.Program;
import compiler.error.ErrorReporter;
import compiler.lexer.Lexer;
import compiler.lexer.TokenType;
import compiler.parser.Parser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserTest {
    @Test
    void multiplicationHasHigherPrecedenceThanAddition() {
        ParseOutcome outcome = parse("দেখাও 2 + 3 * 4;");
        assertFalse(outcome.errors().hasErrors());

        PrintStatement print = assertInstanceOf(PrintStatement.class, outcome.program().statements().get(0));
        BinaryExpression plus = assertInstanceOf(BinaryExpression.class, print.expression());
        assertEquals(TokenType.PLUS, plus.operator());
        BinaryExpression multiply = assertInstanceOf(BinaryExpression.class, plus.right());
        assertEquals(TokenType.STAR, multiply.operator());
    }

    @Test
    void parenthesesOverrideNormalPrecedence() {
        ParseOutcome outcome = parse("দেখাও (2 + 3) * 4;");
        assertFalse(outcome.errors().hasErrors());

        PrintStatement print = assertInstanceOf(PrintStatement.class, outcome.program().statements().get(0));
        BinaryExpression multiply = assertInstanceOf(BinaryExpression.class, print.expression());
        assertEquals(TokenType.STAR, multiply.operator());
        BinaryExpression plus = assertInstanceOf(BinaryExpression.class, multiply.left());
        assertEquals(TokenType.PLUS, plus.operator());
    }

    @Test
    void recoversAndReportsMultipleSyntaxErrors() {
        ParseOutcome outcome = parse("""
                সংখ্যা ক = 10
                দেখাও ক;
                ক = ক + ;
                দেখাও 2
                দেখাও 3;
                """);

        assertTrue(outcome.errors().count() >= 3);
        assertTrue(outcome.program().statements().size() >= 2,
                "Valid statements after bad lines should still be parsed.");
    }

    @Test
    void reportsUnexpectedEndOfFileGracefully() {
        ParseOutcome outcome = parse("যদি (সত্য) {\nদেখাও 1;\n");

        assertTrue(outcome.errors().hasErrors());
        assertTrue(outcome.errors().diagnostics().stream()
                .anyMatch(d -> d.message().contains("Expected '}'")));
    }

    private ParseOutcome parse(String source) {
        ErrorReporter errors = new ErrorReporter();
        Program program = new Parser(new Lexer(source, errors).scanTokens(), errors).parse();
        return new ParseOutcome(program, errors);
    }

    private record ParseOutcome(Program program, ErrorReporter errors) {
    }
}
