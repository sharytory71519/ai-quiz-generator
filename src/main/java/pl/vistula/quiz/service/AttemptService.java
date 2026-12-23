package pl.vistula.quiz.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.vistula.quiz.model.Attempt;
import pl.vistula.quiz.model.Question;
import pl.vistula.quiz.model.Quiz;
import pl.vistula.quiz.repo.AttemptRepository;

import java.util.List;

@Service
@Transactional
public class AttemptService {
    private final QuizService quizzes;
    private final AttemptRepository attempts;

    public AttemptService(QuizService quizzes, AttemptRepository attempts) {
        this.quizzes = quizzes;
        this.attempts = attempts;
    }

    public Attempt submit(Long quizId, String studentName, List<Integer> answers) {
        Quiz quiz = quizzes.get(quizId);
        List<Question> questions = quiz.getQuestions();
        if (answers.size() != questions.size()) {
            throw new IllegalArgumentException("Expected " + questions.size() + " answers but got " + answers.size());
        }
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            Integer chosen = answers.get(i);
            if (chosen != null && (chosen < 0 || chosen >= questions.get(i).getOptions().size())) {
                throw new IllegalArgumentException("Answer " + chosen + " for question " + (i + 1) + " is not a valid option");
            }
            if (chosen != null && chosen == questions.get(i).getCorrectIndex()) score++;
        }
        return attempts.save(new Attempt(quiz, studentName.trim(), answers, score, questions.size()));
    }

    @Transactional(readOnly = true)
    public List<Attempt> forQuiz(Long quizId) {
        quizzes.get(quizId);
        return attempts.findByQuizIdOrderByCreatedAtDesc(quizId);
    }
}
