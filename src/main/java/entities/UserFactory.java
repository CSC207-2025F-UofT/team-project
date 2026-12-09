package entities;

import data_access.InMemoryReviewDataAccessObject;

import java.util.ArrayList;

/**
 * Factory for creating User objects
 */
public class UserFactory {
    public static InMemoryReviewDataAccessObject dataAccessObject = new InMemoryReviewDataAccessObject();

    public static User create(String name, String password) {
        return new User(name, password);
    }
    public static Tutor createTutor(String username, String password, String name, String bio, ArrayList<String> programs, int year, ArrayList<String> subjects,
                                    float rate, String contact) {
        Tutor tutor = new Tutor(username, password);
        tutor.setName(name);
        tutor.setDescription(bio);
        tutor.setPrograms(programs);
        tutor.setYear(year);
        tutor.setCourses(new ArrayList<>(subjects));
        tutor.setRate(rate);
        tutor.setContact(contact);
        dataAccessObject.saveTutor(tutor);
        return tutor;
    }
}