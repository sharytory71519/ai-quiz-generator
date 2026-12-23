# AI Quiz Generator

Vistula University

A web application for creating, generating and taking multiple-choice quizzes. Teachers can write quizzes by hand or generate them from educational text - either with a rule-based generator that needs no AI, or with a local large language model through **Spring AI** and **Ollama**. Students take a quiz, get their score immediately and the results are stored in a database

Topic **Spring AI vs LangChain4j**: the AI generator uses the Spring AI `ChatClient` with structured output

## Authors and contributions

| Student | Student ID | GitHub | Contribution |
|---|---|---|---|
| Arsenii Kolesnyk | 71519 | [sharytory71519](https://github.com/sharytory71519) | Project setup, JPA data model and H2 database, quiz CRUD REST API, validation and error handling, quiz attempts and scoring, rule-based and Spring AI quiz generation, reviews of the frontend and documentation pull requests |
| Felicia Mabvura | 73299 | [Felicia-Mabvura](https://github.com/Felicia-Mabvura) | Web frontend (all pages and the visual design), automated tests, Maven Wrapper, README documentation, screenshots and the "How to use the app" guide, reviews of the backend pull requests, testing and issue reports (Most of her pull requests were done by me because of a github verification issue) |

## Demonstration

The application is demonstrated locally:

- **Application URL after starting:** http://localhost:8080
- **Screenshots:** see [Screenshots](#screenshots) below

## How to use the app

FELICIA: 
1. Start the app (see "Run the application" below) and open http://localhost:8080.
2. To write a quiz yourself, click **Create**, fill in the title and topic, type each question
   with its answers and select the correct one with the round button. Click **Save quiz**.
3. To make a quiz from your notes, click **Generate**, paste at least 4-5 sentences of text,
   choose how many questions you want and click **Generate**. Check the questions and save.
4. To take a quiz, click **Take** next to it in the list, enter your name, choose your answers
   and click **Submit**. You see your score and which answers were right or wrong.
5. To see everyone's scores, click **Results** next to the quiz.
6. Use **Edit** to change a quiz and **Delete** to remove it. Use the search box to find a quiz
   by title or topic.

## Features

- **Quiz management (CRUD):** create, list, search, edit and delete quizzes with 2–6 answer options per question.
- **Quiz generation from text (no AI):** paste a few sentences; each question hides a key word of one sentence, and other key words of the text become the wrong options.
- **AI quiz generation (optional):** the same form can ask a local LLM (Ollama, `llama3.2` by default) to write questions. Spring AI converts the model's JSON answer into Java objects; every generated question is validated before it is saved.
- **Taking quizzes:** students enter their name, answer the questions and immediately see their score with the correct and wrong answers highlighted. The quiz shown to students does not contain the correct answers.
- **Results:** every attempt is stored; the results page lists all attempts and the average score.
- **Validation and errors:** invalid input returns `400 Bad Request`, a missing quiz `404 Not Found`, an unavailable AI model `502 Bad Gateway` — all as JSON problem details.
- **Persistent storage:** H2 database in a file (`./data/quizdb`), so data survives restarts.

## Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Validation) |
| AI | Spring AI 2.1 (`spring-ai-starter-model-ollama`), Ollama with `llama3.2` — optional |
| Database | H2 (file mode), Hibernate/JPA |
| Frontend | HTML, CSS and plain JavaScript (single page, served by Spring Boot) |
| Tests | JUnit 5, Spring Boot Test, MockMvc |
| Build | Maven (Maven Wrapper included) |

## Architecture

```mermaid
flowchart LR
    B[Browser<br/>index.html + app.js] -- "REST / JSON" --> C[Controllers<br/>QuizController<br/>AttemptController<br/>GenerationController]
    C --> S[Services<br/>QuizService<br/>AttemptService<br/>GenerationService]
    S --> R[Spring Data JPA<br/>repositories]
    R --> DB[(H2 database<br/>./data/quizdb)]
    S --> T[TextQuizGenerator<br/>rule-based, no AI]
    S -. "only if APP_AI_ENABLED=true" .-> A[AiQuizGenerator<br/>Spring AI ChatClient]
    A -. HTTP .-> O[Ollama<br/>llama3.2]
```

- **Controllers** (`pl.vistula.quiz.web`) expose the REST API and convert entities to response records (DTOs)
- **Services** (`pl.vistula.quiz.service`) contain the business logic: saving quizzes, scoring attempts, choosing a generator and validating generated questions
- **Generators** (`pl.vistula.quiz.ai`) implement one `QuizGenerator` interface. `AiQuizGenerator` is created only when AI is enabled, so the application runs on any computer with Java, with or without Ollama
- **Frontend** (`src/main/resources/static`) is a single page that talks only to the REST API

### Data model

```mermaid
erDiagram
    QUIZ ||--o{ QUESTION : contains
    QUESTION ||--|{ QUESTION_OPTION : has
    QUIZ ||--o{ ATTEMPT : "is taken in"
    ATTEMPT ||--o{ ATTEMPT_ANSWER : records
    QUIZ { bigint id PK
           varchar title
           varchar topic
           varchar description
           varchar source "MANUAL, TEXT or AI"
           timestamp created_at }
    QUESTION { bigint id PK
               bigint quiz_id FK
               varchar text
               int correct_index
               int position }
    QUESTION_OPTION { bigint question_id FK
                      int option_index
                      varchar option_text }
    ATTEMPT { bigint id PK
              bigint quiz_id FK
              varchar student_name
              int score
              int total
              timestamp created_at }
    ATTEMPT_ANSWER { bigint attempt_id FK
                     int question_index
                     int chosen_index }
```

## Setup and running

### Prerequisites

- **Java 21** (JDK) — check with `java -version`
- Nothing else: Maven is downloaded automatically by the Maven Wrapper, and the H2 database is embedded.
- *Optional, for AI generation:* [Ollama](https://ollama.com) with the `llama3.2` model.

### Run the application

```bash
git clone https://github.com/sharytory71519/ai-quiz-generator.git
cd ai-quiz-generator

# macOS / Linux
./mvnw spring-boot:run

# Windows (Command Prompt or PowerShell)
mvnw.cmd spring-boot:run
```

Open **http://localhost:8080**. On first start the app creates a sample quiz ("HTTP status codes").

### Run with AI generation (optional)

```bash
ollama pull llama3.2        # once, downloads the model (~2 GB)
ollama serve                # if Ollama is not already running

# macOS / Linux
APP_AI_ENABLED=true ./mvnw spring-boot:run

# Windows PowerShell
$env:APP_AI_ENABLED="true"; .\mvnw.cmd spring-boot:run
```

On the **Generate** page the **With AI** tab becomes active. Other settings (environment variables): `OLLAMA_BASE_URL` (default `http://localhost:11434`) and `OLLAMA_MODEL` (default `llama3.2`).

### Run the tests

```bash
./mvnw test          # Windows: mvnw.cmd test
```

6 tests: CRUD, validation, attempts/scoring and generation (API tests with MockMvc on an in-memory database), plus unit tests of the text generator.

### Database

Data is stored in `./data/quizdb.mv.db`. To start from scratch, stop the app and delete the `data` folder.
The H2 console is available at http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/quizdb`, user `sa`, empty password).

## REST API

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/quizzes?search=` | List quizzes (optional search by title or topic) | 200 |
| GET | `/quizzes/{id}` | Quiz with questions and correct answers | 200 |
| POST | `/quizzes` | Create a quiz | 201 |
| PUT | `/quizzes/{id}` | Update a quiz (replaces its questions) | 200 |
| DELETE | `/quizzes/{id}` | Delete a quiz and its results | 204 |
| GET | `/quizzes/{id}/play` | Quiz for students, without correct answers | 200 |
| POST | `/quizzes/{id}/attempts` | Submit answers and get the score | 201 |
| GET | `/quizzes/{id}/attempts` | List results of a quiz | 200 |
| POST | `/quizzes/generate` | Generate and save a quiz (text or AI) | 201 |
| GET | `/generator/status` | Whether AI generation is enabled | 200 |

### Examples

Create a quiz:

```bash
curl -X POST http://localhost:8080/api/quizzes \
  -H "Content-Type: application/json" \
  -d '{"title":"Java basics","topic":"Java","questions":[
        {"text":"Which keyword creates an object?","options":["new","make","class"],"correctIndex":0}]}'
```

```json
{"id":2,"title":"Java basics","topic":"Java","description":null,"source":"MANUAL",
 "createdAt":"2026-12-23T08:24:17Z",
 "questions":[{"id":4,"text":"Which keyword creates an object?","options":["new","make","class"],"correctIndex":0}]}
```

Submit an attempt (`null` = question skipped):

```bash
curl -X POST http://localhost:8080/api/quizzes/1/attempts \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Anna","answers":[1,0,null]}'
```

```json
{"id":1,"quizId":1,"studentName":"Anna","score":2,"total":3,"percent":67,"createdAt":"2026-12-23T08:25:41Z",
 "results":[{"text":"What does status code 404 mean?","chosenIndex":1,"correctIndex":1,"correct":true}, "..."]}
```

Generate a quiz from text without AI:

```bash
curl -X POST http://localhost:8080/api/quizzes/generate \
  -H "Content-Type: application/json" \
  -d '{"topic":"Java ecosystem","count":3,"useAi":false,
       "sourceText":"Java is a programming language created at Sun Microsystems in 1995. The Java Virtual Machine executes compiled bytecode on many platforms. Spring Boot simplifies building production applications with auto-configuration. Hibernate maps Java objects to relational database tables. Maven manages project dependencies and the build lifecycle."}'
```

Error example (validation):

```json
{"title":"Bad Request","status":400,
 "detail":"questions: size must be between 1 and 30; title: must not be blank"}
```

## Screenshots

| | |
|---|---|
| **Quiz list** ![Quiz list](docs/screenshots/01-quiz-list.png) | **Create a quiz** ![New quiz](docs/screenshots/02-new-quiz.png) |
| **Generate from text** ![Generate](docs/screenshots/03-generate.png) | **Edit the generated quiz** ![Edit generated quiz](docs/screenshots/04-edit-generated.png) |
| **Take a quiz** ![Take quiz](docs/screenshots/05-take-quiz.png) | **Result** ![Result](docs/screenshots/06-result.png) |
| **All results** ![Results](docs/screenshots/07-results.png) | |

## Project structure

```text
src/main/java/pl/vistula/quiz
├── QuizApplication.java       # Spring Boot entry point
├── model/                     # JPA entities: Quiz, Question, Attempt
├── repo/                      # Spring Data JPA repositories
├── service/                   # QuizService, AttemptService, GenerationService, DataSeeder
├── ai/                        # QuizGenerator, TextQuizGenerator, AiQuizGenerator (Spring AI)
└── web/                       # REST controllers, DTO records, ApiExceptionHandler
src/main/resources
├── application.properties     # database, AI and server settings
└── static/                    # index.html, app.css, app.js, bg.jpg (frontend)
src/test/java/pl/vistula/quiz  # API and unit tests
docs/screenshots/              # screenshots used in this README
```
## Possible improvements

- Teacher and student accounts with login, so only teachers can edit quizzes
- PostgreSQL instead of H2 and public deployment, so the class can use one shared instance
- Quiz access codes that a teacher shares with a class
- Time limit per quiz and shuffled question order
- Difficulty level and question count settings for AI generation
- Statistics per question (which questions most students get wrong)

## Troubleshooting

| Problem | Solution |
|---|---|
| `JAVA_HOME environment variable is not defined correctly` | Install Java 21 (e.g. Temurin) with "Set JAVA_HOME" enabled, then open a new terminal. |
| `Port 8080 was already in use` | Another copy of the app is running: stop it with Ctrl+C or close that terminal. |
| The "With AI" option is greyed out | AI mode is off. Start Ollama and run the app with `APP_AI_ENABLED=true` (see above). |
| Generating with AI returns an error | Ollama is not running or the model is missing: run `ollama pull llama3.2` and `ollama serve`. |
| "The text is too short" when generating | Paste at least 4–5 full sentences with different key words. |
| I want to start with an empty database | Stop the app and delete the `data` folder. |

## Known limitations

- No user accounts: anyone who can open the app can create, edit and delete quizzes.
- The H2 database is a local file (`./data/quizdb`), so each computer has its own data.
- The text generator creates "fill in the missing word" questions only; it does not understand
  the meaning of the text. Better questions need the optional AI mode.
- AI mode needs Ollama running locally with a downloaded model (~2 GB).
- Students can see their score but there is no time limit and a quiz can be retaken freely.

## Development workflow

Each feature was developed on its own branch and merged into `main` through a Pull Request, reviewed by the other team member:

1. `feature/quiz-crud` — data model, H2 database, quiz CRUD API (Arsenii)
2. `feature/quiz-attempts` — taking quizzes, scoring and results (Arsenii)
3. `feature/quiz-generation` — text-based and Spring AI quiz generation (Arsenii)
4. `feature/web-frontend` — web user interface (Felicia)
5. `docs/tests-and-readme` — automated tests, screenshots and documentation (Felicia)

## References

- Spring Boot — https://spring.io/projects/spring-boot
- Spring AI Reference Documentation — https://docs.spring.io/spring-ai/reference/
- Ollama — https://ollama.com
- H2 Database — https://www.h2database.com

Thank you!
