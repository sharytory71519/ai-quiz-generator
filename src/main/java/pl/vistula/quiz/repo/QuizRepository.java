package pl.vistula.quiz.repo;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.vistula.quiz.model.Quiz;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @EntityGraph(attributePaths = "questions")
    List<Quiz> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "questions")
    List<Quiz> findByTitleContainingIgnoreCaseOrTopicContainingIgnoreCaseOrderByCreatedAtDesc(String title, String topic);
}
