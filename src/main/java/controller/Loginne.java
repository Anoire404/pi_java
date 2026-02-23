package controller;

import com.pi.entities.user;
import com.pi.entity.userservice;
import com.pi.utils.mydatabase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Loginne {

    @FXML
    private TextField emailL;

    @FXML
    private TextField motp;
    
    @FXML
    private Label emailErrorLabel;
    
    @FXML
    private Label motpErrorLabel;

    private Connection con = mydatabase.getInstance().getConnection();

    @FXML
    void login(ActionEvent event) {
        // Cacher les erreurs précédentes
        hideAllErrors();
        
        String email = emailL.getText();
        String mdp = motp.getText();

        // Validation des champs
        boolean isValid = true;
        
        if (email.isEmpty()) {
            showError(emailL, emailErrorLabel, "❌ L'email est obligatoire");
            isValid = false;
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError(emailL, emailErrorLabel, "❌ Format d'email invalide");
            isValid = false;
        }
        
        if (mdp.isEmpty()) {
            showError(motp, motpErrorLabel, "❌ Le mot de passe est obligatoire");
            isValid = false;
        }
        
        if (!isValid) {
            return;
        }

        try {
            String sql = "SELECT * FROM users WHERE email=? AND mdp=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, mdp);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                int userId = rs.getInt("id");

                if (role.equalsIgnoreCase("Admin")) {
                    openPage("/page.fxml");
                } else if (role.equalsIgnoreCase("partenaire")) {
                    // Récupérer l'ID du partenaire depuis la table partenaire
                    openPageWithPartenaire("/Homeemploye.fxml", userId);
                } else if (role.equalsIgnoreCase("Client")) {
                    openPageWithUser("/DashboardClient.fxml", email);
                } else {
                    showError(emailL, emailErrorLabel, "❌ Rôle inconnu: " + role);
                }

            } else {
                showError(emailL, emailErrorLabel, "❌ Email ou mot de passe incorrect");
                showError(motp, motpErrorLabel, "❌ Email ou mot de passe incorrect");
            }

        } catch (Exception e) {
            System.out.println("❌ ERREUR DE CONNEXION:");
            e.printStackTrace();
            showError(emailL, emailErrorLabel, "❌ Erreur de connexion: " + e.getMessage());
        }
    }

    private void openPage(String fxml) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource(fxml));
        emailL.getScene().setRoot(root);
    }

    private void openPageWithUser(String fxml, String email) throws Exception {
        System.out.println("🔄 openPageWithUser - Email: " + email + ", FXML: " + fxml);
        
        // Récupérer l'utilisateur complet depuis la base de données
        String sql = "SELECT * FROM users WHERE email=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, email);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            System.out.println("✅ Utilisateur trouvé dans la base");
            
            user currentUser = new user(
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("prenom"),
                rs.getInt("num"),
                rs.getString("role"),
                rs.getString("mdp")
            );
            currentUser.setId(rs.getInt("id"));
            
            System.out.println("✅ Objet user créé - ID: " + currentUser.getId());
            
            // Charger la page et passer l'utilisateur
            System.out.println("🔄 Chargement du FXML: " + fxml);
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            
            System.out.println("✅ FXML chargé, récupération du contrôleur...");
            DashboardClientController controller = loader.getController();
            
            System.out.println("✅ Contrôleur récupéré, appel de setUser()...");
            controller.setUser(currentUser);
            
            System.out.println("✅ setUser() appelé, changement de scène...");
            emailL.getScene().setRoot(root);
            
            System.out.println("✅ Connexion réussie !");
        } else {
            System.out.println("❌ Utilisateur non trouvé dans la base");
            showError(emailL, emailErrorLabel, "❌ Utilisateur non trouvé");
        }
    }
    
    private void openPageWithPartenaire(String fxml, int userId) throws Exception {
        System.out.println("🔄 openPageWithPartenaire - User ID: " + userId + ", FXML: " + fxml);
        
        // Récupérer l'ID du partenaire depuis la table partenaire
        String sql = "SELECT id FROM partenaire WHERE user_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            int partenaireId = rs.getInt("id");
            System.out.println("✅ Partenaire ID trouvé: " + partenaireId);
            
            // Stocker l'ID du partenaire dans la session
            com.pi.utils.SessionManager.setCurrentPartenaireId(partenaireId);
            System.out.println("✅ ID Partenaire stocké dans SessionManager: " + partenaireId);
            
            // Charger la page
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            emailL.getScene().setRoot(root);
            
            System.out.println("✅ Connexion partenaire réussie !");
        } else {
            System.out.println("❌ Aucun partenaire trouvé pour user_id: " + userId);
            showError(emailL, emailErrorLabel, "❌ Vous n'êtes pas enregistré comme partenaire");
        }
    }

    private void showError(javafx.scene.Node field, Label errorLabel, String message) {
        // Changer le style du champ
        if (field instanceof TextField) {
            field.setStyle("-fx-border-color: #DC2626; -fx-border-width: 2px;");
        }
        
        // Afficher le message d'erreur
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    
    private void hideAllErrors() {
        emailL.setStyle("");
        motp.setStyle("");
        emailErrorLabel.setVisible(false);
        emailErrorLabel.setManaged(false);
        motpErrorLabel.setVisible(false);
        motpErrorLabel.setManaged(false);
    }
}
