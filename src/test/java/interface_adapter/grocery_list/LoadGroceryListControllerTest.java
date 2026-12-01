package interface_adapter.grocery_list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LoadGroceryListControllerTest {

  @Test
  void executeCallsTheInteractorOnce() {
    int[] calls = {0};
    LoadGroceryListController controller = new LoadGroceryListController(() -> calls[0]++);

    controller.execute();

    assertEquals(1, calls[0]);
  }
}
