package compiler.ast;

import java.util.List;

public record BlockStatement(List<Statement> statements, int line, int column) implements Statement {
    public BlockStatement {
        statements = statements == null ? List.of() : List.copyOf(statements);
    }
}
