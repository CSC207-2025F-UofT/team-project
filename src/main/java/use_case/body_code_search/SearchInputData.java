package use_case.body_code_search;

public class SearchInputData {

    public enum ComparisonTypes {
        LESS_THAN, GREATER_THAN, NOT_EQUAL, EQUAL
    }

    public record ParameterComparison(float value, ComparisonTypes comparisonType) {
        public ParameterComparison {
            Objects.requireNonNull(comparisonType, "comparisonType must not be null");
        }
    }

    private final boolean isMajorBody;

    public record ParameterComparison(float value, ComparisonTypes comparisonType) {}

    private final float semiMajorAxis;
    private final ComparisonTypes semiMajorAxisCompare;

    private final float eccentricity;
    private final ComparisonTypes eccentrcityCompare;

    private final float inclination;
    private final ComparisonTypes inclinationCompare;

    private final float perihelionDistance;
    private final ComparisonTypes perihelionDistanceCompare;

    private final float aphelionDistance;
    private final ComparisonTypes aphelionDistanceCompare;

    private final float orbitalPeriod;
    private final ComparisonTypes orbitalPeriodCompare;


    public SearchInputData() {
        this.isMajorBody = true;
    }

    public SearchInputData(SearchInputDataBuilder builder) {
        Objects.requireNonNull(builder, "builder must not be null");
        this.isMajorBody = builder.isMajorBody;
        this.semiMajorAxis = builder.semiMajorAxis;
        this.semiMajorAxisCompare = builder.semiMajorAxisCompare;
        this.eccentricity = builder.eccentricity;
        this.eccentrcityCompare = builder.eccentricityCompare;
        this.inclination = builder.inclination;
        this.inclinationCompare = builder.inclinationCompare;
        this.perihelionDistance = builder.perihelionDistance;
        this.perihelionDistanceCompare = builder.perihelionDistanceCompare;
        this.aphelionDistance = builder.aphelionDistance;
        this.aphelionDistanceCompare = builder.aphelionDistanceCompare;
        this.orbitalPeriod = builder.orbitalPeriod;
        this.orbitalPeriodCompare = builder.orbitalPeriodCompare;
    }

    public ParameterComparison getSemiMajorAxis() { return new ParameterComparison(semiMajorAxis, semiMajorAxisCompare); }

    public ParameterComparison getEccentricity() { return new ParameterComparison(eccentricity, eccentrcityCompare); }

    public ParameterComparison getInclination() { return new ParameterComparison(inclination, inclinationCompare); }

    public ParameterComparison getPerihelionDistance() { return new ParameterComparison(perihelionDistance, perihelionDistanceCompare); }

    public ParameterComparison getAphelionDistance() { return new ParameterComparison(aphelionDistance, aphelionDistanceCompare); }

    public ParameterComparison orbitalPeriod() { return new ParameterComparison(orbitalPeriod, orbitalPeriodCompare); }

    public static class SearchInputDataBuilder {
        private final boolean isMajorBody;

        private float semiMajorAxis;
        private ComparisonTypes semiMajorAxisCompare;

        private float eccentricity;
        private ComparisonTypes eccentricityCompare;

        private float inclination;
        private ComparisonTypes inclinationCompare;

        private float perihelionDistance;
        private ComparisonTypes perihelionDistanceCompare;

        private float aphelionDistance;
        private ComparisonTypes aphelionDistanceCompare;

        private float orbitalPeriod;
        private ComparisonTypes orbitalPeriodCompare;

        public SearchInputDataBuilder(boolean isMajorBody) {
            this.isMajorBody = isMajorBody;
        }

        public SearchInputDataBuilder semiMajorAxis(float semiMajorAxis, ComparisonTypes comparisonType) {
            this.semiMajorAxis = semiMajorAxis;
            this.semiMajorAxisCompare = comparisonType;

            return this;
        }

        public SearchInputDataBuilder eccentricity(float eccentricity, ComparisonTypes comparisonType) {
            this.eccentricity = eccentricity;
            this.eccentricityCompare = comparisonType;

            return this;
        }

        public SearchInputDataBuilder inclination(float inclination, ComparisonTypes comparisonType) {
            this.inclination = inclination;
            this.inclinationCompare = comparisonType;

            return this;
        }

        public SearchInputDataBuilder perihelionDistance(float perihelionDistance, ComparisonTypes comparisonType) {
            this.perihelionDistance = perihelionDistance;
            this.perihelionDistanceCompare = comparisonType;

            return this;
        }

        public SearchInputDataBuilder aphelionDistance(float aphelionDistance, ComparisonTypes comparisonType) {
            this.aphelionDistance = aphelionDistance;
            this.aphelionDistanceCompare = comparisonType;

            return this;
        }

        public SearchInputDataBuilder orbitalPeriod(float orbitalPeriod, ComparisonTypes comparisonType) {
            this.orbitalPeriod = orbitalPeriod;
            this.orbitalPeriodCompare = comparisonType;

            return this;
        }

        public SearchInputData build() {
            return new SearchInputData(this);
        }
    }
}
