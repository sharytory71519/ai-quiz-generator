package pl.vistula.quiz.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.quiz.model.Question;
import pl.vistula.quiz.model.Quiz;
import pl.vistula.quiz.repo.AttemptRepository;
import pl.vistula.quiz.repo.QuizRepository;
import pl.vistula.quiz.web.QuizDtos.QuestionRequest;
import pl.vistula.quiz.web.QuizDtos.QuizRequest;

import java.util.List;

@Service
@Transactional
public class QuizService {
    private final QuizRepository quizzes;
    private final AttemptRepository attempts;

    public QuizService(QuizRepository quizzes, AttemptRepository attempts) {
        this.quizzes = quizzes;
        this.attempts = attempts;
    }

    @Transactional(readOnly = true)
    public List<Quiz> list(String search) {
        if (search == null || search.isBlank()) {
            return quizzes.findAllByOrderByCreatedAtDesc();
        }
        String s = search.trim();
        return quizzes.findByTitleContainingIgnoreCaseOrTopicContainingIgnoreCaseOrderByCreatedAtDesc(s, s);
    }

    @Transactional(readOnly = true)
    public Quiz get(Long id) {
        Quiz quiz = quizzes.findById(id).orElseThrow(() -> new NotFoundException("Quiz " + id + " not found"));
        quiz.getQuestions().forEach(q -> q.getOptions().size());
        return quiz;
    }

    public Quiz create(QuizRequest req, String source) {
        Quiz quiz = new Quiz();
        quiz.setSource(source);
        apply(quiz, req);
        return quizzes.save(quiz);
    }

    public Quiz update(Long id, QuizRequest req) {
        Quiz quiz = get(id);
        if (!attempts.findByQuizIdOrderByCreatedAtDesc(id).isEmpty()) {
            attempts.deleteByQuiz(quiz);
        }
        apply(quiz, req);
        return quiz;
    }

    public void delete(Long id) {
        Quiz quiz = get(id);
        attempts.deleteByQuiz(quiz);
        quizzes.delete(quiz);
    }

    private void apply(Quiz quiz, QuizRequest req) {
        quiz.setTitle(req.title().trim());
        quiz.setTopic(req.topic() == null ? null : req.topic().trim());
        quiz.setDescription(req.description());
        quiz.replaceQuestions(req.questions().stream().map(QuizService::toQuestion).toList());
    }

    private static Question toQuestion(QuestionRequest q) {
        if (q.correctIndex() >= q.options().size()) {
            throw new IllegalArgumentException("correctIndex " + q.correctIndex()
                    + " is outside the options of question \"" + q.text() + "\"");
        }
        return new Question(q.text().trim(), q.options().stream().map(String::trim).toList(), q.correctIndex());
    }
}
