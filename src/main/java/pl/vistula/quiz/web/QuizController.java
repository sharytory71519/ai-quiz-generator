package pl.vistula.quiz.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.vistula.quiz.service.QuizService;
import pl.vistula.quiz.web.QuizDtos.QuizRequest;
import pl.vistula.quiz.web.QuizDtos.QuizResponse;
import pl.vistula.quiz.web.QuizDtos.QuizSummary;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    private final QuizService service;

    public QuizController(QuizService service) {
        this.service = service;
    }

    @GetMapping
    public List<QuizSummary> list(@RequestParam(required = false) String search) {
        return service.list(search).stream().map(QuizSummary::from).toList();
    }

    @GetMapping("/{id}")
    public QuizResponse get(@PathVariable Long id) {
        return QuizResponse.from(service.get(id));
    }

    @PostMapping
    public ResponseEntity<QuizResponse> create(@Valid @RequestBody QuizRequest request) {
        QuizResponse body = QuizResponse.from(service.create(request, "MANUAL"));
        return ResponseEntity.created(URI.create("/api/quizzes/" + body.id())).body(body);
    }

    @PutMapping("/{id}")
    public QuizResponse update(@PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        return QuizResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
