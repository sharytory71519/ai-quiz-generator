package pl.vistula.quiz;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class QuizApiTest {
    private static final String QUIZ = """
            {"title":"Java basics","topic":"Java","questions":[
              {"text":"Which keyword creates an object?","options":["new","make","class"],"correctIndex":0},
              {"text":"Which type stores true/false?","options":["int","boolean"],"correctIndex":1}]}""";

    @Autowired
    MockMvc mvc;

    private long createQuiz() throws Exception {
        String body = mvc.perform(post("/api/quizzes").contentType(MediaType.APPLICATION_JSON).content(QUIZ))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/quizzes/")))
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll("^\\{\"id\":(\\d+).*$", "$1").replaceAll("(?s)\\D.*", ""));
    }

    @Test
    void createReadUpdateDeleteQuiz() throws Exception {
        long id = createQuiz();

        mvc.perform(get("/api/quizzes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java basics"))
                .andExpect(jsonPath("$.questions", hasSize(2)))
                .andExpect(jsonPath("$.questions[1].options[1]").value("boolean"));

        mvc.perform(put("/api/quizzes/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(QUIZ.replace("Java basics", "Java basics v2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java basics v2"));

        mvc.perform(get("/api/quizzes").param("search", "v2"))
                .andExpect(jsonPath("$[*].title", hasItem("Java basics v2")));

        mvc.perform(delete("/api/quizzes/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/quizzes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidQuiz() throws Exception {
        mvc.perform(post("/api/quizzes").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\",\"questions\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("title")));

        mvc.perform(post("/api/quizzes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"questions\":[{\"text\":\"q\",\"options\":[\"a\",\"b\"],\"correctIndex\":7}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("correctIndex")));
    }

    @Test
    void scoresAnAttemptAndHidesAnswersWhenPlaying() throws Exception {
        long id = createQuiz();

        mvc.perform(get("/api/quizzes/" + id + "/play"))
                .andExpect(jsonPath("$.questions[0].correctIndex").doesNotExist());

        mvc.perform(post("/api/quizzes/" + id + "/attempts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Anna\",\"answers\":[0,0]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(1))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.percent").value(50));

        mvc.perform(get("/api/quizzes/" + id + "/attempts"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentName").value("Anna"));

        mvc.perform(post("/api/quizzes/" + id + "/attempts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Bob\",\"answers\":[0]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void generatesQuizFromTextWithoutAi() throws Exception {
        String text = "Java is a programming language created at Sun Microsystems in 1995. "
                + "The Java Virtual Machine executes compiled bytecode on many platforms. "
                + "Spring Boot simplifies building production applications with auto-configuration. "
                + "Hibernate maps Java objects to relational database tables. "
                + "Maven manages project dependencies and the build lifecycle.";
        mvc.perform(post("/api/quizzes/generate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\"Java\",\"sourceText\":\"" + text + "\",\"count\":3,\"useAi\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("TEXT"))
                .andExpect(jsonPath("$.questions", hasSize(3)))
                .andExpect(jsonPath("$.questions[0].options", hasSize(4)));

        mvc.perform(post("/api/quizzes/generate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\"Java\",\"count\":3,\"useAi\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("AI generation is turned off")));
    }
}
