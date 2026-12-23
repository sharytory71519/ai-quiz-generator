package pl.vistula.quiz.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import pl.vistula.quiz.model.Attempt;
import pl.vistula.quiz.model.Quiz;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByQuizIdOrderByCreatedAtDesc(Long quizId);

    @Modifying
    @Query("delete from Attempt a where a.quiz = :quiz")
    void deleteByQuiz(Quiz quiz);
}
