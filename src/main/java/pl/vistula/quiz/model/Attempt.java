package pl.vistula.quiz.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Attempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    @Column(nullable = false, length = 100)
    private String studentName;

    @ElementCollection
    @CollectionTable(name = "attempt_answer", joinColumns = @JoinColumn(name = "attempt_id"))
    @OrderColumn(name = "question_index")
    @Column(name = "chosen_index")
    private List<Integer> answers = new ArrayList<>();

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int total;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Attempt() { }

    public Attempt(Quiz quiz, String studentName, List<Integer> answers, int score, int total) {
        this.quiz = quiz;
        this.studentName = studentName;
        this.answers = new ArrayList<>(answers);
        this.score = score;
        this.total = total;
    }

    public Long getId() { return id; }
    public Quiz getQuiz() { return quiz; }
    public String getStudentName() { return studentName; }
    public List<Integer> getAnswers() { return answers; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
}
