package home.socket;

import server.Message;
import server.MessageCodec;
import server.test.FakeClient;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String username;

    public Client(Socket socket, String username) {
        try {
            this.socket = socket;
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.username = username;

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
                        Message message = MessageCodec.decodeMessage(line);
                        System.out.println(message.getType().name() + " " + message.getPayload());
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }


//    public static void main(String[] args) throws IOException{
//        Socket socket = new Socket("localhost", 5000);
//        FakeClient client = new FakeClient(socket, "michael");
//        client.listenForMessages();
//        client.sendMessages();
//    }
}
