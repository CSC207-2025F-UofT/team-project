package data_visualizer_app.use_case.filter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * A request to apply one operation to a column of the working set.
 * Operation-specific settings are passed as text in {@code parameters},
 * keyed by the constants below.
 */
public class ApplyOperationInputData {
    /** Comparison symbol for a threshold filter, e.g. {@code ">"}. */
    public static final String OPERATOR = "operator";
    /** Comparison value for a threshold filter, e.g. {@code "2.5"}. */
    public static final String VALUE = "value";
    /** Sort direction: {@code "ascending"} or {@code "descending"}. */
    public static final String DIRECTION = "direction";

    private final OperationType operationType;
    private final String column;
    private final Map<String, String> parameters;

    public ApplyOperationInputData(OperationType operationType, String column, Map<String, String> parameters) {
        this.operationType = operationType;
        this.column = column;
        this.parameters = Collections.unmodifiableMap(new HashMap<>(parameters));
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public String getColumn() {
        return column;
    }

    /** Returns the parameter for {@code key}, or {@code null} if it was not given. */
    public String getParameter(String key) {
        return parameters.get(key);
    }
}
