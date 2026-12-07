package interface_adapter.accept_quest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import use_case.accept_quest.AcceptQuestInputData;

class AcceptQuestControllerTest {
  private AcceptQuestInputData received;

  @Test
  void sendsTheClickedQuestAndTheCurrentUser() {
    AcceptQuestController controller =
        new AcceptQuestController(inputData -> received = inputData, () -> "serena");

    controller.execute("7");

    assertEquals("serena", received.getUsername());
    assertEquals("7", received.getQuestId());
  }

  @Test
  void asksForTheUserAtClickTimeNotAtStartup() {
    String[] loggedIn = {"guest"};
    AcceptQuestController controller =
        new AcceptQuestController(inputData -> received = inputData, () -> loggedIn[0]);

    loggedIn[0] = "lucy";
    controller.execute("3");

    assertEquals("lucy", received.getUsername());
  }
}
