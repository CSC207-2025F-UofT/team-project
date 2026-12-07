package interface_adapter.welcome;

import static org.junit.jupiter.api.Assertions.assertEquals;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import org.junit.jupiter.api.Test;
import use_case.welcome.WelcomeInteractor;

/**
 * Tests that each welcome button switches to the right screen.
 */
class WelcomeControllerTest {

  @Test
  void switchToChangesTheScreen() {
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    final String[] shown = new String[1];
    viewManagerModel.addPropertyChangeListener(evt -> shown[0] = (String) evt.getNewValue());

    WelcomePresenter presenter = new WelcomePresenter(new WelcomeViewModel(), viewManagerModel);
    new WelcomeController(new WelcomeInteractor(null, null, presenter, null))
        .switchTo(ViewNames.ADD_CLOTHING);

    assertEquals(ViewNames.ADD_CLOTHING, viewManagerModel.getState());
    assertEquals(ViewNames.ADD_CLOTHING, shown[0]);
  }
}
