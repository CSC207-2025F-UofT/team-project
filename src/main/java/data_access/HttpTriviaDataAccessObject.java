package data_access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Trivia;
import entity.TriviaSpec;
import use_case.DataAccessException;
import use_case.TriviaDataAccessInterface;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/** Converts an Open Trivia DB response into a Trivia object. */
public class HttpTriviaDataAccessObject
        implements TriviaDataAccessInterface {

    @Override
    public Trivia fetchQuestion(TriviaSpec spec) {
        // This project uses a fixed category and difficulty.
        String address = "https://opentdb.com/api.php"
                + "?amount=1&category=18&difficulty=easy&encode=base64";

        try {
            URLConnection connection = new URL(address).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            // Close the stream automatically after reading the response.
            try (InputStream input = connection.getInputStream()) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode data = mapper.readTree(input);

                if (data == null
                        || data.path("response_code").asInt(-1) != 0) {
                    throw new DataAccessException(
                            "Could not get a question. Please retry later.");
                }

                JsonNode question = data.path("results").path(0);

                String prompt = decode(
                        question.path("question").asText());

                String correctAnswer = decode(
                        question.path("correct_answer").asText());

                JsonNode incorrectAnswers =
                        question.path("incorrect_answers");

                if (!incorrectAnswers.isArray()) {
                    throw new DataAccessException(
                            "The question has invalid choices.");
                }

                // Include the correct answer among the displayed choices.
                List<String> choices = new ArrayList<>();
                choices.add(correctAnswer);

                for (JsonNode answer : incorrectAnswers) {
                    choices.add(decode(answer.asText()));
                }

                Collections.shuffle(choices);

                return new Trivia(prompt, choices, correctAnswer);
            }

        } catch (IOException | IllegalArgumentException e) {
            throw new DataAccessException(
                    "Could not load the question. Please retry.", e);
        }
    }

    /** Converts Base64 text into readable text. */
    private String decode(String text) {
        byte[] bytes = Base64.getDecoder().decode(text);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}