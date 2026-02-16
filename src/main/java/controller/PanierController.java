package controller;

import com.pi.entities.PanierItem;
import com.pi.entities.user;
import com.pi.entities.Client;
import com.pi.entity.PanierService;
import com.pi.entity.CommandeService;
import com.pi.entity.ClientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.sql.SQLException;

public class PanierController {

    @FXML private TableView<PanierItem> panierTable;
    @FXML private TableColumn<PanierItem, String> produitColumn;
    @FXML private TableColumn<PanierItem, Double> prixUnitaireColumn;
    @FXML private TableColumn<PanierItem, Integer> quantiteColumn;
    @FXML private TableColumn<PanierItem, Double> totalColumn;
    @FXML private TableColumn<PanierItem, Void> actionsColumn;
    @FXML private Label totalLabel;

    private ObservableList<PanierItem> panierList = FXCollections.observableArrayList();
    private PanierService panierService = new PanierService();
    private CommandeService commandeService = new CommandeService();
    private ClientService clientService = new ClientService();

    private user currentUser;
    private int clientId = -1;

    public void setUser(user user) {
        this.currentUser = user;
        
        // Récupérer l'ID du client à partir de l'ID user
        try {
            Client client = clientService.getByUserId(user.getId());
            if (client != null) {
                this.clientId = client.getId();
                System.out.println("✅ Client ID trouvé: " + clientId);
            } else {
                // Créer automatiquement un client si n'existe pas
                System.out.println("⚠️ Aucun client pour user_id: " + user.getId() + " - Création automatique");
                Client newClient = new Client(user.getId(), user.getName(), user.getPrenom(), user.getEmail());
                clientService.create(newClient);
                
                // Récupérer le client créé
                client = clientService.getByUserId(user.getId());
                if (client != null) {
                    this.clientId = client.getId();
                    System.out.println("✅ Client créé avec ID: " + clientId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de récupérer les informations du client: " + e.getMessage());
        }
        
        loadPanier();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        produitColumn.setCellValueFactory(new PropertyValueFactory<>("produitNom"));
        prixUnitaireColumn.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));

        // Formatage des colonnes de prix
        prixUnitaireColumn.setCellFactory(column -> new TableCell<PanierItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f DH", item));
                }
            }
        });

        totalColumn.setCellFactory(column -> new TableCell<PanierItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f DH", item));
                }
            }
        });

        // Configuration de la colonne des actions
        setupActionsColumn();
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button plusButton = new Button("+");
            private final Button minusButton = new Button("-");
            private final Button deleteButton = new Button("Supprimer");
            private final HBox buttons = new HBox(5, minusButton, plusButton, deleteButton);

            {
                // Style des boutons
                plusButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                minusButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                // Actions des boutons
                plusButton.setOnAction(event -> {
                    PanierItem item = getTableView().getItems().get(getIndex());
                    handleUpdateQuantity(item, item.getQuantite() + 1);
                });

                minusButton.setOnAction(event -> {
                    PanierItem item = getTableView().getItems().get(getIndex());
                    if (item.getQuantite() > 1) {
                        handleUpdateQuantity(item, item.getQuantite() - 1);
                    }
                });

                deleteButton.setOnAction(event -> {
                    PanierItem item = getTableView().getItems().get(getIndex());
                    handleDelete(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    private void loadPanier() {
        try {
            if (clientId == -1) {
                showAlert("Erreur", "Client non identifié");
                return;
            }
            panierList.clear();
            panierList.addAll(panierService.getPanier(clientId));
            panierTable.setItems(panierList);
            updateTotal();
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger le panier: " + e.getMessage());
        }
    }

    private void updateTotal() {
        try {
            if (clientId == -1) return;
            double total = panierService.calculerTotalPanier(clientId);
            totalLabel.setText("Total: " + String.format("%.2f", total) + " DH");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleUpdateQuantity(PanierItem item, int newQuantity) {
        try {
            panierService.modifierQuantite(item.getId(), newQuantity);
            loadPanier(); // Recharger le panier pour mettre à jour l'affichage
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de modifier la quantité: " + e.getMessage());
        }
    }

    private void handleDelete(PanierItem item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Voulez-vous supprimer " + item.getProduitNom() + " du panier ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    panierService.supprimerDuPanier(item.getId());
                    loadPanier(); // Recharger le panier
                    showAlert("Succès", "Article supprimé du panier");
                } catch (SQLException e) {
                    showAlert("Erreur", "Impossible de supprimer l'article: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    public void handleViderPanier() {
        if (panierList.isEmpty()) {
            showAlert("Information", "Votre panier est déjà vide");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir vider votre panier ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    if (clientId == -1) {
                        showAlert("Erreur", "Client non identifié");
                        return;
                    }
                    panierService.viderPanier(clientId);
                    loadPanier(); // Recharger le panier (qui sera vide)
                    showAlert("Succès", "Panier vidé avec succès");
                } catch (SQLException e) {
                    showAlert("Erreur", "Impossible de vider le panier: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    public void handleValiderCommande() {
        if (panierList.isEmpty()) {
            showAlert("Panier vide", "Votre panier est vide. Ajoutez des produits avant de valider.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de commande");
        alert.setHeaderText(null);
        alert.setContentText("Confirmez-vous votre commande ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    if (clientId == -1) {
                        showAlert("Erreur", "Client non identifié");
                        return;
                    }
                    // Passer la commande
                    panierService.passerCommande(clientId, currentUser.getPrenom() + " " + currentUser.getName());

                    // Afficher message de succès
                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Succès");
                    success.setHeaderText(null);
                    success.setContentText("Votre commande a été validée avec succès !");
                    success.showAndWait();

                    // Recharger le panier (qui sera vide)
                    loadPanier();

                } catch (SQLException e) {
                    showAlert("Erreur", "Erreur lors de la validation de la commande: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    public void handleRetour() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/UserHome.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) panierTable.getScene().getWindow();
            stage.setTitle("NEX-ORA - Espace Utilisateur");
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au menu: " + e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        loadPanier();
        showAlert("Succès", "Panier actualisé");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}