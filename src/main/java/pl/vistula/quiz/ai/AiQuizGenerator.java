package pl.vistula.quiz.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.enabled", havingValue = "true")
public class AiQuizGenerator implements QuizGenerator {
    private final ChatClient chat;

    public AiQuizGenerator(ChatClient.Builder builder) {
        this.chat = builder
                .defaultSystem("""
                        You are a careful teacher who writes multiple-choice quiz questions.
                        Every question has exactly 4 options and exactly one correct option.
                        correctIndex is the 0-based index of the correct option.
                        Write in the language of the source text, or in English if there is none.""")
                .build();
    }

    @Override
    public GeneratedQuiz generate(String topic, String sourceText, int count) {
        String source = (sourceText == null || sourceText.isBlank()) ? "(no source text - use general knowledge)" : sourceText;
        return chat.prompt()
                .user(u -> u.text("""
                                Create {count} multiple-choice questions about the topic "{topic}".
                                Base the questions on this source text:
                                ---
                                {source}
                                ---""")
                        .param("count", count)
                        .param("topic", topic == null || topic.isBlank() ? "the source text" : topic)
                        .param("source", source))
                .call()
                .entity(GeneratedQuiz.class);
    }
}
