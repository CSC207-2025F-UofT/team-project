package use_case.dashboard;

import java.util.Optional;

import entity.LocationInfoType;

/**
 * Catalog for input data specific to the analytic types.
 */
public class DashboardInputDataCatalog {
    public record MostVisitedInputData(Optional<LocationInfoType> locationInfoType) implements DashboardInputData {
        @Override
        public AnalyticsType getAnalyticsType() {
            return AnalyticsType.MOST_VISITED;
        }
    }

    public record PhotoActivityInputData(
        Optional<AnalyticsOptions.TimeGrouping> grouping) implements DashboardInputData {
        @Override
        public AnalyticsType getAnalyticsType() {
            return AnalyticsType.PHOTO_ACTIVITY;
        }
    }

    public record GenericInputData(AnalyticsType type) implements DashboardInputData {
        @Override
        public AnalyticsType getAnalyticsType() {
            return type;
        }
    }
}
