package use_case.explain_note;

import entity.TextGlyph;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import use_case.select_text.SelectTextDataAccessInterface;
import use_case.select_text.SelectedTextFormatter;

/**
 * Application logic for explaining an annotation. It is the Strategy context: it holds a
 * map of available {@link ExplanationStrategy} implementations and a current provider that
 * can be swapped at runtime, while depending only on the strategy interface.
 */
public final class ExplainNoteInteractor implements ExplainNoteInputBoundary {
  /** All available strategies keyed by provider. */
  private final Map<ExplanationProvider, ExplanationStrategy> strategies;
  /** The provider currently used. */
  private ExplanationProvider currentProvider;
  /** Source used to build page context. */
  private final SelectTextDataAccessInterface textDataAccess;
  /** Sink for results. */
  private final ExplainNoteOutputBoundary output;
  /** Turns page glyphs into plain text. */
  private final SelectedTextFormatter formatter = new SelectedTextFormatter();

  /**
   * Creates the interactor.
   *
   * @param strategyMap the available strategies, must include the default provider
   * @param defaultProvider the provider used initially
   * @param dataAccess source of page text for context
   * @param outputBoundary sink for results
   */
  public ExplainNoteInteractor(
      final Map<ExplanationProvider, ExplanationStrategy> strategyMap,
      final ExplanationProvider defaultProvider,
      final SelectTextDataAccessInterface dataAccess,
      final ExplainNoteOutputBoundary outputBoundary) {
    if (!strategyMap.containsKey(defaultProvider)) {
      throw new IllegalArgumentException("Default strategy is not available");
    }
    this.strategies = strategyMap;
    this.currentProvider = defaultProvider;
    this.textDataAccess = dataAccess;
    this.output = outputBoundary;
  }

  /** @return the providers that have a configured strategy */
  public Set<ExplanationProvider> availableProviders() {
    return strategies.keySet();
  }

  @Override
  public void setProvider(final ExplanationProvider provider) {
    if (!strategies.containsKey(provider)) {
      output.prepareFailView(provider.getLabel() + " is not configured (missing API key).");
      return;
    }
    this.currentProvider = provider;
  }

  @Override
  public void explain(final ExplainNoteInputData inputData) {
    final String noteText = inputData.getNoteText();
    if (noteText == null || noteText.trim().isEmpty()) {
      output.prepareFailView("Select an annotation before asking for an explanation.");
      return;
    }
    final String pageContext = buildPageContext(inputData);
    try {
      final ExplanationStrategy strategy = strategies.get(currentProvider);
      final String explanation = strategy.explain(noteText, pageContext);
      output.prepareExplanationView(
          new ExplainNoteOutputData(noteText, explanation, currentProvider));
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      output.prepareFailView("The explanation request was interrupted.");
    } catch (IOException | RuntimeException exception) {
      output.prepareFailView(
          currentProvider.getLabel() + " could not explain the note: " + exception.getMessage());
    }
  }

  /** Builds page text best-effort; a missing or unreadable page simply yields no context. */
  private String buildPageContext(final ExplainNoteInputData inputData) {
    final String filePath = inputData.getFilePath();
    final int page = inputData.getPage();
    if (filePath == null || filePath.trim().isEmpty() || page < 1) {
      return "";
    }
    try {
      final List<TextGlyph> glyphs = textDataAccess.getGlyphs(filePath, page);
      return formatter.format(glyphs);
    } catch (IOException | RuntimeException exception) {
      return "";
    }
  }
}
