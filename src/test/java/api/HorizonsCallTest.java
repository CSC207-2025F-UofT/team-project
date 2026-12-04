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

    @Test
    void successMBSearchTest() throws Exception {
        HorizonsCall horizonsAPICaller = new HorizonsCall();
        Path filePath = Path.of(getClass().getResource("/fixtures/successful_mb_search.txt").toURI());
        String expected = normalizeForComparison(Files.readString(filePath, StandardCharsets.UTF_8));
        String actual = normalizeForComparison(horizonsAPICaller.getBodySearch("MB"));

        Assertions.assertEquals(expected, actual);
    }
}
