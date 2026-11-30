package interface_adapter.accept_quest;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the message to show after the user clicks "Start Quest", and tells the page
 * that is listening when it changes.
 */
public class AcceptQuestViewModel {
  /** The name of the property that changes after every "Start Quest" click. */
  public static final String RESULT_PROPERTY = "result";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private String message = "";
  private boolean error;

  /**
   * Returns the message from the last "Start Quest" click.
   *
   * @return the message, or an empty string before the first click
   */
  public String getMessage() {
    return message;
  }

  /**
   * Returns whether the last "Start Quest" click failed.
   *
   * @return true if the message is an error
   */
  public boolean isError() {
    return error;
  }

  /**
   * Stores a new result and notifies the listeners, even if the text is the same as before.
   *
   * @param newMessage the text to show the user
   * @param isError true if the quest could not be started
   */
  public void setResult(String newMessage, boolean isError) {
    this.message = newMessage;
    this.error = isError;
    // A null old value makes sure every click fires, even a repeated message.
    support.firePropertyChange(RESULT_PROPERTY, null, newMessage);
  }

  /**
   * Registers a page to be told about new results.
   *
   * @param listener the page to notify
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
