package entity;

/** Details reported by an outside rescue for a read-only pet listing. */
public record ExternalPetListing(String organization, String website, String description, String ageLabel,
                                 boolean knownAge, PetAgeGroup ageGroup, Boolean vaccinated, Boolean spayedNeutered) {
}
