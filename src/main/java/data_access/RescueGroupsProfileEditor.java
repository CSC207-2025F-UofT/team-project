package data_access;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import entity.PetAgeGroup;
import entity.PetSex;
import entity.Temperament;

/** Edits the text of an imported listing, leaving its structured facts intact. */
interface RescueGroupsProfileEditor {
    Pattern NEGATION = Pattern.compile("\\b(?:not|never|no|isn['’]t|wasn['’]t|doesn['’]t)\\b");
    Pattern HEALTH = Pattern.compile(
            "\\b(?:needs?|requires?|takes?|receives?)\\s+(?:a\\s+)?(?:daily\\s+)?(?:medication|special diet)\\b",
            Pattern.CASE_INSENSITIVE);
    /** How listings usually say a cat is good with kids or other animals, since nobody writes the tag names. */
    Map<Temperament, Pattern> PHRASES = Map.of(
            Temperament.GOOD_WITH_KIDS, phrase("kids?|children|child|toddlers?"),
            Temperament.GOOD_WITH_OTHER_PETS, phrase("cats?|dogs?|pets?|animals|kitties|kittens|felines"));

    Profile edit(String organizationId, String description, Facts facts);

    static Profile locally(String organizationId, String description) {
        final List<Temperament> tags = new ArrayList<>();
        for (Temperament tag : Temperament.values()) {
            final Pattern word = PHRASES.getOrDefault(tag,
                    Pattern.compile("\\b" + tag.name().toLowerCase(Locale.ROOT) + "\\b"));
            for (String clause : description.toLowerCase(Locale.ROOT).split("[.!?;\\n]")) {
                if (word.matcher(clause).find() && !NEGATION.matcher(clause).find()) {
                    tags.add(tag);
                    break;
                }
            }
        }
        final String health = Arrays.stream(description.split("(?<=[.!?])\\s+|\\n+"))
                .map(String::strip)
                .filter(sentence -> HEALTH.matcher(sentence).find()
                        && !NEGATION.matcher(sentence.toLowerCase(Locale.ROOT)).find())
                .findFirst().orElse("");
        return new Profile(description, List.copyOf(tags), health);
    }

    /**
     * Matches phrases such as "great with kids", "gets along with other cats", "responds well to children",
     * "loves children" and "dog-friendly" for the given nouns.
     */
    private static Pattern phrase(String nouns) {
        return Pattern.compile("\\b(?:(?:good|great|gentle|fine|wonderful|ok|okay|friendly|excellent|sweet)"
                + "\\s+(?:with|around)|gets?\\s+along(?:\\s+well)?\\s+with|(?:responds?|does|do)\\s+well\\s+(?:to|with)"
                + "|(?:loves|adores|likes|enjoys))"
                + "\\s+(?:(?:other|older|younger|small|young|resident|the|all)\\s+)*(?:" + nouns + ")\\b"
                + "|\\b(?:" + nouns + ")[\\s-]friendly\\b");
    }

    record Profile(String description, List<Temperament> temperament, String healthNotes) {
    }

    /** The values the gallery filters use for this cat. A null flag means the rescue did not report it. */
    record Facts(String name, PetSex sex, PetAgeGroup ageGroup, String ageLabel, Boolean vaccinated,
                 Boolean spayedNeutered, String breed, String color, String coatLength) {
    }
}
