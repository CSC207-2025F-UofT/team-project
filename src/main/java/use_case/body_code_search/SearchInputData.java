package use_case.body_code_search;

import java.util.Objects;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

public class SearchInputData {

    public enum ComparisonTypes {
        LESS_THAN, GREATER_THAN, NOT_EQUAL, EQUAL
    }

    public static Map<ComparisonTypes, String> ComparisonTypeToString = new HashMap<>(
            Map.of(ComparisonTypes.LESS_THAN, "<",
                    ComparisonTypes.GREATER_THAN, ">",
                    ComparisonTypes.NOT_EQUAL, "<>",
                    ComparisonTypes.EQUAL, "="));

    public record ParameterComparison(float value, ComparisonTypes comparisonType) {
        public ParameterComparison {
            Objects.requireNonNull(comparisonType, "comparisonType must not be null");
        }
    }

    private final boolean isMajorBody;

    private final ParameterComparison semiMajorAxis;
    private final ParameterComparison eccentricity;
    private final ParameterComparison inclination;
    private final ParameterComparison perihelionDistance;
    private final ParameterComparison aphelionDistance;
    private final ParameterComparison orbitalPeriod;

    public SearchInputData() {
        this(new SearchInputDataBuilder(true));
    }

    public SearchInputData(SearchInputDataBuilder builder) {
        Objects.requireNonNull(builder, "builder must not be null");
        this.isMajorBody = builder.isMajorBody;
        this.semiMajorAxis = builder.semiMajorAxis;
        this.eccentricity = builder.eccentricity;
        this.inclination = builder.inclination;
        this.perihelionDistance = builder.perihelionDistance;
        this.aphelionDistance = builder.aphelionDistance;
        this.orbitalPeriod = builder.orbitalPeriod;
    }

    public boolean isMajorBody() {
        return isMajorBody;
    }

    public Optional<ParameterComparison> getSemiMajorAxis() {
        return Optional.ofNullable(semiMajorAxis);
    }

    public Optional<ParameterComparison> getEccentricity() {
        return Optional.ofNullable(eccentricity);
    }

    public Optional<ParameterComparison> getInclination() {
        return Optional.ofNullable(inclination);
    }

    public Optional<ParameterComparison> getPerihelionDistance() {
        return Optional.ofNullable(perihelionDistance);
    }

    public Optional<ParameterComparison> getAphelionDistance() {
        return Optional.ofNullable(aphelionDistance);
    }

    public Optional<ParameterComparison> getOrbitalPeriod() {
        return Optional.ofNullable(orbitalPeriod);
    }

    public static class SearchInputDataBuilder {
        private final boolean isMajorBody;

        private ParameterComparison semiMajorAxis;
        private ParameterComparison eccentricity;
        private ParameterComparison inclination;
        private ParameterComparison perihelionDistance;
        private ParameterComparison aphelionDistance;
        private ParameterComparison orbitalPeriod;

        public SearchInputDataBuilder(boolean isMajorBody) {
            this.isMajorBody = isMajorBody;
        }

        public SearchInputDataBuilder semiMajorAxis(float value, ComparisonTypes comparisonType) {
            this.semiMajorAxis = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputDataBuilder eccentricity(float value, ComparisonTypes comparisonType) {
            this.eccentricity = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputDataBuilder inclination(float value, ComparisonTypes comparisonType) {
            this.inclination = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputDataBuilder perihelionDistance(float value, ComparisonTypes comparisonType) {
            this.perihelionDistance = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputDataBuilder aphelionDistance(float value, ComparisonTypes comparisonType) {
            this.aphelionDistance = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputDataBuilder orbitalPeriod(float value, ComparisonTypes comparisonType) {
            this.orbitalPeriod = new ParameterComparison(value, comparisonType);
            return this;
        }

        public SearchInputData build() {
            return new SearchInputData(this);
        }
    }
}