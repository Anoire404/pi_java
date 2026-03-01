package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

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
    @FXML
    void showecomerce() {
        loadPage("DashboardPartenaire.fxml");
    }
    @FXML
    void showeactivite() {
        loadPage("GestionActivitesPartenaire.fxml");
    }
    @FXML
    void showedestination() {
        loadPage("DestinationView.fxml");
    }
    @FXML
    void showereclamatione() {
        loadPage("reclamatione.fxml");
    }

    @FXML
    void showeavis() {
        loadPage("AvisCommentaire.fxml");
    }
    private void loadPage(String fxmlName) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/" + fxmlName)
            );

            Parent page = loader.load();   // ✅ recharge toujours la nouvelle vue

            contentPane.getChildren().setAll(page);

            AnchorPane.setTopAnchor(page, 0.0);
            AnchorPane.setBottomAnchor(page, 0.0);
            AnchorPane.setLeftAnchor(page, 0.0);
            AnchorPane.setRightAnchor(page, 0.0);

        } catch (IOException e) {
            System.out.println("❌ Impossible de charger : " + fxmlName);
            e.printStackTrace();
        }
    }
}
