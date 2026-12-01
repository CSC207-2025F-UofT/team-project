package app;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import data_access.llm.LlmHttpReply;
import data_access.llm.LlmOpponentProviders;
import data_access.llm.LlmProvider;
import data_access.llm.LlmProviders;
import entity.Action;
import entity.ActionType;
import entity.BotProfile;
import entity.DecisionContext;
import interface_adapter.configure_bot.ProviderSettingsController;
import interface_adapter.configure_bot.ProviderSettingsPresenter;
import interface_adapter.configure_bot.ProviderSettingsViewModel;
import use_case.configure_bot.ProviderSettingsInteractor;
import use_case.opponent_action.OpponentUnavailableException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LlmProviderExtensionTest {
    @Test
    void additionalProviderUsesItsOwnCredentialHeaderModelAndResponseFormat(@TempDir Path directory) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/decide/test-model", exchange -> {
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                boolean accepted = "Bearer test-token".equals(exchange.getRequestHeaders().getFirst("Authorization"))
                        && "CHECK".equals(body);
                byte[] reply = "{\"play\":{\"action\":\"CHECK\"}}".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(accepted ? 200 : 400, reply.length);
                exchange.getResponseBody().write(reply);
            }
            finally {
                exchange.close();
            }
        });
        server.start();
        try {
            Files.writeString(directory.resolve("llm.properties"), "fixture.model=test-model\n");
            LlmProvider fixture = new FixtureProvider("http://127.0.0.1:" + server.getAddress().getPort());
            LlmOpponentProviders opponents = new LlmOpponentProviders(List.of(LlmProviders.anthropic(), fixture),
                    directory);
            ProviderSettingsViewModel model = new ProviderSettingsViewModel();
            ProviderSettingsController settings = new ProviderSettingsController(new ProviderSettingsInteractor(
                    opponents, new ProviderSettingsPresenter(model)));
            settings.load();
            assertEquals(List.of("Anthropic", "Fixture"), model.getState().providerNames());
            settings.selectProvider("Fixture");
            assertEquals("Fixture", model.getState().selectedProvider());
            assertEquals("fixture", Files.readString(directory.resolve("llm-provider")));
            settings.useKey("Fixture", "test-token".toCharArray(), false);
            DecisionContext context = new DecisionContext(List.of(), List.of(), 20, 0,
                    List.of(ActionType.CHECK), 0, 0, 0.5);
            assertEquals(Action.check(), opponents.decide(context, new BotProfile("Balanced", 0.5)));
        }
        finally {
            server.stop(0);
        }
    }

    private static final class FixtureProvider extends LlmProvider {
        FixtureProvider(String baseUrl) {
            super("fixture", "Fixture", baseUrl, "default-model");
        }

        @Override
        public String endpoint(String baseUrl, String model) {
            return baseUrl + "/decide/" + model;
        }

        @Override
        public Map<String, String> headers(String apiKey) {
            return Map.of("Authorization", "Bearer " + apiKey);
        }

        @Override
        public String requestBody(String model, String systemPrompt, String userMessage, List<ActionType> actions) {
            return actions.get(0).name();
        }

        @Override
        public String answerText(LlmHttpReply reply) throws OpponentUnavailableException {
            return reply.readMessage().getJSONObject("play").toString();
        }
    }
}
