package controller;

import com.pi.entities.Activite;
import com.pi.entities.ParticipationDemande;
import com.pi.entity.ActiviteService;
import com.pi.entity.ParticipationDemandeService;
import com.pi.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class GestionActivitesPartenaireController {
    @FXML private TextField nomField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField autreTypeField;  // Nouveau champ pour type personnalisé
    @FXML private ComboBox<String> lieuCombo;
    @FXML private DatePicker dateActivitePicker;
    @FXML private TextField prixField;
    @FXML private TextField nombrePlacesField;
    @FXML private TextField imagesField;
    @FXML private Button selectImageBtn;
    @FXML private Button ajouterBtn;
    @FXML private Button modifierBtn;
    @FXML private Button supprimerBtn;
    
    // Champ de recherche
    @FXML private TextField searchField;
    
    // Labels d'erreur pour validation inline
    @FXML private Label nomErrorLabel;
    @FXML private Label typeErrorLabel;
    @FXML private Label lieuErrorLabel;
    @FXML private Label dateErrorLabel;
    @FXML private Label prixErrorLabel;
    @FXML private Label placesErrorLabel;
    
    @FXML private TableView<Activite> activitesTable;
    @FXML private TableColumn<Activite, String> nomCol;
    @FXML private TableColumn<Activite, String> typeCol;
    @FXML private TableColumn<Activite, String> lieuCol;
    @FXML private TableColumn<Activite, LocalDate> dateCol;
    @FXML private TableColumn<Activite, Double> prixCol;
    @FXML private TableColumn<Activite, Integer> placesCol;
    @FXML private TableColumn<Activite, String> partenaireCol;

    private ActiviteService activiteService;
    private ParticipationDemandeService demandeService;
    private ObservableList<Activite> activitesList;
    private ObservableList<Activite> activitesListeComplete; // Liste complète pour la recherche
    private int partenaireId = 1; // Sera défini par setPartenaireId()

    public void setPartenaireId(int partenaireId) {
        this.partenaireId = partenaireId;
        System.out.println("🔑 GestionActivitesPartenaire - ID Partenaire défini: " + partenaireId);
        loadActivites(); // Charger les activités du partenaire
    }

    @FXML
    public void initialize() {
        activiteService = new ActiviteService();
        demandeService = new ParticipationDemandeService();
        activitesList = FXCollections.observableArrayList();
        activitesListeComplete = FXCollections.observableArrayList();

        setupComboBoxes();
        setupTable();
        loadActivites();
        setupEventHandlers();
    }

    private void setupComboBoxes() {
        typeCombo.setItems(FXCollections.observableArrayList(
            "Sport", "Culture", "Aventure", "Gastronomie", "Détente", "Éducatif", "Autre"
        ));
        
        // Listener pour afficher/cacher le champ "Autre"
        typeCombo.valueProperty().addListener((obs, oldValue, newValue) -> {
            if ("Autre".equals(newValue)) {
                autreTypeField.setVisible(true);
                autreTypeField.setManaged(true);
                autreTypeField.requestFocus();
            } else {
                autreTypeField.setVisible(false);
                autreTypeField.setManaged(false);
                autreTypeField.clear();
            }
        });
        
        lieuCombo.setItems(FXCollections.observableArrayList(
            "Tunis", "Ariana", "Ben Arous", "Manouba", "Nabeul", "Zaghouan",
            "Bizerte", "Béja", "Jendouba", "Kef", "Siliana", "Sousse",
            "Monastir", "Mahdia", "Sfax", "Kairouan", "Kasserine", "Sidi Bouzid",
            "Gabès", "Médenine", "Tataouine", "Gafsa", "Tozeur", "Kébili"
        ));
    }

    private void setupTable() {
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        lieuCol.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateActivite"));
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        placesCol.setCellValueFactory(new PropertyValueFactory<>("placesDisponibles"));
        partenaireCol.setCellValueFactory(new PropertyValueFactory<>("partenaireNom"));
        
        activitesTable.setItems(activitesList);
    }

    private void setupEventHandlers() {
        selectImageBtn.setOnAction(e -> selectImage());
        ajouterBtn.setOnAction(e -> ajouterActivite());
        modifierBtn.setOnAction(e -> modifierActivite());
        supprimerBtn.setOnAction(e -> supprimerActivite());
        
        activitesTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    fillFields(newSelection);
                }
            }
        );
    }

    private void selectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = fileChooser.showOpenDialog(selectImageBtn.getScene().getWindow());
        if (file != null) {
            imagesField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void ajouterActivite() {
        if (!validateFields()) return;

        try {
            // Déterminer le type à enregistrer
            String typeAEnregistrer;
            if ("Autre".equals(typeCombo.getValue())) {
                typeAEnregistrer = autreTypeField.getText().trim();
            } else {
                typeAEnregistrer = typeCombo.getValue();
            }
            
            Activite activite = new Activite(
                nomField.getText(),
                typeAEnregistrer,
                lieuCombo.getValue(),
                dateActivitePicker.getValue(),
                imagesField.getText(),
                Double.parseDouble(prixField.getText()),
                Integer.parseInt(nombrePlacesField.getText()),
                partenaireId
            );
            
            activiteService.ajouter(activite);
            loadActivites();
            clearFields();
        } catch (SQLException e) {
            showError(nomField, nomErrorLabel, "❌ Erreur lors de l'ajout: " + e.getMessage());
        }
    }

    @FXML
    private void modifierActivite() {
        Activite selected = activitesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError(nomField, nomErrorLabel, "❌ Veuillez sélectionner une activité à modifier");
            return;
        }

        if (!validateFields()) return;

        try {
            // Déterminer le type à enregistrer
            String typeAEnregistrer;
            if ("Autre".equals(typeCombo.getValue())) {
                typeAEnregistrer = autreTypeField.getText().trim();
            } else {
                typeAEnregistrer = typeCombo.getValue();
            }
            
            selected.setNom(nomField.getText());
            selected.setType(typeAEnregistrer);
            selected.setLieu(lieuCombo.getValue());
            selected.setDateActivite(dateActivitePicker.getValue());
            selected.setImages(imagesField.getText());
            selected.setPrix(Double.parseDouble(prixField.getText()));
            selected.setNombrePlaces(Integer.parseInt(nombrePlacesField.getText()));
            
            activiteService.modifier(selected);
            loadActivites();
            clearFields();
        } catch (SQLException e) {
            showError(nomField, nomErrorLabel, "❌ Erreur lors de la modification: " + e.getMessage());
        }
    }

    @FXML
    private void supprimerActivite() {
        Activite selected = activitesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError(nomField, nomErrorLabel, "❌ Veuillez sélectionner une activité à supprimer");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'activité?");
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer cette activité?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                activiteService.supprimer(selected.getId());
                loadActivites();
                clearFields();
            } catch (SQLException e) {
                showError(nomField, nomErrorLabel, "❌ Erreur lors de la suppression: " + e.getMessage());
            }
        }
    }

    @FXML
    private void voirParticipants() {
        Activite selected = activitesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError(nomField, nomErrorLabel, "❌ Veuillez sélectionner une activité");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Participants.fxml"));
            Parent root = loader.load();
            
            ParticipantsController controller = loader.getController();
            controller.setActivite(selected);
            
            Stage stage = new Stage();
            stage.setTitle("Participants - " + selected.getNom());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showError(nomField, nomErrorLabel, "❌ Impossible d'ouvrir la fenêtre: " + e.getMessage());
        }
    }

    private void loadActivites() {
        try {
            System.out.println("📋 Chargement des activités pour partenaire ID: " + partenaireId);
            activitesList.clear();
            activitesListeComplete.clear();
            List<Activite> activites = activiteService.getByPartenaire(partenaireId);
            activitesListeComplete.addAll(activites);
            activitesList.addAll(activites);
            System.out.println("✅ " + activitesList.size() + " activité(s) chargée(s)");
        } catch (SQLException e) {
            showError(nomField, nomErrorLabel, "❌ Erreur lors du chargement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void fillFields(Activite activite) {
        nomField.setText(activite.getNom());
        
        // Vérifier si le type existe dans la liste prédéfinie
        String type = activite.getType();
        ObservableList<String> typesList = typeCombo.getItems();
        
        if (typesList.contains(type)) {
            // Type prédéfini
            typeCombo.setValue(type);
        } else {
            // Type personnalisé
            typeCombo.setValue("Autre");
            autreTypeField.setText(type);
            autreTypeField.setVisible(true);
            autreTypeField.setManaged(true);
        }
        
        lieuCombo.setValue(activite.getLieu());
        dateActivitePicker.setValue(activite.getDateActivite());
        prixField.setText(String.valueOf(activite.getPrix()));
        nombrePlacesField.setText(String.valueOf(activite.getNombrePlaces()));
        imagesField.setText(activite.getImages());
    }

    private void clearFields() {
        nomField.clear();
        typeCombo.setValue(null);
        autreTypeField.clear();
        autreTypeField.setVisible(false);
        autreTypeField.setManaged(false);
        lieuCombo.setValue(null);
        dateActivitePicker.setValue(null);
        prixField.clear();
        nombrePlacesField.clear();
        imagesField.clear();
        activitesTable.getSelectionModel().clearSelection();
    }

    private boolean validateFields() {
        boolean isValid = true;
        
        // Cacher tous les messages d'erreur d'abord
        hideAllErrors();
        
        // Réinitialiser les styles des champs
        nomField.setStyle("");
        typeCombo.setStyle("");
        lieuCombo.setStyle("");
        dateActivitePicker.setStyle("");
        prixField.setStyle("");
        nombrePlacesField.setStyle("");
        
        // Validation du nom
        if (nomField.getText().isEmpty()) {
            showError(nomField, nomErrorLabel, "❌ Le nom de l'activité est obligatoire");
            isValid = false;
        }
        
        // Validation du type
        if (typeCombo.getValue() == null) {
            showError(typeCombo, typeErrorLabel, "❌ Le type d'activité est obligatoire");
            isValid = false;
        } else if ("Autre".equals(typeCombo.getValue())) {
            if (autreTypeField.getText() == null || autreTypeField.getText().trim().isEmpty()) {
                showError(autreTypeField, typeErrorLabel, "❌ Veuillez entrer le type personnalisé");
                isValid = false;
            }
        }
        
        // Validation du lieu
        if (lieuCombo.getValue() == null) {
            showError(lieuCombo, lieuErrorLabel, "❌ Le lieu est obligatoire");
            isValid = false;
        }
        
        // Validation de la date
        if (dateActivitePicker.getValue() == null) {
            showError(dateActivitePicker, dateErrorLabel, "❌ La date de l'activité est obligatoire");
            isValid = false;
        } else if (dateActivitePicker.getValue().isBefore(LocalDate.now())) {
            showError(dateActivitePicker, dateErrorLabel, "❌ La date doit être dans le futur");
            isValid = false;
        }
        
        // Validation du prix
        if (prixField.getText().isEmpty()) {
            showError(prixField, prixErrorLabel, "❌ Le prix est obligatoire");
            isValid = false;
        } else {
            try {
                double prix = Double.parseDouble(prixField.getText());
                if (prix <= 0) {
                    showError(prixField, prixErrorLabel, "❌ Le prix doit être supérieur à 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                showError(prixField, prixErrorLabel, "❌ Le prix doit être un nombre valide");
                isValid = false;
            }
        }
        
        // Validation du nombre de places
        if (nombrePlacesField.getText().isEmpty()) {
            showError(nombrePlacesField, placesErrorLabel, "❌ Le nombre de places est obligatoire");
            isValid = false;
        } else {
            try {
                int places = Integer.parseInt(nombrePlacesField.getText());
                if (places <= 0) {
                    showError(nombrePlacesField, placesErrorLabel, "❌ Le nombre de places doit être supérieur à 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                showError(nombrePlacesField, placesErrorLabel, "❌ Le nombre de places doit être un nombre entier");
                isValid = false;
            }
        }

        return isValid;
    }
    
    private void showError(javafx.scene.Node field, Label errorLabel, String message) {
        // Changer le style du champ
        if (field instanceof TextField) {
            field.setStyle("-fx-border-color: #DC2626; -fx-border-width: 2px;");
        } else if (field instanceof ComboBox) {
            field.setStyle("-fx-border-color: #DC2626; -fx-border-width: 2px;");
        } else if (field instanceof DatePicker) {
            field.setStyle("-fx-border-color: #DC2626; -fx-border-width: 2px;");
        }
        
        // Afficher le message d'erreur
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    
    private void hideAllErrors() {
        nomErrorLabel.setVisible(false);
        nomErrorLabel.setManaged(false);
        typeErrorLabel.setVisible(false);
        typeErrorLabel.setManaged(false);
        lieuErrorLabel.setVisible(false);
        lieuErrorLabel.setManaged(false);
        dateErrorLabel.setVisible(false);
        dateErrorLabel.setManaged(false);
        prixErrorLabel.setVisible(false);
        prixErrorLabel.setManaged(false);
        placesErrorLabel.setVisible(false);
        placesErrorLabel.setManaged(false);
    }

    @FXML
    private void deconnexion() {
        try {
            // Charger l'interface de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/loginne.fxml"));
            Parent root = loader.load();
            
            // Obtenir la fenêtre actuelle et la remplacer
            Stage stage = (Stage) activitesTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
            
        } catch (IOException e) {
            showError(nomField, nomErrorLabel, "❌ Erreur lors de la déconnexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void rechercherActivite() {
        String recherche = searchField.getText().toLowerCase().trim();
        
        if (recherche.isEmpty()) {
            // Si le champ est vide, afficher toutes les activités
            activitesList.clear();
            activitesList.addAll(activitesListeComplete);
            return;
        }
        
        // Filtrer les activités
        ObservableList<Activite> activitesFiltrees = FXCollections.observableArrayList();
        
        for (Activite activite : activitesListeComplete) {
            // Rechercher dans le nom, type et lieu
            if (activite.getNom().toLowerCase().contains(recherche) ||
                activite.getType().toLowerCase().contains(recherche) ||
                activite.getLieu().toLowerCase().contains(recherche)) {
                activitesFiltrees.add(activite);
            }
        }
        
        // Mettre à jour la liste affichée
        activitesList.clear();
        activitesList.addAll(activitesFiltrees);
    }
    
    @FXML
    private void actualiserActivites() {
        searchField.clear();
        loadActivites();
        clearFields();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
