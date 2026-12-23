package pl.vistula.quiz.ai;

public interface QuizGenerator {
    GeneratedQuiz generate(String topic, String sourceText, int count);
}
