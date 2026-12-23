package pl.vistula.quiz.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.vistula.quiz.ai.*;
import pl.vistula.quiz.model.Quiz;
import pl.vistula.quiz.web.QuizDtos.QuestionRequest;
import pl.vistula.quiz.web.QuizDtos.QuizRequest;

import java.util.List;
import java.util.Optional;

@Service
public class GenerationService {
    private final Optional<AiQuizGenerator> ai;
    private final TextQuizGenerator text;
    private final QuizService quizzes;
    private final String model;

    public GenerationService(Optional<AiQuizGenerator> ai, TextQuizGenerator text, QuizService quizzes,
                             @Value("${spring.ai.ollama.chat.model:}") String model) {
        this.ai = ai;
        this.text = text;
        this.quizzes = quizzes;
        this.model = model;
    }

    public boolean aiEnabled() { return ai.isPresent(); }

    public String model() { return ai.isPresent() ? model : null; }

    public Quiz generate(String topic, String sourceText, int count, boolean useAi) {
        GeneratedQuiz generated;
        String source;
        if (useAi) {
            AiQuizGenerator gen = ai.orElseThrow(() -> new IllegalArgumentException(
                    "AI generation is turned off on this server (app.ai.enabled=false). Use 'From text' instead."));
            try {
                generated = gen.generate(topic, sourceText, count);
            } catch (RuntimeException e) {
                throw new GenerationException("The AI model is not available or returned invalid output: " + e.getMessage(), e);
            }
            source = "AI";
        } else {
            generated = text.generate(topic, sourceText, count);
            source = "TEXT";
        }
        return quizzes.create(validate(generated, topic), source);
    }

    private static QuizRequest validate(GeneratedQuiz g, String topic) {
        if (g == null || g.questions() == null || g.questions().isEmpty()) {
            throw new GenerationException("The generator returned no questions", null);
        }
        List<QuestionRequest> questions = g.questions().stream()
                .filter(q -> q != null && q.text() != null && !q.text().isBlank() && q.options() != null
                        && q.options().size() >= 2 && q.options().size() <= 6
                        && q.options().stream().allMatch(o -> o != null && !o.isBlank())
                        && q.correctIndex() >= 0 && q.correctIndex() < q.options().size())
                .map(q -> new QuestionRequest(q.text(), q.options(), q.correctIndex()))
                .toList();
        if (questions.isEmpty()) {
            throw new GenerationException("None of the generated questions passed validation", null);
        }
        String title = g.title() == null || g.title().isBlank() ? (topic == null ? "Generated quiz" : topic) : g.title();
        return new QuizRequest(title.length() > 200 ? title.substring(0, 200) : title, topic, null, questions);
    }
}
