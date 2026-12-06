package api;

import org.junit.jupiter.api.Test;
import use_case.body_code_search.SearchInputData;
import use_case.body_code_search.SearchOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HorizonsSearchGatewayTest {

    /**
     * Tests to ensure SearchInputData for small bodies with numerous filters and repeated filters gets serialized
     * and parsed properly.
     */
    @Test
    void testSerializesRepeatedFilters() {
        RecordingHorizonsCall horizonsCall = new RecordingHorizonsCall();
        HorizonsSearchGateway gateway = new HorizonsSearchGateway(horizonsCall);
        SearchInputData inputData = new SearchInputData.SearchInputDataBuilder(false)
                .addFilter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.LESS_THAN, 2.5f)
                .addFilter(SearchInputData.FilterParameter.ECCENTRICITY,
                        SearchInputData.ComparisonTypes.GREATER_THAN, 0.1f)
                .addFilter(SearchInputData.FilterParameter.INCLINATION,
                    SearchInputData.ComparisonTypes.NOT_EQUAL, 12.0f)
                .addFilter(SearchInputData.FilterParameter.PERIHELION_DISTANCE,
                    SearchInputData.ComparisonTypes.EQUAL, 0.5f)
                .addFilter(SearchInputData.FilterParameter.APHELION_DISTANCE,
                    SearchInputData.ComparisonTypes.LESS_THAN, 4.0f)
                .addFilter(SearchInputData.FilterParameter.ORBITAL_PERIOD,
                    SearchInputData.ComparisonTypes.GREATER_THAN, 1.25f)
                .addFilter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.EQUAL, 2.0f)
                .build();

        gateway.search(inputData);

        assertEquals("A < 2.5; EC > 0.1; IN <> 12.0; QR = 0.5; ADIST < 4.0; PER > 1.25; A = 2.0",
            horizonsCall.command);
    }

    /**
     * Tests to ensure the row getter from SearchOutputData returned by HorizonsSearchGateway behaves as expected.
     */
    @Test
    void testGatewayCallReturnRows() {
        RecordingHorizonsCall horizonsCall = new RecordingHorizonsCall();
        HorizonsSearchGateway gateway = new HorizonsSearchGateway(horizonsCall);
        SearchInputData inputData = new SearchInputData.SearchInputDataBuilder(false)
                .addFilter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.EQUAL, 2.0f)
                .addFilter(SearchInputData.FilterParameter.ECCENTRICITY,
                        SearchInputData.ComparisonTypes.EQUAL, 0.1f)
                .build();
        SearchOutputData outputData = gateway.search(inputData);

        assertEquals(1, outputData.getRows().size());
        assertEquals("Ryugu", outputData.getRows().getFirst().get(1));
    }

    /**
     * Tests to make sure a search with Major Body selected (default for SearchInputData constructor)
     * will make a search using the command "MB".
     */
    @Test
    void testMajorBodySearchCommand() {
        RecordingHorizonsCall horizonsCall = new RecordingHorizonsCall();
        new HorizonsSearchGateway(horizonsCall).search(new SearchInputData());

        assertEquals("MB", horizonsCall.command);
    }

    /**
     * Tests to ensure empty responses from a Horizons API call are handled properly.
     */
    @Test
    void testEmptyResponseIsNotReportedAsNoMatches() {
        HorizonsCallBoundary horizonsCall = new RecordingHorizonsCall() {
            @Override
            public String getBodySearch(String command) {
                return " ";
            }
        };

        assertThrows(IllegalStateException.class,
                () -> new HorizonsSearchGateway(horizonsCall).search(new SearchInputData()));
    }

    /**
     * A fake Horizons call which contains only one body formatted to match the Horizons API style for small
     * body searches with fake fill-in filters.
     */
    private static class RecordingHorizonsCall implements HorizonsCallBoundary {
        private String command;

        @Override
        public String getBodySearch(String command) {
            this.command = command;
            String header = String.format("%8s  %8s  %-13s  %-25s  %-8s  %-8s%n",
                "Record #", "Epoch-yr", "Primary Desig", "Name", "A", "EC");
            String row = String.format("%8s  %8s  %-13s  %-25s  %-8s  %-8s%n",
                "1", "2019", "1999 JU3", "Ryugu", "2.0", "0.1");
            return header + "--------  --------  -------------  ------------------------- -------- --------\n" + row;
        }

        @Override
        public String getEphemerisData(String command, String startTime, String endTime,
                                       String longitude, String latitude) {
            return "";
        }
    }
}