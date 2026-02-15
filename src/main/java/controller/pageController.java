package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

public class pageController {

    @FXML
    private AnchorPane contentPane;

    @FXML
    void showUsers() {
        loadPage("login.fxml");
    }

    @FXML
    void showReclamation() {
        loadPage("detaille.fxml");
    }

    private void loadPage(String fxmlName) {
        try {
            Parent page = FXMLLoader.load(
                    getClass().getResource("/" + fxmlName)
            );

            contentPane.getChildren().clear();
            contentPane.getChildren().add(page);

            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);

        } catch (Exception e) {
            System.out.println("❌ Impossible de charger : " + fxmlName);
            e.printStackTrace();
        }
    }
}
