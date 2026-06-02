package mk.ukim.finki.wp.dailydebugger.web;

import jakarta.servlet.http.HttpSession;
import mk.ukim.finki.wp.dailydebugger.models.CodePuzzle;
import mk.ukim.finki.wp.dailydebugger.models.UserHistory;
import mk.ukim.finki.wp.dailydebugger.services.GameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }


    @GetMapping
    public String getGamePage(Model model, HttpSession session) {
        CodePuzzle puzzle = gameService.getDailyPuzzle();
        String username   = (String) session.getAttribute("username");
        model.addAttribute("puzzle",     puzzle);
        model.addAttribute("username",   username != null ? username : "Анонимен");
        model.addAttribute("hasGuessed", false);
        model.addAttribute("isCorrect",  false);
        return "index";
    }

    @PostMapping("/guess")
    public String submitGuess(@RequestParam String guess,
                              @RequestParam Long puzzleId,
                              HttpSession session, Model model) {
        String username  = (String) session.getAttribute("username");
        String userParam = username != null ? username : "anonymous";
        boolean isCorrect = gameService.submitGuess(userParam, guess, puzzleId);
        model.addAttribute("puzzle",     gameService.getDailyPuzzle());
        model.addAttribute("isCorrect",  isCorrect);
        model.addAttribute("hasGuessed", true);
        model.addAttribute("username",   username != null ? username : "Анонимен");
        return "index";
    }


    @GetMapping("/leaderboard")
    public String getLeaderboard(Model model, HttpSession session) {
        String username = (String) session.getAttribute("username");
        model.addAttribute("leaderboard", gameService.getLeaderboard());
        model.addAttribute("username",    username != null ? username : "Анонимен");
        return "leaderboard";
    }


    @GetMapping("/history")
    public String getUserHistory(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) return "redirect:/game/login";
        List<UserHistory> history = gameService.getUserHistory(username);
        model.addAttribute("history",  history);
        model.addAttribute("username", username);
        return "history";
    }


    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session, Model model) {
        String error = gameService.login(username, password);
        if (error != null) {
            model.addAttribute("loginError", error);
            return "login";
        }
        session.setAttribute("username", username);
        return "redirect:/game";
    }


    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("registerError", "Лозинките не се совпаѓаат!");
            return "login";
        }
        if (username.isBlank() || username.length() < 3) {
            model.addAttribute("registerError", "Корисничкото ime мора да има барем 3 знаци!");
            return "login";
        }
        if (password.length() < 4) {
            model.addAttribute("registerError", "Лозинката мора да има барем 4 знаци!");
            return "login";
        }
        String error = gameService.register(username, password);
        if (error != null) {
            model.addAttribute("registerError", error);
            return "login";
        }
        model.addAttribute("registerSuccess", "Успешна регистрација! Сега можеш да се најавиш.");
        return "login";
    }


    @GetMapping("/logout")
    public String doLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/game";
    }
}
