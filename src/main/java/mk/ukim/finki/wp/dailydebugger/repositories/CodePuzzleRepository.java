package mk.ukim.finki.wp.dailydebugger.repositories;

import mk.ukim.finki.wp.dailydebugger.models.CodePuzzle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.Optional;

public interface CodePuzzleRepository extends JpaRepository<CodePuzzle, Long> {


    @Query("SELECT p FROM CodePuzzle p WHERE p.activatedAt IS NOT NULL AND p.activatedAt >= :since ORDER BY p.activatedAt DESC")
    Optional<CodePuzzle> findActiveAfter(LocalDateTime since);
}
