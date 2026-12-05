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

    /**
     * Tests that the response from a major body search matches expected values.
     * @throws Exception
     */
    @Test
    void successMBSearchTest() throws Exception {
        HorizonsCall horizonsAPICaller = new HorizonsCall();
        Path filePath = Path.of(getClass().getResource("/fixtures/successful_mb_search.txt").toURI());
        String expected = Files.readString(filePath, StandardCharsets.UTF_8);
        String actual = horizonsAPICaller.getBodySearch("MB");

        Assertions.assertEquals(expected, actual);
    }

    //TODO: Take a look back at this test before submitting. It gets outdated very easily and overall
    // serves little purpose. Likely needs to be merged into Gateway tests.
}
