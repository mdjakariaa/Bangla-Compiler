package compiler.error;

public enum ErrorType {
    LEXICAL("Lexical Error"),
    SYNTAX("Syntax Error"),
    SEMANTIC("Semantic Error"),
    FILE_INPUT("File/Input Error"),
    CODE_GENERATION("Code Generation Error");

    private final String displayName;

    ErrorType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
