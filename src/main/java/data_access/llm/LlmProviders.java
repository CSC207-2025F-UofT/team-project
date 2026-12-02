package data_access.llm;

import java.util.List;

/** Built-in opponent services available to the application. */
public final class LlmProviders {
    private static final LlmProvider ANTHROPIC = new AnthropicApi();
    private static final LlmProvider GEMINI = new GeminiApi();
    private static final List<LlmProvider> SUPPORTED = List.of(ANTHROPIC, GEMINI);

    private LlmProviders() {
    }

    public static LlmProvider anthropic() {
        return ANTHROPIC;
    }

    public static LlmProvider gemini() {
        return GEMINI;
    }

    /** Built-in providers in the order shown in opponent settings. */
    public static List<LlmProvider> supported() {
        return SUPPORTED;
    }
}
