package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * A campus building the player can walk to.
 *
 * A location is open on its {@code openDays}; an empty set means every day.
 * {@code closedInBadWeather} is read from the file now and used by Story 9
 * (weather). {@code npcIds} and {@code pickupItemIds} say what is there, for
 * Stories 7 and 6.
 */
public class Location {

    private final String id;
    private final String name;
    private final String description;
    private final Set<Integer> openDays;
    private final boolean closedInBadWeather;
    private final List<String> npcIds;
    private final List<String> pickupItemIds;

    public Location(String id, String name, String description, Set<Integer> openDays,
                    boolean closedInBadWeather, List<String> npcIds, List<String> pickupItemIds) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.openDays = new TreeSet<Integer>(openDays);
        this.closedInBadWeather = closedInBadWeather;
        this.npcIds = new ArrayList<String>(npcIds);
        this.pickupItemIds = new ArrayList<String>(pickupItemIds);
    }

    /** True if the building is open on this day of the week (1 to 7). */
    public boolean isOpenOn(int day) {
        return openDays.isEmpty() || openDays.contains(day);
    }

    /**
     * @return why the building is closed on this day, for the player to read,
     *         or null if it is open
     */
    public String closedReason(int day) {
        if (isOpenOn(day)) {
            return null;
        }
        return name + " is closed today. It is only open on " + describeOpenDays() + ".";
    }

    /** "Day 3", "Days 3 and 6", "Days 1, 2 and 3". */
    private String describeOpenDays() {
        List<String> days = new ArrayList<String>();
        for (int day : openDays) {
            days.add(String.valueOf(day));
        }
        if (days.size() == 1) {
            return "Day " + days.get(0);
        }
        String allButLast = String.join(", ", days.subList(0, days.size() - 1));
        return "Days " + allButLast + " and " + days.get(days.size() - 1);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Set<Integer> getOpenDays() {
        return new TreeSet<Integer>(openDays);
    }

    public boolean isClosedInBadWeather() {
        return closedInBadWeather;
    }

    public List<String> getNpcIds() {
        return new ArrayList<String>(npcIds);
    }

    public List<String> getPickupItemIds() {
        return new ArrayList<String>(pickupItemIds);
    }
}
