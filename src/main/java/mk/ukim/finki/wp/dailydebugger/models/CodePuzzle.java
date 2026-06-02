package mk.ukim.finki.wp.dailydebugger.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "code_puzzles")
public class CodePuzzle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "day_number", nullable = false, unique = true)
    private int dayNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String snippet;

    @Column(nullable = false)
    private String solution;

    private LocalDateTime activatedAt;

    public CodePuzzle() {}
    public CodePuzzle(int dayNumber, String snippet, String solution) {
        this.dayNumber = dayNumber;
        this.snippet   = snippet;
        this.solution  = solution;
    }

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public int getDayNumber()                    { return dayNumber; }
    public void setDayNumber(int dayNumber)      { this.dayNumber = dayNumber; }
    public String getSnippet()                   { return snippet; }
    public void setSnippet(String snippet)       { this.snippet = snippet; }
    public String getSolution()                  { return solution; }
    public void setSolution(String solution)     { this.solution = solution; }
    public LocalDateTime getActivatedAt()        { return activatedAt; }
    public void setActivatedAt(LocalDateTime at) { this.activatedAt = at; }
}
