package compiler.semantic;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class SymbolTable {
    private final Map<String, Symbol> symbols = new LinkedHashMap<>();

    public boolean declare(Symbol symbol) {
        if (symbols.containsKey(symbol.name())) {
            return false;
        }
        symbols.put(symbol.name(), symbol);
        return true;
    }

    public Optional<Symbol> lookup(String name) {
        return Optional.ofNullable(symbols.get(name));
    }

    public boolean contains(String name) {
        return symbols.containsKey(name);
    }

    public Map<String, Symbol> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(symbols));
    }
}
