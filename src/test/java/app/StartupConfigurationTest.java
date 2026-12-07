package app;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupConfigurationTest {
    private static Map<String, String> fullEnvironment() {
        Map<String, String> environment = new HashMap<>();
        for (String name : AppBuilder.REQUIRED_ENVIRONMENT_VARIABLES) {
            environment.put(name, "value");
        }
        return environment;
    }

    @Test
    void nothingIsMissingWhenEveryVariableIsSet() {
        assertTrue(AppBuilder.missingVariables(fullEnvironment()).isEmpty());
    }

    @Test
    void unsetAndBlankVariablesAreAllReported() {
        Map<String, String> environment = fullEnvironment();
        environment.remove("COSMOS_KEY");
        environment.put("COSMOS_USER_CONTAINER", "  ");

        assertEquals(List.of("COSMOS_KEY", "COSMOS_USER_CONTAINER"),
                AppBuilder.missingVariables(environment));
    }

    @Test
    void emptyEnvironmentReportsEveryVariable() {
        assertEquals(AppBuilder.REQUIRED_ENVIRONMENT_VARIABLES,
                AppBuilder.missingVariables(new HashMap<>()));
    }

    @Test
    void startupMessageNamesEachMissingVariable() {
        String message = Main.missingConfigurationMessage(
                new MissingConfigurationException(List.of("COSMOS_KEY", "AZURE_FOUNDRY_API_KEY")));

        assertTrue(message.contains("COSMOS_KEY"));
        assertTrue(message.contains("AZURE_FOUNDRY_API_KEY"));
    }
}
