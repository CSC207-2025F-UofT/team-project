package com.terrain.app;

import com.terrain.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    public static void main( String[] args )
    {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        MainView mainView = new AppBuilder().build();

        Scene scene = new Scene(mainView, 1200, 600);

        stage.setTitle("Terrain Generator");
        stage.setScene(scene);
        stage.show();
    }
}
