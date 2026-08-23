package compiler.semantic;

public enum DataType {
    INTEGER("NUMBER"),
    BOOLEAN("BOOLEAN"),
    ERROR("ERROR");

    private final String displayName;

    DataType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
