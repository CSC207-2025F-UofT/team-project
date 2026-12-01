package app;

import app.demo.CastDemoGame;
import entity.Game;
import networking.server.GameServer;
import networking.server.RoomManager;
import org.java_websocket.WebSocket;

import java.util.Arrays;

public class ServerMain {
    public static void main(String[] args) {
        //Make Routers
        MessageRouter<WebSocket> lobbyRouter = new MessageRouter<>();

        //Make Room
        RoomManager roomManager = new RoomManager();

        GameServer server = new GameServer(8080, lobbyRouter, roomManager);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { server.stop(1000); }
            catch (InterruptedException exception) { Thread.currentThread().interrupt(); }
        }));
        System.out.println("Match code: MAIN. Connect two clients to port " + port + ".");
    }
}
