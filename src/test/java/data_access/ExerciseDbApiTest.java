package data_access;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExerciseDbApiTest {

    @Test
    void testSearchExercises() {
        ExerciseDbApi api = new ExerciseDbApi();

        List<String> results = api.searchExercises("bench");

        assertFalse(results.isEmpty());
    }

    @Test
    void testInvalidSearch() {
        ExerciseDbApi api = new ExerciseDbApi();

        assertTrue(api.searchExercises(null).isEmpty());
        assertTrue(api.searchExercises("").isEmpty());
        assertTrue(api.searchExercises("   ").isEmpty());
    }

    @Test
    void testParseExerciseNames() {
        ExerciseDbApi api = new ExerciseDbApi();

        String json = "{\n" +
                      "    \"success\": true,\n" +
                      "    \"data\": [\n" +
                      "        {\"name\": \"Bench Press\"},\n" +
                      "        {\"name\": \"Squat\"},\n" +
                      "        {\"name\": \"Cable Fly\"}\n" +
                      "    ]\n" +
                      "}\n";

        List<String> names = api.getResponseNames(json);

        assertEquals(
                List.of("Bench Press", "Squat", "Cable Fly"),
                names
        );
    }
}
