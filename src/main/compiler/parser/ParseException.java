package compiler.parser;

final class ParseException extends RuntimeException {
    ParseException() {
        super(null, null, false, false);
    }
}
