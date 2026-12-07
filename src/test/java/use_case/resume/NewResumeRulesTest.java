package use_case.resume;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NewResumeRulesTest {
  private static final byte[] PDF = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);

  @Test
  void acceptsNamedPdf() {
    assertTrue(NewResumeRules.problemWith("Fall 2026", PDF).isEmpty());
  }

  @Test
  void nameIsCheckedBeforeTheFile() {
    assertEquals(Optional.of(NewResumeRules.EMPTY_NAME), NewResumeRules.problemWith(null, null));
    assertEquals(Optional.of(NewResumeRules.EMPTY_NAME), NewResumeRules.problemWith(" ", PDF));
  }

  @Test
  void fileMustStartWithThePdfHeader() {
    assertInvalid(null);
    assertInvalid(new byte[0]);
    assertInvalid(new byte[] {'%', 'P', 'D', 'F'});
    assertInvalid("%PDX-1.4".getBytes(StandardCharsets.US_ASCII));
    assertInvalid("PDF-%".getBytes(StandardCharsets.US_ASCII));
  }

  private static void assertInvalid(byte[] file) {
    assertEquals(Optional.of(NewResumeRules.INVALID_PDF), NewResumeRules.problemWith("A", file));
  }
}
