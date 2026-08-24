package compiler.semantic;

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
import compiler.lexer.TokenType;

import java.util.Optional;

public final class SemanticAnalyzer {
    private final ErrorReporter errors;
    private final SymbolTable symbols = new SymbolTable();

    public SemanticAnalyzer(ErrorReporter errors) {
        this.errors = errors;
    }

    public SymbolTable analyze(Program program) {
        if (program == null) {
            semanticError(0, 0, "Cannot analyze a null program.");
            return symbols;
        }
        for (Statement statement : program.statements()) {
            analyzeStatement(statement);
        }
        return symbols;
    }

    public SymbolTable symbolTable() {
        return symbols;
    }

    private void analyzeStatement(Statement statement) {
        if (statement instanceof VariableDeclaration declaration) {
            analyzeDeclaration(declaration);
        } else if (statement instanceof AssignmentStatement assignment) {
            analyzeAssignment(assignment);
        } else if (statement instanceof PrintStatement printStatement) {
            inferType(printStatement.expression());
        } else if (statement instanceof IfStatement ifStatement) {
            analyzeIf(ifStatement);
        } else if (statement instanceof WhileStatement whileStatement) {
            analyzeWhile(whileStatement);
        } else if (statement instanceof BlockStatement block) {
            analyzeBlock(block);
        } else {
            semanticError(statement.line(), statement.column(),
                    "Unsupported statement encountered during semantic analysis.");
        }
    }

    private void analyzeDeclaration(VariableDeclaration declaration) {
        Optional<Symbol> existing = symbols.lookup(declaration.name());
        DataType initializerType = declaration.initializer() == null
                ? null
                : inferType(declaration.initializer());
        DataType declaredType = toDataType(declaration.declaredType());

        if (existing.isPresent()) {
            Symbol first = existing.get();
            semanticError(declaration.line(), declaration.column(),
                    "Variable '%s' is already declared at line %d, column %d."
                            .formatted(declaration.name(), first.declarationLine(), first.declarationColumn()));
        } else {
            symbols.declare(new Symbol(
                    declaration.name(), declaredType, declaration.line(), declaration.column()));
        }

        if (initializerType != null && initializerType != DataType.ERROR && initializerType != declaredType) {
            semanticError(declaration.line(), declaration.column(),
                    "Variable '%s' is %s but %s was assigned."
                            .formatted(declaration.name(), declaredType.displayName(), initializerType.displayName()));
        }
    }

    private void analyzeAssignment(AssignmentStatement assignment) {
        DataType valueType = inferType(assignment.value());
        Optional<Symbol> symbol = symbols.lookup(assignment.name());
        if (symbol.isEmpty()) {
            semanticError(assignment.line(), assignment.column(),
                    "Variable '%s' is not declared.".formatted(assignment.name()));
            return;
        }

        DataType expected = symbol.get().type();
        if (valueType != DataType.ERROR && valueType != expected) {
            semanticError(assignment.line(), assignment.column(),
                    "Variable '%s' is %s but %s was assigned."
                            .formatted(assignment.name(), expected.displayName(), valueType.displayName()));
        }
    }

    private void analyzeIf(IfStatement statement) {
        DataType conditionType = inferType(statement.condition());
        if (conditionType != DataType.ERROR && conditionType != DataType.BOOLEAN) {
            semanticError(statement.condition().line(), statement.condition().column(),
                    "IF condition must be BOOLEAN, but found %s."
                            .formatted(conditionType.displayName()));
        }
        analyzeBlock(statement.thenBranch());
        if (statement.elseBranch() != null) {
            analyzeBlock(statement.elseBranch());
        }
    }

    private void analyzeWhile(WhileStatement statement) {
        DataType conditionType = inferType(statement.condition());
        if (conditionType != DataType.ERROR && conditionType != DataType.BOOLEAN) {
            semanticError(statement.condition().line(), statement.condition().column(),
                    "WHILE condition must be BOOLEAN, but found %s."
                            .formatted(conditionType.displayName()));
        }
        analyzeBlock(statement.body());
    }

    private void analyzeBlock(BlockStatement block) {
        for (Statement statement : block.statements()) {
            analyzeStatement(statement);
        }
    }

    private DataType inferType(Expression expression) {
        if (expression instanceof LiteralExpression literal) {
            return toDataType(literal.literalType());
        }
        if (expression instanceof VariableExpression variable) {
            Optional<Symbol> symbol = symbols.lookup(variable.name());
            if (symbol.isEmpty()) {
                semanticError(variable.line(), variable.column(),
                        "Variable '%s' is not declared.".formatted(variable.name()));
                return DataType.ERROR;
            }
            return symbol.get().type();
        }
        if (expression instanceof UnaryExpression unary) {
            DataType operandType = inferType(unary.operand());
            if (unary.operator() == TokenType.MINUS) {
                if (operandType == DataType.ERROR) {
                    return DataType.ERROR;
                }
                if (operandType != DataType.INTEGER) {
                    semanticError(unary.line(), unary.column(),
                            "Unary '-' requires NUMBER, but found %s."
                                    .formatted(operandType.displayName()));
                    return DataType.ERROR;
                }
                return DataType.INTEGER;
            }
            semanticError(unary.line(), unary.column(), "Unsupported unary operator.");
            return DataType.ERROR;
        }
        if (expression instanceof BinaryExpression binary) {
            return inferBinaryType(binary);
        }

        semanticError(expression.line(), expression.column(),
                "Unsupported expression encountered during semantic analysis.");
        return DataType.ERROR;
    }

    private DataType inferBinaryType(BinaryExpression binary) {
        DataType left = inferType(binary.left());
        DataType right = inferType(binary.right());
        if (left == DataType.ERROR || right == DataType.ERROR) {
            return DataType.ERROR;
        }

        return switch (binary.operator()) {
            case PLUS, MINUS, STAR, SLASH -> {
                if (left != DataType.INTEGER || right != DataType.INTEGER) {
                    semanticError(binary.line(), binary.column(),
                            "Arithmetic operator '%s' requires NUMBER operands, but found %s and %s."
                                    .formatted(operatorText(binary.operator()),
                                            left.displayName(), right.displayName()));
                    yield DataType.ERROR;
                }
                yield DataType.INTEGER;
            }
            case EQUAL_EQUAL, BANG_EQUAL -> {
                if (left != right) {
                    semanticError(binary.line(), binary.column(),
                            "Equality comparison requires operands of the same type, but found %s and %s."
                                    .formatted(left.displayName(), right.displayName()));
                    yield DataType.ERROR;
                }
                yield DataType.BOOLEAN;
            }
            case LESS, LESS_EQUAL, GREATER, GREATER_EQUAL -> {
                if (left != DataType.INTEGER || right != DataType.INTEGER) {
                    semanticError(binary.line(), binary.column(),
                            "Relational operator '%s' requires NUMBER operands, but found %s and %s."
                                    .formatted(operatorText(binary.operator()),
                                            left.displayName(), right.displayName()));
                    yield DataType.ERROR;
                }
                yield DataType.BOOLEAN;
            }
            default -> {
                semanticError(binary.line(), binary.column(), "Unsupported binary operator.");
                yield DataType.ERROR;
            }
        };
    }

    private DataType toDataType(TypeName typeName) {
        return switch (typeName) {
            case INTEGER -> DataType.INTEGER;
            case BOOLEAN -> DataType.BOOLEAN;
        };
    }

    private String operatorText(TokenType type) {
        return switch (type) {
            case PLUS -> "+";
            case MINUS -> "-";
            case STAR -> "*";
            case SLASH -> "/";
            case EQUAL_EQUAL -> "==";
            case BANG_EQUAL -> "!=";
            case LESS -> "<";
            case LESS_EQUAL -> "<=";
            case GREATER -> ">";
            case GREATER_EQUAL -> ">=";
            default -> type.name();
        };
    }

    private void semanticError(int line, int column, String message) {
        if (errors != null) {
            errors.report(ErrorType.SEMANTIC, line, column, message);
        }
    }
}
