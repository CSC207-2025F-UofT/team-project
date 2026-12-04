package server;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable{
    private static ClientHandler matchMakingHandler;
    private Socket socket;
    private BufferedWriter bufferedWriter;
    private BufferedReader bufferedReader;
    private String username;
    private ClientHandler opponent;

    // Possible statuses: HOME, GAME
    private String status;

    private void sendMessage(Message message) {
        try {
            this.bufferedWriter.write(MessageCodec.encodeMessage(message));
            this.bufferedWriter.newLine();
            this.bufferedWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private synchronized static void findMatch(ClientHandler clientHandler) {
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
        }
    }

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.username = bufferedReader.readLine();
            this.status = "HOME";
        } catch (IOException e) {
            closeEverything();
        }
    }

    private void closeEverything() {
        try {
            if (this.bufferedReader != null) {
                this.bufferedReader.close();
            }
            if (this.bufferedWriter != null) {
                this.bufferedReader.close();
            }
            if (this.socket != null) {
                this.socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while (socket.isConnected()) {
            try {
                Message message = MessageCodec.decodeMessage(bufferedReader.readLine());
                if (status.equals("HOME") && message.getType() == MessageType.QUEUE) {
                    findMatch(this);
                }
            } catch (IOException e) {
                closeEverything();
                break;
            }
        }
    }

}
