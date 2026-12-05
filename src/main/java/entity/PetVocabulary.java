package entity;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates rescue listing language into the vocabulary used by PawPortal. */
public final class PetVocabulary {
    private static final Pattern NEGATION = words(
            "not|never|no|(?:isn|wasn|doesn|aren|weren|don|didn|can|won|wouldn|shouldn)['’]t|cannot");
    private static final Pattern CONTRAST = words("but|however|although|though|yet");
    private static final Pattern HEALTH = words(
            "(?:needs?|requires?|takes?|receives?)\\s+(?:a\\s+)?(?:daily\\s+)?(?:medication|special diet)");
    private static final Map<Temperament, Pattern> TEMPERAMENT = Map.of(
            Temperament.AFFECTIONATE, words("affectionate|cuddly|lap[\\s-]+cats?"),
            Temperament.SHY, words("shy|timid|hides"),
            Temperament.PLAYFUL, words("playful|play|loves?\\s+(?:playing\\s+with\\s+)?toys"),
            Temperament.CALM, words("calm|mellow|laid[\\s-]+back"),
            Temperament.ENERGETIC, words("energetic"),
            Temperament.GOOD_WITH_KIDS, goodWith("kids?|children|child|toddlers?"),
            Temperament.INDEPENDENT, words("independent"),
            Temperament.GOOD_WITH_OTHER_PETS, goodWith("cats?|dogs?|pets?|animals|kitties|kittens|felines"));
    private static final Pattern COAT_NOTE = Pattern.compile("\\(([^()]*)\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern HAIRLESS = words("hairless|hair[\\s-]+less|no[\\s-]+coat");
    private static final Pattern MEDIUM_HAIR = words("medium(?:[\\s-]+length)?[\\s-]*(?:coat|hair(?:ed)?)"
            + "|semi[\\s-]*long[\\s-]*(?:coat|hair(?:ed)?)");
    private static final Pattern LONG_HAIR = words("long(?:[\\s-]+length)?[\\s-]*(?:coat|hair(?:ed)?)");
    private static final Pattern SHORT_HAIR = words("short(?:[\\s-]+length)?[\\s-]*(?:coat|hair(?:ed)?)");
    private static final Map<String, String> BREED_COATS = Map.of(
            "persian", "Long", "maine coon", "Long", "siamese", "Short", "russian blue", "Short",
            "sphynx", "Hairless", "canadian sphynx", "Hairless");

    private PetVocabulary() {
    }

    /** Finds temperament tags in affirmative clauses of a listing. */
    public static List<Temperament> temperament(String description) {
        final EnumSet<Temperament> tags = EnumSet.noneOf(Temperament.class);
        for (String sentence : description.split("[.!?;\\n]+")) {
            for (String clause : CONTRAST.split(sentence)) {
                if (!NEGATION.matcher(clause).find()) {
                    TEMPERAMENT.forEach((tag, pattern) -> {
                        if (pattern.matcher(clause).find()) {
                            tags.add(tag);
                        }
                    });
                }
            }
        }
        return List.copyOf(tags);
    }

    /** Returns the first explicit medication or diet note, using the rescue's wording. */
    public static String healthNote(String description) {
        return Arrays.stream(description.split("(?<=[.!?])\\s+|\\n+"))
                .map(String::strip)
                .filter(sentence -> HEALTH.matcher(sentence).find() && !NEGATION.matcher(sentence).find())
                .findFirst().orElse("");
    }

    /** Uses an explicit breed coat note, the reported length, or a recognized breed coat in that order. */
    public static String hairLength(String reported, String breed) {
        final Matcher notes = COAT_NOTE.matcher(breed);
        while (notes.find()) {
            final String length = coatFromWords(notes.group(1));
            if (!length.isEmpty()) {
                return length;
            }
        }
        if (!reported.isBlank()) {
            return reported.strip();
        }
        final String length = coatFromWords(breed);
        return length.isEmpty() ? BREED_COATS.getOrDefault(breed.strip().toLowerCase(Locale.ROOT), "") : length;
    }

    private static String coatFromWords(String text) {
        if (HAIRLESS.matcher(text).find()) {
            return "Hairless";
        }
        if (MEDIUM_HAIR.matcher(text).find()) {
            return "Medium";
        }
        final boolean longHair = LONG_HAIR.matcher(text).find();
        final boolean shortHair = SHORT_HAIR.matcher(text).find();
        if (longHair == shortHair) {
            return "";
        }
        return longHair ? "Long" : "Short";
    }

    private static Pattern words(String alternatives) {
        return Pattern.compile("\\b(?:" + alternatives + ")\\b", Pattern.CASE_INSENSITIVE);
    }

    private static Pattern goodWith(String nouns) {
        return words("(?:(?:good|great|gentle|fine|wonderful|ok|okay|friendly|excellent|sweet)"
                + "\\s+(?:with|around)|gets?\\s+along(?:\\s+well)?\\s+with|(?:responds?|does|do)\\s+well\\s+(?:to|with)"
                + "|(?:loves|adores|likes|enjoys))"
                + "\\s+(?:(?:other|older|younger|small|young|resident|the|all)\\s+)*(?:" + nouns + ")"
                + "|(?:" + nouns + ")[\\s-]friendly");
    }
}
