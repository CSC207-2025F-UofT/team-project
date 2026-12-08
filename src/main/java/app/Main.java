package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
//                .addLoginView()
//                .addRegisterView()
//                .addConfirmEmailView()
//                .addForgotPasswordView()
//                .addTempView()
                .addResetPasswordView()
//                .addLoginUseCase()
//                .addRegisterUseCase()
//                .addConfirmEmailUseCase()
//                .addForgotPasswordUseCase()
//                .addResetPasswordUseCase()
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
