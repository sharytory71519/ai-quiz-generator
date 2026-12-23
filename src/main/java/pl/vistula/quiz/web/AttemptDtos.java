package pl.vistula.quiz.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.vistula.quiz.model.Attempt;
import pl.vistula.quiz.model.Question;
import pl.vistula.quiz.model.Quiz;

import java.time.Instant;
import java.util.List;

public final class AttemptDtos {
    private AttemptDtos() { }

    public record PlayQuestion(Long id, String text, List<String> options) {
        static PlayQuestion from(Question q) {
            return new PlayQuestion(q.getId(), q.getText(), List.copyOf(q.getOptions()));
        }
    }

    public record PlayQuiz(Long id, String title, String topic, String description, List<PlayQuestion> questions) {
        static PlayQuiz from(Quiz q) {
            return new PlayQuiz(q.getId(), q.getTitle(), q.getTopic(), q.getDescription(),
                    q.getQuestions().stream().map(PlayQuestion::from).toList());
        }
    }

    public record AttemptRequest(@NotBlank @Size(max = 100) String studentName,
                                 @NotNull List<Integer> answers) { }

    public record QuestionResult(String text, Integer chosenIndex, int correctIndex, boolean correct) { }

    public record AttemptResponse(Long id, Long quizId, String studentName, int score, int total,
                                  int percent, Instant createdAt, List<QuestionResult> results) {
        static AttemptResponse from(Attempt a) {
            List<Question> qs = a.getQuiz().getQuestions();
            List<QuestionResult> results = new java.util.ArrayList<>();
            for (int i = 0; i < qs.size(); i++) {
                Integer chosen = i < a.getAnswers().size() ? a.getAnswers().get(i) : null;
                int correct = qs.get(i).getCorrectIndex();
                results.add(new QuestionResult(qs.get(i).getText(), chosen, correct, chosen != null && chosen == correct));
            }
            int percent = a.getTotal() == 0 ? 0 : Math.round(100f * a.getScore() / a.getTotal());
            return new AttemptResponse(a.getId(), a.getQuiz().getId(), a.getStudentName(), a.getScore(), a.getTotal(),
                    percent, a.getCreatedAt(), results);
        }
    }

    public record AttemptSummary(Long id, String studentName, int score, int total, Instant createdAt) {
        static AttemptSummary from(Attempt a) {
            return new AttemptSummary(a.getId(), a.getStudentName(), a.getScore(), a.getTotal(), a.getCreatedAt());
        }
    }
}
