package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import entity.Pet;
import entity.PetAgeGroup;
import entity.PetSex;
import entity.Temperament;
import use_case.browse_pets.AgeGroupFilter;
import use_case.browse_pets.AgeRangeFilter;

class RescueGroupsPetMapperTest {
    @Test
    void readsDescriptionsRescueCreditAndNestedPhotoUrlsFromTheFeed() {
        final JSONObject response = new JSONObject("""
                {
                  "data": [{
                    "type": "animals", "id": "42",
                    "attributes": {"name": "Cocoa", "ageString": "6 months old", "coatLength": "Short",
                        "descriptionText": "She&rsquo;s&nbsp;playful.\\n\\nEnjoys &ldquo;sunbeams&rdquo;&#46;",
                        "isCurrentVaccinations": true},
                    "relationships": {
                        "orgs": {"data": {"type": "orgs", "id": "3"}},
                        "pictures": {"data": [{"type": "pictures", "id": "9"}]},
                        "colors": {"data": [{"type": "colors", "id": "4"}]}
                    }
                  }],
                  "included": [
                    {"type": "pictures", "id": "9", "attributes": {
                        "large": {"url": "https://cdn.rescuegroups.org/example/cocoa.jpg", "resolutionX": 500}}},
                    {"type": "orgs", "id": "3", "attributes": {
                        "name": "Sample Rescue", "url": "https://rescue.example.test"}},
                    {"type": "colors", "id": "4", "attributes": {"name": "Chocolate"}}
                  ]
                }
                """);

        final Pet cat = RescueGroupsPetMapper.read(response).get(0);

        assertEquals("rescuegroups:42", cat.getId());
        assertEquals("She’s playful.\n\nEnjoys “sunbeams”.", cat.getExternalListing().description());
        assertEquals("Sample Rescue", cat.getExternalListing().organization());
        assertEquals("https://rescue.example.test", cat.getExternalListing().website());
        assertEquals("https://cdn.rescuegroups.org/example/cocoa.jpg", cat.getPhotoPath());
        assertEquals("Chocolate", cat.getProfileDetails().getColor());
        assertEquals("Short", cat.getProfileDetails().getHairLength());
        assertEquals("6 months old", cat.getExternalListing().ageLabel());
        assertTrue(new AgeRangeFilter(0, 0).matches(cat));
        assertTrue(cat.getExternalListing().vaccinated());
        assertNull(cat.getExternalListing().spayedNeutered());
    }

    @Test
    void excludesUnattributedAndPendingListingsAndKeepsUnknownAgesOutOfTheKittenFilter() {
        final JSONObject response = new JSONObject("""
                {
                  "data": [
                    {"id": "1", "attributes": {"name": "Pip"}},
                    {"id": "2", "attributes": {"name": "Juniper", "isAdoptionPending": true},
                      "relationships": {"orgs": {"data": [{"type": "orgs", "id": "3"}]}}},
                    {"id": "3", "attributes": {"name": "Clove", "descriptionText": "A visit is pending."},
                      "relationships": {"orgs": {"data": [{"type": "orgs", "id": "3"}]}}},
                    {"id": "4", "attributes": {"name": "Violet", "ageGroup": "Adult"},
                      "relationships": {"orgs": {"data": [{"type": "orgs", "id": "3"}]}}},
                    {"id": "5", "attributes": {"name": "Coming&nbsp;Soon: Fern"},
                      "relationships": {"orgs": {"data": [{"type": "orgs", "id": "3"}]}}},
                    {"id": "6", "attributes": {"name": "Basil (PENDING)", "isAdoptionPending": false},
                      "relationships": {"orgs": {"data": [{"type": "orgs", "id": "3"}]}}}
                  ],
                  "included": [{"type": "orgs", "id": "3", "attributes": {"name": "Sample Rescue"}}]
                }
                """);

        final List<Pet> cats = RescueGroupsPetMapper.read(response);

        assertEquals(List.of("Clove", "Violet"), cats.stream().map(Pet::getName).toList());
        assertEquals("Age not listed", cats.get(0).getExternalListing().ageLabel());
        assertFalse(new AgeRangeFilter(0, 0).matches(cats.get(0)));
        assertTrue(new AgeGroupFilter(PetAgeGroup.ADULT).matches(cats.get(1)));
    }

    @Test
    void givesTheEditorTheFilterValuesAndShowsTheEditedAbout() {
        final JSONObject response = new JSONObject("""
                {
                  "data": [{
                    "id": "7",
                    "attributes": {"name": "Mochi", "sex": "Female", "ageGroup": "Young", "ageString": "2 years old",
                        "breedString": "Tabby", "colorDetails": "Brown", "coatLength": "Medium",
                        "isAltered": true, "descriptionText": "Mochi is a playful senior boy."},
                    "relationships": {"orgs": {"data": {"type": "orgs", "id": "3"}}}
                  }],
                  "included": [{"type": "orgs", "id": "3", "attributes": {"name": "Sample Rescue"}}]
                }
                """);
        final List<RescueGroupsProfileEditor.Facts> seen = new ArrayList<>();

        final Pet cat = RescueGroupsPetMapper.read(response, (organizationId, description, facts) -> {
            seen.add(facts);
            return new RescueGroupsProfileEditor.Profile("Mochi is a playful young girl.",
                    List.of(Temperament.PLAYFUL), "");
        }).get(0);

        assertEquals(List.of(new RescueGroupsProfileEditor.Facts("Mochi", PetSex.FEMALE, PetAgeGroup.YOUNG,
                "2 years old", null, true, "Tabby", "Brown", "Medium")), seen);
        assertEquals("Mochi is a playful young girl.", cat.getExternalListing().description());
        assertEquals(List.of(Temperament.PLAYFUL), cat.getTemperamentTags());
    }

    @Test
    void stripsWebsiteUrlsAndDecodesRepeatedEntitiesInDescriptions() {
        assertEquals("Loves naps.\n\nSlow & gentle.",
                RescueGroupsDescription.clean("Loves&nbsp;naps.\nhttps://example.test/adopt\n\nSlow &amp;amp; gentle."));
    }

    @Test
    void putsBackLineBreaksThatTheFeedDropped() {
        assertEquals("Meet Lucifer!\nLucifer is shy.\nHe likes Mr. Smith and U.S. rescues.",
                RescueGroupsDescription.clean("Meet Lucifer!Lucifer is shy.He likes Mr. Smith and U.S. rescues."));
    }

    @Test
    void repairsMisencodedPunctuationAndRemovesStrayControlCharacters() {
        final String punctuation = "– she’s playful.";
        final String misencoded = new String(punctuation.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);

        assertEquals("Café – she’s playful.\n\nPurrs. 🐾", RescueGroupsDescription.clean(
                "Café " + misencoded + "\n\nPurrs.\u0080 \u200B🐾\uFFFD"));
    }
}
