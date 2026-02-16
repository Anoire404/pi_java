package controller;

import com.pi.entities.Product;
import com.pi.entity.ProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.sql.SQLException;

public class GestionProduitsController {

    @FXML private TableView<Product> produitsTable;
    @FXML private TableColumn<Product, String> nomColumn;
    @FXML private TableColumn<Product, Double> prixColumn;
    @FXML private TableColumn<Product, Integer> quantiteColumn;
    @FXML private TableColumn<Product, String> statutColumn;
    @FXML private TableColumn<Product, Void> actionsColumn;
    @FXML private TextField searchField;

    @FXML private VBox formContainer;
    @FXML private Label formTitle;
    @FXML private TextField nomField;
    @FXML private TextArea descriptionField;
    @FXML private TextField prixField;
    @FXML private TextField quantiteField;
    @FXML private ComboBox<String> statutComboBox;

    private ObservableList<Product> produitsList = FXCollections.observableArrayList();
    private ProductService productService = new ProductService();

    private int partenaireId = -1;
    private Product selectedProduct;
    private boolean isEditMode = false;

    // ✅ Reçoit uniquement l'ID du partenaire
    public void setPartenaireId(int id) {
        this.partenaireId = id;
        System.out.println("✅ GestionProduits - partenaireId reçu: " + id);
        loadProduits();
    }

    @FXML
    public void initialize() {
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));

        statutComboBox.getItems().addAll("actif", "inactif", "rupture");
        statutComboBox.setValue("actif");

        setupActionsColumn();
        formContainer.setVisible(false);
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button("Modifier");
            private final Button deleteButton = new Button("Supprimer");
            private final HBox buttons = new HBox(5, editButton, deleteButton);

            {
                editButton.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    handleEdit(p);
                });
                deleteButton.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    handleDelete(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    private void loadProduits() {
        if (partenaireId == -1) {
            System.out.println("⚠️ partenaireId non défini - impossible de charger les produits");
            return;
        }
        try {
            System.out.println("🔄 Chargement des produits pour partenaire ID: " + partenaireId);
            produitsList.clear();
            produitsList.addAll(productService.getByPartenaire(partenaireId));
            produitsTable.setItems(produitsList);
            System.out.println("✅ " + produitsList.size() + " produits chargés et affichés dans la table");
            
            // Debug: afficher les produits
            for (Product p : produitsList) {
                System.out.println("  - " + p.getNom() + " (Prix: " + p.getPrix() + ", Stock: " + p.getQuantite() + ")");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL lors du chargement des produits: " + e.getMessage());
            e.printStackTrace();
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleAdd() {
        if (partenaireId == -1) {
            showAlert("Erreur", "Partenaire non identifié");
            return;
        }
        isEditMode = false;
        selectedProduct = null;
        formTitle.setText("Ajouter un produit");
        clearForm();
        formContainer.setVisible(true);
    }

    private void handleEdit(Product p) {
        if (partenaireId == -1) return;
        isEditMode = true;
        selectedProduct = p;
        formTitle.setText("Modifier un produit");
        nomField.setText(p.getNom());
        descriptionField.setText(p.getDescription());
        prixField.setText(String.valueOf(p.getPrix()));
        quantiteField.setText(String.valueOf(p.getQuantite()));
        statutComboBox.setValue(p.getStatut());
        formContainer.setVisible(true);
    }

    @FXML
    public void handleSave() {
        if (partenaireId == -1) {
            showAlert("Erreur", "Partenaire non identifié");
            return;
        }

        try {
            String nom = nomField.getText().trim();
            String desc = descriptionField.getText().trim();
            double prix = Double.parseDouble(prixField.getText().trim());
            int qte = Integer.parseInt(quantiteField.getText().trim());
            String statut = statutComboBox.getValue();

            if (nom.isEmpty()) {
                showAlert("Erreur", "Le nom est obligatoire");
                return;
            }

            if (isEditMode && selectedProduct != null) {
                selectedProduct.setNom(nom);
                selectedProduct.setDescription(desc);
                selectedProduct.setPrix(prix);
                selectedProduct.setQuantite(qte);
                selectedProduct.setStatut(statut);
                productService.modifierProduitPartenaire(selectedProduct, partenaireId);
                showAlert("Succès", "Produit modifié");
            } else {
                Product p = new Product(nom, prix, partenaireId);
                p.setDescription(desc);
                p.setQuantite(qte);
                p.setStatut(statut);
                productService.ajouter(p);
                showAlert("Succès", "Produit ajouté");
            }

            handleCancel();
            loadProduits();

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Valeurs numériques invalides");
        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void handleDelete(Product p) {
        if (partenaireId == -1) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setContentText("Supprimer " + p.getNom() + " ?");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try {
                    productService.supprimerProduitPartenaire(p.getId(), partenaireId);
                    loadProduits();
                    showAlert("Succès", "Produit supprimé");
                } catch (SQLException e) {
                    showAlert("Erreur", e.getMessage());
                }
            }
        });
    }

    @FXML
    public void handleCancel() {
        clearForm();
        formContainer.setVisible(false);
    }

    @FXML
    public void handleSearch() {
        String text = searchField.getText().trim().toLowerCase();
        if (text.isEmpty()) {
            loadProduits();
            return;
        }
        try {
            ObservableList<Product> filtered = FXCollections.observableArrayList();
            for (Product p : productService.getByPartenaire(partenaireId)) {
                if (p.getNom().toLowerCase().contains(text) ||
                        p.getDescription().toLowerCase().contains(text)) {
                    filtered.add(p);
                }
            }
            produitsList.clear();
            produitsList.addAll(filtered);
            produitsTable.setItems(produitsList);
        } catch (SQLException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        loadProduits();
        searchField.clear();
    }

    @FXML
    public void handleClearSearch() {
        searchField.clear();
        loadProduits();
    }

    private void clearForm() {
        nomField.clear();
        descriptionField.clear();
        prixField.clear();
        quantiteField.clear();
        statutComboBox.setValue("actif");
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(message);
        a.show();
    }

    @FXML
    public void handleRetour() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) produitsTable.getScene().getWindow();
            stage.setTitle("NEX-ORA - Espace Partenaire");
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au menu: " + e.getMessage());
        }
    }
}