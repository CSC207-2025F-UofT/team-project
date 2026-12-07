package home.socket;

import home.interface_adapter.start_game.StartGameController;
import server.Message;
import server.MessageCodec;
import server.MessageType;
import server.test.FakeClient;

import javax.swing.*;
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String username;
    private StartGameController startGameController;

    public Client(Socket socket) {
        try {
            this.socket = socket;
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.username = "we haven't set this up yet";
            bufferedWriter.write(username);
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(Message message) {
        try {
            if (socket.isConnected()) {
                bufferedWriter.write(MessageCodec.encodeMessage(message));
                bufferedWriter.newLine();
                bufferedWriter.flush();
            } else {
                System.out.println("socket not connected buddy");
            }
        } catch (IOException e) {

        }
    }

    public void listenForMessages() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while(socket.isConnected()) {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            break;
                        }
                        Message message = MessageCodec.decodeMessage(line);
                        System.out.println(message.getType().name() + " " + message.getPayload());

                        if (message.getType() == MessageType.MATCH_FOUND) {
                            SwingUtilities.invokeLater(()->startGameController.startGame());
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setStartGameController(StartGameController startGameController) {
        this.startGameController = startGameController;
    }
}
