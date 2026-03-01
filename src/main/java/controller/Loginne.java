package controller;
import com.pi.entities.user;
//import com.pi.entity.FingerprintService;
import com.pi.entity.userservice;
import com.pi.utils.SessionManager;
import com.pi.utils.mydatabase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Loginne {

    @FXML
    private TextField emailL;

    @FXML
    private PasswordField motpHidden;

    @FXML
    private TextField motpVisible;

    @FXML
    private Button showButton;

    private final Connection con = mydatabase.getInstance().getConnection();

    @FXML
    void openForgotPassword(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(getClass().getResource("/ForgotPassword.fxml"));
        Stage stage = (Stage) emailL.getScene().getWindow();
        stage.setScene(new Scene(root));
    }

    // ==================== ALLER INSCRIPTION ====================
    @FXML
    void goToInscription(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/InscriptionClient.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    // ==================== LOGIN ====================
    @FXML
    void login(ActionEvent event) {

        String mdp = motpHidden.isVisible() ? motpHidden.getText().trim() : motpVisible.getText().trim();
        String email = emailL.getText().trim();

        if (email.isEmpty() || mdp.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        try {

            String sql = "SELECT * FROM users WHERE email=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int userId = rs.getInt("id");
                String role = rs.getString("role");
                String hashedPassword = rs.getString("mdp");
                int tentative = rs.getInt("tentative");
                boolean validation = rs.getBoolean("validation");
                long blockUntil = rs.getLong("block_until");
                int blockLevel = rs.getInt("block_level");

                long now = System.currentTimeMillis();

                // 🔒 Vérifier si compte bloqué
                if (!validation) {

                    if (now < blockUntil) {
                        long seconds = (blockUntil - now) / 1000;
                        showError("Compte bloqué encore " + seconds + " secondes");
                        return;
                    } else {
                        // Débloquer automatiquement
                        validation = true;
                        tentative = 0;

                        String unlockSql = "UPDATE users SET validation=1, tentative=0 WHERE id=?";
                        PreparedStatement unlockPs = con.prepareStatement(unlockSql);
                        unlockPs.setInt(1, userId);
                        unlockPs.executeUpdate();
                    }
                }

                // 🔐 Vérification BCrypt
                if (BCrypt.checkpw(mdp, hashedPassword)) {

                    // Reset sécurité
                    String resetSql = "UPDATE users SET tentative=0, block_level=0 WHERE id=?";
                    PreparedStatement resetPs = con.prepareStatement(resetSql);
                    resetPs.setInt(1, userId);
                    resetPs.executeUpdate();

                    // 🔥 CREATION OBJET USER
                    user loggedUser = new user();
                    loggedUser.setId(userId);
                    loggedUser.setEmail(email);
                    loggedUser.setRole(role);
                    loggedUser.setPrenom(rs.getString("prenom"));
                    loggedUser.setName(rs.getString("nom"));
                    loggedUser.setNum(rs.getInt("num"));

                    // 🔥 SAUVEGARDE SESSION
                    SessionManager.setCurrentUser(loggedUser);

                    System.out.println("✅ Utilisateur connecté ID: " + userId);

                    String pageToOpen;

                    if (role.equalsIgnoreCase("Admin")) {
                        pageToOpen = "/page.fxml";
                    } else if (role.equalsIgnoreCase("partenaire")) {
                        pageToOpen = "/Homeemploye.fxml";
                    } else if (role.equalsIgnoreCase("Client")) {
                        pageToOpen = "/homeclient.fxml";
                    } else {
                        showError("Rôle inconnu");
                        return;
                    }

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/loading.fxml"));
                    Parent root = loader.load();

                    Stage stage = (Stage) emailL.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.show();

                    LoadingController controller = loader.getController();
                    controller.setStage(stage);
                    controller.startLoading(pageToOpen);
                } else {

                    // ❌ Mot de passe incorrect
                    tentative++;

                    if (tentative >= 3) {

                        blockLevel++;
                        long blockTime;

                        if (blockLevel == 1) {
                            blockTime = 30;
                        } else if (blockLevel == 2) {
                            blockTime = 60;
                        } else {
                            blockTime = 30 * blockLevel;
                        }

                        long newBlockUntil = System.currentTimeMillis() + (blockTime * 1000);

                        String blockSql = "UPDATE users SET validation=0, tentative=0, block_until=?, block_level=? WHERE id=?";
                        PreparedStatement blockPs = con.prepareStatement(blockSql);
                        blockPs.setLong(1, newBlockUntil);
                        blockPs.setInt(2, blockLevel);
                        blockPs.setInt(3, userId);
                        blockPs.executeUpdate();

                        showError("Compte bloqué pendant " + blockTime + " secondes");

                    } else {

                        String updateSql = "UPDATE users SET tentative=? WHERE id=?";
                        PreparedStatement updatePs = con.prepareStatement(updateSql);
                        updatePs.setInt(1, tentative);
                        updatePs.setInt(2, userId);
                        updatePs.executeUpdate();

                        showError("Email ou mot de passe incorrect (Tentative " + tentative + "/3)");
                    }
                }

            } else {
                showError("Email ou mot de passe incorrect");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de connexion");
        }
    }

    // ==================== BUTTON SHOW PASSWORD ====================
    @FXML
    public void initialize() {

        // Affiche le mot de passe quand on appuie sur le bouton
        showButton.setOnMousePressed(event -> {
            motpVisible.setText(motpHidden.getText());
            motpVisible.setVisible(true);
            motpVisible.setManaged(true);

            motpHidden.setVisible(false);
            motpHidden.setManaged(false);
        });

        showButton.setOnMouseReleased(event -> {
            motpHidden.setText(motpVisible.getText());
            motpHidden.setVisible(true);
            motpHidden.setManaged(true);

            motpVisible.setVisible(false);
            motpVisible.setManaged(false);
        });
    }

    // ==================== MESSAGE ERREUR ====================
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void openByRole(String role){

        try {

            String pageToOpen;

            if (role.equalsIgnoreCase("Admin")) {
                pageToOpen = "/page.fxml";
            } else if (role.equalsIgnoreCase("partenaire")) {
                pageToOpen = "/Homeemploye.fxml";
            } else if (role.equalsIgnoreCase("Client")) {
                pageToOpen = "/homeclient.fxml";
            } else {
                showError("Rôle inconnu");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/loading.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) emailL.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

            LoadingController controller = loader.getController();
            controller.setStage(stage);
            controller.startLoading(pageToOpen);

        } catch (Exception e){
            e.printStackTrace();
        }
    }

    public void loginWithFingerprint(int fingerId) {

        try {
            userservice service = new userservice(); // créer une instance
            user u = service.findByFingerId(fingerId);

            if (u != null) {
                showInfo("Bienvenue " + u.getName());
                // ouvrir dashboard ici
            } else {
                showError("Aucun utilisateur avec cette empreinte");
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }
    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}