package mk.ukim.finki.wp.dailydebugger.models;

import java.util.ArrayList;
import java.util.List;

public class Tokenizer {

    public static List<Token> tokenize(String code) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < code.length()) {
            char c = code.charAt(i);
            if (c == '\n') {
                tokens.add(new Token(Token.Type.NEWLINE, "\n"));
                i++;
            } else if (c == ' ' || c == '\t' || c == '\r') {
                StringBuilder sb = new StringBuilder();
                while (i < code.length() && isSpace(code.charAt(i))) {
                    sb.append(code.charAt(i));
                    i++;
                }
                tokens.add(new Token(Token.Type.SPACE, sb.toString()));
            } else {

                StringBuilder sb = new StringBuilder();
                while (i < code.length() && !isSpace(code.charAt(i)) && code.charAt(i) != '\n') {
                    sb.append(code.charAt(i));
                    i++;
                }
                tokens.add(new Token(Token.Type.WORD, sb.toString()));
            }
        }
        return tokens;
    }

    private static boolean isSpace(char c) {
        return c == ' ' || c == '\t' || c == '\r';
    }
}
