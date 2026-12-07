package usecase;

import entity.Event;
import java.util.List;

/**
 * Storage for calendar events. Use cases depend on this interface, not on a concrete file or
 * database.
 */
public interface EventDataAccessInterface {
  /**
   * Saves an event, replacing any stored event with the same id.
   *
   * @param event the event to save
   */
  void saveEvent(Event event);

  /**
   * Finds an event by id.
   *
   * @param id the event's id
   * @return the event, or null if there is none with that id
   */
  Event getEvent(String id);

  /**
   * Deletes the event with the given id.
   *
   * @param id the event's id
   * @return true if an event was deleted
   */
  boolean deleteEvent(String id);

  /**
   * Returns every stored event.
   *
   * @return all events; empty if there are none
   */
  List<Event> getAllEvents();

  /**
   * Deletes every stored event.
   *
   * @return true if at least one event was deleted
   */
  boolean deleteAllEvents();
}
