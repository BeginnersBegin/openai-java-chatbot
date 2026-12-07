# Software Development Chatbot (Java + Spring Boot + OpenAI)

A simple chat web page that answers software development questions such as
*"What is Agile methodology?"* or *"What is the difference between a stack and a queue?"*.
A Spring Boot server passes each question to OpenAI (`gpt-4o-mini`) and sends the answer back.

```
Browser (static/index.html + main.js)
   │  POST /getChatbotResponse  {"userMessage": "..."}
   ▼
Spring Boot (ChatbotController) ──► OpenAIService (RestTemplate) ──► OpenAI Chat Completions API
```

| File | Purpose |
|---|---|
| `src/main/java/com/chatbot/ChatbotApplication.java` | Spring Boot entry point |
| `src/main/java/com/chatbot/controller/ChatbotController.java` | `POST /getChatbotResponse` |
| `src/main/java/com/chatbot/service/OpenAIService.java` | Calls the OpenAI API, with error handling and timeouts |
| `src/main/resources/application.properties` | Port and OpenAI settings |
| `src/main/resources/static/` | Chat interface (`index.html`, `style.css`, `main.js`) |
| `pom.xml` | Maven build (Spring Boot 3.2, Java 17) |

## Run in the IBM Skills Network Cloud IDE

Upload `openai-java-chatbot.zip` to `/home/project` (right-click in the Explorer →
**Upload Files…**), then:

```bash
cd /home/project
unzip openai-java-chatbot.zip && cd openai-java-chatbot
mvn clean install
mvn spring-boot:run
```
Wait for `Started ChatbotApplication`, then open
**Skills Network Toolbox → Launch Application → port 3000**.
The lab provides `OPENAI_API_KEY` for its free OpenAI access.

If you see `Port 3000 was already in use`, an old server is still running.
Stop it with `fuser -k 3000/tcp`, then start again.

## Run on your own PC

Requires **Java 17+** and **Maven 3.6+**, plus your own OpenAI API key.

```bash
export OPENAI_API_KEY="sk-..."        # PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn clean install
mvn spring-boot:run
```
Open http://localhost:3000

Or run the packaged jar: `java -jar target/chatbot-app-1.0.0.jar`

Optional settings (environment variables, read in `application.properties`):

| Variable | Default | Meaning |
|---|---|---|
| `OPENAI_MODEL` | `gpt-4o-mini` | Model to use (pick a non-deprecated one) |
| `OPENAI_MAX_TOKENS` | `500` | Maximum answer length |
| `OPENAI_BASE_URL` | `https://api.openai.com/v1` | Any OpenAI-compatible endpoint |
| `PORT` | `3000` | Server port |

Never commit your API key. `.env` is in `.gitignore`.

## Testing

Type these into **Ask me anything…** one at a time and press **Enter** or **Send**:

1. *What is Agile methodology?* Expect an iterative approach, sprints, feedback,
   and frameworks such as Scrum and Kanban.
2. *What is the difference between a stack and a queue?* Expect stack = LIFO
   (push/pop) and queue = FIFO (enqueue/dequeue).

Wording changes from run to run, but the core points should match.

You can also test the API directly from a second terminal:
```bash
curl -X POST -H "Content-Type: application/json" \
     -d '{"userMessage": "What is Agile methodology?"}' \
     http://127.0.0.1:3000/getChatbotResponse
```

Expected behaviour for problem cases:

| Situation | Chat shows |
|---|---|
| Empty message or invalid JSON | *"Please type a question first."* (HTTP 400) |
| Invalid API key (401) | *"Sorry, the AI service returned an error: Incorrect API key provided…"* |
| OpenAI server error (5xx) | *"Sorry, the AI service returned an error: …"* with OpenAI's message |
| API unreachable or timed out | *"Sorry, I couldn't reach the AI service. Please try again."* |

## Changes from the lab's starter code

- **Starts without a key:** `openai.api.key=${OPENAI_API_KEY:}` has an empty default. The
  original `${OPENAI_API_KEY}` stopped the app at startup with *"Could not resolve
  placeholder"* if the variable was missing. Now it starts, and the chat shows the API's error.
- **Timeouts:** 10 s to connect and 60 s to read. `SimpleClientHttpRequestFactory` waits
  forever by default.
- **Clearer errors:** 4xx *and* 5xx responses now show OpenAI's own error message.
  Before, 5xx fell through to *"Sorry, I couldn't understand that."* and 401 only showed
  `401 UNAUTHORIZED`. Network failures get their own message.
- **Input checks:** a blank or missing message, or malformed JSON, returns a chat-style
  `400` instead of Spring's default error JSON, which the page displayed as `undefined`.
- **Longer answers:** `max_tokens` is 500 instead of 150, which cut answers off.
- **System prompt:** a short system message keeps answers focused on software development.
- **Configurable:** the model, max tokens, base URL and port come from environment variables.
- **One reusable `RestTemplate`** instead of a new one for every request.
- **Friendlier chat:** the Enter key sends, empty messages are ignored, a "Thinking…"
  bubble shows while waiting, and the chat scrolls to the newest message.
- **`.gitignore` replaced.** The template was for Python and didn't exclude Maven's `target/`.

## Credits

Built while completing the IBM Skills Network lab *"Creating a Chatbot Using OpenAI
and Java"* (Ramanujam Srinivasan). Starter code from the
[lab's repository](https://github.com/ibm-developer-skills-network/cyigb-Create-a-Chatbot-using-OpenAI-and-Java)
(Apache 2.0).
