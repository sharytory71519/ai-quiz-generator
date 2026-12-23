package pl.vistula.quiz.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.vistula.quiz.service.GenerationService;
import pl.vistula.quiz.web.QuizDtos.QuizResponse;

@RestController
@RequestMapping("/api")
public class GenerationController {
    public record GenerateRequest(@Size(max = 200) String topic,
                                  @Size(max = 20000) String sourceText,
                                  @Min(1) @Max(10) int count,
                                  boolean useAi) { }

    public record GeneratorStatus(boolean aiEnabled, String model) { }

    private final GenerationService generation;

    public GenerationController(GenerationService generation) {
        this.generation = generation;
    }

    @GetMapping("/generator/status")
    public GeneratorStatus status() {
        return new GeneratorStatus(generation.aiEnabled(), generation.model());
    }

    @PostMapping("/quizzes/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponse generate(@Valid @RequestBody GenerateRequest request) {
        return QuizResponse.from(generation.generate(request.topic(), request.sourceText(), request.count(), request.useAi()));
    }
}
