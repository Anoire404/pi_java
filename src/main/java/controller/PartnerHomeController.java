package controller;

import com.pi.entities.user;
import com.pi.entities.Partenaire;
import com.pi.entity.PartenaireService;
import com.pi.utils.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class PartnerHomeController {

    private PartenaireService partenaireService = new PartenaireService();

    @FXML
    public void initialize() {
        // ✅ Auto-connexion en mode test si aucun utilisateur connecté
        if (!SessionManager.getInstance().isLoggedIn()) {
            autoConnectTestPartner();
        }
    }

    /**
     * Connexion automatique avec un partenaire de test
     * Cherche le premier partenaire dans la base de données
     */
    private void autoConnectTestPartner() {
        try {
            // Récupérer le premier partenaire (ID = 1 par défaut)
            Partenaire partenaire = partenaireService.getById(1);
            
            if (partenaire != null) {
                // Créer un utilisateur à partir du partenaire
                user testUser = new user();
                testUser.setId(partenaire.getUserId());
                testUser.setName(partenaire.getResponsableNom());
                testUser.setRole("partenaire");
                
                // Initialiser la session
                SessionManager.getInstance().setCurrentUser(testUser);
                System.out.println("✅ Auto-connexion partenaire ID: " + partenaire.getId() + " (user_id: " + partenaire.getUserId() + ")");
            } else {
                System.out.println("⚠️ Aucun partenaire trouvé avec ID=1. Créez un partenaire dans la base de données.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur auto-connexion: " + e.getMessage());
        }
    }

    private Stage stage(ActionEvent e) {
        return (Stage) ((javafx.scene.Node) e.getSource()).getScene().getWindow();
    }

    @FXML
    private void goEcommerce(ActionEvent event) {
        try {
            // Récupérer l'utilisateur connecté
            user currentUser = SessionManager.getInstance().getCurrentUser();
            
            if (currentUser == null) {
                showAlert("Erreur", "Aucun utilisateur connecté");
                return;
            }
            
            // Récupérer le partenaire associé à cet utilisateur
            Partenaire partenaire = partenaireService.getByUserId(currentUser.getId());
            
            if (partenaire == null) {
                showAlert("Erreur", "Aucun partenaire trouvé pour cet utilisateur.\nVeuillez contacter l'administrateur.");
                return;
            }
            
            // Charger la page GestionProduits avec le partenaireId
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/GestionProduits.fxml"));
            Parent root = loader.load();
            
            GestionProduitsController controller = loader.getController();
            controller.setPartenaireId(partenaire.getId());
            
            Stage stage = stage(event);
            stage.setTitle("Partenaire — E-commerce");
            stage.setScene(new Scene(root));
            stage.show();
            
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page: " + ex.getMessage());
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Erreur base de données: " + ex.getMessage());
        }
    }

    @FXML
    private void goActivite(ActionEvent event) {
        try {
            AppNavigator.goTo(stage(event), "/activite.fxml", "Partenaire — Publier une activité");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void goDestination(ActionEvent event) {
        try {
            AppNavigator.goTo(stage(event), "/Destination.fxml", "Partenaire — Destinations");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
