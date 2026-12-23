package pl.vistula.quiz.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.vistula.quiz.repo.QuizRepository;
import pl.vistula.quiz.web.QuizDtos.QuestionRequest;
import pl.vistula.quiz.web.QuizDtos.QuizRequest;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private final QuizRepository repository;
    private final QuizService service;

    public DataSeeder(QuizRepository repository, QuizService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        service.create(new QuizRequest("HTTP status codes", "Web development",
                "Sample quiz created on first start.",
                List.of(
                        new QuestionRequest("What does status code 404 mean?",
                                List.of("OK", "Not Found", "Internal Server Error", "Created"), 1),
                        new QuestionRequest("Which status code is returned after a resource is created?",
                                List.of("201 Created", "200 OK", "204 No Content", "302 Found"), 0),
                        new QuestionRequest("Which code means the server failed unexpectedly?",
                                List.of("400 Bad Request", "401 Unauthorized", "500 Internal Server Error", "301 Moved Permanently"), 2))),
                "MANUAL");
    }
}
