package app;

import home.socket.Client;

import javax.swing.*;
import java.io.IOException;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws IOException {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addRegisterView()
                .addConfirmEmailView()
                .addForgotPasswordView()
                .addResetPasswordView()
                .addHomeView()
//                .addBattleView()
//                .addStartGameUseCase(new Client(new Socket("localhost", 5000)))
                .addLoginUseCase()
                .addEnterQueueUseCase()
                .addRegisterUseCase()
                .addConfirmEmailUseCase()
                .addResetPasswordUseCase()
                .addForgotPasswordUseCase()
                .build();

        application.setSize(1000, 1000);
        application.setLocationRelativeTo(null);
        application.setVisible(true);

//        GitHubAPI gitHubAPI = new GitHubAPI();
//        GitHubFile gitHubFile = gitHubAPI.readFile("src/data/users.json");
//        System.out.println(gitHubFile.getContent());
//        JSONObject newUser = new JSONObject().put("item2", "test2");
//        gitHubFile.getContent().put(newUser);
//        gitHubAPI.writeFile("Testing Adding Users", gitHubFile);
    }
}
