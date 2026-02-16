package controller;

import com.pi.entities.Product;
import com.pi.entities.user;
import com.pi.entities.Client;
import com.pi.entity.ProductService;
import com.pi.entity.PanierService;
import com.pi.entity.ClientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.sql.SQLException;

public class CatalogueClientController {

    @FXML private TableView<Product> produitsTable;
    @FXML private TableColumn<Product, String> nomColumn;
    @FXML private TableColumn<Product, String> descriptionColumn;
    @FXML private TableColumn<Product, Double> prixColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;
    @FXML private TableColumn<Product, Void> actionColumn;
    @FXML private TextField searchField;

    private ObservableList<Product> produitsList = FXCollections.observableArrayList();
    private ProductService productService = new ProductService();
    private PanierService panierService = new PanierService();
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
        
        loadProduits();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        // Formatage de la colonne prix
        prixColumn.setCellFactory(column -> new TableCell<Product, Double>() {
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

        setupActionColumn();
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button addButton = new Button("Ajouter au panier");
            private final Spinner<Integer> quantitySpinner = new Spinner<>();
            private final HBox box = new HBox(5, quantitySpinner, addButton);

            {
                addButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                addButton.setPrefWidth(120);
                quantitySpinner.setPrefWidth(60);
                quantitySpinner.setEditable(true);

                addButton.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    int quantity = quantitySpinner.getValue();
                    handleAddToCart(product, quantity);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Product product = getTableView().getItems().get(getIndex());
                    if (product.getQuantite() <= 0) {
                        Label label = new Label("Rupture de stock");
                        label.setStyle("-fx-text-fill: #e74c3c;");
                        setGraphic(label);
                    } else {
                        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, product.getQuantite(), 1));
                        setGraphic(box);
                    }
                }
            }
        });
    }

    private void loadProduits() {
        try {
            produitsList.clear();
            // Afficher TOUS les produits de la base de données
            produitsList.addAll(productService.afficher());
            produitsTable.setItems(produitsList);
            System.out.println("✅ " + produitsList.size() + " produits chargés dans le catalogue");
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les produits: " + e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String searchText = searchField.getText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            loadProduits();
            return;
        }

        try {
            ObservableList<Product> filteredList = FXCollections.observableArrayList();

            for (Product p : productService.afficher()) {
                // Rechercher dans TOUS les produits sans filtrage
                if (p.getNom().toLowerCase().contains(searchText) ||
                        p.getDescription().toLowerCase().contains(searchText)) {
                    filteredList.add(p);
                }
            }

            produitsList.clear();
            produitsList.addAll(filteredList);
            produitsTable.setItems(produitsList);

            if (filteredList.isEmpty()) {
                showAlert("Recherche", "Aucun produit trouvé pour \"" + searchText + "\"");
            }

        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        loadProduits();
        searchField.clear();
        showAlert("Succès", "Catalogue actualisé");
    }

    @FXML
    public void handleGoToPanier() {
        try {
            if (currentUser == null) {
                showAlert("Erreur", "Aucun utilisateur connecté");
                return;
            }

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/Panier.fxml"));
            javafx.scene.Parent root = loader.load();

            PanierController controller = loader.getController();
            controller.setUser(currentUser);

            javafx.stage.Stage stage = (javafx.stage.Stage) produitsTable.getScene().getWindow();
            stage.setTitle("Mon Panier");
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le panier: " + e.getMessage());
        }
    }

    @FXML
    public void handleRetour() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/UserHome.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) produitsTable.getScene().getWindow();
            stage.setTitle("NEX-ORA - Espace Utilisateur");
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au menu: " + e.getMessage());
        }
    }

    private void handleAddToCart(Product product, int quantity) {
        try {
            if (clientId == -1) {
                showAlert("Erreur", "Client non identifié");
                return;
            }

            panierService.ajouterAuPanier(clientId, product.getId(), quantity);
            showAlert("Succès", quantity + " x " + product.getNom() + " ajouté(s) au panier");

        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}