package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JsonTest {

  @Test
  void quoteEscapesSpecialCharacters() {
    final String quoted = Json.quote("a\"b\\c\nd");
    assertTrue(quoted.startsWith("\""));
    assertTrue(quoted.endsWith("\""));
    assertTrue(quoted.contains("\\\""));
    assertTrue(quoted.contains("\\\\"));
    assertTrue(quoted.contains("\\n"));
  }

  @Test
  void extractsGroqStyleContentField() {
    final String response =
        "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"hello world\"}}]}";
    assertEquals("hello world", Json.extractString(response, "content"));
  }

  @Test
  void extractsGeminiStyleTextField() {
    final String response =
        "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"an explanation\"}]}}]}";
    assertEquals("an explanation", Json.extractString(response, "text"));
  }

  @Test
  void unescapesReturnedText() {
    final String response = "{\"content\":\"line1\\nline2\\twith \\\"quotes\\\"\"}";
    final String extracted = Json.extractString(response, "content");
    assertEquals("line1\nline2\twith \"quotes\"", extracted);
  }

  @Test
  void missingFieldReturnsNull() {
    assertNull(Json.extractString("{\"other\":\"value\"}", "content"));
  }
}
