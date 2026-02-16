package controller;

import com.pi.entity.ActiviteService;
import com.pi.entities.activite;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class activiteController {

    @FXML private TextField titretext;
    @FXML private TextField typetext;
    @FXML private TextField genretext;
    @FXML private TextField lieu;
    @FXML private DatePicker datePicker;
    @FXML private TextField heureField; // HH:mm
    @FXML private TextField destext;
    @FXML private TextField createurIdText;

    private final ActiviteService activiteService = new ActiviteService();

    @FXML
    private void ajouteractivite(ActionEvent event) {
        try {
            if (isEmpty(titretext) || isEmpty(typetext) || isEmpty(genretext) ||
                    isEmpty(lieu) || datePicker.getValue() == null ||
                    isEmpty(heureField) || isEmpty(createurIdText)) {
                showError("Tous les champs obligatoires doivent être remplis.");
                return;
            }

            String genre = genretext.getText().trim().toUpperCase();
            if (!genre.equals("MASCULIN") && !genre.equals("FEMININ") && !genre.equals("MIXTE")) {
                showError("Genre doit être : MASCULIN / FEMININ / MIXTE");
                return;
            }

            LocalDate d = datePicker.getValue();
            LocalTime t;
            try {
                t = LocalTime.parse(heureField.getText().trim()); // ex 18:30
            } catch (Exception e) {
                showError("Heure invalide. Exemple: 18:30");
                return;
            }
            LocalDateTime dateActivite = LocalDateTime.of(d, t);

            int createurId;
            try {
                createurId = Integer.parseInt(createurIdText.getText().trim());
            } catch (NumberFormatException e) {
                showError("createur_id doit être un nombre.");
                return;
            }

            activite a = new activite();
            a.setTitre(titretext.getText().trim());
            a.setType(typetext.getText().trim());
            a.setGenreCible(genre);
            a.setLieu(lieu.getText().trim());
            a.setDateActivite(dateActivite);
            a.setDescription(destext.getText() == null ? "" : destext.getText().trim());
            a.setCreateurId(createurId);

            activiteService.ajouter(a);
            showInfo("Activité ajoutée ✅");

            openHome(createurId);

        } catch (SQLException e) {
            showError("Erreur SQL: " + e.getMessage());
        } catch (IOException e) {
            showError("home.fxml introuvable (mets-le dans src/main/resources)");
        }
    }

    @FXML
    private void goHistorique(ActionEvent event) {
        try {
            int userId = 3;
            if (!isEmpty(createurIdText)) userId = Integer.parseInt(createurIdText.getText().trim());
            openHome(userId);
        } catch (NumberFormatException e) {
            showError("createur_id invalide.");
        } catch (IOException e) {
            showError("home.fxml introuvable (mets-le dans src/main/resources)");
        }
    }

    private void openHome(int userId) throws IOException {
        var url = getClass().getResource("/homeactivite.fxml");
        if (url == null) {
            throw new IOException("home.fxml introuvable");
        }

        FXMLLoader loader = new FXMLLoader(url);
        Parent root = loader.load();

        HomeController hc = loader.getController();
        hc.setCurrentUserId(userId);
        hc.refresh();

        titretext.getScene().setRoot(root);
    }

    private boolean isEmpty(TextField tf) {
        return tf == null || tf.getText() == null || tf.getText().trim().isEmpty();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Succès");
        a.setHeaderText(msg);
        a.show();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Erreur");
        a.setHeaderText(msg);
        a.show();
    }

    @FXML
    private void handleRetour(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
            Parent root = loader.load();
            titretext.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Impossible de retourner au menu: " + e.getMessage());
        }
    }
}
