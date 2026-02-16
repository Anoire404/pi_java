package com.pi.Controllers;

import com.pi.entities.Destination;
import com.pi.entity.DestinationService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.Callback;


import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.TableCell;


import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DestinationController {

    @FXML private TextField nomField;
    @FXML private TextField descriptionField;
    @FXML private TextField localisationField;
    @FXML private TextField statutField;
    @FXML private TextField imagesField; // images séparées par virgule

    @FXML private TableView<Destination> tableView;
    @FXML private TableColumn<Destination, Integer> colId;
    @FXML private TableColumn<Destination, String> colNom;
    @FXML private TableColumn<Destination, String> colDescription;
    @FXML private TableColumn<Destination, String> colLocalisation;
    @FXML private TableColumn<Destination, String> colStatut;
    @FXML
    private TableColumn<Destination, String> colImages;

    @FXML private TableColumn<Destination, Void> colActions;





    @FXML private Button btnAjouter;
    @FXML private Button btnModifierDest;

    private DestinationService service = new DestinationService();
    private ObservableList<Destination> destinationsList = FXCollections.observableArrayList();

    private Integer selectedId = null;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colLocalisation.setCellValueFactory(new PropertyValueFactory<>("localisation"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // afficher les images sous forme texte
        colImages.setCellValueFactory(cellData -> {
            List<String> images = cellData.getValue().getImages();
            if (images != null) {
                return new javafx.beans.property.SimpleStringProperty(String.join(",", images));
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });


        colImages.setCellFactory(column -> new TableCell<Destination, String>() {

            private final ImageView imageView = new ImageView();

            {
                imageView.setFitWidth(80);
                imageView.setFitHeight(60);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    Destination destination = getTableView().getItems().get(getIndex());

                    if (destination.getImages() != null && !destination.getImages().isEmpty()) {

                        String imagePath = destination.getImages().get(0);

                        Image image = new Image("file:" + imagePath, true);
                        imageView.setImage(image);

                        setGraphic(imageView);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });


        addButtonToTable();
        loadDestinations();

        TextField[] champs = {nomField, descriptionField, localisationField, statutField, imagesField};
        for (TextField champ : champs) {
            champ.textProperty().addListener((obs, oldText, newText) -> {
                if (!newText.isEmpty()) {
                    champ.setStyle(null); // supprime le rouge quand le champ est rempli
                }
            });
        }

    }


    private void loadDestinations() {
        try {
            destinationsList.clear();
            destinationsList.addAll(service.afficher());
            tableView.setItems(destinationsList);
        } catch (SQLException e) {
            showAlert("Erreur DB", e.getMessage());
        }
    }


//ce ci pour controle de saisie
    private boolean validerChamps() {
        if (nomField.getText().isEmpty() ||
                descriptionField.getText().isEmpty() ||
                localisationField.getText().isEmpty() ||
                statutField.getText().isEmpty() ||
                imagesField.getText().isEmpty()) {

            showAlert("Champs manquants", "Veuillez remplir tous les champs avant de continuer !");
            return false;
        }
        return true;
    }
//ce ci pour le champs vide rouge
    private boolean validerChampsAvecStyle() {
        boolean valide = true;

        // Liste de tous les champs à valider
        TextField[] champs = {nomField, descriptionField, localisationField, statutField, imagesField};

        for (TextField champ : champs) {
            if (champ.getText().isEmpty()) {
                // Champ vide → bordure rouge
                champ.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
                valide = false;
            } else {
                // Champ rempli → bordure normale
                champ.setStyle(null);
            }
        }

        if (!valide) {
            showAlert("Champs manquants", "Veuillez remplir tous les champs en rouge avant de continuer !");
        }

        return valide;
    }



    // ======================= AJOUTER =======================
    @FXML
    public void ajouterDestination() {
        if (!validerChampsAvecStyle()) {
            return; // arrête si validation échoue
        }

        try {
            List<String> imagesList = new ArrayList<>();
            if (!imagesField.getText().isEmpty()) {
                imagesList = Arrays.asList(imagesField.getText().split(","));
            }

            Destination d = new Destination(
                    nomField.getText(),
                    descriptionField.getText(),
                    localisationField.getText(),
                    statutField.getText(),
                    imagesList
            );

            service.ajouter(d);
            showAlert("Succès", "Destination ajoutée avec succès");

            loadDestinations();
            clearFields();

        } catch (SQLException e) {
            showAlert("Erreur DB", e.getMessage());
        }
    }


    // ======================= MODIFIER =======================
    @FXML
    public void modifierDestination() {
        if (!validerChampsAvecStyle()) {
            return; // arrête si validation échoue
        }

        try {
            List<String> imagesList = new ArrayList<>();
            if (!imagesField.getText().isEmpty()) {
                imagesList = Arrays.asList(imagesField.getText().split(","));
            }

            Destination d = new Destination(
                    selectedId,
                    nomField.getText(),
                    descriptionField.getText(),
                    localisationField.getText(),
                    statutField.getText(),
                    imagesList
            );

            service.modifier(d);

            showAlert("Succès", "Destination modifiée avec succès");

            loadDestinations();
            clearFields();

            btnAjouter.setVisible(true);
            btnModifierDest.setVisible(false);
            selectedId = null;

        } catch (SQLException e) {
            showAlert("Erreur DB", e.getMessage());
        }
    }


    // ======================= BOUTONS TABLE =======================
    private void addButtonToTable() {

        Callback<TableColumn<Destination, Void>, TableCell<Destination, Void>> cellFactory = param -> new TableCell<>() {

            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");

            {
                btnModifier.setOnAction(event -> {

                    Destination d = getTableView().getItems().get(getIndex());

                    selectedId = d.getId();

                    nomField.setText(d.getNom());
                    descriptionField.setText(d.getDescription());
                    localisationField.setText(d.getLocalisation());
                    statutField.setText(d.getStatut());

                    if (d.getImages() != null) {
                        imagesField.setText(String.join(",", d.getImages()));
                    }

                    btnAjouter.setVisible(false);
                    btnModifierDest.setVisible(true);
                });

                btnSupprimer.setOnAction(event -> {
                    Destination d = getTableView().getItems().get(getIndex());
                    try {
                        service.supprimer(d.getId());
                        showAlert("Succès", "Destination supprimée");
                        loadDestinations();
                        clearFields();
                    } catch (SQLException e) {
                        showAlert("Erreur DB", e.getMessage());
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox pane = new HBox(10, btnModifier, btnSupprimer);
                    setGraphic(pane);
                }
            }
        };

        colActions.setCellFactory(cellFactory);
    }

    // ======================= CLEAR =======================
    private void clearFields() {
        nomField.clear();
        descriptionField.clear();
        localisationField.clear();
        statutField.clear();
        imagesField.clear();
    }

    // ======================= ALERT =======================
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }



    @FXML
    private void choisirImage() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            imagesField.setText(file.getAbsolutePath());
        }
    }

}
