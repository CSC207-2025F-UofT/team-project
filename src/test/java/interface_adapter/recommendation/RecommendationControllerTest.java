package interface_adapter.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.UiTasks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;

class RecommendationControllerTest {
  @Test
  void ignoresRepeatedRefreshWhileBusyAndAllowsRetryAfterWorkerFailure() {
    RecommendationViewModel model = new RecommendationViewModel();
    Queue<Runnable> work = new ArrayDeque<>();
    List<Boolean> requests = new ArrayList<>();
    RecommendationController controller =
        new RecommendationController(
            refresh -> {
              requests.add(refresh);
              if (requests.size() == 1) {
                throw new IllegalStateException("Unexpected failure");
              }
              model.display(List.of(), "Finished", "");
            },
            model,
            new UiTasks(work::add, Runnable::run));

    controller.profileChanged();
    assertTrue(work.isEmpty());
    controller.open();
    controller.execute();
    assertTrue(model.getState().isLoading());
    assertEquals(1, work.size());
    work.remove().run();
    assertFalse(model.getState().isLoading());
    assertTrue(model.getState().getMessage().contains("Please refresh"));

    controller.execute();
    controller.execute();
    assertEquals(1, work.size());
    work.remove().run();
    assertEquals(List.of(false, true), requests);
    assertFalse(model.getState().isLoading());
    assertEquals("Finished", model.getState().getMessage());
  }
}
