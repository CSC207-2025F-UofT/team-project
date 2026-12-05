package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import entity.Pet;
import entity.PetVocabulary;
import entity.Temperament;
import use_case.browse_pets.TemperamentFilter;

class RescueGroupsVocabularyTest {
    private static List<Temperament> tags(String description) {
        return PetVocabulary.temperament(description);
    }

    @Test
    void findsGoodWithKidsAndOtherPetsInEverydayWording() {
        assertEquals(List.of(Temperament.GOOD_WITH_KIDS, Temperament.GOOD_WITH_OTHER_PETS),
                tags("Luna is great with kids. She gets along well with other cats."));
        assertEquals(List.of(Temperament.GOOD_WITH_KIDS), tags("He loves children and naps all day"));
        assertEquals(List.of(Temperament.AFFECTIONATE, Temperament.GOOD_WITH_KIDS), tags("A kid-friendly lap cat"));
        assertEquals(List.of(Temperament.GOOD_WITH_OTHER_PETS), tags("Good with dogs"));
        assertEquals(List.of(Temperament.GOOD_WITH_OTHER_PETS), tags("Fine around the resident cats"));
        assertEquals(List.of(Temperament.GOOD_WITH_KIDS), tags("They respond well to children as well as adults"));
        assertEquals(List.of(Temperament.GOOD_WITH_OTHER_PETS), tags("Does well with other cats"));
    }

    @Test
    void ignoresNegatedOrUnrelatedMentions() {
        assertEquals(List.of(), tags("She is not good with kids. He has never lived with dogs."));
        assertEquals(List.of(), tags("Please, no other cats in the home"));
        assertEquals(List.of(), tags("Our kids named her Pepper"));
    }

    @Test
    void keepsMatchingSingleWordTags() {
        assertEquals(List.of(Temperament.SHY, Temperament.PLAYFUL), tags("Shy at first. Playful later."));
    }

    @Test
    void matchesShelterSynonymsAndRespectsNegationAndWordBoundaries() {
        assertEquals(List.of(Temperament.AFFECTIONATE, Temperament.SHY, Temperament.PLAYFUL, Temperament.CALM),
                tags("A cuddly lap cat. Timid at first and sometimes hides. Loves toys. Mellow and laid-back."));
        assertEquals(List.of(Temperament.PLAYFUL), tags("She's not a lap cat, but loves toys."));
        assertEquals(List.of(), tags("On display today. Never hides. Isn't laid back."));
    }

    @Test
    void usesExplicitCoatNotesBeforeReportedCoatThenInfersFromBreed() {
        assertEquals("Long", PetVocabulary.hairLength("Short", "Tabby (long coat)"));
        assertEquals("Short", PetVocabulary.hairLength("Short", "Domestic Longhair"));
        assertEquals("Medium", PetVocabulary.hairLength("", "Domestic Medium Hair"));
        assertEquals("Short", PetVocabulary.hairLength("", "Domestic Shorthair"));
        assertEquals("Hairless", PetVocabulary.hairLength("", "Sphynx"));
        assertEquals("", PetVocabulary.hairLength("", "Tabby"));
    }

    @Test
    void aRescueCatDescribedAsGoodWithKidsShowsUpUnderThatFilter() {
        final JSONObject response = new JSONObject("""
                {
                  "data": [{"id": "8", "attributes": {"name": "Pepper",
                      "descriptionText": "Pepper is wonderful with young children."},
                    "relationships": {"orgs": {"data": {"type": "orgs", "id": "3"}}}}],
                  "included": [{"type": "orgs", "id": "3", "attributes": {"name": "Sample Rescue"}}]
                }
                """);

        final Pet cat = RescueGroupsPetMapper.read(response).get(0);

        assertTrue(new TemperamentFilter(Set.of(Temperament.GOOD_WITH_KIDS)).matches(cat));
    }
}
