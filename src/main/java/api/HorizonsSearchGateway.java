package api;

import use_case.body_code_search.SearchGateway;
import use_case.body_code_search.SearchInputData;
import use_case.body_code_search.SearchOutputData;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Adapts the Horizons body-search API to the body-code search use-case port. */
public class HorizonsSearchGateway implements SearchGateway {
    private final HorizonsCallBoundary horizonsCall;

    /** Creates the gateway with a Horizons API boundary implementation. */
    public HorizonsSearchGateway(HorizonsCallBoundary horizonsCall) {
        this.horizonsCall = Objects.requireNonNull(horizonsCall, "horizonsCall must not be null");
    }

    /** Executes a Horizons search and converts its response into use-case output data. */
    @Override
    public SearchOutputData search(SearchInputData inputData) {
        Objects.requireNonNull(inputData, "inputData must not be null");
        String response = horizonsCall.getBodySearch(createCommand(inputData));
        if (response == null || response.isBlank()) {
            throw new IllegalStateException("Horizons body search returned an empty response.");
        }
        return HorizonsSearchResultParser.parse(response, inputData.isMajorBody(), getFilterCodes(inputData));
    }

    /** Builds a Horizons command from the search input's body mode and filters. */
    private static String createCommand(SearchInputData inputData) {
        if (inputData.isMajorBody()) {
            return "MB";
        }

        return inputData.getFilters().stream()
                .map(filter -> parameterCode(filter.parameter()) + " "
                        + comparisonOperator(filter.comparisonType()) + " " + filter.value())
                .collect(Collectors.joining("; "));
    }

    /** Maps a domain filter parameter to its Horizons query token. */
    private static String parameterCode(SearchInputData.FilterParameter parameter) {
        return switch (parameter) {
            case SEMI_MAJOR_AXIS -> "A";
            case ECCENTRICITY -> "EC";
            case INCLINATION -> "IN";
            case PERIHELION_DISTANCE -> "QR";
            case APHELION_DISTANCE -> "ADIST";
            case ORBITAL_PERIOD -> "PER";
        };
    }

    /** Maps a domain comparison to the Horizons command operator. */
    private static String comparisonOperator(SearchInputData.ComparisonTypes comparisonType) {
        return switch (comparisonType) {
            case LESS_THAN -> "<";
            case GREATER_THAN -> ">";
            case NOT_EQUAL -> "<>";
            case EQUAL -> "=";
        };
    }

    /** Returns each requested output parameter once, preserving its first-use order. */
    private static List<String> getFilterCodes(SearchInputData inputData) {
        LinkedHashSet<String> codes = inputData.getFilters().stream()
                .map(filter -> parameterCode(filter.parameter()))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return List.copyOf(codes);
    }
}