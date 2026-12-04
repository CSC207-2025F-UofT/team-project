package data_access;

import java.net.URI;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.ExternalPetListing;
import entity.Pet;
import entity.PetAgeGroup;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;

/** Translates JSON:API animal records and their included relationships into pet profiles. */
final class RescueGroupsPetMapper {
    private static final Pattern REPORTED_AGE =
            Pattern.compile("\\b([0-9]{1,3})\\s*(years?|yrs?|months?|mos?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern UNAVAILABLE_NAME = Pattern.compile(
            "\\b(?:coming[\\s_\\p{Pd}]+soon|pending|not[\\s_\\p{Pd}]+(?:yet[\\s_\\p{Pd}]+)?available)\\b",
            Pattern.CASE_INSENSITIVE);

    private RescueGroupsPetMapper() {
    }

    static List<Pet> read(JSONObject response) {
        return read(response, (organizationId, description, facts) ->
                RescueGroupsProfileEditor.locally(organizationId, description));
    }

    static List<Pet> read(JSONObject response, RescueGroupsProfileEditor editor) {
        final Map<String, JSONObject> included = new HashMap<>();
        for (Object value : response.optJSONArray("included", new JSONArray())) {
            if (value instanceof JSONObject record) {
                included.put(recordKey(record), record.optJSONObject("attributes", new JSONObject()));
            }
        }

        final List<Pet> pets = new ArrayList<>();
        for (Object value : response.getJSONArray("data")) {
            if (value instanceof JSONObject animal) {
                final Pet pet = toPet(animal, included, editor);
                if (pet != null) {
                    pets.add(pet);
                }
            }
        }
        return pets;
    }

    private static Pet toPet(JSONObject animal, Map<String, JSONObject> included, RescueGroupsProfileEditor editor) {
        final JSONObject pet = animal.optJSONObject("attributes", new JSONObject());
        final JSONObject relationships = animal.optJSONObject("relationships", new JSONObject());
        final JSONObject organization = related(relationships, "orgs", included).stream()
                .findFirst().orElseGet(JSONObject::new);
        final String name = RescueGroupsDescription.clean(pet.optString("name"));
        final String rescue = organization.optString("name").strip();
        final String id = animal.optString("id").strip();
        if (id.isEmpty() || name.isEmpty() || rescue.isEmpty() || pet.optBoolean("isAdoptionPending")
                || UNAVAILABLE_NAME.matcher(name).find()) {
            return null;
        }

        final int age = ageInYears(pet.optString("birthDate"), pet.optString("ageString"));
        final String ageLabel = firstText(pet.optString("ageString"), yearsLabel(age), pet.optString("ageGroup"),
                "Age not listed");
        final Boolean vaccinated = reportedFlag(pet, "isCurrentVaccinations");
        final Boolean altered = reportedFlag(pet, "isAltered");
        final PetAgeGroup ageGroup = ageGroup(pet.optString("ageGroup"), age);
        final String color = firstText(pet.optString("colorDetails"),
                related(relationships, "colors", included).stream()
                        .findFirst().map(record -> record.optString("name")).orElse(""));
        final PetProfileDetails details = new PetProfileDetails(color, pet.optString("coatLength"),
                reportedFlag(pet, "isMicrochipped"));
        final String breed = firstText(pet.optString("breedString"), pet.optString("breedPrimary"),
                "Breed not listed");
        final PetSex sex = sex(pet.optString("sex"));
        final String description = firstText(RescueGroupsDescription.clean(pet.optString("descriptionText")),
                RescueGroupsDescription.clean(pet.optString("summary")));
        final RescueGroupsProfileEditor.Facts facts = new RescueGroupsProfileEditor.Facts(name, sex, ageGroup,
                ageLabel, vaccinated, altered, breed, details.getColor(), details.getHairLength());
        final RescueGroupsProfileEditor.Profile profile =
                editor.edit(organizationId(relationships), description, facts);
        final ExternalPetListing source = new ExternalPetListing(rescue, webUrl(organization.optString("url")),
                profile.description(), ageLabel, age >= 0, ageGroup, vaccinated, altered);
        final String reportedHealth = RescueGroupsDescription.clean(pet.optString("specialNeedsDetails"));
        final String healthNotes = String.join(" · ", List.of(reportedHealth, profile.healthNotes()).stream()
                .filter(note -> !note.isBlank()).distinct().toList());
        return new Pet("rescuegroups:" + id, name, Species.CAT, breed, Math.max(age, 0), sex,
                profile.temperament(),
                firstText(healthNotes, pet.optBoolean("isSpecialNeeds") ? "Special needs reported" : ""),
                false, Boolean.TRUE.equals(vaccinated), Boolean.TRUE.equals(altered), null,
                photo(pet, related(relationships, "pictures", included)), PetStatus.AVAILABLE, details, source);
    }

    private static String organizationId(JSONObject relationships) {
        final Object data = relationships.optJSONObject("orgs", new JSONObject()).opt("data");
        if (data instanceof JSONObject link) {
            return link.optString("id");
        }
        if (data instanceof JSONArray links && links.length() == 1 && links.optJSONObject(0) != null) {
            return links.getJSONObject(0).optString("id");
        }
        return "";
    }

    private static List<JSONObject> related(JSONObject relationships, String type, Map<String, JSONObject> included) {
        final Object data = relationships.optJSONObject(type, new JSONObject()).opt("data");
        final List<JSONObject> values = new ArrayList<>();
        if (data instanceof JSONArray links) {
            for (Object link : links) {
                if (link instanceof JSONObject reference) {
                    addRelated(reference, included, values);
                }
            }
        } else if (data instanceof JSONObject reference) {
            addRelated(reference, included, values);
        }
        return values;
    }

    private static void addRelated(JSONObject link, Map<String, JSONObject> included, List<JSONObject> values) {
        final JSONObject record = included.get(recordKey(link));
        if (record != null) {
            values.add(record);
        }
    }

    private static String recordKey(JSONObject record) {
        return record.optString("type") + "/" + record.optString("id");
    }

    private static String photo(JSONObject pet, List<JSONObject> pictures) {
        pictures.sort(Comparator.comparingInt(picture -> picture.optInt("order", Integer.MAX_VALUE)));
        for (JSONObject picture : pictures) {
            final String url = firstText(pictureUrl(picture, "large"), pictureUrl(picture, "small"),
                    pictureUrl(picture, "original"));
            if (!url.isEmpty()) {
                return url;
            }
        }
        return photoUrl(pet.optString("pictureThumbnailUrl"));
    }

    private static String pictureUrl(JSONObject picture, String size) {
        final JSONObject image = picture.optJSONObject(size);
        return photoUrl(image == null ? picture.optString(size) : image.optString("url"));
    }

    private static String photoUrl(String value) {
        final String url = webUrl(value);
        return url.startsWith("https://") ? url : "";
    }

    private static String webUrl(String value) {
        try {
            final URI uri = URI.create(value.strip());
            if (uri.getHost() != null && uri.getUserInfo() == null
                    && ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
                return uri.toASCIIString();
            }
        } catch (IllegalArgumentException exception) {
            // The listing may contain a missing or malformed URL.
        }
        return "";
    }

    private static int ageInYears(String birthDate, String reportedAge) {
        if (!birthDate.isBlank()) {
            try {
                final LocalDate birthday = LocalDate.parse(birthDate.split("T", 2)[0]);
                final LocalDate today = LocalDate.now();
                if (!birthday.isAfter(today)) {
                    return Period.between(birthday, today).getYears();
                }
            } catch (DateTimeParseException exception) {
                // Fall back to the age supplied by the rescue.
            }
        }
        final Matcher matcher = REPORTED_AGE.matcher(reportedAge);
        if (matcher.find()) {
            final int amount = Integer.parseInt(matcher.group(1));
            return matcher.group(2).toLowerCase(Locale.ROOT).startsWith("m") ? amount / 12 : amount;
        }
        return -1;
    }

    private static String yearsLabel(int age) {
        if (age < 0) {
            return "";
        }
        return age == 1 ? "1 year old" : age + " years old";
    }

    private static PetAgeGroup ageGroup(String reportedGroup, int age) {
        return switch (reportedGroup.strip().toLowerCase(Locale.ROOT)) {
            case "baby", "kitten" -> PetAgeGroup.KITTEN;
            case "young" -> PetAgeGroup.YOUNG;
            case "adult" -> PetAgeGroup.ADULT;
            case "senior" -> PetAgeGroup.SENIOR;
            default -> PetAgeGroup.fromYears(age);
        };
    }

    private static PetSex sex(String sex) {
        return switch (sex.toLowerCase(Locale.ROOT)) {
            case "female" -> PetSex.FEMALE;
            case "male" -> PetSex.MALE;
            default -> PetSex.UNKNOWN;
        };
    }

    private static Boolean reportedFlag(JSONObject pet, String key) {
        return pet.opt(key) instanceof Boolean value ? value : null;
    }

    private static String firstText(String... choices) {
        for (String choice : choices) {
            if (!choice.isBlank()) {
                return choice.strip();
            }
        }
        return "";
    }
}
