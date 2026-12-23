package pl.vistula.quiz.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import pl.vistula.quiz.model.Question;
import pl.vistula.quiz.model.Quiz;

import java.time.Instant;
import java.util.List;

public final class QuizDtos {
    private QuizDtos() { }

    public record QuestionRequest(
            @NotBlank @Size(max = 1000) String text,
            @NotNull @Size(min = 2, max = 6) List<@NotBlank @Size(max = 500) String> options,
            @Min(0) int correctIndex) { }

    public record QuizRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 200) String topic,
            @Size(max = 1000) String description,
            @NotNull @Size(min = 1, max = 30) List<@Valid QuestionRequest> questions) { }

    public record QuestionResponse(Long id, String text, List<String> options, int correctIndex) {
        static QuestionResponse from(Question q) {
            return new QuestionResponse(q.getId(), q.getText(), List.copyOf(q.getOptions()), q.getCorrectIndex());
        }
    }

    public record QuizSummary(Long id, String title, String topic, String source, int questionCount, Instant createdAt) {
        static QuizSummary from(Quiz q) {
            return new QuizSummary(q.getId(), q.getTitle(), q.getTopic(), q.getSource(), q.getQuestions().size(), q.getCreatedAt());
        }
    }

    public record QuizResponse(Long id, String title, String topic, String description, String source,
                               Instant createdAt, List<QuestionResponse> questions) {
        static QuizResponse from(Quiz q) {
            return new QuizResponse(q.getId(), q.getTitle(), q.getTopic(), q.getDescription(), q.getSource(),
                    q.getCreatedAt(), q.getQuestions().stream().map(QuestionResponse::from).toList());
        }
    }
}
