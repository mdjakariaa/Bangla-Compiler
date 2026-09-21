package compiler.parser;

import compiler.ast.AssignmentStatement;
import compiler.ast.BinaryExpression;
import compiler.ast.BlockStatement;
import compiler.ast.Expression;
import compiler.ast.IfStatement;
import compiler.ast.LiteralExpression;
import compiler.ast.PrintStatement;
import compiler.ast.Program;
import compiler.ast.Statement;
import compiler.ast.TypeName;
import compiler.ast.UnaryExpression;
import compiler.ast.VariableDeclaration;
import compiler.ast.VariableExpression;
import compiler.ast.WhileStatement;
import compiler.error.ErrorReporter;
import compiler.error.ErrorType;
import compiler.lexer.Token;
import compiler.lexer.TokenType;

import java.util.ArrayList;
import java.util.List;

public final class Parser {
    private final List<Token> tokens;
    private final ErrorReporter errors;
    private int current = 0;

    public Parser(List<Token> tokens, ErrorReporter errors) {
        this.tokens = tokens == null || tokens.isEmpty()
                ? List.of(new Token(TokenType.EOF, "", 1, 1))
                : tokens;
        this.errors = errors;
    }

    public Program parse() {
        List<Statement> statements = new ArrayList<>();
        skipNewlines();

        while (!isAtEnd()) {
            if (match(TokenType.RIGHT_BRACE)) {
                Token brace = previous();
                report(brace, "Unexpected '}' without a matching block opener.");
                skipNewlines();
                continue;
            }

            try {
                statements.add(statement());
            } catch (ParseException ignored) {
                synchronize();
            }
            skipNewlines();
        }

        return new Program(statements);
    }

    private Statement statement() {
        if (match(TokenType.KW_NUMBER)) {
            return declaration(TypeName.INTEGER, previous());
        }
        if (match(TokenType.KW_BOOLEAN)) {
            return declaration(TypeName.BOOLEAN, previous());
        }
        if (match(TokenType.KW_PRINT)) {
            return printStatement(previous());
        }
        if (match(TokenType.KW_IF)) {
            return ifStatement(previous());
        }
        if (match(TokenType.KW_WHILE)) {
            return whileStatement(previous());
        }
        if (match(TokenType.LEFT_BRACE)) {
            return block(previous());
        }
        if (check(TokenType.IDENTIFIER)) {
            return assignmentStatement();
        }

        throw error(peek(), "Expected a statement.");
    }

    private Statement declaration(TypeName type, Token typeToken) {
        Token name = consume(TokenType.IDENTIFIER, "Expected a variable name after the data type.");
        Expression initializer = null;
        if (match(TokenType.ASSIGN)) {
            initializer = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after variable declaration.");
        return new VariableDeclaration(type, name.lexeme(), initializer, typeToken.line(), typeToken.column());
    }

    private Statement assignmentStatement() {
        Token name = advance();
        consume(TokenType.ASSIGN, "Expected '=' after variable name in assignment.");
        Expression value = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after assignment.");
        return new AssignmentStatement(name.lexeme(), value, name.line(), name.column());
    }

    private Statement printStatement(Token keyword) {
        Expression value = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after print statement.");
        return new PrintStatement(value, keyword.line(), keyword.column());
    }

    private Statement ifStatement(Token keyword) {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'যদি'.");
        Expression condition = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after IF condition.");
        skipNewlines();
        Token openBrace = consume(TokenType.LEFT_BRACE, "Expected '{' to start IF block.");
        BlockStatement thenBranch = block(openBrace);

        skipNewlines();
        BlockStatement elseBranch = null;
        if (match(TokenType.KW_ELSE)) {
            skipNewlines();
            Token elseOpen = consume(TokenType.LEFT_BRACE, "Expected '{' to start ELSE block.");
            elseBranch = block(elseOpen);
        }

        return new IfStatement(condition, thenBranch, elseBranch, keyword.line(), keyword.column());
    }

    private Statement whileStatement(Token keyword) {
        consume(TokenType.LEFT_PAREN, "Expected '(' after 'যতক্ষণ'.");
        Expression condition = expression();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after WHILE condition.");
        skipNewlines();
        Token openBrace = consume(TokenType.LEFT_BRACE, "Expected '{' to start WHILE block.");
        BlockStatement body = block(openBrace);
        return new WhileStatement(condition, body, keyword.line(), keyword.column());
    }

    private BlockStatement block(Token openBrace) {
        List<Statement> statements = new ArrayList<>();
        skipNewlines();

        while (!check(TokenType.RIGHT_BRACE) && !isAtEnd()) {
            try {
                statements.add(statement());
            } catch (ParseException ignored) {
                synchronize();
            }
            skipNewlines();
        }

        consume(TokenType.RIGHT_BRACE, "Expected '}' after block.");
        return new BlockStatement(statements, openBrace.line(), openBrace.column());
    }

    private Expression expression() {
        return equality();
    }

    private Expression equality() {
        Expression expression = comparison();
        while (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {
            Token operator = previous();
            Expression right = comparison();
            expression = new BinaryExpression(
                    expression, operator.type(), right, operator.line(), operator.column());
        }
        return expression;
    }

    private Expression comparison() {
        Expression expression = term();
        while (match(TokenType.LESS, TokenType.LESS_EQUAL,
                TokenType.GREATER, TokenType.GREATER_EQUAL)) {
            Token operator = previous();
            Expression right = term();
            expression = new BinaryExpression(
                    expression, operator.type(), right, operator.line(), operator.column());
        }
        return expression;
    }

    private Expression term() {
        Expression expression = factor();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            Token operator = previous();
            Expression right = factor();
            expression = new BinaryExpression(
                    expression, operator.type(), right, operator.line(), operator.column());
        }
        return expression;
    }

    private Expression factor() {
        Expression expression = unary();
        while (match(TokenType.STAR, TokenType.SLASH)) {
            Token operator = previous();
            Expression right = unary();
            expression = new BinaryExpression(
                    expression, operator.type(), right, operator.line(), operator.column());
        }
        return expression;
    }

    private Expression unary() {
        if (match(TokenType.MINUS)) {
            Token operator = previous();
            Expression operand = unary();
            return new UnaryExpression(operator.type(), operand, operator.line(), operator.column());
        }
        return primary();
    }

    private Expression primary() {
        if (match(TokenType.INTEGER)) {
            Token token = previous();
            try {
                return new LiteralExpression(
                        Integer.parseInt(token.lexeme()), TypeName.INTEGER, token.line(), token.column());
            } catch (NumberFormatException ex) {
                report(token, "Integer literal is outside the supported 32-bit range.");
                return new LiteralExpression(0, TypeName.INTEGER, token.line(), token.column());
            }
        }
        if (match(TokenType.TRUE)) {
            Token token = previous();
            return new LiteralExpression(true, TypeName.BOOLEAN, token.line(), token.column());
        }
        if (match(TokenType.FALSE)) {
            Token token = previous();
            return new LiteralExpression(false, TypeName.BOOLEAN, token.line(), token.column());
        }
        if (match(TokenType.IDENTIFIER)) {
            Token token = previous();
            return new VariableExpression(token.lexeme(), token.line(), token.column());
        }
        if (match(TokenType.LEFT_PAREN)) {
            Expression inner = expression();
            consume(TokenType.RIGHT_PAREN, "Expected ')' after expression.");
            return inner;
        }

        throw error(peek(), "Expected an expression.");
    }

    private void synchronize() {
        while (!isAtEnd()) {
            if (check(TokenType.SEMICOLON)) {
                advance();
                return;
            }
            if (check(TokenType.NEWLINE)) {
                advance();
                return;
            }
            if (check(TokenType.RIGHT_BRACE)) {
                return;
            }
            advance();
        }
    }

    private void skipNewlines() {
        while (match(TokenType.NEWLINE)) {
            // Newlines separate statements and are recovery points.
        }
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }
        throw error(peek(), message);
    }

    private ParseException error(Token token, String message) {
        report(token, message);
        return new ParseException();
    }

    private void report(Token token, String message) {
        if (errors != null) {
            errors.report(ErrorType.SYNTAX, token.line(), token.column(), message);
        }
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) {
            return type == TokenType.EOF;
        }
        return peek().type() == type;
    }

    private Token advance() {
        if (!isAtEnd()) {
            current++;
        }
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(Math.min(current, tokens.size() - 1));
    }

    private Token previous() {
        return tokens.get(Math.max(0, current - 1));
    }
}
