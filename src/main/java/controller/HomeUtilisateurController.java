package controller;

import com.pi.entities.activite;
import com.pi.entity.ActiviteService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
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

                Label title = new Label("📌 " + safe(a.getTitre()));
                title.setStyle("-fx-font-size:16px; -fx-font-weight:bold;");

                Label user = new Label("👤 Créateur : " + a.getCreateurId());

                Label meta = new Label(
                        "📍 " + safe(a.getLieu()) +
                                "   |   🏷 " + safe(a.getType()) +
                                "   |   👥 " + safe(a.getGenreCible())
                );

                String dateStr = (a.getDateActivite() != null)
                        ? a.getDateActivite().format(FMT)
                        : "N/A";
                Label dateLabel = new Label("📅 " + dateStr);

                Label desc = new Label("📝 " + safe(a.getDescription()));
                desc.setWrapText(true);

                VBox box = new VBox(6, title, user, meta, dateLabel, desc);
                box.setStyle(
                        "-fx-padding:12;" +
                                "-fx-background-color:white;" +
                                "-fx-border-color:#dcdcdc;" +
                                "-fx-border-radius:10;" +
                                "-fx-background-radius:10;"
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
}
