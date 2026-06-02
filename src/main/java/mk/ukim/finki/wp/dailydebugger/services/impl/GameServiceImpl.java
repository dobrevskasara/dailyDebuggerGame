package mk.ukim.finki.wp.dailydebugger.services.impl;

import mk.ukim.finki.wp.dailydebugger.models.*;
import mk.ukim.finki.wp.dailydebugger.repositories.*;
import mk.ukim.finki.wp.dailydebugger.services.GameService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class GameServiceImpl implements GameService {

    private final CodePuzzleRepository  puzzleRepo;
    private final UserRepository        userRepo;
    private final UserHistoryRepository historyRepo;

    public GameServiceImpl(CodePuzzleRepository puzzleRepo,
                           UserRepository userRepo,
                           UserHistoryRepository historyRepo) {
        this.puzzleRepo  = puzzleRepo;
        this.userRepo    = userRepo;
        this.historyRepo = historyRepo;
    }

    @Override
    @Transactional
    public CodePuzzle getDailyPuzzle() {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        Optional<CodePuzzle> active = puzzleRepo.findActiveAfter(since);
        if (active.isPresent()) return active.get();

        long total = puzzleRepo.count();
        if (total == 0) throw new RuntimeException("Нема загатки во базата!");

        List<CodePuzzle> never = puzzleRepo.findAll().stream()
                .filter(p -> p.getActivatedAt() == null)
                .limit(1).toList();

        CodePuzzle next;
        if (!never.isEmpty()) {
            next = never.get(0);
        } else {
            next = puzzleRepo.findAll().stream()
                    .min((a, b) -> a.getActivatedAt().compareTo(b.getActivatedAt()))
                    .orElseThrow();
        }
        next.setActivatedAt(LocalDateTime.now());
        puzzleRepo.save(next);
        return next;
    }

    @Override
    @Transactional
    public boolean submitGuess(String username, String guess, Long puzzleId) {
        System.out.println("=== submitGuess called ===");
        System.out.println("username: " + username);
        System.out.println("guess: " + guess);
        System.out.println("puzzleId: " + puzzleId);

        boolean isCorrect = "SOLVED".equals(guess);
        System.out.println("isCorrect: " + isCorrect);

        boolean loggedIn = username != null && !username.isBlank()
                        && !username.equalsIgnoreCase("anonymous");
        System.out.println("loggedIn: " + loggedIn);

        if (loggedIn && isCorrect) {
            Optional<CodePuzzle> puzzleOpt = puzzleRepo.findById(puzzleId);
            System.out.println("puzzle found: " + puzzleOpt.isPresent());

            Optional<User> userOpt = userRepo.findByUsername(username);
            System.out.println("user found: " + userOpt.isPresent());

            if (puzzleOpt.isPresent() && userOpt.isPresent()) {
                CodePuzzle puzzle = puzzleOpt.get();
                User user = userOpt.get();

                boolean alreadySolved = historyRepo.findByUser(user).stream()
                        .anyMatch(h -> h.getPuzzle().getId().equals(puzzle.getId()) && h.isCorrect());
                System.out.println("alreadySolved: " + alreadySolved);

                if (!alreadySolved) {
                    UserHistory history = new UserHistory(user, puzzle, LocalDate.now(), true);
                    historyRepo.save(history);
                    user.setScore(user.getScore() + 10);
                    userRepo.save(user);
                    System.out.println("=== SAVED! user=" + username + " puzzle=" + puzzleId + " score=" + user.getScore());
                }
            }
        }
        return isCorrect;
    }

    @Override
    public List<User> getLeaderboard() {
        return userRepo.findTop10ByOrderByScoreDesc();
    }

    @Override
    public List<UserHistory> getUserHistory(String username) {
        return userRepo.findByUsername(username)
                .map(historyRepo::findByUser)
                .orElseThrow(() -> new RuntimeException("Корисникот не е пронајден: " + username));
    }

    @Override
    public String login(String username, String password) {
        Optional<User> user = userRepo.findByUsername(username);
        if (user.isEmpty()) return "Корисникот не постои. Прво регистрирај се!";
        if (!user.get().getPassword().equals(password))
            return "Погрешна лозинка!";
        return null; // OK
    }

    @Override
    public String register(String username, String password) {
        if (userRepo.findByUsername(username).isPresent())
            return "Корисничкото ime \"" + username + "\" веќе постои!";
        userRepo.save(new User(username, password));
        return null;
    }
}
