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

    @Test
    void testGetResponseInstructions() {
        ExerciseDbApi api = new ExerciseDbApi();

        String json = "{\n" +
                "  \"data\": {\n" +
                "    \"name\": \"Bench Press\",\n" +
                "    \"instructions\": [\n" +
                "      \"Lie on the bench\",\n" +
                "      \"Lower the bar\",\n" +
                "      \"Press the bar upward\"\n" +
                "    ]\n" +
                "  }\n" +
                "}";

        List<String> instructions =
                api.getResponseInstructions(json);

        assertEquals(
                List.of(
                        "Lie on the bench",
                        "Lower the bar",
                        "Press the bar upward"
                ),
                instructions
        );
    }

    @Test
    void testInstructionsNotFound() {
        ExerciseDbApi api = new ExerciseDbApi();

        String json = "{\n" +
                "  \"data\": {\n" +
                "    \"name\": \"Bench Press\"\n" +
                "  }\n" +
                "}";

        List<String> instructions = api.getResponseInstructions(json);

        assertTrue(instructions.isEmpty());
    }

    @Test
    void testGetExerciseInstructions() {
        ExerciseDbApi api = new ExerciseDbApi();

        List<String> instructions =
                api.getExerciseInstructions("dumbbell bench squat");

        assertFalse(instructions.isEmpty());
    }
}
