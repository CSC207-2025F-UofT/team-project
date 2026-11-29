package interface_adapter.accept_quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import use_case.accept_quest.AcceptQuestOutputData;

class AcceptQuestPresenterTest {
  private final AcceptQuestViewModel viewModel = new AcceptQuestViewModel();
  private final AcceptQuestPresenter presenter = new AcceptQuestPresenter(viewModel);
  private int fired;

  AcceptQuestPresenterTest() {
    viewModel.addPropertyChangeListener(event -> fired++);
  }

  @Test
  void successNamesTheStartedQuest() {
    presenter.prepareSuccessView(new AcceptQuestOutputData("7", "Visit the ROM"));

    assertEquals("Quest started: Visit the ROM", viewModel.getMessage());
    assertFalse(viewModel.isError());
    assertEquals(1, fired);
  }

  @Test
  void failShowsTheReasonAsAnError() {
    presenter.prepareFailView("You're already doing this quest.");

    assertEquals("You're already doing this quest.", viewModel.getMessage());
    assertTrue(viewModel.isError());
  }

  @Test
  void repeatedFailureStillNotifiesThePage() {
    presenter.prepareFailView("You're already doing this quest.");
    presenter.prepareFailView("You're already doing this quest.");

    assertEquals(2, fired);
  }
}
