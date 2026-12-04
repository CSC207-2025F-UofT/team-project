package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import entity.PetAgeGroup;
import entity.PetSex;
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
    void sendsTheFilterValuesWithTheListingSoAboutCanMatchThem() {
        final var facts = new RescueGroupsProfileEditor.Facts("Mochi", PetSex.FEMALE, PetAgeGroup.YOUNG,
                "2 years old", null, true, "Tabby", "", "Medium");

        final JSONObject message = DeepSeekProfileEditor.userMessage("Mochi is a senior boy.", facts);
        final JSONObject sent = message.getJSONObject("facts");

        assertEquals("Mochi is a senior boy.", message.getString("listing"));
        assertEquals("Mochi", sent.getString("name"));
        assertEquals("Female", sent.getString("sex"));
        assertEquals("Young", sent.getString("lifeStage"));
        assertEquals("2 years old", sent.getString("age"));
        assertEquals("Not listed", sent.getString("vaccinated"));
        assertEquals("Yes", sent.getString("spayedOrNeutered"));
        assertEquals("Tabby", sent.getString("breed"));
        assertEquals("Not listed", sent.getString("color"));
        assertEquals("Medium", sent.getString("coatLength"));
    }

    @Test
    void labelsEveryOtherFilterValue() {
        final var facts = new RescueGroupsProfileEditor.Facts("Pip", PetSex.MALE, PetAgeGroup.KITTEN,
                "Age not listed", false, null, "Breed not listed", "Black", null);
        final JSONObject sent = DeepSeekProfileEditor.userMessage("", facts).getJSONObject("facts");

        assertEquals("Not listed", sent.getString("breed"));
        assertEquals("Black", sent.getString("color"));

        assertEquals("Male", sent.getString("sex"));
        assertEquals("Kitten", sent.getString("lifeStage"));
        assertEquals("Not listed", sent.getString("age"));
        assertEquals("No", sent.getString("vaccinated"));
        assertEquals("Not listed", sent.getString("spayedOrNeutered"));
        assertEquals("Not listed", sent.getString("coatLength"));
        assertEquals("Not listed", DeepSeekProfileEditor.userMessage("", new RescueGroupsProfileEditor.Facts(
                "Pip", PetSex.UNKNOWN, PetAgeGroup.UNKNOWN, "", null, null, "", "", ""))
                .getJSONObject("facts").getString("lifeStage"));
        assertEquals("Adult", DeepSeekProfileEditor.userMessage("", new RescueGroupsProfileEditor.Facts(
                "Pip", PetSex.UNKNOWN, PetAgeGroup.ADULT, "", null, null, "", "", ""))
                .getJSONObject("facts").getString("lifeStage"));
        assertEquals("Senior", DeepSeekProfileEditor.userMessage("", new RescueGroupsProfileEditor.Facts(
                "Pip", PetSex.UNKNOWN, PetAgeGroup.SENIOR, "", null, null, "", "", ""))
                .getJSONObject("facts").getString("lifeStage"));
        assertTrue(DeepSeekProfileEditor.userMessage("Hi", null).getJSONObject("facts").isEmpty());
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
