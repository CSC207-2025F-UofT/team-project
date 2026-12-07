package interface_adapter.meal_plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ViewMealPlanControllerTest {

  private int calls;

  @Test
  void runsTheUseCaseOnce() {
    ViewMealPlanController controller = new ViewMealPlanController(() -> calls++);

    controller.execute();

    assertEquals(1, calls);
  }
}
