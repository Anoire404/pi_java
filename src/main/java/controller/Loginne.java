package controller;

import com.pi.utils.mydatabase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Loginne {

    @FXML
    private TextField emailL;

    @FXML
    private TextField motp;

    private Connection con = mydatabase.getInstance().getConnection();

    @FXML
    void login(ActionEvent event) {
        String email = emailL.getText();
        String mdp = motp.getText();

        if (email.isEmpty() || mdp.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        try {
            String sql = "SELECT role FROM users WHERE email=? AND mdp=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, mdp);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                if (role.equalsIgnoreCase("Admin")) {
                    openPage("/page.fxml");
                } else if (role.equalsIgnoreCase("Employe")) {
                    openPage("/Homeemploye.fxml");
                } else {
                    showError("Rôle inconnu");
                }

            } else {
                showError("Email ou mot de passe incorrect");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de connexion");
        }
    }

    private void openPage(String fxml) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource(fxml));
        emailL.getScene().setRoot(root);
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(msg);
        alert.show();
    }
}
