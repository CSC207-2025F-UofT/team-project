package app;

import app.demo.CastDemoGame;
import networking.server.GameServer;
import usecase.startgame.StartGameInteractor;

import java.util.Arrays;

public class ServerMain {
    public static void main(String[] args) {
        int port = Arrays.stream(args).filter(arg -> arg.startsWith("--port="))
                .mapToInt(arg -> Integer.parseInt(arg.substring(7))).findFirst().orElse(8080);
        ServerAppBuilder builder = new ServerAppBuilder();
        if (Arrays.asList(args).contains("--cast-demo")) {
            builder.addMatch("MAIN", CastDemoGame.createResponseDemo());
        } else {
            builder.addMatch("MAIN", StartGameInteractor.createMatch("Player 1", "Player 2"));
        }
        GameServer server = builder.build(port);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { server.stop(1000); }
            catch (InterruptedException exception) { Thread.currentThread().interrupt(); }
        }));
        System.out.println("Host or join from the client menu. Listening on port " + port + ".");
    }
}
