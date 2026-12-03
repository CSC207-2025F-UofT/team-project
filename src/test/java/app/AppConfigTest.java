package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.AppConfig.DataMode;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class AppConfigTest {

  private static final Map<String, String> NO_ENV = Map.of();

  // ---- Data mode ----

  @Test
  void from_nothingSet_usesFakeData() {
    assertEquals(DataMode.FAKE, AppConfig.from(new Properties(), null, NO_ENV).dataMode());
  }

  @Test
  void from_fileSaysReal_usesRealData() {
    Properties file = new Properties();
    file.setProperty("data.mode", "real");

    assertEquals(DataMode.REAL, AppConfig.from(file, null, NO_ENV).dataMode());
  }

  @Test
  void from_overrideGiven_overrideWinsOverFile() {
    Properties file = new Properties();
    file.setProperty("data.mode", "real");

    assertEquals(DataMode.FAKE, AppConfig.from(file, " FAKE ", NO_ENV).dataMode());
  }

  @Test
  void from_unknownMode_throwsWithClearMessage() {
    Properties file = new Properties();
    IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class, () -> AppConfig.from(file, "sql", NO_ENV));

    assertEquals("data.mode must be 'fake' or 'real', but was 'sql'", e.getMessage());
  }

  // ---- API keys ----

  @Test
  void from_keysInFile_readsAndTrimsThem() {
    Properties file = new Properties();
    file.setProperty("finnhub.api.key", " fh-file ");
    file.setProperty("twelvedata.api.key", "td-file");

    AppConfig config = AppConfig.from(file, null, NO_ENV);

    assertEquals("fh-file", config.finnhubKey());
    assertEquals("td-file", config.twelveDataKey());
    assertTrue(config.hasApiKeys());
  }

  @Test
  void from_keysInEnvironment_winOverFile() {
    Properties file = new Properties();
    file.setProperty("finnhub.api.key", "fh-file");
    file.setProperty("twelvedata.api.key", "td-file");
    Map<String, String> env = Map.of("FINNHUB_API_KEY", "fh-env", "TWELVEDATA_API_KEY", "td-env");

    AppConfig config = AppConfig.from(file, null, env);

    assertEquals("fh-env", config.finnhubKey());
    assertEquals("td-env", config.twelveDataKey());
  }

  @Test
  void from_blankEnvironmentVariable_fallsBackToFile() {
    Properties file = new Properties();
    file.setProperty("finnhub.api.key", "fh-file");

    AppConfig config = AppConfig.from(file, null, Map.of("FINNHUB_API_KEY", "  "));

    assertEquals("fh-file", config.finnhubKey());
  }

  @Test
  void from_noKeys_leavesThemEmpty() {
    AppConfig config = AppConfig.from(new Properties(), null, NO_ENV);

    assertEquals("", config.finnhubKey());
    assertEquals("", config.twelveDataKey());
    assertFalse(config.hasApiKeys());
  }

  @Test
  void hasApiKeys_onlyOneKey_isFalse() {
    assertFalse(new AppConfig(DataMode.REAL, "fh", "").hasApiKeys());
    assertFalse(new AppConfig(DataMode.REAL, "", "td").hasApiKeys());
  }

  @Test
  void toString_withKeys_neverShowsThem() {
    String text = new AppConfig(DataMode.REAL, "secret-fh", "secret-td").toString();

    assertFalse(text.contains("secret"));
    assertEquals("AppConfig[dataMode=REAL, finnhubKey=set, twelveDataKey=set]", text);
  }

  @Test
  void constructor_nullKey_throws() {
    assertThrows(NullPointerException.class, () -> new AppConfig(DataMode.REAL, null, ""));
  }
}
