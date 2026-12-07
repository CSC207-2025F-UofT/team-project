package data_access;

import entity.Item;
import entity.Location;
import entity.Midterm;
import org.junit.jupiter.api.Test;
import use_case.midterm.MidtermInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that the game's real data files have what the Midterm from Hell
 * relies on. The rules are tested with fakes elsewhere; these tests are
 * here so that an edit to a JSON file cannot quietly break the midterm.
 */
class MidtermContentTest {

    @Test
    void theExamCentreExistsAndIsOnlyOpenOnDaysThreeAndSix() {
        JsonLocationDataAccessObject locations = new JsonLocationDataAccessObject("locations.json");

        Location examCentre = locations.getLocation(MidtermInteractor.EXAM_CENTRE_ID);

        assertNotNull(examCentre);
        assertEquals("Exam Centre", examCentre.getName());
        for (int day = 1; day <= 7; day++) {
            boolean examDay = day == 3 || day == 6;
            assertEquals(examDay, examCentre.isOpenOn(day), "Day " + day);
        }
    }

    @Test
    void theCheatSheetIsARealItem() {
        JsonItemDataAccessObject items = new JsonItemDataAccessObject("items.json");

        Item cheatSheet = items.getItem(Midterm.CHEAT_SHEET_ID);

        assertNotNull(cheatSheet);
        assertEquals("Cheat Sheet", cheatSheet.getName());
    }

    @Test
    void theCheatSheetCanBePickedUpAtBahenBeforeTheFirstMidterm() {
        JsonLocationDataAccessObject locations = new JsonLocationDataAccessObject("locations.json");

        Location bahen = locations.getLocation("bahen");

        assertTrue(bahen.getPickupItemIds().contains(Midterm.CHEAT_SHEET_ID));
        // Bahen has to be open on a day up to and including the first exam day.
        assertTrue(bahen.isOpenOn(1));
        assertTrue(bahen.isOpenOn(3));
    }
}
