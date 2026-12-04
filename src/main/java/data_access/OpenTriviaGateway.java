package data_access;

import entity.Question;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class OpenTriviaGateway implements FetchQuestionsDataAccessInterface {

    // A simple cache to prevent 429 errors during testing
    private List<Question> cachedQuestions = null;
    private long lastFetchTime = 0;

    @Override
    public List<Question> fetchQuestions(String category, int amount) {
        // If we fetched recently (within 5 seconds), return the cache!
        if (cachedQuestions != null && System.currentTimeMillis() - lastFetchTime < 5000) {
            return cachedQuestions;
        }

        List<Question> questions = new ArrayList<>();
        try {
            String urlString = "https://opentdb.com/api.php?amount=" + amount + "&category=9&type=multiple";
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            String json = response.toString();

            // Split by the "question" key
            String[] parts = json.split("\"question\":\"");

            for (int i = 1; i < parts.length; i++) { // Start at 1 to skip the header
                String part = parts[i];

                // 1. Extract Question Text
                String questionText = part.split("\"")[0];
                questionText = decodeHtml(questionText);

                // 2. Extract Correct Answer
                // The string looks like: ...,"correct_answer":"Paris","incorrect_answers":[...]
                String[] correctParts = part.split("\"correct_answer\":\"");
                String correctAnswer = correctParts[1].split("\"")[0];
                correctAnswer = decodeHtml(correctAnswer);

                // 3. Extract Incorrect Answers
                String[] incorrectParts = part.split("\"incorrect_answers\":\\[");
                String incorrectBlock = incorrectParts[1].split("\\]")[0]; // Grab everything inside the brackets
                String[] incorrectAnswers = incorrectBlock.split("\",\""); // Split by quotes

                // 4. Build the Choices List
                List<String> choices = new ArrayList<>();
                choices.add(correctAnswer);
                for (String incorrect : incorrectAnswers) {
                    choices.add(decodeHtml(incorrect.replace("\"", ""))); // Remove extra quotes
                }

                // 5. Shuffle choices and find the new index of the correct answer
                java.util.Collections.shuffle(choices);
                int correctIndex = choices.indexOf(correctAnswer);


                // 6. Create the full Question object
                questions.add(new Question(
                        questionText,
                        choices,
                        correctIndex,
                        "General", // Hardcoded for now
                        "easy"      // Hardcoded for now
                ));
            }

            // Save to cache
            cachedQuestions = questions;
            lastFetchTime = System.currentTimeMillis();

        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to API: " + e.getMessage());
        }
        return questions;
    }

    // Helper method to clean up HTML entities from the API
    private String decodeHtml(String text) {
        return text.replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&amp;", "&")
                .replace("&eacute;", "é")
                .replace("&ldquo;", "\"")
                .replace("&rdquo;", "\"")
                .replace("&rsquo;", "'")
                .replace("\\u0151", "ő"); // Add this line!

    }
}