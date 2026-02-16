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
        
        // ✅ Initialiser la session
        SessionManager.getInstance().setCurrentUser(user);
        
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
    public void handleLogout() {
        // ✅ Nettoyer la session
        SessionManager.getInstance().logout();
        
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/login.fxml"));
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