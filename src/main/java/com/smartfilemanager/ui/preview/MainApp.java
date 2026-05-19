package com.smartfilemanager.ui.preview;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main.fxml")
        );

        Scene scene = new Scene(loader.load(), 1200, 700);

        CSSManager.apply(scene, CSSManager.Theme.DARK_BLUE);

        stage.setTitle("Smart File Manager");
        stage.show();
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
