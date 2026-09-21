package compiler.lexer;

public record Token(TokenType type, String lexeme, int line, int column) {
    public Token {
        if (type == null) {
            throw new IllegalArgumentException("Token type cannot be null.");
        }
        if (lexeme == null) {
            lexeme = "";
        }
    }

    @Override
    public String toString() {
        return "%s('%s')@%d:%d".formatted(type, lexeme, line, column);
    }
}
