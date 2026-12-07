package app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thrown at startup when environment variables the app needs are not set. */
public final class MissingConfigurationException extends RuntimeException {
    private final List<String> missingVariables;

    public MissingConfigurationException(List<String> missingVariables) {
        super("Required environment variables are not set: " + String.join(", ", missingVariables));
        this.missingVariables = Collections.unmodifiableList(new ArrayList<>(missingVariables));
    }

    /** The names of the variables that are not set, in the order they were checked. */
    public List<String> getMissingVariables() {
        return missingVariables;
    }
}
