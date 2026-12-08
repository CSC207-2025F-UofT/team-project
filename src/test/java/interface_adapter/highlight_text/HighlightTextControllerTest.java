package interface_adapter.highlight_text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.highlight_text.HighlightTextInputData;

class HighlightTextControllerTest {
  @Test
  void passesSelectionToUseCase() {
    final List<HighlightTextInputData> received = new ArrayList<>();
    new HighlightTextController(received::add).highlight("doc-1", "/a.pdf", 3, 9, 2);

    assertEquals(1, received.size());
    final HighlightTextInputData input = received.get(0);
    assertEquals("doc-1", input.getDocumentId());
    assertEquals("/a.pdf", input.getFilePath());
    assertEquals(3, input.getPage());
    assertEquals(9, input.getAnchorIndex());
    assertEquals(2, input.getFocusIndex());
  }
}
