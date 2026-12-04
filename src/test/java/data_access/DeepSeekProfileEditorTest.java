package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import entity.Temperament;

class DeepSeekProfileEditorTest {
    @Test
    void readsCleanedAboutTagsAndGroundedHealthText() {
        final JSONObject response = new JSONObject("""
                {"about":"A shy cat.&nbsp; She warms up slowly.",
                 "temperament":["SHY","INVENTED_TAG"],"healthQuote":"She eats a special diet."}
                """);
        final var profile = DeepSeekProfileEditor.parse(response, "She is shy. She eats a special diet.");

        assertEquals("A shy cat. She warms up slowly.", profile.description());
        assertEquals(List.of(Temperament.SHY), profile.temperament());
        assertEquals("She eats a special diet.", profile.healthNotes());
        response.put("healthQuote", "Her vaccinations are current.");
        assertEquals("", DeepSeekProfileEditor.parse(response, "She is shy.").healthNotes());
    }

    @Test
    void fallsBackToLocalTagsForAnOrganizationWithoutApproval() {
        final var editor = new DeepSeekProfileEditor("fake-test-key", "42").forRefresh();

        final var profile = editor.edit("24",
                "She's shy at first. She is playful. She is not energetic. She needs a special diet.", null);

        assertEquals(List.of(Temperament.SHY, Temperament.PLAYFUL), profile.temperament());
        assertEquals("She needs a special diet.", profile.healthNotes());
    }
}
