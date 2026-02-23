package controller;

import com.pi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class pageController {

    @FXML
    private AnchorPane contentPane;

    @FXML
    void showUsers() {
        loadPage("loginne.fxml");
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
        loadPageWithPartenaire("GestionActivitesPartenaire.fxml");
    }
    @FXML
    void showedestination() {
        loadPage("DestinationView.fxml");
    }

    @FXML
    void showeavis() {
        loadPage("AvisCommentaire.fxml");
    }

    @FXML
    private void deconnexion() {
        try {
            // Effacer la session utilisateur
            SessionManager.clearSession();
            
            // Charger l'interface de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/loginne.fxml"));
            Parent root = loader.load();
            
            // Obtenir la fenêtre actuelle et la remplacer
            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
            
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la déconnexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void loadPageWithPartenaire(String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/" + fxmlName));
            Parent page = loader.load();
            
            // Récupérer le contrôleur et passer l'ID du partenaire
            if (fxmlName.equals("GestionActivitesPartenaire.fxml")) {
                GestionActivitesPartenaireController controller = loader.getController();
                int partenaireId = SessionManager.getCurrentPartenaireId();
                System.out.println("🔑 ID Partenaire récupéré de la session: " + partenaireId);
                controller.setPartenaireId(partenaireId);
            }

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
