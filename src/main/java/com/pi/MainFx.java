package com.pi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainFx extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainFx.class.getResource("/com/pi/view/AvisCommentaire.fxml"));
        stage.setScene(new Scene(loader.load(), 1100, 650));
        stage.setTitle("Voyage & Loisirs - Avis & Commentaires");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
