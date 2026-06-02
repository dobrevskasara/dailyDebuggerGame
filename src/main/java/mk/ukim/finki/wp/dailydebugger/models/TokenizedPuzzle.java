package mk.ukim.finki.wp.dailydebugger.models;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TokenizedPuzzle {
    private final CodePuzzle puzzle;
    private final List<Token> tokens;
    private final Set<String> guessedWords;

    public TokenizedPuzzle(CodePuzzle puzzle, List<Token> tokens, Set<String> guessedWords) {
        this.puzzle       = puzzle;
        this.tokens       = tokens;
        this.guessedWords = guessedWords;
    }

    public CodePuzzle getPuzzle()          { return puzzle; }
    public List<Token> getTokens()         { return tokens; }
    public Set<String> getGuessedWords()   { return guessedWords; }

    public long getTotalBlanks() {
        return tokens.stream().filter(Token::isWord).count();
    }

    public long getRevealedCount() {
        return tokens.stream()
                .filter(t -> t.isWord() && guessedWords.contains(t.getValue().toUpperCase()))
                .count();
    }

    public boolean isAllRevealed() {
        return getTotalBlanks() > 0 && getRevealedCount() == getTotalBlanks();
    }
}
