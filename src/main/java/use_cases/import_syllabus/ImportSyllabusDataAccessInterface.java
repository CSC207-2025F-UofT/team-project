package use_cases.import_syllabus;

import java.util.List;

import entities.Event;

/**
 * What the import-syllabus use case needs from storage (Interface Segregation).
 */
public interface ImportSyllabusDataAccessInterface {

    /**
     * Whether a course with the given id exists.
     *
     * @param courseId the course id
     * @return true if it exists
     */
    boolean courseExists(String courseId);

    /**
     * Stores several events in one transaction: all or nothing.
     *
     * @param events the events to store
     * @throws use_cases.common.DataAccessException if storage fails
     */
    void saveAll(List<Event> events);

    /** Stores one event; used to report partial failures row by row. */
    void save(Event event);

    /** Returns stored events so duplicate imports can be skipped safely. */
    List<Event> findAllEvents();
}
