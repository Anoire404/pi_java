package controller;

import com.pi.entities.Product;
import com.pi.entity.ProductService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

public class GestionProduitsController {

    @FXML private FlowPane produitsContainer;
    @FXML private VBox formContainer;
    @FXML private Label formTitle;
    @FXML private TextField nomField;
    @FXML private Label nomError;
    @FXML private TextArea descriptionField;
    @FXML private Label descriptionError;
    @FXML private TextField prixField;
    @FXML private Label prixError;
    @FXML private TextField quantiteField;
    @FXML private Label quantiteError;
    @FXML private ComboBox<String> statutComboBox;
    @FXML private TextField imagePathField;
    @FXML private ImageView imagePreview;

    private ProductService productService = new ProductService();
    private int partenaireId = 1;
    private Product selectedProduct;
    private boolean isEditMode = false;
    private File selectedImageFile = null;

    public void setPartenaireId(int id) {
        this.partenaireId = id;
        System.out.println("✅ GestionProduits - partenaireId reçu: " + id);
        loadProduits();
    }

    @FXML
    public void initialize() {
        // Valeurs correspondant à l'ENUM de la base de données
        statutComboBox.getItems().addAll("actif", "inactif","rupture");
        statutComboBox.setValue("actif");
        formContainer.setVisible(false);
        loadProduits();
    }

    private void loadProduits() {
        try {
            produitsContainer.getChildren().clear();
            var produits = productService.getByPartenaire(partenaireId);
            
            for (Product p : produits) {
                produitsContainer.getChildren().add(createProductCard(p));
            }
            
            System.out.println("✅ " + produits.size() + " produits chargés");
        } catch (SQLException e) {
            System.out.println("⚠️ Erreur chargement produits: " + e.getMessage());
            showAlert("Erreur", e.getMessage());
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); " +
                     "-fx-padding: 15;");
        card.setPrefWidth(250);
        card.setAlignment(Pos.TOP_CENTER);

        // Image du produit
        ImageView imageView = new ImageView();
        imageView.setFitWidth(220);
        imageView.setFitHeight(180);
        imageView.setPreserveRatio(true);
        imageView.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 4;");
        
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            try {
                File imageFile = new File(product.getImageUrl());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    imageView.setImage(image);
                } else {
                    imageView.setImage(null);
                }
            } catch (Exception e) {
                imageView.setImage(null);
            }
        }

        // Nom du produit
        Label nomLabel = new Label(product.getNom());
        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1F2937;");
        nomLabel.setWrapText(true);
        nomLabel.setMaxWidth(220);

        // Description
        Label descLabel = new Label(product.getDescription() != null ? 
            (product.getDescription().length() > 60 ? 
                product.getDescription().substring(0, 60) + "..." : 
                product.getDescription()) : 
            "Pas de description");
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(220);

        // Prix et stock
        HBox infoBox = new HBox(10);
        infoBox.setAlignment(Pos.CENTER);
        
        Label prixLabel = new Label(String.format("%.2f DH", product.getPrix()));
        prixLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");
        
        Label stockLabel = new Label("Stock: " + product.getQuantite());
        stockLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
        
        infoBox.getChildren().addAll(prixLabel, new Region(), stockLabel);
        HBox.setHgrow(infoBox.getChildren().get(1), Priority.ALWAYS);

        // Statut
        Label statutLabel = new Label(product.getStatut().toUpperCase());
        String statutColor = product.getStatut().equals("actif") ? "#27ae60" : 
                            product.getStatut().equals("rupture") ? "#e74c3c" : "#95a5a6";
        statutLabel.setStyle("-fx-background-color: " + statutColor + "; " +
                            "-fx-text-fill: white; -fx-padding: 4 12; " +
                            "-fx-background-radius: 12; -fx-font-size: 11px;");

        // Boutons d'action
        HBox buttonsBox = new HBox(8);
        buttonsBox.setAlignment(Pos.CENTER);
        
        Button editBtn = new Button("✏️ Modifier");
        editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-padding: 6 12; -fx-cursor: hand; -fx-font-size: 12px;");
        editBtn.setOnAction(e -> handleEdit(product));
        
        Button deleteBtn = new Button("🗑️ Supprimer");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                          "-fx-padding: 6 12; -fx-cursor: hand; -fx-font-size: 12px;");
        deleteBtn.setOnAction(e -> handleDelete(product));
        
        buttonsBox.getChildren().addAll(editBtn, deleteBtn);

        card.getChildren().addAll(imageView, nomLabel, descLabel, infoBox, statutLabel, buttonsBox);
        return card;
    }

    @FXML
    public void handleAdd() {
        isEditMode = false;
        selectedProduct = null;
        formTitle.setText("Ajouter un produit");
        clearForm();
        formContainer.setVisible(true);
    }

    @FXML
    public void handleSelectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File file = fileChooser.showOpenDialog(imagePathField.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            imagePathField.setText(file.getName());
            
            try {
                Image image = new Image(file.toURI().toString());
                imagePreview.setImage(image);
                imagePreview.setVisible(true);
                System.out.println("✅ Image sélectionnée: " + file.getAbsolutePath());
            } catch (Exception e) {
                System.out.println("❌ Erreur lors du chargement de l'aperçu: " + e.getMessage());
            }
        }
    }
    
    private String saveImage(File imageFile) {
        if (imageFile == null) return null;
        
        try {
            Path imagesDir = Paths.get("images/products");
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
            }
            
            String fileName = System.currentTimeMillis() + "_" + imageFile.getName();
            Path targetPath = imagesDir.resolve(fileName);
            
            Files.copy(imageFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("✅ Image sauvegardée: " + targetPath.toString());
            return "images/products/" + fileName;
            
        } catch (IOException e) {
            System.out.println("❌ Erreur lors de la sauvegarde de l'image: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void handleEdit(Product p) {
        isEditMode = true;
        selectedProduct = p;
        formTitle.setText("Modifier un produit");
        nomField.setText(p.getNom());
        descriptionField.setText(p.getDescription());
        prixField.setText(String.valueOf(p.getPrix()));
        quantiteField.setText(String.valueOf(p.getQuantite()));
        statutComboBox.setValue(p.getStatut());
        
        if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
            imagePathField.setText(p.getImageUrl());
            try {
                File imageFile = new File(p.getImageUrl());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    imagePreview.setImage(image);
                    imagePreview.setVisible(true);
                } else {
                    imagePreview.setVisible(false);
                }
            } catch (Exception e) {
                imagePreview.setVisible(false);
            }
        } else {
            imagePathField.setText("Aucune image");
            imagePreview.setVisible(false);
        }
        selectedImageFile = null;
        
        formContainer.setVisible(true);
    }

    @FXML
    public void handleSave() {
        // Réinitialiser les erreurs
        clearErrors();
        
        // Valider les champs
        boolean isValid = true;
        
        String nom = nomField.getText().trim();
        if (nom.isEmpty()) {
            showFieldError(nomError, "Le nom du produit est obligatoire");
            isValid = false;
        }
        
        String prixText = prixField.getText().trim();
        double prix = 0;
        if (prixText.isEmpty()) {
            showFieldError(prixError, "Le prix est obligatoire");
            isValid = false;
        } else {
            try {
                prix = Double.parseDouble(prixText);
                if (prix <= 0) {
                    showFieldError(prixError, "Le prix doit être supérieur à 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                showFieldError(prixError, "Le prix doit être un nombre valide");
                isValid = false;
            }
        }
        
        String quantiteText = quantiteField.getText().trim();
        int qte = 0;
        if (quantiteText.isEmpty()) {
            showFieldError(quantiteError, "La quantité est obligatoire");
            isValid = false;
        } else {
            try {
                qte = Integer.parseInt(quantiteText);
                if (qte < 0) {
                    showFieldError(quantiteError, "La quantité ne peut pas être négative");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                showFieldError(quantiteError, "La quantité doit être un nombre entier");
                isValid = false;
            }
        }
        
        if (!isValid) {
            return;
        }

        try {
            String desc = descriptionField.getText().trim();
            String statut = statutComboBox.getValue();

            String imageUrl = null;
            if (selectedImageFile != null) {
                imageUrl = saveImage(selectedImageFile);
            } else if (isEditMode && selectedProduct != null) {
                imageUrl = selectedProduct.getImageUrl();
            }

            if (isEditMode && selectedProduct != null) {
                selectedProduct.setNom(nom);
                selectedProduct.setDescription(desc);
                selectedProduct.setPrix(prix);
                selectedProduct.setQuantite(qte);
                selectedProduct.setStatut(statut);
                selectedProduct.setImageUrl(imageUrl);
                productService.modifierProduitPartenaire(selectedProduct, partenaireId);
                showAlert("Succès", "Produit modifié avec succès");
            } else {
                Product p = new Product(nom, prix, partenaireId);
                p.setDescription(desc);
                p.setQuantite(qte);
                p.setStatut(statut);
                p.setImageUrl(imageUrl);
                productService.ajouter(p);
                showAlert("Succès", "Produit ajouté avec succès");
            }

            handleCancel();
            loadProduits();

        } catch (SQLException e) {
            showAlert("Erreur", "Erreur lors de l'enregistrement: " + e.getMessage());
        }
    }
    
    private void showFieldError(Label errorLabel, String message) {
        errorLabel.setText("⚠ " + message);
        errorLabel.setVisible(true);
    }
    
    private void clearErrors() {
        nomError.setVisible(false);
        descriptionError.setVisible(false);
        prixError.setVisible(false);
        quantiteError.setVisible(false);
    }

    private void handleDelete(Product p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le produit");
        alert.setContentText("Voulez-vous vraiment supprimer " + p.getNom() + " ?");
        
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

    private void clearForm() {
        nomField.clear();
        descriptionField.clear();
        prixField.clear();
        quantiteField.clear();
        statutComboBox.setValue("actif");
        imagePathField.clear();
        imagePreview.setImage(null);
        imagePreview.setVisible(false);
        selectedImageFile = null;
        clearErrors();
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(message);
        a.show();
    }
}
