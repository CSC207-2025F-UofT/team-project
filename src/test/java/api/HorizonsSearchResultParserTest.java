package api;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import use_case.body_code_search.SearchOutputData;

class HorizonsSearchResultParserTest {

    /**
     * Tests to ensure the parser for small bodies returns correct column labels and rows.
     */
    @Test
    void testSmallBodyResultLabelRowParsing() {
        String result = """
                *******************************************************************************
                JPL/DASTCOM                Small-body Search Results

                 Comet AND asteroid parameter search:
                    A < 2.5; A > 2.49;

                 Matching small-bodies:

                    Record #  Epoch-yr  Primary Desig  Name                      A
                    --------  --------  -------------  ------------------------- ---------------
                        6488    2018    1991 GU9        Drebach                  2.4905057316411
                        7256    2018    1993 VJ5        Bonhoeffer               2.4931486074734
                 (2 matches.)
                *******************************************************************************
                """;
        SearchOutputData outputData = HorizonsSearchResultParser.parse(result, false, List.of("A"));

        assertEquals(List.of("ID", "Name", "Primary Designation", "A"), outputData.getColumnLabels());
        assertEquals(List.of(
                List.of("6488", "Drebach", "1991 GU9", "2.4905057316411"),
                List.of("7256", "Bonhoeffer", "1993 VJ5", "2.4931486074734")), outputData.getRows());
    }

    /**
     * Tests to ensure the parser for major bodies returns correct column labels and rows.
     */
    @Test
    void testMajorBodyResultLabelRowParsing() {
        String result = """
                Multiple major-bodies match string "*"

                  ID#      Name                               Designation  IAU/aliases/other
                  -------  ---------------------------------  -----------  -------------------
                        0  Solar System Barycenter                         SSB
                      199  Mercury
                Number of matches = 2
                """;

        SearchOutputData outputData = HorizonsSearchResultParser.parse(result, true, List.of());

        assertEquals(List.of("ID", "Name", "Primary Designation"), outputData.getColumnLabels());
        assertEquals(List.of(
                List.of("0", "Solar System Barycenter", ""),
                List.of("199", "Mercury", "")), outputData.getRows());
    }

    /**
     * Tests to ensure parser correctly identifies when no small bodies are found and that correct
     * columns are still created for filters in that case.
     */
    @Test
    void testNoMatchingRowsAreRepresentedAsEmptyResults() {
        SearchOutputData outputData = HorizonsSearchResultParser.parse(
                "No matching small-bodies found.", false, List.of("IN"));

        assertFalse(outputData.hasResults());
        assertEquals(List.of("ID", "Name", "Primary Designation", "IN"), outputData.getColumnLabels());
    }
}