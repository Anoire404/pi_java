package controller;

import com.pi.entities.Commentaire;
import com.pi.entities.user;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.List;

public final class CommentaireDialog extends Dialog<Commentaire> {

    private final ComboBox<user> userCombo = new ComboBox<>();
    private final TextArea contenuArea = new TextArea();

    public CommentaireDialog(List<user> users, Commentaire initial) {
        setTitle(initial == null ? "Ajouter Commentaire" : "Modifier Commentaire");
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        userCombo.setItems(FXCollections.observableArrayList(users));
        contenuArea.setWrapText(true);
        contenuArea.setPrefRowCount(6);

        if (!users.isEmpty()) userCombo.getSelectionModel().select(0);

        if (initial != null) {
            users.stream().filter(u -> u.getId() == initial.getUserId()).findFirst()
                    .ifPresent(u -> userCombo.getSelectionModel().select(u));
            contenuArea.setText(initial.getContenu());
        }

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);

        g.addRow(0, new Label("User"), userCombo);
        g.addRow(1, new Label("Contenu"), contenuArea);

        getDialogPane().setContent(g);

        setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            user u = userCombo.getSelectionModel().getSelectedItem();
            String contenu = contenuArea.getText() == null ? "" : contenuArea.getText().trim();

            Commentaire c = new Commentaire();
            if (initial != null) {
                c.setId(initial.getId());
                c.setAvisId(initial.getAvisId());
            }
            c.setUserId(u == null ? 0 : u.getId());
            c.setContenu(contenu);
            return c;
        });
    }
}
