package controller;

import com.pi.entities.user;
import com.pi.entities.Product;
import com.pi.entity.ProductService;
import com.pi.entity.PanierService;
import com.pi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class DashboardClientController {

    @FXML private Label welcomeLabel;
    @FXML private StackPane contentPane;

    private user currentUser;
    private ProductService productService = new ProductService();
    private PanierService panierService = new PanierService();

    public void setUser(user user) {
        this.currentUser = user;
        SessionManager.setCurrentUser(user);  // Stocker dans la session
        SessionManager.setCurrentClientId(user.getId());  // Stocker l'ID client
        welcomeLabel.setText("Bienvenue, " + user.getPrenom() + " " + user.getName());
        showCatalogue();  // ✅ Affiche le catalogue automatiquement
    }

    @FXML
    public void showCatalogue() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/CatalogueClient.fxml"));
            Parent view = loader.load();

            CatalogueClientController controller = loader.getController();
            controller.setUser(currentUser);

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le catalogue: " + e.getMessage());
        }
    }

    @FXML
    public void showActivites() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ActivitesClient.fxml"));
            Parent view = loader.load();

            ActivitesClientController controller = loader.getController();
            if (currentUser != null) {
                controller.setClientId(currentUser.getId());
            }

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les activités: " + e.getMessage());
        }
    }

    @FXML
    public void showPanier() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Panier.fxml"));
            Parent view = loader.load();

            PanierController controller = loader.getController();
            controller.setUser(currentUser);

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le panier: " + e.getMessage());
        }
    }

    @FXML
    public void showMesCommandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/MesCommandes.fxml"));
            Parent view = loader.load();

            MesCommandesController controller = loader.getController();
            controller.setUser(currentUser);

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les commandes: " + e.getMessage());
        }
    }

    @FXML
    public void showDestinations() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DestinationView.fxml"));
            Parent view = loader.load();

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les destinations: " + e.getMessage());
        }
    }

    @FXML
    public void showAvis() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AvisCommentaire.fxml"));
            Parent view = loader.load();

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les avis: " + e.getMessage());
        }
    }
    @FXML
    public void showdemandeparticiper() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Paricipants.fxml"));
            Parent view = loader.load();

            contentPane.getChildren().clear();
            contentPane.getChildren().add(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les participant: " + e.getMessage());
        }
    }
    @FXML
    public void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/loginne.fxml"));
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}