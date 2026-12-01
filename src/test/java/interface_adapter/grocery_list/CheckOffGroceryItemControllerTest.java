package interface_adapter.grocery_list;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.check_off_grocery_item.CheckOffGroceryItemInputData;

class CheckOffGroceryItemControllerTest {

  @Test
  void executeSendsNameAndCheckedState() {
    List<CheckOffGroceryItemInputData> received = new ArrayList<>();
    CheckOffGroceryItemController controller = new CheckOffGroceryItemController(received::add);

    controller.execute("Onion", true);
    controller.execute("Garlic", false);

    assertEquals(2, received.size());
    assertEquals("Onion", received.get(0).getIngredientName());
    assertTrue(received.get(0).isChecked());
    assertEquals("Garlic", received.get(1).getIngredientName());
    assertFalse(received.get(1).isChecked());
  }
}
