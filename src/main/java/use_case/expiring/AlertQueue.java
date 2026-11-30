package use_case.expiring;

import entity.PantryItem;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Prioritized queue of pantry items expiring within 5 days.
 * Expired items (daysUntilExpiry <= 0) are placed first, ordered by largest
 * magnitude of daysUntilExpiry via Insertion Sort, followed by items expiring
 * in 1..5 days ordered from soonest to latest.
 */
public class AlertQueue {
    public static final int DEFAULT_WARNING_DAYS = 5;

    private final Deque<PantryItem> queue = new ArrayDeque<>();

    public AlertQueue() {
    }

    public AlertQueue(List<PantryItem> pantryItems) {
        rebuild(pantryItems, DEFAULT_WARNING_DAYS);
    }

    /**
     * Loops over pantry items to filter those expiring within thresholdDays
     * and rebuilds the prioritized queue.
     */
    public void rebuild(List<PantryItem> pantryItems, int thresholdDays) {
        queue.clear();

        List<PantryItem> expiredItems = new ArrayList<>();
        List<PantryItem> expiringSoonItems = new ArrayList<>();

        for (PantryItem item : pantryItems) {
            long days = item.daysUntilExpiry(LocalDate.now());
            if (days <= 0) {
                expiredItems.add(item);
            } else if (days <= thresholdDays) {
                expiringSoonItems.add(item);
            }
        }

        // Insertion Sort: expired items ordered by largest magnitude of daysUntilExpiry first
        // (e.g., -5 before -2 before 0)
        insertionSortExpiredByMagnitude(expiredItems);

        // Insertion Sort: upcoming items ordered by fewest days remaining first
        // (e.g., 1 before 3 before 5)
        insertionSortUpcomingAscending(expiringSoonItems);

        for (PantryItem expired : expiredItems) {
            queue.addLast(expired);
        }
        for (PantryItem upcoming : expiringSoonItems) {
            queue.addLast(upcoming);
        }
    }

    /**
     * Insertion Sort for expired items (daysUntilExpiry <= 0), descending by |daysUntilExpiry|.
     */
    static void insertionSortExpiredByMagnitude(List<PantryItem> expiredItems) {
        for (int i = 1; i < expiredItems.size(); i++) {
            PantryItem key = expiredItems.get(i);
            long keyMagnitude = Math.abs(key.daysUntilExpiry(LocalDate.now()));
            int j = i - 1;

            while (j >= 0 && Math.abs(expiredItems.get(j).daysUntilExpiry(LocalDate.now())) < keyMagnitude) {
                expiredItems.set(j + 1, expiredItems.get(j));
                j--;
            }
            expiredItems.set(j + 1, key);
        }
    }

    /**
     * Insertion Sort for upcoming items (1..thresholdDays), ascending by daysUntilExpiry.
     */
    static void insertionSortUpcomingAscending(List<PantryItem> upcomingItems) {
        for (int i = 1; i < upcomingItems.size(); i++) {
            PantryItem key = upcomingItems.get(i);
            long keyDays = key.daysUntilExpiry(LocalDate.now());
            int j = i - 1;

            while (j >= 0 && upcomingItems.get(j).daysUntilExpiry(LocalDate.now()) > keyDays) {
                upcomingItems.set(j + 1, upcomingItems.get(j));
                j--;
            }
            upcomingItems.set(j + 1, key);
        }
    }

    /**
     * Dequeues the highest-priority item at the front of the queue.
     */
    public PantryItem dequeue() {
        return queue.pollFirst();
    }

    /**
     * Dequeues a specific item when it is marked used or expired from the alert list.
     *
     * @return the removed PantryItem, or null if not present in the queue
     */
    public PantryItem dequeueById(String itemId) {
        Iterator<PantryItem> iterator = queue.iterator();
        while (iterator.hasNext()) {
            PantryItem current = iterator.next();
            if (current.getId().equals(itemId)) {
                iterator.remove();
                return current;
            }
        }
        return null;
    }

    public PantryItem peek() {
        return queue.peekFirst();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public List<PantryItem> getOrderedAlerts() {
        return new ArrayList<>(queue);
    }
}
