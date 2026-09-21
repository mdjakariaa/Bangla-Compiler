package compiler.ast;

import java.util.List;

public record Program(List<Statement> statements) {
    public Program {
        statements = statements == null ? List.of() : List.copyOf(statements);
    }
}
