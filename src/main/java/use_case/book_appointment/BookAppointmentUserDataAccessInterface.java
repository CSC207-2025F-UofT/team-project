package use_case.book_appointment;

import java.util.List;

/**
 * DAO interface for the users (doctors) a patient can book an appointment with.
 */
public interface BookAppointmentUserDataAccessInterface {

    /**
     * Returns the usernames of all users.
     * @return every user's username, in alphabetical order
     */
    List<String> getAllUsernames();
}
