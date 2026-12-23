package pl.vistula.quiz.ai;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class TextQuizGeneratorTest {
    private final TextQuizGenerator generator = new TextQuizGenerator(new Random(42));

    private static final String TEXT = "Photosynthesis converts sunlight into chemical energy in plants. "
            + "Chlorophyll absorbs light mostly in the blue and red wavelengths. "
            + "Oxygen is released as a byproduct of splitting water molecules. "
            + "Glucose produced by plants is used for growth and respiration. "
            + "Stomata are small openings that control gas exchange in leaves.";

    @Test
    void createsValidQuestionsWithTheAnswerRemovedFromTheSentence() {
        GeneratedQuiz quiz = generator.generate("Biology", TEXT, 4);
        assertEquals("Biology", quiz.title());
        assertEquals(4, quiz.questions().size());
        for (GeneratedQuiz.GeneratedQuestion q : quiz.questions()) {
            assertEquals(4, q.options().size());
            assertTrue(q.text().contains("_____"));
            String answer = q.options().get(q.correctIndex());
            assertFalse(q.text().contains(" " + answer + " "), "answer must be hidden: " + q.text());
            assertEquals(4, q.options().stream().map(String::toLowerCase).distinct().count(), "options must differ");
        }
    }

    @Test
    void rejectsMissingOrTooShortText() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate("x", "", 3));
        assertThrows(IllegalArgumentException.class, () -> generator.generate("x", "One short sentence only.", 3));
    }
}
