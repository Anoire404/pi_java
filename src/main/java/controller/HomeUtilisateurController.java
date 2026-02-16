package controller;

import com.pi.entities.activite;
import com.pi.entity.ActiviteService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomeUtilisateurController {

    @FXML
    private ListView<activite> feedList;

    private final ActiviteService activiteService = new ActiviteService();

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private void initialize() {
        setupListDesign();
        refresh(); // charger automatiquement à l'ouverture
    }

    // 🎨 Design de chaque activité dans la ListView
    private void setupListDesign() {

        feedList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(activite a, boolean empty) {
                super.updateItem(a, empty);

                if (empty || a == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                // Titre avec icône
                Label title = new Label("🎯 " + safe(a.getTitre()));
                title.setStyle("-fx-font-size:18px; -fx-font-weight:bold; -fx-text-fill:#111827;");

                // Créateur
                Label user = new Label("👤 Créateur : " + a.getCreateurId());
                user.setStyle("-fx-font-size:13px; -fx-text-fill:#6b7280;");

                // Métadonnées (lieu, type, genre)
                HBox metaBox = new HBox(15);
                
                Label lieu = new Label("📍 " + safe(a.getLieu()));
                lieu.setStyle("-fx-font-size:13px; -fx-text-fill:#374151;");
                
                Label type = new Label("🏷️ " + safe(a.getType()));
                type.setStyle("-fx-font-size:13px; -fx-text-fill:#374151; -fx-background-color:#dbeafe; -fx-padding:4 10; -fx-background-radius:6;");
                
                Label genre = new Label("👥 " + safe(a.getGenreCible()));
                genre.setStyle("-fx-font-size:13px; -fx-text-fill:#374151; -fx-background-color:#dcfce7; -fx-padding:4 10; -fx-background-radius:6;");
                
                metaBox.getChildren().addAll(lieu, type, genre);

                // Date
                String dateStr = (a.getDateActivite() != null)
                        ? a.getDateActivite().format(FMT)
                        : "N/A";
                Label dateLabel = new Label("📅 " + dateStr);
                dateLabel.setStyle("-fx-font-size:14px; -fx-text-fill:#059669; -fx-font-weight:bold;");

                // Description
                Label desc = new Label("📝 " + safe(a.getDescription()));
                desc.setWrapText(true);
                desc.setStyle("-fx-font-size:13px; -fx-text-fill:#6b7280; -fx-padding:8 0 0 0;");

                // Container
                VBox box = new VBox(10, title, user, metaBox, dateLabel, desc);
                box.setStyle(
                        "-fx-padding:16;" +
                        "-fx-background-color:white;" +
                        "-fx-border-color:#e5e7eb;" +
                        "-fx-border-width:1;" +
                        "-fx-border-radius:12;" +
                        "-fx-background-radius:12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 6, 0.1, 0, 2);"
                );

                setGraphic(box);
            }
        });
    }

    // 🔄 Charger les activités depuis DB
    public void refresh() {
        try {
            List<activite> list = activiteService.afficher();
            feedList.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            showError("Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // bouton Refresh (FXML)
    @FXML
    private void refreshButton(ActionEvent event) {
        refresh();
    }

    // 🔙 Retour vers la page ajout (activite.fxml)
    @FXML
    private void retour(ActionEvent event) {
        try {
            var url = getClass().getResource("/activite.fxml");
            if (url == null) {
                showError("activite.fxml introuvable (mets-le dans src/main/resources)");
                return;
            }
            Parent root = FXMLLoader.load(url);
            feedList.getScene().setRoot(root);

        } catch (IOException e) {
            showError("Erreur de retour: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // petites utilitaires
    private String safe(String s) {
        return (s == null) ? "" : s;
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
            Parent root = loader.load();
            feedList.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Impossible de retourner au menu: " + e.getMessage());
        }
    }
}
