package UseCases.Core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashMap;
import org.junit.Test;

public class UserQuestionnaireDataTest {
    @Test
    public void constructorsAndAccessorsExposeQuestionnaireData() {
        UserQuestionnaireData empty = new UserQuestionnaireData("alice");
        assertEquals("alice", empty.getUsername());
        assertTrue(empty.getData().isEmpty());
        assertNull(empty.getData("workHabit"));

        HashMap<String, Object> initialData = new HashMap<>();
        initialData.put("workHabit", "quiet");
        UserQuestionnaireData populated = new UserQuestionnaireData("bob", initialData);
        assertEquals("bob", populated.getUsername());
        assertSame(initialData, populated.getData());
        assertEquals("quiet", populated.getData("workHabit"));
    }

    @Test
    public void updateDataReportsNewKeysAndReplacesExistingValues() {
        UserQuestionnaireData data = new UserQuestionnaireData("alice");

        assertTrue(data.updateData("workHabit", "quiet"));
        assertEquals("quiet", data.getData("workHabit"));
        assertFalse(data.updateData("workHabit", "collaborative"));
        assertEquals("collaborative", data.getData("workHabit"));
    }

    @Test
    public void builderBuildsARecordWithAllSevenAnswers() {
        UserQuestionnaireData data = completeBuilder().build();

        assertEquals("alice", data.getUsername());
        assertEquals(7, data.getData().size());
        assertEquals("focused", data.getData("workHabit"));
        assertEquals("tea", data.getData("favDrink"));
        assertEquals("reading", data.getData("eveningHabit"));
        assertEquals("travel", data.getData("favConvo"));
        assertEquals("Japan", data.getData("favDestination"));
        assertEquals("early", data.getData("sleepHabit"));
        assertEquals("together", data.getData("milkCereal"));
    }

    @Test
    public void builderRejectsEachMissingRequiredAnswer() {
        String[] fields = {
            "workHabit", "favDrink", "eveningHabit", "favConvo",
            "favDestination", "sleepHabit", "milkCereal"
        };
        for (String missing : fields) {
            try {
                builderMissing(missing).build();
                fail("Expected the missing " + missing + " answer to be rejected.");
            } catch (IllegalStateException expected) {
                assertEquals(missing + " is null", expected.getMessage());
            }
        }
    }

    private static UserQuestionnaireData.UserQuestionnaireDataBuilder completeBuilder() {
        return new UserQuestionnaireData.UserQuestionnaireDataBuilder("alice")
                .setWorkHabit("focused")
                .setFavDrink("tea")
                .setEveningHabit("reading")
                .setFavConvo("travel")
                .setFavDestination("Japan")
                .setSleepHabit("early")
                .setMilkCereal("together");
    }

    private static UserQuestionnaireData.UserQuestionnaireDataBuilder builderMissing(String missing) {
        UserQuestionnaireData.UserQuestionnaireDataBuilder builder =
                new UserQuestionnaireData.UserQuestionnaireDataBuilder("alice");
        if (!"workHabit".equals(missing)) {
            builder.setWorkHabit("focused");
        }
        if (!"favDrink".equals(missing)) {
            builder.setFavDrink("tea");
        }
        if (!"eveningHabit".equals(missing)) {
            builder.setEveningHabit("reading");
        }
        if (!"favConvo".equals(missing)) {
            builder.setFavConvo("travel");
        }
        if (!"favDestination".equals(missing)) {
            builder.setFavDestination("Japan");
        }
        if (!"sleepHabit".equals(missing)) {
            builder.setSleepHabit("early");
        }
        if (!"milkCereal".equals(missing)) {
            builder.setMilkCereal("together");
        }
        return builder;
    }
}
