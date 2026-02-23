package controller;

import com.pi.entities.Activite;
import com.pi.entities.ParticipationDemande;
import com.pi.entities.Paiement;
import com.pi.entity.ActiviteService;
import com.pi.entity.ParticipationDemandeService;
import com.pi.entity.PaiementService;
import com.pi.entities.user;
import com.pi.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ActivitesClientController {
    @FXML private ListView<Activite> activitesListView;
    @FXML private Label nomLabel;
    @FXML private Label typeLabel;
    @FXML private Label lieuLabel;
    @FXML private Label dateLabel;
    @FXML private Label prixLabel;
    @FXML private Label placesLabel;
    @FXML private Label partenaireNomLabel;
    @FXML private Label partenaireEmailLabel;
    @FXML private Label partenaireTelLabel;
    @FXML private Label welcomeClientLabel;
    @FXML private ImageView imageView;
    @FXML private TextField nomClientField;
    @FXML private TextField emailClientField;
    @FXML private TextField telephoneClientField;
    @FXML private ComboBox<String> methodePaiementCombo;
    @FXML private Button participerBtn;
    @FXML private Button payerBtn;
    @FXML private VBox detailsPane;
    
    // Champs de recherche
    @FXML private ComboBox<String> searchTypeCombo;
    @FXML private ComboBox<String> searchLieuCombo;
    @FXML private DatePicker searchDatePicker;
    
    // Labels d'erreur pour validation inline
    @FXML private Label nomErrorLabel;
    @FXML private Label emailErrorLabel;
    @FXML private Label telephoneErrorLabel;
    @FXML private Label paiementErrorLabel;

    private ActiviteService activiteService;
    private ParticipationDemandeService demandeService;
    private PaiementService paiementService;
    private ObservableList<Activite> activitesList;
    private ObservableList<Activite> activitesListeComplete; // Liste complète pour la recherche
    private Activite selectedActivite;
    private int clientId = 1; // À récupérer de la session

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    @FXML
    public void initialize() {
        activiteService = new ActiviteService();
        demandeService = new ParticipationDemandeService();
        paiementService = new PaiementService();
        activitesList = FXCollections.observableArrayList();
        activitesListeComplete = FXCollections.observableArrayList();

        setupListView();
        setupMethodePaiement();
        setupSearchFields();
        loadActivites();
        detailsPane.setVisible(false);
        
        // Afficher le message de bienvenue avec le client connecté
        afficherBienvenue();
    }
    
    private void afficherBienvenue() {
        user currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            welcomeClientLabel.setText("Bienvenue, " + currentUser.getPrenom() + " " + currentUser.getName());
        }
    }

    private void setupListView() {
        activitesListView.setCellFactory(param -> new ListCell<Activite>() {
            @Override
            protected void updateItem(Activite item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.getNom() + " - " + item.getLieu() + " (" + item.getDateActivite() + ")");
                    
                    // Si places disponibles = 0, afficher en rouge
                    if (item.getPlacesDisponibles() <= 0) {
                        setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #C62828; -fx-font-weight: bold;");
                        setText("🔴 COMPLET - " + item.getNom() + " - " + item.getLieu() + " (" + item.getDateActivite() + ")");
                    } else if (item.getPlacesDisponibles() <= 3) {
                        // Si moins de 3 places, afficher en orange (avertissement)
                        setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100;");
                        setText("⚠️ " + item.getPlacesDisponibles() + " places - " + item.getNom() + " - " + item.getLieu() + " (" + item.getDateActivite() + ")");
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        activitesListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    showDetails(newSelection);
                }
            }
        );
    }

    private void setupMethodePaiement() {
        methodePaiementCombo.setItems(FXCollections.observableArrayList(
            "Carte Bancaire", "Espèces", "Virement", "Mobile Payment"
        ));
        methodePaiementCombo.setValue("Carte Bancaire");
    }

    private void setupSearchFields() {
        // Configuration des ComboBox de recherche
        searchTypeCombo.setItems(FXCollections.observableArrayList(
            "Tous les types", "Sport", "Culture", "Gastronomie", "Nature", "Aventure", "Détente"
        ));
        searchTypeCombo.setValue("Tous les types");
        
        searchLieuCombo.setItems(FXCollections.observableArrayList(
            "Tous les lieux", "Tunis", "Zaghouan", "Jendouba", "Sousse", "Sfax", "Monastir", "Kairouan"
        ));
        searchLieuCombo.setValue("Tous les lieux");
    }

    private void loadActivites() {
        try {
            activitesList.clear();
            activitesListeComplete.clear();
            // Utiliser la méthode avec infos partenaire pour les clients
            List<Activite> activites = activiteService.getAllWithPartenaireInfo();
            activitesListeComplete.addAll(activites);
            activitesList.addAll(activites);
            activitesListView.setItems(activitesList);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showDetails(Activite activite) {
        selectedActivite = activite;
        detailsPane.setVisible(true);
        
        nomLabel.setText(activite.getNom());
        typeLabel.setText("Type: " + activite.getType());
        lieuLabel.setText("Lieu: " + activite.getLieu());
        dateLabel.setText("Date: " + activite.getDateActivite());
        prixLabel.setText("Prix: " + activite.getPrix() + " TND");
        
        // Afficher les places disponibles avec couleur selon disponibilité
        if (activite.getPlacesDisponibles() <= 0) {
            placesLabel.setText("Places disponibles: 0 - COMPLET");
            placesLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else if (activite.getPlacesDisponibles() <= 3) {
            placesLabel.setText("Places disponibles: " + activite.getPlacesDisponibles() + " - Dépêchez-vous!");
            placesLabel.setStyle("-fx-text-fill: #E65100; -fx-font-weight: bold;");
        } else {
            placesLabel.setText("Places disponibles: " + activite.getPlacesDisponibles());
            placesLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
        }
        
        // Afficher les informations du partenaire (récupérées depuis la base)
        if (activite.getPartenaireNom() != null && !activite.getPartenaireNom().equals("Non disponible")) {
            partenaireNomLabel.setText("📍 Partenaire: " + activite.getPartenaireNom());
        } else {
            partenaireNomLabel.setText("📍 Partenaire: Non disponible");
        }
        
        // Ne plus afficher l'email
        partenaireEmailLabel.setVisible(false);
        partenaireEmailLabel.setManaged(false);
        
        if (activite.getPartenaireTelephone() != null && !activite.getPartenaireTelephone().equals("Non disponible")) {
            partenaireTelLabel.setText("📞 Téléphone: " + activite.getPartenaireTelephone());
        } else {
            partenaireTelLabel.setText("📞 Téléphone: Non disponible");
        }

        // Charger l'image
        if (activite.getImages() != null && !activite.getImages().isEmpty()) {
            try {
                File file = new File(activite.getImages());
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString());
                    imageView.setImage(image);
                }
            } catch (Exception e) {
                System.out.println("Erreur chargement image: " + e.getMessage());
            }
        }
        
        // Pré-remplir automatiquement les informations du client depuis la session
        remplirInfosClient();
        
        // Vérifier automatiquement le statut de la demande
        checkDemandeStatus();
    }
    
    // Nouvelle méthode pour pré-remplir les informations du client
    private void remplirInfosClient() {
        user currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            // Remplir avec les informations de l'utilisateur connecté
            String nomComplet = currentUser.getPrenom() + " " + currentUser.getName();
            nomClientField.setText(nomComplet);
            emailClientField.setText(currentUser.getEmail());
            
            // Convertir le numéro en String
            if (currentUser.getNum() > 0) {
                telephoneClientField.setText(String.valueOf(currentUser.getNum()));
            }
            
            // Désactiver les champs pour éviter la modification
            nomClientField.setEditable(false);
            emailClientField.setEditable(false);
            telephoneClientField.setEditable(false);
            
            // Ajouter un style pour indiquer que c'est pré-rempli
            nomClientField.setStyle("-fx-background-color: #F3F4F6;");
            emailClientField.setStyle("-fx-background-color: #F3F4F6;");
            telephoneClientField.setStyle("-fx-background-color: #F3F4F6;");
        }
    }
    @FXML
    private void checkDemandeStatus() {
        try {
            var demandes = demandeService.getByClient(clientId);
            ParticipationDemande demande = null;
            
            for (ParticipationDemande d : demandes) {
                if (d.getActiviteId() == selectedActivite.getId()) {
                    demande = d;
                    break;
                }
            }

            // Vérifier si l'activité est complète
            boolean activiteComplete = selectedActivite.getPlacesDisponibles() <= 0;

            if (demande == null) {
                // Pas de demande
                if (activiteComplete) {
                    participerBtn.setDisable(true);
                    payerBtn.setDisable(true);
                    participerBtn.setText("🔴 COMPLET");
                    participerBtn.setStyle("-fx-background-color: #C62828; -fx-text-fill: white;");
                } else {
                    participerBtn.setDisable(false);
                    payerBtn.setDisable(true);
                    participerBtn.setText("Envoyer Demande");
                    participerBtn.setStyle("");
                }
            } else {
                switch (demande.getStatut()) {
                    case "EN_ATTENTE":
                        participerBtn.setDisable(true);
                        payerBtn.setDisable(true);
                        participerBtn.setText("⏳ En attente");
                        participerBtn.setStyle("");
                        break;
                        
                    case "ACCEPTEE":
                        if (demande.isPaiementEffectue()) {
                            participerBtn.setDisable(true);
                            payerBtn.setDisable(true);
                            participerBtn.setText("✅ Payé");
                            participerBtn.setStyle("");
                        } else {
                            participerBtn.setDisable(true);
                            payerBtn.setDisable(false);
                            participerBtn.setText("✅ Acceptée");
                            participerBtn.setStyle("");
                        }
                        break;
                        
                    case "REFUSEE":
                        if (activiteComplete) {
                            participerBtn.setDisable(true);
                            participerBtn.setText("🔴 COMPLET");
                            participerBtn.setStyle("-fx-background-color: #C62828; -fx-text-fill: white;");
                        } else {
                            participerBtn.setDisable(false);
                            participerBtn.setText("❌ Refusée - Réessayer");
                            participerBtn.setStyle("");
                        }
                        payerBtn.setDisable(true);
                        break;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur vérification statut: " + e.getMessage());
        }
    }

    @FXML
    private void envoyerDemande() {
        if (selectedActivite == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une activité");
            return;
        }

        // Validation inline sans alerte
        if (!validateClientFields()) {
            // Les erreurs sont déjà affichées sous les champs
            return;
        }

        if (selectedActivite.getPlacesDisponibles() <= 0) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Plus de places disponibles");
            return;
        }

        try {
            ParticipationDemande demande = new ParticipationDemande(
                selectedActivite.getId(),
                clientId,
                nomClientField.getText(),
                emailClientField.getText(),
                telephoneClientField.getText()
            );
            
            demandeService.ajouter(demande);
            
            // Cacher les erreurs après succès
            hideAllErrors();
            
            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Demande envoyée avec succès!\n\n" +
                "Votre demande est en attente d'acceptation par le partenaire.\n" +
                "Vous recevrez une notification une fois acceptée.\n" +
                "Vous pourrez alors procéder au paiement.");
            
            // Désactiver le bouton payer jusqu'à acceptation
            payerBtn.setDisable(true);
            participerBtn.setDisable(true);
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'envoi: " + e.getMessage());
        }
    }

    @FXML
    private void effectuerPaiement() {
        if (selectedActivite == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une activité");
            return;
        }

        try {
            // Récupérer la dernière demande du client pour cette activité
            var demandes = demandeService.getByClient(clientId);
            ParticipationDemande demande = null;
            for (ParticipationDemande d : demandes) {
                if (d.getActiviteId() == selectedActivite.getId() && !d.isPaiementEffectue()) {
                    demande = d;
                    break;
                }
            }

            if (demande == null) {
                showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez d'abord envoyer une demande de participation");
                return;
            }

            // Vérifier que la demande est acceptée
            if (!demande.getStatut().equals("ACCEPTEE")) {
                showAlert(Alert.AlertType.WARNING, "Attention", 
                    "Votre demande n'a pas encore été acceptée par le partenaire.\n\n" +
                    "Statut actuel: " + demande.getStatut() + "\n\n" +
                    "Veuillez attendre que le partenaire accepte votre demande avant de procéder au paiement.");
                return;
            }

            // Ouvrir l'interface de paiement
            ouvrirInterfacePaiement(demande);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du paiement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void ouvrirInterfacePaiement(ParticipationDemande demande) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/InterfacePaiement.fxml"));
            Parent root = loader.load();
            
            InterfacePaiementController controller = loader.getController();
            controller.setDemande(demande, selectedActivite);
            
            Stage stage = new Stage();
            stage.setTitle("Paiement - " + selectedActivite.getNom());
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> {
                // Recharger les activités après le paiement
                loadActivites();
            });
            stage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
            // Si l'interface de paiement n'existe pas encore, utiliser l'ancien système
            effectuerPaiementDirect(demande);
        }
    }

    private void effectuerPaiementDirect(ParticipationDemande demande) {
        try {
            // Créer le paiement
            Paiement paiement = new Paiement(
                demande.getId(),
                clientId,
                selectedActivite.getId(),
                selectedActivite.getPrix(),
                methodePaiementCombo.getValue()
            );
            paiement.setStatut("COMPLETE");
            paiement.setReferenceTransaction("REF-" + UUID.randomUUID().toString().substring(0, 8));
            
            paiementService.ajouter(paiement);

            // Mettre à jour la demande
            demande.setPaiementEffectue(true);
            demandeService.modifier(demande);

            // Mettre à jour les places disponibles
            activiteService.updatePlacesDisponibles(
                selectedActivite.getId(), 
                selectedActivite.getPlacesDisponibles() - 1
            );

            showAlert(Alert.AlertType.INFORMATION, "Succès", 
                "Paiement effectué avec succès!\n\n" +
                "Référence: " + paiement.getReferenceTransaction() + "\n" +
                "Montant: " + selectedActivite.getPrix() + " TND\n" +
                "Méthode: " + methodePaiementCombo.getValue() + "\n\n" +
                "Vous recevrez une confirmation par email.");
            
            loadActivites();
            clearClientFields();
            payerBtn.setDisable(true);
            participerBtn.setDisable(false);
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du paiement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void voirStatutDemande() {
        if (selectedActivite == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner une activité");
            return;
        }

        try {
            // Récupérer toutes les demandes du client pour cette activité
            var demandes = demandeService.getByClient(clientId);
            ParticipationDemande demande = null;
            
            for (ParticipationDemande d : demandes) {
                if (d.getActiviteId() == selectedActivite.getId()) {
                    demande = d;
                    break;
                }
            }

            if (demande == null) {
                showAlert(Alert.AlertType.INFORMATION, "Information", 
                    "Vous n'avez pas encore envoyé de demande pour cette activité.\n\n" +
                    "Cliquez sur 'Participer' pour envoyer une demande.");
                return;
            }

            // Afficher le statut détaillé
            String statutMessage = "";
            Alert.AlertType alertType = Alert.AlertType.INFORMATION;
            
            switch (demande.getStatut()) {
                case "EN_ATTENTE":
                    alertType = Alert.AlertType.INFORMATION;
                    statutMessage = "⏳ DEMANDE EN ATTENTE\n\n" +
                        "Votre demande de participation a été envoyée avec succès.\n\n" +
                        "📋 Détails:\n" +
                        "• Activité: " + selectedActivite.getNom() + "\n" +
                        "• Date demande: " + demande.getDateDemande() + "\n" +
                        "• Statut: En attente de validation\n\n" +
                        "Le partenaire " + selectedActivite.getPartenaireNom() + " va examiner votre demande.\n" +
                        "Vous serez notifié dès qu'une décision sera prise.";
                    
                    // Désactiver le bouton payer
                    payerBtn.setDisable(true);
                    participerBtn.setDisable(true);
                    break;
                    
                case "ACCEPTEE":
                    alertType = Alert.AlertType.CONFIRMATION;
                    if (demande.isPaiementEffectue()) {
                        statutMessage = "✅ DEMANDE ACCEPTÉE - PAIEMENT EFFECTUÉ\n\n" +
                            "Félicitations! Votre participation est confirmée.\n\n" +
                            "📋 Détails:\n" +
                            "• Activité: " + selectedActivite.getNom() + "\n" +
                            "• Date demande: " + demande.getDateDemande() + "\n" +
                            "• Statut: Acceptée et payée\n" +
                            "• Paiement: Effectué ✓\n\n" +
                            "Vous recevrez un email de confirmation avec tous les détails.";
                    } else {
                        statutMessage = "✅ DEMANDE ACCEPTÉE\n\n" +
                            "Bonne nouvelle! Le partenaire a accepté votre demande.\n\n" +
                            "📋 Détails:\n" +
                            "• Activité: " + selectedActivite.getNom() + "\n" +
                            "• Date demande: " + demande.getDateDemande() + "\n" +
                            "• Statut: Acceptée\n" +
                            "• Paiement: En attente\n\n" +
                            "💳 Vous pouvez maintenant procéder au paiement en cliquant sur le bouton 'Payer'.";
                        
                        // Activer le bouton payer
                        payerBtn.setDisable(false);
                        participerBtn.setDisable(true);
                    }
                    break;
                    
                case "REFUSEE":
                    alertType = Alert.AlertType.ERROR;
                    statutMessage = "❌ DEMANDE REFUSÉE\n\n" +
                        "Malheureusement, votre demande a été refusée.\n\n" +
                        "📋 Détails:\n" +
                        "• Activité: " + selectedActivite.getNom() + "\n" +
                        "• Date demande: " + demande.getDateDemande() + "\n" +
                        "• Statut: Refusée\n\n" +
                        "Raisons possibles:\n" +
                        "• Places complètes\n" +
                        "• Critères non remplis\n" +
                        "• Activité annulée\n\n" +
                        "Vous pouvez contacter le partenaire pour plus d'informations:\n" +
                        "📧 " + selectedActivite.getPartenaireEmail() + "\n" +
                        "📞 " + selectedActivite.getPartenaireTelephone();
                    
                    // Réactiver le bouton participer pour une nouvelle demande
                    payerBtn.setDisable(true);
                    participerBtn.setDisable(false);
                    break;
                    
                default:
                    statutMessage = "Statut inconnu: " + demande.getStatut();
            }

            showAlert(alertType, "Statut de votre demande", statutMessage);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la récupération du statut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateClientFields() {
        boolean isValid = true;
        
        // Cacher tous les messages d'erreur d'abord
        hideAllErrors();
        
        // Réinitialiser les styles des champs
        nomClientField.setStyle("-fx-background-color: #F3F4F6;");
        emailClientField.setStyle("-fx-background-color: #F3F4F6;");
        telephoneClientField.setStyle("-fx-background-color: #F3F4F6;");
        methodePaiementCombo.setStyle("");
        
        // Validation du nom
        if (nomClientField.getText().isEmpty()) {
            showError(nomClientField, nomErrorLabel, "Le nom est obligatoire");
            isValid = false;
        }
        
        // Validation de l'email
        if (emailClientField.getText().isEmpty()) {
            showError(emailClientField, emailErrorLabel, "L'email est obligatoire");
            isValid = false;
        } else if (!emailClientField.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError(emailClientField, emailErrorLabel, "Cette adresse email est invalide");
            isValid = false;
        }
        
        // Validation du téléphone
        if (telephoneClientField.getText().isEmpty()) {
            showError(telephoneClientField, telephoneErrorLabel, "Le téléphone est obligatoire");
            isValid = false;
        } else if (!telephoneClientField.getText().matches("\\d{8,}")) {
            showError(telephoneClientField, telephoneErrorLabel, "Le numéro de téléphone doit contenir au moins 8 chiffres");
            isValid = false;
        }
        
        // Validation de la méthode de paiement
        if (methodePaiementCombo.getValue() == null || methodePaiementCombo.getValue().isEmpty()) {
            showError(methodePaiementCombo, paiementErrorLabel, "La méthode de paiement est obligatoire");
            isValid = false;
        }
        
        return isValid;
    }
    
    private void showError(javafx.scene.Node field, Label errorLabel, String message) {
        // Changer le style du champ
        if (field instanceof TextField) {
            field.setStyle("-fx-border-color: #C62828; -fx-border-width: 2px; -fx-background-color: #FFEBEE;");
        } else if (field instanceof ComboBox) {
            field.setStyle("-fx-border-color: #C62828; -fx-border-width: 2px;");
        }
        
        // Afficher le message d'erreur
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    
    private void hideAllErrors() {
        nomErrorLabel.setVisible(false);
        nomErrorLabel.setManaged(false);
        emailErrorLabel.setVisible(false);
        emailErrorLabel.setManaged(false);
        telephoneErrorLabel.setVisible(false);
        telephoneErrorLabel.setManaged(false);
        paiementErrorLabel.setVisible(false);
        paiementErrorLabel.setManaged(false);
    }

    private void clearClientFields() {
        nomClientField.clear();
        emailClientField.clear();
        telephoneClientField.clear();
    }

    @FXML
    private void rechercherActivites() {
        String typeRecherche = searchTypeCombo.getValue();
        String lieuRecherche = searchLieuCombo.getValue();
        LocalDate dateRecherche = searchDatePicker.getValue();
        
        // Filtrer la liste complète
        ObservableList<Activite> activitesFiltrees = FXCollections.observableArrayList();
        
        for (Activite activite : activitesListeComplete) {
            boolean correspond = true;
            
            // Filtrer par type
            if (typeRecherche != null && !typeRecherche.equals("Tous les types")) {
                if (!activite.getType().equalsIgnoreCase(typeRecherche)) {
                    correspond = false;
                }
            }
            
            // Filtrer par lieu
            if (lieuRecherche != null && !lieuRecherche.equals("Tous les lieux")) {
                if (!activite.getLieu().equalsIgnoreCase(lieuRecherche)) {
                    correspond = false;
                }
            }
            
            // Filtrer par date
            if (dateRecherche != null) {
                LocalDate dateActivite = activite.getDateActivite();
                if (dateActivite == null || !dateActivite.equals(dateRecherche)) {
                    correspond = false;
                }
            }
            
            if (correspond) {
                activitesFiltrees.add(activite);
            }
        }
        
        // Mettre à jour la liste affichée
        activitesList.clear();
        activitesList.addAll(activitesFiltrees);
        
        // Afficher un message si aucun résultat
        if (activitesFiltrees.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Recherche", 
                "Aucune activité trouvée avec les critères sélectionnés.");
        }
    }
    
    @FXML
    private void reinitialiserRecherche() {
        // Réinitialiser les champs de recherche
        searchTypeCombo.setValue("Tous les types");
        searchLieuCombo.setValue("Tous les lieux");
        searchDatePicker.setValue(null);
        
        // Réafficher toutes les activités
        activitesList.clear();
        activitesList.addAll(activitesListeComplete);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
