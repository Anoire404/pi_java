package controller;

import com.pi.entities.activite;
import com.pi.entity.ActiviteService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomeController {

    @FXML private ListView<activite> feedList;

    private final ActiviteService activiteService = new ActiviteService();
    private int currentUserId;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void setCurrentUserId(int id) {
        this.currentUserId = id;
    }

    @FXML
    private void initialize() {
        feedList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(activite a, boolean empty) {
                super.updateItem(a, empty);

                if (empty || a == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                Label user = new Label("👤 Utilisateur: #" + a.getCreateurId());
                user.setStyle("-fx-font-weight: bold;");

                Label title = new Label("📌 " + a.getTitre());
                title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

                String date = (a.getDateActivite() != null) ? a.getDateActivite().format(FMT) : "";

                Label meta = new Label("Type: " + a.getType() +
                        " | Genre: " + a.getGenreCible() +
                        " | Lieu: " + a.getLieu() +
                        " | Date: " + date);

                Label desc = new Label(a.getDescription() == null ? "" : a.getDescription());
                desc.setWrapText(true);

                VBox box = new VBox(6, user, title, meta, desc);
                box.setStyle("-fx-padding: 12; -fx-background-color: white; -fx-border-color: #dcdcdc; " +
                        "-fx-border-radius: 10; -fx-background-radius: 10;");

                setGraphic(box);
            }
        });

        refresh();
    }

    public void refresh() {
        try {
            List<activite> all = activiteService.afficher();
            feedList.setItems(FXCollections.observableArrayList(all));
        } catch (SQLException e) {
            popupError("Erreur SQL: " + e.getMessage());
        }
    }

    @FXML
    private void refreshButton() {
        refresh();
    }

    @FXML
    private void retour() {
        try {
            var url = getClass().getResource("/activite.fxml");
            if (url == null) {
                popupError("activite.fxml introuvable (mets-le dans src/main/resources)");
                return;
            }
            Parent root = FXMLLoader.load(url);
            feedList.getScene().setRoot(root);
        } catch (IOException e) {
            popupError("Erreur retour: " + e.getMessage());
        }
    }

    @FXML
    private void supprimerSelection() {
        activite selected = feedList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            popupInfo("Sélectionne une activité à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer cette activité ?");
        confirm.setContentText("ID=" + selected.getId() + " / " + selected.getTitre());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            activiteService.supprimer(selected.getId());
            refresh();
        } catch (SQLException e) {
            popupError("Erreur SQL: " + e.getMessage());
        }
    }

    @FXML
    private void modifierSelection() {
        activite selected = feedList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            popupInfo("Sélectionne une activité à modifier.");
            return;
        }

        // Optionnel: seulement le créateur modifie
        // if (selected.getCreateurId() != currentUserId) {
        //     popupError("Tu ne peux modifier que tes activités.");
        //     return;
        // }

        TextField lieuField = new TextField(selected.getLieu());
        TextField dateField = new TextField(
                selected.getDateActivite() != null ? selected.getDateActivite().format(FMT) : ""
        );

        VBox content = new VBox(10,
                new Label("Nouveau lieu:"),
                lieuField,
                new Label("Nouvelle date (yyyy-MM-dd HH:mm):"),
                dateField
        );

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier activité");
        dialog.setHeaderText("Modifier lieu / date");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String newLieu = lieuField.getText().trim();
                    if (newLieu.isEmpty()) {
                        popupError("Lieu obligatoire.");
                        return;
                    }

                    LocalDateTime newDate;
                    try {
                        newDate = LocalDateTime.parse(dateField.getText().trim(), FMT);
                    } catch (Exception e) {
                        popupError("Date invalide. Exemple: 2026-02-14 18:30");
                        return;
                    }

                    selected.setLieu(newLieu);
                    selected.setDateActivite(newDate);

                    activiteService.setToUpdate(selected);
                    activiteService.modifier(selected.getId());

                    refresh();

                } catch (SQLException e) {
                    popupError("Erreur SQL: " + e.getMessage());
                }
            }
        });
    }

    private void popupError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Erreur");
        a.setHeaderText(msg);
        a.show();
    }

    private void popupInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Info");
        a.setHeaderText(msg);
        a.show();
    }
}
