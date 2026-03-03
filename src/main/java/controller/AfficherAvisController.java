package controller;

import com.pi.api.SimpleToxicityDetector;
import com.pi.entities.Avis;
import com.pi.entities.Commentaire;
import com.pi.entities.user;
import com.pi.entity.*;
import com.pi.utils.AlertUtils;
import com.pi.validation.ValidationException;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AfficherAvisController {
    
    @FXML private BorderPane rootPane;
    @FXML private TextField searchField;
    @FXML private Button sortButton;
    @FXML private Button themeToggleBtn;
    @FXML private TabPane centerTabs;
    
    @FXML private TableView<Avis> avisTable;
    @FXML private TableColumn<Avis, String> colAvisUser;
    @FXML private TableColumn<Avis, Number> colAvisRating;
    @FXML private TableColumn<Avis, String> colAvisTitre;
    @FXML private TableColumn<Avis, String> colAvisImage;
    @FXML private TableColumn<Avis, String> colAvisCreated;
    
    @FXML private TableView<Commentaire> comTable;
    @FXML private TableColumn<Commentaire, Number> colComAvis;
    @FXML private TableColumn<Commentaire, String> colComUser;
    @FXML private TableColumn<Commentaire, String> colComContenu;
    @FXML private TableColumn<Commentaire, String> colComCreated;
    
    @FXML private Label selectedAvisLabel;
    @FXML private ComboBox<user> comUserCombo;
    @FXML private TextArea comContenuArea;
    @FXML private Button addComButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    
    @FXML private Label comUserError;
    @FXML private Label comContenuError;
    @FXML private Label comToxicityWarning;
    
    private boolean isDarkMode = false;
    private PauseTransition spellcheckPause;
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    
    private final AvisService avisService = new AvisService();
    private final CommentaireService commentaireService = new CommentaireService();
    private final userservice userService = new userservice();
    private final UserWarningService warningService = new UserWarningService();
    private final EmailService emailService = new EmailService();
    
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    private List<user> cachedUsers = List.of();
    
    private final ObservableList<Avis> avisData = FXCollections.observableArrayList();
    private final FilteredList<Avis> avisFiltered = new FilteredList<>(avisData, a -> true);
    private final SortedList<Avis> avisSorted = new SortedList<>(avisFiltered);
    
    private final ObservableList<Commentaire> commentaireData = FXCollections.observableArrayList();
    
    @FXML
    public void initialize() {
        setupTables();
        setupSearch();
        setupActionsState();
        setupUserCombos();
        
        // Charger le CSS immédiatement sur le rootPane
        if (rootPane != null) {
            rootPane.getStylesheets().clear();
            try {
                rootPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            } catch (Exception e) {
                System.err.println("Erreur chargement CSS: " + e.getMessage());
            }
        }
        
        // Configurer la correction orthographique automatique pour les commentaires
        setupAutoSpellcheck();
        
        onRefresh();
    }
    
    private void setupAutoSpellcheck() {
        if (comContenuArea == null) return;
        
        // Créer une pause de 2 secondes après la dernière frappe
        spellcheckPause = new PauseTransition(Duration.seconds(2));
        spellcheckPause.setOnFinished(event -> autoCorrectText());
        
        // Écouter les changements dans le TextArea
        comContenuArea.textProperty().addListener((observable, oldValue, newValue) -> {
            // Redémarrer le timer à chaque frappe
            spellcheckPause.stop();
            if (newValue != null && !newValue.trim().isEmpty() && newValue.length() > 3) {
                spellcheckPause.playFromStart();
            }
        });
        
        System.out.println("✅ Correction orthographique automatique activée (commentaires)");
    }
    
    private void autoCorrectText() {
        String text = comContenuArea.getText();
        if (text == null || text.trim().isEmpty()) return;
        
        // Appeler l'API de correction en arrière-plan
        new Thread(() -> {
            try {
                String correctedText = callSpellcheckAPI(text);
                if (correctedText != null && !correctedText.equals(text)) {
                    // Mettre à jour le texte sur le thread JavaFX
                    Platform.runLater(() -> {
                        int caretPosition = comContenuArea.getCaretPosition();
                        comContenuArea.setText(correctedText);
                        // Restaurer la position du curseur (approximativement)
                        if (caretPosition <= correctedText.length()) {
                            comContenuArea.positionCaret(caretPosition);
                        }
                        System.out.println("✓ Commentaire corrigé automatiquement");
                    });
                }
            } catch (Exception e) {
                System.err.println("Correction orthographique non disponible: " + e.getMessage());
            }
        }).start();
    }
    
    private String callSpellcheckAPI(String text) throws Exception {
        String jsonPayload = String.format(
            "{\"text\": \"%s\", \"language\": \"fr\"}",
            escapeJson(text)
        );
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:8090/api/spellcheck"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return extractCorrectedText(response.body());
        }
        
        throw new IOException("SpellcheckServer error: " + response.statusCode());
    }
    
    private String extractCorrectedText(String jsonResponse) {
        // Parse simple du JSON pour extraire "correctedText"
        int start = jsonResponse.indexOf("\"correctedText\":\"");
        if (start == -1) return null;
        
        start += 17; // Longueur de "correctedText":"
        int end = jsonResponse.indexOf("\"", start);
        if (end == -1) return null;
        
        String corrected = jsonResponse.substring(start, end);
        return unescapeJson(corrected);
    }
    
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    private String unescapeJson(String text) {
        return text.replace("\\n", "\n")
                   .replace("\\r", "\r")
                   .replace("\\t", "\t")
                   .replace("\\\"", "\"")
                   .replace("\\\\", "\\");
    }
    
    private void setupTables() {
        // Avis (sans colonne ID)
        colAvisUser.setCellValueFactory(v -> new SimpleStringProperty(userLabel(v.getValue().getUserId())));
        colAvisRating.setCellValueFactory(v -> new SimpleIntegerProperty(v.getValue().getRating()));
        colAvisTitre.setCellValueFactory(v -> new SimpleStringProperty(safe(v.getValue().getTitre())));
        colAvisCreated.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().getCreatedAt() == null ? "" : DT.format(v.getValue().getCreatedAt())
        ));
        
        // Colonne Image avec affichage visuel (Images et GIFs)
        colAvisImage.setCellFactory(column -> new TableCell<Avis, String>() {
            private final ImageView imageView = new ImageView();
            
            {
                imageView.setFitWidth(80);
                imageView.setFitHeight(60);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
            }
            
            @Override
            protected void updateItem(String mediaPath, boolean empty) {
                super.updateItem(mediaPath, empty);
                
                if (empty || mediaPath == null || mediaPath.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    try {
                        // Vérifier si c'est une URL (GIF) ou un chemin local (Image)
                        if (mediaPath.startsWith("http://") || mediaPath.startsWith("https://")) {
                            // C'est un GIF (URL)
                            Image image = new Image(mediaPath, 80, 60, true, true, true);
                            imageView.setImage(image);
                            setGraphic(imageView);
                            setText(null);
                        } else {
                            // C'est une image locale
                            File file = new File(mediaPath);
                            if (file.exists()) {
                                Image image = new Image(file.toURI().toString(), 80, 60, true, true);
                                imageView.setImage(image);
                                setGraphic(imageView);
                                setText(null);
                            } else {
                                setGraphic(null);
                                setText("❌");
                            }
                        }
                    } catch (Exception e) {
                        setGraphic(null);
                        setText("❌");
                    }
                }
            }
        });
        
        colAvisImage.setCellValueFactory(v -> {
            String mediaPath = v.getValue().getMediaPath(); // Image ou GIF
            return new SimpleStringProperty(mediaPath);
        });
        
        // Commentaires (sans colonne ID)
        colComAvis.setCellValueFactory(v -> new SimpleIntegerProperty(v.getValue().getAvisId()));
        colComUser.setCellValueFactory(v -> new SimpleStringProperty(userLabel(v.getValue().getUserId())));
        colComContenu.setCellValueFactory(v -> new SimpleStringProperty(safe(v.getValue().getContenu())));
        colComCreated.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().getCreatedAt() == null ? "" : DT.format(v.getValue().getCreatedAt())
        ));
        
        avisTable.setItems(avisSorted);
        comTable.setItems(commentaireData);
        
        avisTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n == null) {
                if (selectedAvisLabel != null) selectedAvisLabel.setText("Aucun avis sélectionné");
                commentaireData.clear();
                return;
            }
            if (selectedAvisLabel != null) {
                selectedAvisLabel.setText("Avis sélectionné: " + safe(n.getTitre()));
            }
            loadCommentairesForSelectedAvis();
        });
        
        centerTabs.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null && Objects.equals(n.getId(), "tabCommentaires")) {
                loadCommentairesForSelectedAvis();
            }
        });
    }
    
    private void setupSearch() {
        if (searchField == null) return;
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = (newV == null ? "" : newV.trim()).toLowerCase(Locale.ROOT);
            avisFiltered.setPredicate(a -> matchesAvis(a, q));
        });
    }
    
    private boolean matchesAvis(Avis a, String q) {
        if (q.isEmpty()) return true;
        String hay = (userLabel(a.getUserId()) + " " + safe(a.getTitre()) + " " + safe(a.getContenu()))
                .toLowerCase(Locale.ROOT);
        return hay.contains(q);
    }
    
    private void setupActionsState() {
        if (editButton != null && deleteButton != null) {
            editButton.disableProperty().bind(
                    Bindings.createBooleanBinding(
                            this::noSelectionOnActiveTab,
                            centerTabs.getSelectionModel().selectedItemProperty(),
                            avisTable.getSelectionModel().selectedItemProperty(),
                            comTable.getSelectionModel().selectedItemProperty()
                    )
            );
            deleteButton.disableProperty().bind(editButton.disableProperty());
        }
        if (addComButton != null) {
            addComButton.disableProperty().bind(avisTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }
    
    private boolean noSelectionOnActiveTab() {
        Tab active = centerTabs.getSelectionModel().getSelectedItem();
        if (active == null) return true;
        if (Objects.equals(active.getId(), "tabAvis")) {
            return avisTable.getSelectionModel().getSelectedItem() == null;
        }
        return comTable.getSelectionModel().getSelectedItem() == null;
    }
    
    private void setupUserCombos() {
        if (comUserCombo != null) {
            comUserCombo.setPromptText("Sélectionner un utilisateur...");
            comUserCombo.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(user u, boolean empty) {
                    super.updateItem(u, empty);
                    setText(empty || u == null ? null : formatUser(u));
                }
            });
            comUserCombo.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(user u, boolean empty) {
                    super.updateItem(u, empty);
                    setText(empty || u == null ? "Sélectionner..." : formatUser(u));
                }
            });
        }
    }
    
    @FXML
    public void onRefresh() {
        try {
            cachedUsers = userService.afficher();
            
            if (comUserCombo != null) {
                comUserCombo.setItems(FXCollections.observableArrayList(cachedUsers));
                comUserCombo.getSelectionModel().clearSelection();
            }
            
            avisData.setAll(avisService.afficher());
            
            Avis selected = avisTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                avisData.stream().filter(a -> a.getId() == selected.getId()).findFirst()
                        .ifPresent(a -> avisTable.getSelectionModel().select(a));
            } else {
                commentaireData.clear();
                if (selectedAvisLabel != null) selectedAvisLabel.setText("Aucun avis sélectionné");
            }
            
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    private void loadCommentairesForSelectedAvis() {
        Avis selected = avisTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            commentaireData.clear();
            return;
        }
        
        try {
            commentaireData.setAll(commentaireService.afficherParAvis(selected.getId()));
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    @FXML
    public void onAddNew() {
        navigateToAjout();
    }
    
    @FXML
    public void onAddCommentaire() {
        clearAllErrors();
        
        Avis selectedAvis = avisTable.getSelectionModel().getSelectedItem();
        if (selectedAvis == null) {
            AlertUtils.error("Erreur", "Sélectionnez un avis d'abord.");
            return;
        }
        
        user u = comUserCombo.getSelectionModel().getSelectedItem();
        if (u == null) {
            markInvalid(comUserCombo, comUserError, "Sélectionnez un utilisateur.");
            return;
        }
        
        String contenu = safe(comContenuArea.getText()).trim();
        if (contenu.length() < 3 || contenu.length() > 2000) {
            markInvalid(comContenuArea, comContenuError, "Contenu: 3 à 2000 caractères.");
            return;
        }
        
        try {
            // Vérifier si l'utilisateur est bloqué (optionnel)
            try {
                if (warningService.isUserBlocked(u.getId())) {
                    AlertUtils.error("Compte bloqué", 
                        "Cet utilisateur a été bloqué suite à des violations répétées.");
                    return;
                }
            } catch (Exception e) {
                // Table user_warnings n'existe pas encore - continuer
            }
            
            // Analyse de toxicité avec détecteur local
            try {
                SimpleToxicityDetector.ToxicityResult toxicity = SimpleToxicityDetector.analyze(contenu);
                
                if (toxicity.isToxic()) {
                    int warningCount = warningService.getWarningCount(u.getId());
                    warningService.addWarning(u.getId());
                    
                    int newWarningCount = warningCount + 1;
                    
                    try {
                        emailService.sendWarningEmail(u, newWarningCount, contenu);
                    } catch (Exception emailEx) {
                        System.err.println("Email non envoyé: " + emailEx.getMessage());
                    }
                    
                    if (newWarningCount >= 3) {
                        AlertUtils.error("Compte bloqué", 
                            "L'utilisateur a été bloqué suite à des violations répétées.");
                        return;
                    }
                    
                    String warningMsg = String.format(
                        "⚠️ Contenu potentiellement inapproprié (%.0f%% toxicité).\n" +
                        "Mots détectés: %s\n" +
                        "Avertissement %d/3.",
                        toxicity.getToxicityScore() * 100,
                        toxicity.getDetectedWord(),
                        newWarningCount
                    );
                    
                    if (comToxicityWarning != null) {
                        comToxicityWarning.setText(warningMsg);
                        comToxicityWarning.setManaged(true);
                        comToxicityWarning.setVisible(true);
                    }
                    
                    boolean proceed = AlertUtils.confirm("Contenu inapproprié", 
                        warningMsg + "\n\nVoulez-vous quand même ajouter ce commentaire ?");
                    
                    if (!proceed) return;
                }
            } catch (Exception apiEx) {
                // Erreur - continuer sans vérification
                System.err.println("Détection toxicité non disponible: " + apiEx.getMessage());
            }
            
            Commentaire c = new Commentaire(selectedAvis.getId(), u.getId(), contenu);
            commentaireService.ajouter(c);
            
            comContenuArea.clear();
            comUserCombo.getSelectionModel().clearSelection();
            loadCommentairesForSelectedAvis();
            
            Tab t = findTab("tabCommentaires");
            if (t != null) centerTabs.getSelectionModel().select(t);
            
        } catch (ValidationException ve) {
            AlertUtils.error("Validation", ve.getMessage());
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    @FXML
    public void onEdit() {
        Tab active = centerTabs.getSelectionModel().getSelectedItem();
        if (active == null) return;
        
        if (Objects.equals(active.getId(), "tabAvis")) editAvis();
        else editCommentaire();
    }
    
    @FXML
    public void onDelete() {
        Tab active = centerTabs.getSelectionModel().getSelectedItem();
        if (active == null) return;
        
        if (Objects.equals(active.getId(), "tabAvis")) deleteAvis();
        else deleteCommentaire();
    }
    
    private void editAvis() {
        Avis selected = avisTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        try {
            cachedUsers = userService.afficher();
            AvisDialog d = new AvisDialog(cachedUsers, selected);
            d.showAndWait().ifPresent(updated -> {
                try {
                    avisService.setToUpdate(updated);
                    avisService.modifier(selected.getId());
                    onRefresh();
                } catch (ValidationException ve) {
                    AlertUtils.error("Validation", ve.getMessage());
                } catch (SQLException e) {
                    AlertUtils.error("Erreur BD", e.getMessage());
                }
            });
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    private void deleteAvis() {
        Avis selected = avisTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        if (!AlertUtils.confirm("Suppression", 
            "Supprimer l'avis \"" + safe(selected.getTitre()) + "\" ? " +
            "(Les commentaires associés seront également supprimés)")) return;
        
        try {
            avisService.supprimer(selected.getId());
            onRefresh();
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    private void editCommentaire() {
        Commentaire selected = comTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        try {
            cachedUsers = userService.afficher();
            CommentaireDialog d = new CommentaireDialog(cachedUsers, selected);
            d.showAndWait().ifPresent(updated -> {
                try {
                    commentaireService.setToUpdate(updated);
                    commentaireService.modifier(selected.getId());
                    loadCommentairesForSelectedAvis();
                } catch (ValidationException ve) {
                    AlertUtils.error("Validation", ve.getMessage());
                } catch (SQLException e) {
                    AlertUtils.error("Erreur BD", e.getMessage());
                }
            });
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    private void deleteCommentaire() {
        Commentaire selected = comTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        if (!AlertUtils.confirm("Suppression", 
            "Supprimer ce commentaire ?")) return;
        
        try {
            commentaireService.supprimer(selected.getId());
            loadCommentairesForSelectedAvis();
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        }
    }
    
    @FXML
    public void onSortMenu() {
        if (sortButton == null) return;
        
        ContextMenu menu = new ContextMenu();
        
        MenuItem byDateDesc = new MenuItem("Date (récent → ancien)");
        MenuItem byDateAsc = new MenuItem("Date (ancien → récent)");
        MenuItem byRatingDesc = new MenuItem("Note (5 → 1)");
        MenuItem byRatingAsc = new MenuItem("Note (1 → 5)");
        MenuItem byTitleAsc = new MenuItem("Titre (A → Z)");
        MenuItem byTitleDesc = new MenuItem("Titre (Z → A)");
        MenuItem reset = new MenuItem("Reset");
        
        byDateDesc.setOnAction(e -> avisSorted.setComparator(
                Comparator.comparing(Avis::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed()
        ));
        byDateAsc.setOnAction(e -> avisSorted.setComparator(
                Comparator.comparing(Avis::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
        ));
        byRatingDesc.setOnAction(e -> avisSorted.setComparator(Comparator.comparingInt(Avis::getRating).reversed()));
        byRatingAsc.setOnAction(e -> avisSorted.setComparator(Comparator.comparingInt(Avis::getRating)));
        byTitleAsc.setOnAction(e -> avisSorted.setComparator(
                Comparator.comparing(a -> safe(a.getTitre()).toLowerCase(Locale.ROOT))
        ));
        byTitleDesc.setOnAction(e -> avisSorted.setComparator(
                Comparator.comparing((Avis a) -> safe(a.getTitre()).toLowerCase(Locale.ROOT)).reversed()
        ));
        reset.setOnAction(e -> avisSorted.setComparator(null));
        
        menu.getItems().addAll(
                byDateDesc, byDateAsc,
                new SeparatorMenuItem(),
                byRatingDesc, byRatingAsc,
                new SeparatorMenuItem(),
                byTitleAsc, byTitleDesc,
                new SeparatorMenuItem(),
                reset
        );
        
        menu.show(sortButton, Side.BOTTOM, 0, 0);
    }
    
    @FXML
    public void showEmojiPicker() {
        String[] emojis = {"😀", "😃", "😄", "😁", "😊", "😍", "🥰", "😘", "😎", "🤗",
                          "😂", "🤣", "😅", "😆", "😉", "😌", "😔", "😢", "😭", "😡",
                          "👍", "👎", "👏", "🙏", "💪", "✨", "⭐", "❤️", "💯", "🔥"};
        
        ChoiceDialog<String> dialog = new ChoiceDialog<>(emojis[0], emojis);
        dialog.setTitle("Sélectionner un emoji");
        dialog.setHeaderText("Choisissez un emoji à insérer");
        dialog.setContentText("Emoji:");
        
        dialog.showAndWait().ifPresent(emoji -> {
            comContenuArea.insertText(comContenuArea.getCaretPosition(), emoji);
        });
    }
    
    @FXML
    public void insertImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        try {
            File file = fileChooser.showOpenDialog(comContenuArea.getScene().getWindow());
            if (file != null) {
                String imagePath = file.getAbsolutePath();
                String imageTag = "\n[IMAGE: " + file.getName() + " - " + imagePath + "]\n";
                comContenuArea.insertText(comContenuArea.getCaretPosition(), imageTag);
                
                // Message de confirmation
                System.out.println("Image ajoutée: " + file.getName());
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout d'image: " + e.getMessage());
            AlertUtils.error("Erreur", "Impossible d'ajouter l'image. Vérifiez que le fichier existe.");
        }
    }
    
    @FXML
    public void insertGif() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Insérer un GIF");
        dialog.setHeaderText("Insérer un GIF depuis une URL");
        dialog.setContentText("URL du GIF:");
        
        dialog.showAndWait().ifPresent(url -> {
            if (!url.trim().isEmpty()) {
                comContenuArea.insertText(comContenuArea.getCaretPosition(), 
                    "\n[GIF: " + url + "]\n");
            }
        });
    }
    
    @FXML
    public void toggleTheme() {
        isDarkMode = !isDarkMode;
        
        if (rootPane != null) {
            rootPane.getStylesheets().clear();
            try {
                if (isDarkMode) {
                    rootPane.getStylesheets().add(getClass().getResource("/style-dark.css").toExternalForm());
                    if (themeToggleBtn != null) themeToggleBtn.setText("☀️");
                } else {
                    rootPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
                    if (themeToggleBtn != null) themeToggleBtn.setText("🌙");
                }
            } catch (Exception e) {
                System.err.println("Erreur changement thème: " + e.getMessage());
            }
        }
    }
    
    @FXML
    public void onLogout() {
        boolean confirm = AlertUtils.confirm("Déconnexion", 
            "Êtes-vous sûr de vouloir vous déconnecter ?");
        
        if (confirm) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/loginne.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (IOException e) {
                AlertUtils.error("Erreur", "Impossible de charger la page de connexion.");
            }
        }
    }
    
    private void navigateToAjout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjouterAvis.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
        } catch (IOException e) {
            AlertUtils.error("Erreur", "Impossible de charger la page d'ajout.");
        }
    }
    
    private Tab findTab(String id) {
        for (Tab t : centerTabs.getTabs()) {
            if (Objects.equals(t.getId(), id)) return t;
        }
        return null;
    }
    
    private void clearAllErrors() {
        clearInvalid(comUserCombo, comUserError);
        clearInvalid(comContenuArea, comContenuError);
        
        if (comToxicityWarning != null) {
            comToxicityWarning.setText("");
            comToxicityWarning.setManaged(false);
            comToxicityWarning.setVisible(false);
        }
    }
    
    private void markInvalid(Control field, Label error, String msg) {
        if (field != null && !field.getStyleClass().contains("invalid")) {
            field.getStyleClass().add("invalid");
        }
        if (error != null) {
            error.setText(msg);
            error.setManaged(true);
            error.setVisible(true);
        }
    }
    
    private void clearInvalid(Control field, Label error) {
        if (field != null) field.getStyleClass().remove("invalid");
        if (error != null) {
            error.setText("");
            error.setManaged(false);
            error.setVisible(false);
        }
    }
    
    private String userLabel(int userId) {
        for (user u : cachedUsers) {
            if (u.getId() == userId) return formatUser(u);
        }
        return "User#" + userId;
    }
    
    private String formatUser(user u) {
        if (u == null) return "";
        String prenom = u.getPrenom() == null ? "" : u.getPrenom().trim();
        String nom = u.getName() == null ? "" : u.getName().trim();
        String full = (prenom + " " + nom).trim();
        return full.isBlank() ? "User#" + u.getId() : full;
    }
    
    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
