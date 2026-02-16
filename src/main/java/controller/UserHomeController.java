package controller;

import com.pi.entities.user;
import com.pi.entities.Client;
import com.pi.entity.ClientService;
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

public class UserHomeController {

    private ClientService clientService = new ClientService();

    @FXML
    public void initialize() {
        // ✅ Auto-connexion en mode test si aucun utilisateur connecté
        if (!SessionManager.getInstance().isLoggedIn()) {
            autoConnectTestClient();
        }
    }

    /**
     * Connexion automatique avec un client de test
     * Cherche le premier client dans la base de données
     */
    private void autoConnectTestClient() {
        try {
            // Récupérer le premier client (ID = 1 par défaut)
            Client client = clientService.getById(1);
            
            if (client != null) {
                // Créer un utilisateur à partir du client
                user testUser = new user();
                testUser.setId(client.getUserId());
                testUser.setName(client.getNom());
                testUser.setPrenom(client.getPrenom());
                testUser.setEmail(client.getEmail());
                testUser.setRole("client");
                
                // Initialiser la session
                SessionManager.getInstance().setCurrentUser(testUser);
                System.out.println("✅ Auto-connexion client ID: " + client.getId() + " (user_id: " + client.getUserId() + ")");
            } else {
                System.out.println("⚠️ Aucun client trouvé avec ID=1. Créez un client dans la base de données.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur auto-connexion: " + e.getMessage());
        }
    }

    private Stage stage(ActionEvent e) {
        return (Stage) ((javafx.scene.Node) e.getSource()).getScene().getWindow();
    }

    @FXML
    private void goCatalogue(ActionEvent event) {
        try {
            // Récupérer l'utilisateur connecté
            user currentUser = SessionManager.getInstance().getCurrentUser();
            
            if (currentUser == null) {
                showAlert("Erreur", "Aucun utilisateur connecté");
                return;
            }
            
            // Charger la page Catalogue avec l'utilisateur
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/CatalogueClient.fxml"));
            Parent root = loader.load();
            
            CatalogueClientController controller = loader.getController();
            controller.setUser(currentUser);
            
            Stage stage = stage(event);
            stage.setTitle("Utilisateur — Catalogue");
            stage.setScene(new Scene(root));
            stage.show();
            
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page: " + ex.getMessage());
        }
    }

    @FXML
    private void goPanier(ActionEvent event) {
        try {
            // Récupérer l'utilisateur connecté
            user currentUser = SessionManager.getInstance().getCurrentUser();
            
            if (currentUser == null) {
                showAlert("Erreur", "Aucun utilisateur connecté");
                return;
            }
            
            // Charger la page Panier avec l'utilisateur
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Panier.fxml"));
            Parent root = loader.load();
            
            PanierController controller = loader.getController();
            controller.setUser(currentUser);
            
            Stage stage = stage(event);
            stage.setTitle("Utilisateur — Mon Panier");
            stage.setScene(new Scene(root));
            stage.show();
            
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible de charger le panier: " + ex.getMessage());
        }
    }

    @FXML
    private void goActivites(ActionEvent event) {
        try {
            AppNavigator.goTo(stage(event), "/homeutilisateur.fxml", "Utilisateur — Activités");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void goDestination(ActionEvent event) {
        try {
            AppNavigator.goTo(stage(event), "/Destination.fxml", "Utilisateur — Destinations");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void goAvis(ActionEvent event) {
        try {
            AppNavigator.goTo(stage(event), "/Avis.fxml", "Utilisateur — Avis");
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
