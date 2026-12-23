package pl.vistula.quiz.ai;

import java.util.List;

public record GeneratedQuiz(String title, List<GeneratedQuestion> questions) {
    public record GeneratedQuestion(String text, List<String> options, int correctIndex) { }
}
