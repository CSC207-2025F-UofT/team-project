package app;

import data_access.LlmTerrainSource;
import data_access.OfflineTerrainSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class AppBuilderTest {

    @Test
    void fallsBackToTheOfflineSourceWithNoApiKey() {
        assertInstanceOf(OfflineTerrainSource.class, AppBuilder.terrainSource(null));
        assertInstanceOf(OfflineTerrainSource.class, AppBuilder.terrainSource(""));
        assertInstanceOf(OfflineTerrainSource.class, AppBuilder.terrainSource("   "));
    }

    @Test
    void routesToOpenRouterWhenAnApiKeyIsConfigured() {
        assertInstanceOf(LlmTerrainSource.class, AppBuilder.terrainSource("sk-test-key"));
    }
}
