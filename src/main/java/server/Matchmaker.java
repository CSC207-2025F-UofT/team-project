package server;

public class Matchmaker {

    private static ClientHandler matchMakingHandler;

    public static void findMatch(ClientHandler clientHandler) {
        if (matchMakingHandler != null) {
            matchMakingHandler.opponent = clientHandler;
            clientHandler.opponent = matchMakingHandler;

            matchMakingHandler.status = "GAME";
            clientHandler.status = "GAME";

            matchMakingHandler.sendMessage(new Message(MessageType.MATCH_FOUND, ""));
            clientHandler.sendMessage(new Message(MessageType.MATCH_FOUND, ""));

            matchMakingHandler = null;

        } else {
            matchMakingHandler = clientHandler;
            matchMakingHandler.status = "QUEUE";
        }
    }
}
