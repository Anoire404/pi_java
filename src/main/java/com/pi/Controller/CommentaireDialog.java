package com.pi.Controller;

import com.pi.entities.Commentaire;
import com.pi.entities.user;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.List;

public final class CommentaireDialog extends Dialog<Commentaire> {

    private final ComboBox<user> userCombo = new ComboBox<>();
    private final TextArea contenuArea = new TextArea();

    public CommentaireDialog(List<user> users, int avisId, Commentaire initial) {
        setTitle(initial == null ? "Ajouter Commentaire" : "Modifier Commentaire");
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        userCombo.setItems(FXCollections.observableArrayList(users));
        contenuArea.setWrapText(true);
        contenuArea.setPrefRowCount(5);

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

        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.disableProperty().bind(
                userCombo.valueProperty().isNull()
                        .or(contenuArea.textProperty().length().lessThan(2))
                        .or(contenuArea.textProperty().length().greaterThan(2000))
        );

        setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;
            return new Commentaire(avisId, userCombo.getValue().getId(), contenuArea.getText());
        });
    }
}
