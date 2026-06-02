package mk.ukim.finki.wp.dailydebugger.models;

public class Token {
    public enum Type { WORD, NEWLINE, SPACE }

    private final Type type;
    private final String value;

    public Token(Type type, String value) {
        this.type  = type;
        this.value = value;
    }

    public Type getType()    { return type; }
    public String getValue() { return value; }

    public boolean isWord()    { return type == Type.WORD; }
    public boolean isNewline() { return type == Type.NEWLINE; }
    public boolean isSpace()   { return type == Type.SPACE; }
}
