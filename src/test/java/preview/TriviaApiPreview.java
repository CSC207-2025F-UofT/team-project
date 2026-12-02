package preview;

import data_access.HttpTriviaDataAccessObject;
import entity.Trivia;
import entity.TriviaSource;
import entity.TriviaSpec;
import use_case.DataAccessException;
import use_case.TriviaDataAccessInterface;

import java.util.Optional;

/** checks whether the API can return a question. */
public class TriviaApiPreview {

    public static void main(String[] args) {
        TriviaDataAccessInterface source =
                new HttpTriviaDataAccessObject();

        TriviaSpec spec = new TriviaSpec(
                TriviaSource.API,
                Optional.of("18"),
                Optional.of("easy"));

        try {
            // Request one question
            Trivia question = source.fetchQuestion(spec);

            System.out.println("API request succeeded!");
            System.out.println("Question: " + question.prompt());

            // Display all choices
            for (String choice : question.choices()) {
                System.out.println("- " + choice);
            }

        } catch (DataAccessException e) {
            System.out.println("API request failed.");
            e.printStackTrace();
        }
    }
}