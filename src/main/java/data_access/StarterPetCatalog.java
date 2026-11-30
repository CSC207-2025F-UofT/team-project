package data_access;

import java.util.List;

import entity.Pet;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import entity.Temperament;

/** Supplies the starter listings for a new PawPortal catalog. */
public final class StarterPetCatalog {
    private StarterPetCatalog() {
    }

    /** Returns new listing instances for an empty catalog. */
    public static List<Pet> createPets() {
        final Pet piggy = new Pet("adoptapet-48129404", "Piggy- CP", Species.CAT, "Snowshoe", 8, PetSex.FEMALE,
                List.of(Temperament.AFFECTIONATE), "Piggy can get stressed during travel and vet visits.",
                false, true, true, null, "classpath:/listing-photos/piggy-cp.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown or Chocolate (Mostly)", "Short", true));

        final Pet olivia = new Pet("adoptapet-49053181", "Olivia", Species.CAT, "Domestic Shorthair", 4,
                PetSex.FEMALE, List.of(Temperament.AFFECTIONATE, Temperament.PLAYFUL),
                "Olivia's rescue listing describes a prescription diet and a supplement for litter-box issues.",
                false, true, true, null, "classpath:/listing-photos/olivia.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black & White or Tuxedo", "Short", null));

        final Pet minerva = new Pet("adoptapet-49119242", "Minerva", Species.CAT, "Domestic Shorthair", 11,
                PetSex.FEMALE, List.of(Temperament.AFFECTIONATE, Temperament.CALM), "",
                false, true, true, null, "classpath:/listing-photos/minerva.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Calico or Dilute Calico", "Short", null));

        final Pet fenton = new Pet("adoptapet-47909159", "Fenton", Species.CAT, "Domestic Shorthair", 10,
                PetSex.MALE, List.of(Temperament.CALM, Temperament.AFFECTIONATE),
                "The rescue lists daily medication for hyperthyroidism and a special diet for kidney disease.",
                true, true, true, null, "classpath:/listing-photos/fenton.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown Tabby", "Short", null));

        final Pet normaJean = new Pet("adoptapet-49532165", "Norma Jean", Species.CAT, "Domestic Shorthair", 1,
                PetSex.FEMALE, List.of(Temperament.PLAYFUL, Temperament.INDEPENDENT), "",
                false, true, true, null, "classpath:/listing-photos/norma-jean.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Orange or Red Tabby", "Short", null));

        final Pet noelle = new Pet("adoptapet-47816517", "Noelle", Species.CAT, "Domestic Mediumhair", 1,
                PetSex.FEMALE, List.of(Temperament.PLAYFUL, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/noelle.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black & White or Tuxedo", "Medium", null));

        final Pet duchess = new Pet("adoptapet-49000329", "Duchess", Species.CAT, "Domestic Shorthair", 10,
                PetSex.FEMALE, List.of(Temperament.SHY), "",
                false, true, true, null, "classpath:/listing-photos/duchess.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Calico or Dilute Calico", "Short", true));

        final Pet meela = new Pet("adoptapet-49998903", "Meela", Species.CAT, "Domestic Shorthair", 0,
                PetSex.FEMALE, List.of(Temperament.PLAYFUL, Temperament.AFFECTIONATE), "",
                false, true, true, null, "classpath:/listing-photos/meela.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown Tabby", "Short", null));

        final Pet phoenix = new Pet("adoptapet-49126865", "Phoenix", Species.CAT, "Calico", 4,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.CALM),
                "Phoenix has had all her teeth removed, according to the rescue.",
                false, true, true, null, "classpath:/listing-photos/phoenix.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Calico or Dilute Calico", "", null));

        final Pet kiwi = new Pet("adoptapet-45856922", "Kiwi", Species.CAT, "Domestic Shorthair", 2,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/kiwi.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black (Mostly)", "Short", null));

        final Pet shiloh = new Pet("adoptapet-46418939", "Shiloh", Species.CAT, "Domestic Shorthair", 3,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/shiloh.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black & White or Tuxedo", "Short", null));

        final Pet fonzie = new Pet("adoptapet-38173874", "Fonzie", Species.CAT, "Domestic Shorthair", 5,
                PetSex.MALE, List.of(Temperament.AFFECTIONATE, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/fonzie.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Orange or Red (Mostly)", "Short", null));

        final Pet cooper = new Pet("adoptapet-47758843", "Cooper", Species.CAT, "Domestic Longhair", 5,
                PetSex.MALE, List.of(Temperament.SHY, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/cooper.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black (Mostly)", "Long", null));

        final Pet bailey = new Pet("ntcr-21607232", "Bailey", Species.CAT, "Domestic Longhair", 5,
                PetSex.MALE, List.of(Temperament.SHY, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/bailey.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown Tabby", "Long", null));

        final Pet casey = new Pet("ntcr-15072817", "Casey", Species.CAT, "Domestic Longhair", 7,
                PetSex.MALE, List.of(Temperament.PLAYFUL, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/casey.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Gray Tabby", "Long", null));

        final Pet grover = new Pet("ntcr-18547072", "Grover", Species.CAT, "Domestic Shorthair", 6,
                PetSex.MALE, List.of(Temperament.PLAYFUL, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/grover.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown Tabby and White", "Short", null));

        final Pet hobo = new Pet("ntcr-18437616", "Hobo", Species.CAT, "Domestic Shorthair", 10,
                PetSex.MALE, List.of(Temperament.PLAYFUL, Temperament.ENERGETIC), "",
                false, true, true, null, "classpath:/listing-photos/hobo.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black & White or Tuxedo", "Short", null));

        final Pet hope = new Pet("ntcr-22403457", "Hope", Species.CAT, "Domestic Shorthair", 1,
                PetSex.FEMALE, List.of(Temperament.AFFECTIONATE, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/hope.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Gray and White", "Short", null));

        final Pet inky = new Pet("ntcr-20256040", "Inky", Species.CAT, "Domestic Shorthair", 3,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/inky.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black (All)", "Short", null));

        final Pet lucy = new Pet("ntcr-22794785", "Lucy", Species.CAT, "Domestic Shorthair", 2,
                PetSex.FEMALE, List.of(Temperament.CALM, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/lucy.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Gray Tabby", "Short", null));

        final Pet frankie = new Pet("ntcr-17724652", "Frankie", Species.CAT, "Domestic Shorthair", 7,
                PetSex.MALE, List.of(Temperament.SHY, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/frankie.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Brown Tabby", "Short", null));

        final Pet gabby = new Pet("ntcr-21991748", "Gabby", Species.CAT, "Domestic Longhair", 1,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.PLAYFUL), "",
                false, true, true, null, "classpath:/listing-photos/gabby.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Tabby", "Long", null));

        final Pet roxy = new Pet("ntcr-22048778", "Roxy", Species.CAT, "Domestic Longhair", 2,
                PetSex.FEMALE, List.of(Temperament.SHY, Temperament.GOOD_WITH_OTHER_PETS), "",
                false, true, true, null, "classpath:/listing-photos/roxy.jpg", PetStatus.AVAILABLE,
                new PetProfileDetails("Black (Mostly)", "Long", null));

        return List.of(piggy, olivia, minerva, fenton, normaJean, noelle, duchess, meela, phoenix, kiwi, shiloh,
                fonzie, cooper, bailey, casey, grover, hobo, hope, inky, lucy, frankie, gabby, roxy);
    }
}
