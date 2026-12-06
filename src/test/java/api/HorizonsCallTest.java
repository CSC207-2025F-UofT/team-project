package api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import api.HorizonsCall;


public class HorizonsCallTest {

    private static String normalizeForComparison(String text) {
        String lfNormalized = text
                .replace("\r\n", "\n")
                .replace("\r", "\n");

        return lfNormalized.replaceAll("(?m)[ \\t]+$", "");
    }

    /**
     * Tests that the response from a major body search matches expected values.
     * @throws Exception
     */
    @Test
    void successMBSearchTest() throws Exception {
        HorizonsCall horizonsAPICaller = new HorizonsCall();
        Path filePath = Path.of(getClass().getResource("/fixtures/successful_mb_search.txt").toURI());
        String expected = normalizeForComparison(Files.readString(filePath, StandardCharsets.UTF_8));
        String actual = normalizeForComparison(horizonsAPICaller.getBodySearch("MB"));

        Assertions.assertEquals(expected, actual);
    }

    //TODO: Take a look back at this test before submitting. It gets outdated very easily and overall
    // serves little purpose. Likely needs to be merged into Gateway tests.

    @Test
    void successEphemerisDataTest() {
        HorizonsCall horizonsAPICaller = new HorizonsCall();

        String actual = horizonsAPICaller.getEphemerisData(
                "499",
                "2026-12-03 00:00",
                "2026-12-04 00:00",
                "-79.3832",
                "43.6532"
        );

        Assertions.assertTrue(actual.contains("$$SOE"));
        Assertions.assertTrue(actual.contains("$$EOE"));
        Assertions.assertTrue(actual.contains("2026-Dec-03"));
    }

}
