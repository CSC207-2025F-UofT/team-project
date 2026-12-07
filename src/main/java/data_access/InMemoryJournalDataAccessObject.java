package data_access;

import entity.JournalEntry;
import use_case.journal.JournalGateway;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryJournalDataAccessObject implements JournalGateway {

    private final Map<String, JournalEntry> entries = new HashMap<>();

    @Override
    public void save(JournalEntry entry) {
        entries.put(key(entry.getTripId(), entry.getDate()), entry);
    }

    @Override
    public JournalEntry findByTripAndDate(String tripId, LocalDate date) {
        return entries.get(key(tripId, date));
    }

    @Override
    public List<JournalEntry> findByTripId(String tripId) {
        List<JournalEntry> result = new ArrayList<>();

        for (JournalEntry entry : entries.values()) {
            if (entry.getTripId().equals(tripId)) {
                result.add(entry);
            }
        }

        return result;
    }

    private static String key(String tripId, LocalDate date) {
        return tripId + "|" + date;
    }
}
