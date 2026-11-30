package interfaceadapter.buy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.buy.BuyInputData;

class BuyControllerTest {

  @Test
  void execute_ticketValues_passesThemToUseCase() {
    // Inputs
    List<BuyInputData> received = new ArrayList<>();
    BuyController controller = new BuyController(received::add);

    // Action
    controller.execute("order-1", "AAPL", 10);

    // Assertion
    assertEquals(List.of(new BuyInputData("order-1", "AAPL", 10)), received);
  }

  @Test
  void execute_sameOrderIdTwice_passesBothCallsThrough() {
    // Inputs
    List<BuyInputData> received = new ArrayList<>();
    BuyController controller = new BuyController(received::add);

    // Action
    controller.execute("order-1", "AAPL", 10);
    controller.execute("order-1", "AAPL", 10);

    // Assertion: blocking the repeat is the use case's job, not the controller's
    assertEquals(2, received.size());
  }

  @Test
  void constructor_nullUseCase_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class, () -> new BuyController(null));
  }
}
