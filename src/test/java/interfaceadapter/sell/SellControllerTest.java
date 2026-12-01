package interfaceadapter.sell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.sell.SellInputData;

class SellControllerTest {

  @Test
  void execute_ticketValues_passesThemToUseCase() {
    // Inputs
    List<SellInputData> received = new ArrayList<>();
    SellController controller = new SellController(received::add);

    // Action
    controller.execute("order-1", "AAPL", 5);

    // Assertion
    assertEquals(List.of(new SellInputData("order-1", "AAPL", 5)), received);
  }

  @Test
  void execute_sameOrderIdTwice_passesBothCallsThrough() {
    // Inputs
    List<SellInputData> received = new ArrayList<>();
    SellController controller = new SellController(received::add);

    // Action
    controller.execute("order-1", "AAPL", 5);
    controller.execute("order-1", "AAPL", 5);

    // Assertion: blocking the repeat is the use case's job, not the controller's
    assertEquals(2, received.size());
  }

  @Test
  void constructor_nullUseCase_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new SellController(null));
  }
}
