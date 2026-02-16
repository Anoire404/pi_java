package controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class AppNavigator {

    private AppNavigator() {}

    public static void goTo(Stage stage, String fxmlPath, String title) throws IOException {
        URL url = AppNavigator.class.getResource(fxmlPath);
        if (url == null) {
            throw new IOException("FXML introuvable: " + fxmlPath + " (mets-le dans src/main/resources)");
        }
        Parent root = FXMLLoader.load(url);
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }
}
