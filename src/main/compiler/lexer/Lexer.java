package compiler.lexer;

import compiler.error.ErrorReporter;
import compiler.error.ErrorType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Lexer {
    private static final Map<String, TokenType> KEYWORDS = Map.of(
            "সংখ্যা", TokenType.KW_NUMBER,
            "সত্যমিথ্যা", TokenType.KW_BOOLEAN,
            "দেখাও", TokenType.KW_PRINT,
            "যদি", TokenType.KW_IF,
            "নাহলে", TokenType.KW_ELSE,
            "যতক্ষণ", TokenType.KW_WHILE,
            "সত্য", TokenType.TRUE,
            "মিথ্যা", TokenType.FALSE
    );

    private final String source;
    private final ErrorReporter errors;
    private final List<Token> tokens = new ArrayList<>();

    private int current = 0;
    private int line = 1;
    private int column = 1;

    public Lexer(String source, ErrorReporter errors) {
        this.source = source == null ? "" : source;
        this.errors = errors;
    }

    public List<Token> scanTokens() {
        while (!isAtEnd()) {
            scanToken();
        }
        tokens.add(new Token(TokenType.EOF, "", line, column));
        return List.copyOf(tokens);
    }

    private void scanToken() {
        int tokenLine = line;
        int tokenColumn = column;
        char c = advance();

        switch (c) {
            case ' ', '\t', '\r' -> {
                // Ignore horizontal whitespace.
            }
            case '\n' -> tokens.add(new Token(TokenType.NEWLINE, "\\n", tokenLine, tokenColumn));
            case '+' -> add(TokenType.PLUS, "+", tokenLine, tokenColumn);
            case '-' -> add(TokenType.MINUS, "-", tokenLine, tokenColumn);
            case '*' -> add(TokenType.STAR, "*", tokenLine, tokenColumn);
            case '(' -> add(TokenType.LEFT_PAREN, "(", tokenLine, tokenColumn);
            case ')' -> add(TokenType.RIGHT_PAREN, ")", tokenLine, tokenColumn);
            case '{' -> add(TokenType.LEFT_BRACE, "{", tokenLine, tokenColumn);
            case '}' -> add(TokenType.RIGHT_BRACE, "}", tokenLine, tokenColumn);
            case ';' -> add(TokenType.SEMICOLON, ";", tokenLine, tokenColumn);
            case '=' -> {
                if (match('=')) {
                    add(TokenType.EQUAL_EQUAL, "==", tokenLine, tokenColumn);
                } else {
                    add(TokenType.ASSIGN, "=", tokenLine, tokenColumn);
                }
            }
            case '!' -> {
                if (match('=')) {
                    add(TokenType.BANG_EQUAL, "!=", tokenLine, tokenColumn);
                } else {
                    lexicalError(tokenLine, tokenColumn, "Unexpected '!'. Did you mean '!='?");
                }
            }
            case '<' -> {
                if (match('=')) {
                    add(TokenType.LESS_EQUAL, "<=", tokenLine, tokenColumn);
                } else {
                    add(TokenType.LESS, "<", tokenLine, tokenColumn);
                }
            }
            case '>' -> {
                if (match('=')) {
                    add(TokenType.GREATER_EQUAL, ">=", tokenLine, tokenColumn);
                } else {
                    add(TokenType.GREATER, ">", tokenLine, tokenColumn);
                }
            }
            case '/' -> {
                if (match('/')) {
                    while (!isAtEnd() && peek() != '\n') {
                        advance();
                    }
                } else {
                    add(TokenType.SLASH, "/", tokenLine, tokenColumn);
                }
            }
            default -> {
                if (isAsciiDigit(c)) {
                    scanNumber(tokenLine, tokenColumn, c);
                } else if (isIdentifierStart(c)) {
                    scanIdentifier(tokenLine, tokenColumn, c);
                } else {
                    lexicalError(tokenLine, tokenColumn,
                            "Unrecognized character '%s'.".formatted(c));
                }
            }
        }
    }

    private void scanNumber(int tokenLine, int tokenColumn, char first) {
        StringBuilder builder = new StringBuilder().append(first);
        while (!isAtEnd() && isAsciiDigit(peek())) {
            builder.append(advance());
        }
        add(TokenType.INTEGER, builder.toString(), tokenLine, tokenColumn);
    }

    private void scanIdentifier(int tokenLine, int tokenColumn, char first) {
        StringBuilder builder = new StringBuilder().append(first);
        while (!isAtEnd() && isIdentifierPart(peek())) {
            builder.append(advance());
        }
        String text = builder.toString();
        add(KEYWORDS.getOrDefault(text, TokenType.IDENTIFIER), text, tokenLine, tokenColumn);
    }

    private boolean isIdentifierStart(char c) {
        return c == '_' || Character.isLetter(c);
    }

    private boolean isIdentifierPart(char c) {
        int type = Character.getType(c);
        return c == '_'
                || Character.isLetterOrDigit(c)
                || type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK;
    }

    private boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private void lexicalError(int tokenLine, int tokenColumn, String message) {
        if (errors != null) {
            errors.report(ErrorType.LEXICAL, tokenLine, tokenColumn, message);
        }
    }

    private void add(TokenType type, String lexeme, int tokenLine, int tokenColumn) {
        tokens.add(new Token(type, lexeme, tokenLine, tokenColumn));
    }

    private char advance() {
        char c = source.charAt(current++);
        if (c == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return c;
    }

    private boolean match(char expected) {
        if (isAtEnd() || source.charAt(current) != expected) {
            return false;
        }
        advance();
        return true;
    }

    private char peek() {
        return isAtEnd() ? '\0' : source.charAt(current);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }
}
