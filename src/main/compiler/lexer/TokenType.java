package compiler.lexer;

public enum TokenType {
    // Keywords
    KW_NUMBER,
    KW_BOOLEAN,
    KW_PRINT,
    KW_IF,
    KW_ELSE,
    KW_WHILE,
    TRUE,
    FALSE,

    // Literals and identifiers
    IDENTIFIER,
    INTEGER,

    // Arithmetic operators
    PLUS,
    MINUS,
    STAR,
    SLASH,

    // Assignment and comparison
    ASSIGN,
    EQUAL_EQUAL,
    BANG_EQUAL,
    LESS,
    LESS_EQUAL,
    GREATER,
    GREATER_EQUAL,

    // Punctuation
    LEFT_PAREN,
    RIGHT_PAREN,
    LEFT_BRACE,
    RIGHT_BRACE,
    SEMICOLON,
    NEWLINE,

    EOF
}
