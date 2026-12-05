package use_case.open_world_map;

import entities.DishStamp;
import entities.PlaceType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;
import use_case.DishData;

/** A snapshot of one country's stamps, in the order recorded in the passport. */
public final class CountryStampSummary {
    public static final CountryStampSummary UNTRIED = new CountryStampSummary(List.of());

    public final List<Stamp> stamps;
    public final OptionalDouble averageRating;
    public final Optional<LocalDate> firstTriedDate;
    public final Optional<LocalDate> lastTriedDate;

    CountryStampSummary(List<DishStamp> records) {
        stamps = records.stream().map(Stamp::new).collect(Collectors.toUnmodifiableList());
        averageRating = records.stream().mapToInt(DishStamp::getRating).average();
        firstTriedDate = records.stream().map(DishStamp::getDate).min(LocalDate::compareTo);
        lastTriedDate = records.stream().map(DishStamp::getDate).max(LocalDate::compareTo);
    }

    public int getStampCount() {
        return stamps.size();
    }

    /** One stamp, as the map's side panel needs it. */
    public static final class Stamp {
        public final String id;
        public final DishData dish;
        public final LocalDate date;
        public final PlaceType placeType;
        public final int rating;
        public final String notes;
        public final String restaurantName;

        private Stamp(DishStamp stamp) {
            id = stamp.getId();
            dish = new DishData(stamp.getDish());
            date = stamp.getDate();
            placeType = stamp.getPlaceType();
            rating = stamp.getRating();
            notes = stamp.getNotes();
            restaurantName = stamp.getRestaurantName();
        }
    }
}
