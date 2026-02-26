package controller;

import com.pi.entities.Product;
import com.pi.entities.user;
import com.pi.entity.ProductService;
import com.pi.entity.PanierService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

public class CatalogueClientController {

    @FXML private FlowPane produitsContainer;
    @FXML private TextField searchField;
    @FXML private Label countLabel;
    @FXML private VBox emptyMessage;

    private ProductService productService = new ProductService();
    private PanierService panierService = new PanierService();
    private user currentUser;
    private int clientId = -1;
    private List<Product> allProducts;

    public void setUser(user user) {
        this.currentUser = user;
        this.clientId = user.getId();
        System.out.println("✅ Utilisateur connecté - ID: " + clientId + ", Nom: " + user.getPrenom() + " " + user.getName());
        loadProduits();
    }

    @FXML
    public void initialize() {
        // Initialisation si nécessaire
    }

    private void loadProduits() {
        try {
            produitsContainer.getChildren().clear();
            allProducts = productService.afficher().stream()
                    .filter(p -> p.getQuantite() > 0 && "actif".equals(p.getStatut()))
                    .toList();
            
            displayProducts(allProducts);
            updateCount(allProducts.size());
            
            System.out.println("✅ " + allProducts.size() + " produits chargés dans le catalogue");
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les produits: " + e.getMessage());
        }
    }

    private void displayProducts(List<Product> products) {
        produitsContainer.getChildren().clear();
        
        if (products.isEmpty()) {
            emptyMessage.setVisible(true);
            produitsContainer.setVisible(false);
        } else {
            emptyMessage.setVisible(false);
            produitsContainer.setVisible(true);
            
            for (Product p : products) {
                produitsContainer.getChildren().add(createProductCard(p));
            }
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); " +
                     "-fx-padding: 0;");
        card.setPrefWidth(280);
        card.setAlignment(Pos.TOP_CENTER);

        // Container pour l'image
        VBox imageContainer = new VBox();
        imageContainer.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 12 12 0 0;");
        imageContainer.setPrefHeight(200);
        imageContainer.setAlignment(Pos.CENTER);
        
        ImageView imageView = new ImageView();
        imageView.setFitWidth(280);
        imageView.setFitHeight(200);
        imageView.setPreserveRatio(true);
        
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            try {
                File imageFile = new File(product.getImageUrl());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    imageView.setImage(image);
                } else {
                    // Image par défaut
                    Label noImage = new Label("📦");
                    noImage.setStyle("-fx-font-size: 48px; -fx-text-fill: #9CA3AF;");
                    imageContainer.getChildren().add(noImage);
                }
            } catch (Exception e) {
                Label noImage = new Label("📦");
                noImage.setStyle("-fx-font-size: 48px; -fx-text-fill: #9CA3AF;");
                imageContainer.getChildren().add(noImage);
            }
        } else {
            Label noImage = new Label("📦");
            noImage.setStyle("-fx-font-size: 48px; -fx-text-fill: #9CA3AF;");
            imageContainer.getChildren().add(noImage);
        }
        
        if (imageView.getImage() != null) {
            imageContainer.getChildren().add(imageView);
        }

        // Container pour le contenu
        VBox contentBox = new VBox(10);
        contentBox.setStyle("-fx-padding: 15;");
        
        // Nom du produit
        Label nomLabel = new Label(product.getNom());
        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1F2937;");
        nomLabel.setWrapText(true);
        nomLabel.setMaxWidth(250);

        // Description
        Label descLabel = new Label(product.getDescription() != null ? 
            (product.getDescription().length() > 80 ? 
                product.getDescription().substring(0, 80) + "..." : 
                product.getDescription()) : 
            "Pas de description");
        descLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(250);
        descLabel.setMaxHeight(60);

        // Prix
        Label prixLabel = new Label(String.format("%.2f DH", product.getPrix()));
        prixLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");

        // Stock disponible
        HBox stockBox = new HBox(5);
        stockBox.setAlignment(Pos.CENTER_LEFT);
        Label stockIcon = new Label("✓");
        stockIcon.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        Label stockLabel = new Label(product.getQuantite() + " en stock");
        stockLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60;");
        stockBox.getChildren().addAll(stockIcon, stockLabel);

        // Sélecteur de quantité et bouton
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER);
        actionBox.setStyle("-fx-padding: 10 0 0 0;");
        
        Spinner<Integer> quantitySpinner = new Spinner<>();
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, product.getQuantite(), 1));
        quantitySpinner.setPrefWidth(80);
        quantitySpinner.setEditable(true);
        quantitySpinner.setStyle("-fx-font-size: 14px;");
        
        Button addButton = new Button("🛒 Ajouter au panier");
        addButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                          "-fx-padding: 10 20; -fx-cursor: hand; -fx-font-size: 13px; " +
                          "-fx-background-radius: 6;");
        addButton.setPrefWidth(250);
        addButton.setOnAction(e -> handleAddToCart(product, quantitySpinner.getValue()));
        
        actionBox.getChildren().addAll(quantitySpinner, addButton);
        VBox.setMargin(actionBox, new javafx.geometry.Insets(5, 0, 0, 0));

        contentBox.getChildren().addAll(nomLabel, descLabel, prixLabel, stockBox, actionBox);
        card.getChildren().addAll(imageContainer, contentBox);
        
        return card;
    }

    private void handleAddToCart(Product product, int quantity) {
        try {
            if (clientId == -1) {
                showAlert("Erreur", "Vous devez être connecté pour ajouter au panier");
                return;
            }

            // Ajouter au panier (la méthode gère automatiquement les doublons)
            panierService.ajouterAuPanier(clientId, product.getId(), quantity);

            showAlert("Succès", quantity + " x " + product.getNom() + " ajouté(s) au panier !");
            System.out.println("✅ Produit ajouté au panier: " + product.getNom() + " (x" + quantity + ")");
            
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible d'ajouter au panier: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleSearch() {
        String searchText = searchField.getText().trim().toLowerCase();
        
        if (searchText.isEmpty()) {
            displayProducts(allProducts);
            updateCount(allProducts.size());
            return;
        }

        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getNom().toLowerCase().contains(searchText) ||
                           (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchText)))
                .toList();
        
        displayProducts(filtered);
        updateCount(filtered.size());
        System.out.println("🔍 Recherche: " + filtered.size() + " produits trouvés");
    }

    @FXML
    public void handleClearSearch() {
        searchField.clear();
        displayProducts(allProducts);
        updateCount(allProducts.size());
    }

    private void updateCount(int count) {
        countLabel.setText(count + " produit" + (count > 1 ? "s" : "") + " disponible" + (count > 1 ? "s" : ""));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
