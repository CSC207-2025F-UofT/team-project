package use_case.questionnaire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuestionnaireOutputDataTest {
  @Test
  void outputCopiesListsAndPreventsMutation() {
    List<String> tops = new ArrayList<>(List.of("Red"));
    List<String> bottoms = new ArrayList<>(List.of("Blue"));
    List<String> styles = new ArrayList<>(List.of("Vintage"));
    QuestionnaireOutputData output = new QuestionnaireOutputData(tops, bottoms, styles);
    tops.clear();
    bottoms.clear();
    styles.clear();
    assertEquals(List.of("Red"), output.getAvailableTops());
    assertEquals(List.of("Blue"), output.getAvailableBottoms());
    assertEquals(List.of("Vintage"), output.getAvailableStyles());
    assertThrows(UnsupportedOperationException.class, () -> output.getAvailableTops().add("Black"));
    assertThrows(UnsupportedOperationException.class, () -> output.getAvailableBottoms().clear());
    assertThrows(UnsupportedOperationException.class, () -> output.getAvailableStyles().clear());
  }
}
