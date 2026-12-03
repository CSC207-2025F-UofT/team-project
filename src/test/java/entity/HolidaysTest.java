package entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HolidaysTest {
    private static final LocalDate HOLIDAY = LocalDate.of(2026, 12, 25);
    private final Holidays holidays = new Holidays();

    @Test
    void emptyCollectionReturnsNoHolidayAndEmptyDateSet() {
        assertFalse(holidays.isHoliday(Country.CA, HOLIDAY));
        assertTrue(holidays.getHolidays(Country.CA).isEmpty());
    }

    @Test
    void lookupUsesBothCountryAndFullDateIncludingYear() {
        holidays.addHoliday(Country.CA, HOLIDAY);
        assertTrue(holidays.isHoliday(Country.CA, HOLIDAY));
        assertFalse(holidays.isHoliday(Country.US, HOLIDAY));
        assertFalse(holidays.isHoliday(Country.CA, HOLIDAY.plusYears(1)));
        assertFalse(holidays.isHoliday(Country.CA, HOLIDAY.plusDays(1)));
    }

    @Test
    void duplicateDatesAreDeduplicatedWhileDifferentYearsRemainDistinct() {
        holidays.addHoliday(Country.CA, HOLIDAY);
        holidays.addHoliday(Country.CA, HOLIDAY);
        holidays.addHoliday(Country.CA, HOLIDAY.plusYears(1));
        assertEquals(Set.of(HOLIDAY, HOLIDAY.plusYears(1)), holidays.getHolidays(Country.CA));
    }

    @Test
    void returnedSetIsIndependentFromStoredDatesInBothDirections() {
        holidays.addHoliday(Country.CA, HOLIDAY);
        Set<LocalDate> copy = holidays.getHolidays(Country.CA);
        copy.clear();
        copy.add(HOLIDAY.plusDays(1));
        assertTrue(holidays.isHoliday(Country.CA, HOLIDAY));
        assertFalse(holidays.isHoliday(Country.CA, HOLIDAY.plusDays(1)));

        holidays.addHoliday(Country.CA, HOLIDAY.plusYears(1));
        assertFalse(copy.contains(HOLIDAY.plusYears(1)));
    }

    @Test
    void changingSetReturnedForUnknownCountryDoesNotPopulateCollection() {
        Set<LocalDate> unknown = holidays.getHolidays(Country.FR);
        unknown.add(HOLIDAY);
        assertFalse(holidays.isHoliday(Country.FR, HOLIDAY));
        assertTrue(holidays.getHolidays(Country.FR).isEmpty());
    }

    @Test
    void nullKeysAndDatesArePermittedByDocumentedCollectionContract() {
        holidays.addHoliday(null, HOLIDAY);
        holidays.addHoliday(Country.CA, null);
        assertTrue(holidays.isHoliday(null, HOLIDAY));
        assertTrue(holidays.isHoliday(Country.CA, null));
        assertTrue(holidays.getHolidays(Country.CA).contains(null));
    }
}
