package compiler;

import compiler.error.ErrorReporter;
import compiler.lexer.Lexer;
import compiler.lexer.Token;
import compiler.lexer.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LexerTest {
    @Test
    void recognizesBanglaKeywordsIdentifiersAndLiterals() {
        ErrorReporter errors = new ErrorReporter();
        List<Token> tokens = new Lexer(
                "সংখ্যা ক = 12;\nসত্যমিথ্যা ঠিক = সত্য;", errors).scanTokens();

        assertFalse(errors.hasErrors());
        assertEquals(TokenType.KW_NUMBER, tokens.get(0).type());
        assertEquals(TokenType.IDENTIFIER, tokens.get(1).type());
        assertEquals("ক", tokens.get(1).lexeme());
        assertEquals(TokenType.INTEGER, tokens.get(3).type());
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.KW_BOOLEAN));
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.TRUE));
    }

    @Test
    void recognizesComparisonOperators() {
        ErrorReporter errors = new ErrorReporter();
        List<Token> tokens = new Lexer("ক == খ; ক != খ; ক <= খ; ক >= খ;", errors).scanTokens();

        assertFalse(errors.hasErrors());
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.EQUAL_EQUAL && t.lexeme().equals("==")));
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.BANG_EQUAL));
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.LESS_EQUAL));
        assertTrue(tokens.stream().anyMatch(t -> t.type() == TokenType.GREATER_EQUAL));
    }

    @Test
    void tracksLineAndColumn() {
        ErrorReporter errors = new ErrorReporter();
        List<Token> tokens = new Lexer("\n  দেখাও 1;", errors).scanTokens();
        Token print = tokens.stream().filter(t -> t.type() == TokenType.KW_PRINT).findFirst().orElseThrow();

        assertEquals(2, print.line());
        assertEquals(3, print.column());
    }

    @Test
    void reportsInvalidCharacterWithoutThrowing() {
        ErrorReporter errors = new ErrorReporter();
        new Lexer("সংখ্যা ক = 1 @ 2;", errors).scanTokens();

        assertTrue(errors.hasErrors());
        assertEquals(1, errors.count());
        assertTrue(errors.diagnostics().get(0).message().contains("@"));
    }
}
