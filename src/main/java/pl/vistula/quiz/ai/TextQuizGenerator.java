package pl.vistula.quiz.ai;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class TextQuizGenerator implements QuizGenerator {
    private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.!?])\\s+");
    private static final Pattern WORD = Pattern.compile("[\\p{L}][\\p{L}\\p{N}-]{4,}");
    private static final Set<String> STOP_WORDS = Set.of(
            "about", "after", "again", "against", "because", "before", "being", "below", "between", "could",
            "doing", "during", "every", "further", "having", "their", "there", "these", "those", "through",
            "under", "until", "where", "which", "while", "would", "other", "should", "another", "without",
            "within", "always", "often", "usually", "called", "using", "first", "second", "third");

    private final Random random;

    public TextQuizGenerator() { this(new Random()); }

    TextQuizGenerator(Random random) { this.random = random; }

    @Override
    public GeneratedQuiz generate(String topic, String sourceText, int count) {
        if (sourceText == null || sourceText.isBlank()) {
            throw new IllegalArgumentException("Paste a source text (at least a few sentences) to generate a quiz without AI");
        }
        List<String> sentences = Arrays.stream(SENTENCE_END.split(sourceText.replaceAll("\\s+", " ").trim()))
                .map(String::trim).filter(s -> s.split(" ").length >= 5).toList();

        Map<String, String> keyWordOf = new LinkedHashMap<>();
        for (String s : sentences) {
            keyWord(s).ifPresent(w -> keyWordOf.put(s, w));
        }
        Set<String> allKeys = new LinkedHashSet<>(keyWordOf.values());
        if (keyWordOf.size() < 1 || allKeys.size() < 4) {
            throw new IllegalArgumentException("The text is too short: use at least 4 longer sentences with different key words");
        }

        List<Map.Entry<String, String>> entries = new ArrayList<>(keyWordOf.entrySet());
        Collections.shuffle(entries, random);
        List<GeneratedQuiz.GeneratedQuestion> questions = new ArrayList<>();
        Set<String> usedAnswers = new HashSet<>();
        for (Map.Entry<String, String> e : entries) {
            if (questions.size() == count) break;
            String answer = e.getValue();
            if (!usedAnswers.add(answer.toLowerCase(Locale.ROOT))) continue;
            List<String> distractors = new ArrayList<>(allKeys);
            distractors.removeIf(w -> w.equalsIgnoreCase(answer));
            Collections.shuffle(distractors, random);
            List<String> options = new ArrayList<>(distractors.subList(0, 3));
            int correct = random.nextInt(4);
            options.add(correct, answer);
            String blanked = e.getKey().replaceFirst("\\b" + Pattern.quote(answer) + "\\b", "_____");
            questions.add(new GeneratedQuiz.GeneratedQuestion("Fill in the missing word: " + blanked, options, correct));
        }
        String title = (topic == null || topic.isBlank()) ? "Quiz from text" : topic.trim();
        return new GeneratedQuiz(title, questions);
    }

    private static Optional<String> keyWord(String sentence) {
        return WORD.matcher(sentence).results().map(m -> m.group())
                .filter(w -> !STOP_WORDS.contains(w.toLowerCase(Locale.ROOT)))
                .max(Comparator.comparingInt(String::length));
    }
}
