package use_case.explain_note;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.TextGlyph;
import entity.TextGlyph.Kind;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.select_text.SelectTextDataAccessInterface;

class ExplainNoteInteractorTest {
  private final RecordingOutput output = new RecordingOutput();

  private SelectTextDataAccessInterface textGatewayReturning(final String text) {
    return (path, page) -> {
      final java.util.List<TextGlyph> glyphs = new java.util.ArrayList<>();
      for (char character : text.toCharArray()) {
        if (character == ' ') {
          glyphs.add(TextGlyph.separator(Kind.SPACE));
        } else {
          glyphs.add(TextGlyph.character(String.valueOf(character), 0, 0, 0.01, 0.01));
        }
      }
      return glyphs;
    };
  }

  private ExplainNoteInteractor interactorWith(
      final ExplanationStrategy strategy, final SelectTextDataAccessInterface gateway) {
    final Map<ExplanationProvider, ExplanationStrategy> strategies =
        new EnumMap<>(ExplanationProvider.class);
    strategies.put(strategy.provider(), strategy);
    return new ExplainNoteInteractor(strategies, strategy.provider(), gateway, output);
  }

  @Test
  void explainsNoteWithPageContext() {
    final RecordingStrategy strategy = new RecordingStrategy(ExplanationProvider.OFFLINE);
    final ExplainNoteInteractor interactor =
        interactorWith(strategy, textGatewayReturning("page context words"));

    interactor.explain(new ExplainNoteInputData("my note", "/a.pdf", 1));

    assertNull(output.failure);
    assertEquals("my note", strategy.lastNote);
    assertEquals("page context words", strategy.lastContext);
    assertTrue(output.result.getExplanation().contains("my note"));
  }

  @Test
  void blankNoteIsRejected() {
    final ExplainNoteInteractor interactor =
        interactorWith(
            new RecordingStrategy(ExplanationProvider.OFFLINE), textGatewayReturning("x"));

    interactor.explain(new ExplainNoteInputData("   ", "/a.pdf", 1));

    assertNull(output.result);
    assertEquals("Select an annotation before asking for an explanation.", output.failure);
  }

  @Test
  void switchingToUnconfiguredProviderReportsFailure() {
    final ExplainNoteInteractor interactor =
        interactorWith(
            new RecordingStrategy(ExplanationProvider.OFFLINE), textGatewayReturning("x"));

    interactor.setProvider(ExplanationProvider.GROQ);

    assertTrue(output.failure.contains("not configured"));
  }

  @Test
  void strategyFailureIsReported() {
    final ExplanationStrategy broken =
        new ExplanationStrategy() {
          @Override
          public String explain(final String noteText, final String pageContext) throws IOException {
            throw new IOException("network down");
          }

          @Override
          public ExplanationProvider provider() {
            return ExplanationProvider.OFFLINE;
          }
        };
    final ExplainNoteInteractor interactor =
        interactorWith(broken, textGatewayReturning("x"));

    interactor.explain(new ExplainNoteInputData("note", "/a.pdf", 1));

    assertNull(output.result);
    assertTrue(output.failure.contains("network down"));
  }

  private static final class RecordingStrategy implements ExplanationStrategy {
    private final ExplanationProvider provider;
    private String lastNote;
    private String lastContext;

    RecordingStrategy(final ExplanationProvider explanationProvider) {
      this.provider = explanationProvider;
    }

    @Override
    public String explain(final String noteText, final String pageContext) {
      this.lastNote = noteText;
      this.lastContext = pageContext;
      return "explained: " + noteText;
    }

    @Override
    public ExplanationProvider provider() {
      return provider;
    }
  }

  private static final class RecordingOutput implements ExplainNoteOutputBoundary {
    private ExplainNoteOutputData result;
    private String failure;

    @Override
    public void prepareExplanationView(final ExplainNoteOutputData outputData) {
      this.result = outputData;
    }

    @Override
    public void prepareFailView(final String error) {
      this.failure = error;
    }
  }
}
