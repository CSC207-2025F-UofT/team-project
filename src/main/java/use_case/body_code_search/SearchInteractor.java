package use_case.body_code_search;

public class SearchInteractor implements SearchInputBoundary {

    @Override
    public void execute(SearchInputData searchInputData) {

    }

    private static String createSearchQuery(SearchInputData searchInputData) {
        if (searchInputData.isMajorBody()) {
            return "MB";
        }

        StringBuilder searchQuery = new StringBuilder();

        if (searchInputData.getEccentricity().isPresent()) {
            SearchInputData.ParameterComparison eccentricity = searchInputData.getEccentricity().get();
            String comparisonSymbol = SearchInputData.ComparisonTypeToString.get(eccentricity.comparisonType());
            String additionalSearchParameter = "EC " + comparisonSymbol + " " + eccentricity.value() + "; ";
            searchQuery.append(additionalSearchParameter);
        }

        if (searchInputData.getInclination().isPresent()) {
            SearchInputData.ParameterComparison inclination = searchInputData.getInclination().get();
            String comparisonSymbol = SearchInputData.ComparisonTypeToString.get(inclination.comparisonType());
            String additionalSearchParameter = "IN " + comparisonSymbol + " " + inclination.value() + "; ";
            searchQuery.append(additionalSearchParameter);
        }

        if (searchInputData.getPerihelionDistance().isPresent()) {
            SearchInputData.ParameterComparison perihelionDistance = searchInputData.getPerihelionDistance().get();
            String compareSymbol = SearchInputData.ComparisonTypeToString.get(perihelionDistance.comparisonType());
            String additionalSearchParameter = "QR " + compareSymbol + " " + perihelionDistance.value() + "; ";
            searchQuery.append(additionalSearchParameter);
        }

        if (searchInputData.getAphelionDistance().isPresent()) {
            SearchInputData.ParameterComparison aphelionDistance = searchInputData.getAphelionDistance().get();
            String compareSymbol = SearchInputData.ComparisonTypeToString.get(aphelionDistance.comparisonType());
            String additionalSearchParameter = "ADIST " + compareSymbol + " " + aphelionDistance.value() + "; ";
            searchQuery.append(additionalSearchParameter);
        }

        if (searchInputData.getOrbitalPeriod().isPresent()) {
            SearchInputData.ParameterComparison orbitalPeriod = searchInputData.getOrbitalPeriod().get();
            String compareSymbol = SearchInputData.ComparisonTypeToString.get(orbitalPeriod.comparisonType());
            String additionalSearchParameter = "PER " + compareSymbol + " " + orbitalPeriod.value() + "; ";
            searchQuery.append(additionalSearchParameter);
        }

        return searchQuery.toString().replaceAll("[; ]$", "");
    }
}
