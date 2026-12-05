package data_access;

import entity.AnswerOption;
import entity.Library;
import entity.Question;
import entity.Quiz;
import use_case.take_quiz.TakeQuizDataAccessInterface;
import use_case.edit_quiz.EditQuizDataAccessInterface;

import java.util.List;
import java.util.Map;

/**
 * Provides the quiz questions, kept in memory.
 * Take quiz reads the quiz; Edit quiz reads it and saves a new version.
 * Saved changes last until the program closes.
 */
public class InMemoryQuizDataAccessObject implements TakeQuizDataAccessInterface,
        EditQuizDataAccessInterface {
    private Quiz quiz;

    public InMemoryQuizDataAccessObject() {
        this.quiz = buildDefaultQuiz();
    }

    @Override
    public Quiz getQuiz() {
        return quiz;
    }

    @Override
    public void saveQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    private static AnswerOption option(String text, Map<Library, Integer> weights) {
        return new AnswerOption(text, weights);
    }

    private static Quiz buildDefaultQuiz() {
        return new Quiz("Which UofT library will you meet the love of your life?", List.of(
                new Question("Which UofT cafe is your favourite spot for a romantic date?", List.of(
                        option("The Arbor Room", Map.of(Library.UC, 1)),
                        option("Robarts Starbucks", Map.of(Library.ROBARTS, 2)),
                        option("Cafe Reznikoff", Map.of(Library.THOMAS_FISHER, 1, Library.GRAHAM, 1)),
                        option("Kibo Cafe & Market", Map.of(Library.GERSTEIN, 2)))),
                new Question("Which of these study spaces in Robarts would you NEVER take the love of your life to?",
                        List.of(
                                option("Robarts Commons", Map.of(Library.THOMAS_FISHER, 1)),
                                option("11th floor cubicle", Map.of(Library.GERSTEIN, 1)),
                                option("Second floor cafeteria", Map.of(Library.GRAHAM, 1, Library.ROBARTS, 1)),
                                option("Media room", Map.of(Library.EMMANUEL, 1, Library.UC, 1)))),
                new Question("What is UofT's best college?", List.of(
                        option("New College", Map.of(Library.GERSTEIN, 1)),
                        option("University College", Map.of(Library.UC, 2)),
                        option("Trinity", Map.of(Library.EMMANUEL, 1)),
                        option("Victoria", Map.of(Library.THOMAS_FISHER, 1)),
                        option("Innis", Map.of(Library.GRAHAM, 1)),
                        option("St. Michael's", Map.of(Library.ROBARTS, 1)),
                        option("Woodsworth", Map.of(Library.EMMANUEL, 1)))),
                new Question("It's been a long day studying. Which food truck are you and the love of your life "
                        + "stopping at on the way home?", List.of(
                        option("Momo Junction", Map.of(Library.EMMANUEL, 1)),
                        option("Wheels on Co. Beans", Map.of(Library.GERSTEIN, 1)),
                        option("Pink Food Truck", Map.of(Library.UC, 1)),
                        option("Mama's Best Hot Dog Stand", Map.of(Library.ROBARTS, 1)))),
                new Question("Which genre of book do you enjoy reading the most?", List.of(
                        option("Romance", Map.of(Library.ROBARTS, 1)),
                        option("Mystery", Map.of(Library.THOMAS_FISHER, 2)),
                        option("Historical fiction", Map.of(Library.GRAHAM, 1)),
                        option("Memoir", Map.of(Library.GERSTEIN, 1)),
                        option("Fantasy", Map.of(Library.EMMANUEL, 1)),
                        option("Sci-fi", Map.of(Library.UC, 1)))),
                new Question("If there was a zombie apocalypse, which UofT building are you and your partner "
                        + "choosing as your bunker?", List.of(
                        option("Forestry Building", Map.of(Library.GRAHAM, 2)),
                        option("Sidney Smith", Map.of(Library.ROBARTS, 1)),
                        option("University College", Map.of(Library.UC, 1)),
                        option("Bahen", Map.of(Library.GERSTEIN, 1)))),
                new Question("What's your favourite season in Toronto?", List.of(
                        option("Summer", Map.of(Library.UC, 1)),
                        option("Winter", Map.of(Library.ROBARTS, 1)),
                        option("Fall", Map.of(Library.EMMANUEL, 1)),
                        option("Spring", Map.of(Library.GRAHAM, 1)))),
                new Question("What's your dream first date?", List.of(
                        option("A walk across campus at sunset", Map.of(Library.UC, 1)),
                        option("Arguing over a reading over dinner", Map.of(Library.EMMANUEL, 1)),
                        option("A museum or gallery exhibit", Map.of(Library.THOMAS_FISHER, 1)),
                        option("Cooking together", Map.of(Library.GERSTEIN, 1)))),
                new Question("Which energy are you drawn to?", List.of(
                        option("Pre-med, running on 4 hours of sleep, but always makes time for you",
                                Map.of(Library.GERSTEIN, 2)),
                        option("English major, a novel always in their bag, writes you very nice love letters",
                                Map.of(Library.THOMAS_FISHER, 2)),
                        option("Philosophy, always down to debate, is playful but can be serious",
                                Map.of(Library.EMMANUEL, 2)),
                        option("Math major, well-organized, always makes plans for the two of you",
                                Map.of(Library.GRAHAM, 2)),
                        option("Rotman, always dressed up, will pay for all your dinners",
                                Map.of(Library.ROBARTS, 2))))
        ));
    }
}