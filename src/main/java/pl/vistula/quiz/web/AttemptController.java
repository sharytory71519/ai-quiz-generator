package pl.vistula.quiz.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.vistula.quiz.service.AttemptService;
import pl.vistula.quiz.service.QuizService;
import pl.vistula.quiz.web.AttemptDtos.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes/{quizId}")
public class AttemptController {
    private final QuizService quizzes;
    private final AttemptService attempts;

    public AttemptController(QuizService quizzes, AttemptService attempts) {
        this.quizzes = quizzes;
        this.attempts = attempts;
    }

    @GetMapping("/play")
    public PlayQuiz play(@PathVariable Long quizId) {
        return PlayQuiz.from(quizzes.get(quizId));
    }

    @PostMapping("/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptResponse submit(@PathVariable Long quizId, @Valid @RequestBody AttemptRequest request) {
        return AttemptResponse.from(attempts.submit(quizId, request.studentName(), request.answers()));
    }

    @GetMapping("/attempts")
    public List<AttemptSummary> list(@PathVariable Long quizId) {
        return attempts.forQuiz(quizId).stream().map(AttemptSummary::from).toList();
    }
}
