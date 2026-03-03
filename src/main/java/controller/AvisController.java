// src/main/java/controller/AvisController.java
package controller;

import com.pi.entities.Avis;
import com.pi.entities.Commentaire;
import com.pi.entities.user;
import com.pi.entity.AvisService;
import com.pi.entity.CommentaireService;
import com.pi.entity.userservice;
import com.pi.validation.ValidationException;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import com.pi.utils.AlertUtils;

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

public final class AvisController {

    private final AvisService avisService = new AvisService();
    private final CommentaireService commentaireService = new CommentaireService();
    private final userservice userService = new userservice();

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private List<user> cachedUsers = List.of();

    private final ObservableList<Avis> avisData = FXCollections.observableArrayList();
    private final FilteredList<Avis> avisFiltered = new FilteredList<>(avisData, a -> true);
    private final SortedList<Avis> avisSorted = new SortedList<>(avisFiltered);

    private final ObservableList<Commentaire> commentaireData = FXCollections.observableArrayList();

    // Top bar
    @FXML private TextField searchField;
    @FXML private Button sortButton;

    // Center tabs + tables
    @FXML private TabPane centerTabs;

    @FXML private TableView<Avis> avisTable;
    @FXML private TableColumn<Avis, Number> colAvisId;
    @FXML private TableColumn<Avis, String> colAvisUser;
    @FXML private TableColumn<Avis, Number> colAvisRating;
    @FXML private TableColumn<Avis, String> colAvisTitre;
    @FXML private TableColumn<Avis, String> colAvisCreated;

    @FXML private TableView<Commentaire> comTable;
    @FXML private TableColumn<Commentaire, Number> colComId;
    @FXML private TableColumn<Commentaire, Number> colComAvis;
    @FXML private TableColumn<Commentaire, String> colComUser;
    @FXML private TableColumn<Commentaire, String> colComContenu;
    @FXML private TableColumn<Commentaire, String> colComCreated;

    @FXML private Label selectedAvisLabel;

    // Right - (ancien) commentaire
    @FXML private ComboBox<user> comUserCombo;
    @FXML private TextArea comContenuArea;
    @FXML private Button addComButton;

    // Right - nouvelle UI "Soumettre un avis"
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextArea messageArea;

    @FXML private Label fullNameError;
    @FXML private Label emailError;
    @FXML private Label messageError;
    @FXML private Label ratingError;

    @FXML private Button star1;
    @FXML private Button star2;
    @FXML private Button star3;
    @FXML private Button star4;
    @FXML private Button star5;

    // (si tu as gardé les anciens champs avis dans un autre FXML, on ne casse pas)
    @FXML private ComboBox<user> avisUserCombo;
    @FXML private ComboBox<Integer> avisRatingCombo;
    @FXML private TextField avisTitreField;
    @FXML private TextArea avisContenuArea;
    @FXML private Button addAvisButton;

    // Labels erreurs (si présents)
    @FXML private Label avisUserError;
    @FXML private Label avisTitreError;
    @FXML private Label avisContenuError;
    @FXML private Label comUserError;
    @FXML private Label comContenuError;

    // Actions
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    // Rating stars
    private int rating = 0;

    // Auto-correct
    private final HttpClient http = HttpClient.newBuilder().build();
    private volatile long lastSpellcheckAt = 0L;

    @FXML
    public void initialize() {
        setupTables();
        setupSearch();
        setupActionsState();
        setupUserCombos();
        setupSortMenu();
        setupAutoCorrect();
        setupDefaults();
        onRefresh();
    }

    private void setupTables() {
        colAvisId.setCellValueFactory(v -> new SimpleIntegerProperty(v.getValue().getId()));
        colAvisUser.setCellValueFactory(v -> new SimpleStringProperty(userLabel(v.getValue().getUserId())));
        colAvisRating.setCellValueFactory(v -> new SimpleIntegerProperty(v.getValue().getRating()));
        colAvisTitre.setCellValueFactory(v -> new SimpleStringProperty(safe(v.getValue().getTitre())));
        colAvisCreated.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().getCreatedAt() == null ? "" : DT.format(v.getValue().getCreatedAt())
        ));

        colComId.setCellValueFactory(v -> new SimpleIntegerProperty(v.getValue().getId()));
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
                if (selectedAvisLabel != null) selectedAvisLabel.setText("Aucun avis sélectionné.");
                commentaireData.clear();
                return;
            }
            if (selectedAvisLabel != null) selectedAvisLabel.setText("Avis #" + n.getId() + " • " + safe(n.getTitre()));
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
        String hay = (a.getId() + " " + userLabel(a.getUserId()) + " " + safe(a.getTitre()) + " " + safe(a.getContenu()))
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
        if (comUserCombo != null) setupUserCombo(comUserCombo, "Sélectionner un user...");
        if (avisUserCombo != null) setupUserCombo(avisUserCombo, "Sélectionner un user...");
    }

    private void setupUserCombo(ComboBox<user> combo, String placeholder) {
        combo.setPromptText(placeholder);

        combo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(user u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? null : formatUser(u));
            }
        });

        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(user u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? placeholder : formatUser(u));
            }
        });
    }

    private void setupSortMenu() {
        avisSorted.setComparator(null);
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
        MenuItem reset = new MenuItem("Reset (ordre BD)");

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

    private void setupAutoCorrect() {
        if (messageArea != null) {
            messageArea.addEventFilter(KeyEvent.KEY_RELEASED, e -> onTypingSpellcheck(messageArea, e));
        }
        if (comContenuArea != null) {
            comContenuArea.addEventFilter(KeyEvent.KEY_RELEASED, e -> onTypingSpellcheck(comContenuArea, e));
        }
        if (avisContenuArea != null) {
            avisContenuArea.addEventFilter(KeyEvent.KEY_RELEASED, e -> onTypingSpellcheck(avisContenuArea, e));
        }
    }

    private void setupDefaults() {
        clearAllErrors();
        setRating(0);

        if (avisRatingCombo != null) {
            avisRatingCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
            avisRatingCombo.getSelectionModel().select(Integer.valueOf(5));
        }
        if (avisContenuArea != null) avisContenuArea.setWrapText(true);
        if (comContenuArea != null) comContenuArea.setWrapText(true);
        if (messageArea != null) messageArea.setWrapText(true);
    }

    // ===========================
    // ✅ DB REFRESH + LOAD
    // ===========================
    @FXML
    public void onRefresh() {
        try {
            cachedUsers = userService.afficher();

            if (avisUserCombo != null) {
                avisUserCombo.setItems(FXCollections.observableArrayList(cachedUsers));
                avisUserCombo.getSelectionModel().clearSelection();
            }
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
                if (selectedAvisLabel != null) selectedAvisLabel.setText("Aucun avis sélectionné.");
            }

        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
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
            AlertUtils.error("DB", e.getMessage());
        }
    }

    // ===========================
    // ✅ Nouvelle UI "Soumettre un avis"
    // ===========================
    @FXML
    public void onStar(javafx.event.ActionEvent e) {
        Button b = (Button) e.getSource();
        int value = (b == star1) ? 1 : (b == star2) ? 2 : (b == star3) ? 3 : (b == star4) ? 4 : 5;
        setRating(value);
    }

    private void setRating(int value) {
        rating = value;
        if (star1 == null) return;

        List<Button> stars = List.of(star1, star2, star3, star4, star5);
        for (int i = 0; i < stars.size(); i++) {
            Button s = stars.get(i);
            s.getStyleClass().remove("selected");
            if (i < value) s.getStyleClass().add("selected");
        }
    }

    @FXML
    public void onSubmitFeedback() {
        clearAllErrors();

        String fullName = safe(fullNameField == null ? null : fullNameField.getText()).trim();
        String email = safe(emailField == null ? null : emailField.getText()).trim();
        String message = safe(messageArea == null ? null : messageArea.getText()).trim();

        boolean ok = true;

        if (fullName.isBlank()) {
            markInvalid(fullNameField, fullNameError, "Le nom est obligatoire.");
            ok = false;
        }

        if (email.isBlank()) {
            markInvalid(emailField, emailError, "L'e-mail est obligatoire.");
            ok = false;
        } else if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            markInvalid(emailField, emailError, "E-mail invalide.");
            ok = false;
        }

        if (message.length() < 10 || message.length() > 5000) {
            markInvalid(messageArea, messageError, "Message: 10 à 5000 caractères.");
            ok = false;
        }

        if (rating < 1 || rating > 5) {
            if (ratingError != null) {
                ratingError.setText("Veuillez choisir une note (1 à 5).");
                ratingError.setManaged(true);
                ratingError.setVisible(true);
            }
            ok = false;
        }

        if (!ok) return;

        try {
            user u = findUserByEmail(email);
            if (u == null) {
                markInvalid(emailField, emailError, "Aucun utilisateur avec cet e-mail.");
                return;
            }

            String titre = buildAutoTitle(fullName, rating, message);
            Avis a = new Avis(u.getId(), rating, titre, message);

            avisService.ajouter(a); // ✅ INSERT BD
            onRefresh();            // ✅ AFFICHAGE DIRECT

            if (fullNameField != null) fullNameField.clear();
            if (emailField != null) emailField.clear();
            if (messageArea != null) messageArea.clear();
            setRating(0);

        } catch (ValidationException ve) {
            AlertUtils.error("Validation", ve.getMessage());
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
        }
    }

    private user findUserByEmail(String email) throws SQLException {
        String target = safe(email).trim().toLowerCase(Locale.ROOT);

        for (user u : cachedUsers) {
            if (u.getEmail() != null && u.getEmail().trim().toLowerCase(Locale.ROOT).equals(target)) {
                return u;
            }
        }

        // refresh users once (au cas où)
        cachedUsers = userService.afficher();
        for (user u : cachedUsers) {
            if (u.getEmail() != null && u.getEmail().trim().toLowerCase(Locale.ROOT).equals(target)) {
                return u;
            }
        }

        return null;
    }

    private String buildAutoTitle(String fullName, int rating, String message) {
        String base = ("Avis de " + fullName + " (" + rating + "★)").trim();
        if (base.length() > 100) base = base.substring(0, 100);

        if (base.length() >= 8) return base;

        String snippet = message.length() > 30 ? message.substring(0, 30) : message;
        String t = (base + " - " + snippet).trim();
        return t.length() > 100 ? t.substring(0, 100) : t;
    }

    // ===========================
    // ✅ Anciennes actions (si tu les gardes)
    // ===========================
    @FXML
    public void onAddAvis() {
        if (avisUserCombo == null) {
            AlertUtils.error("Avis", "Ce formulaire n'est pas actif dans cette UI.");
            return;
        }

        clearAllErrors();

        user u = avisUserCombo.getSelectionModel().getSelectedItem();
        Integer r = avisRatingCombo.getSelectionModel().getSelectedItem();
        if (r == null) r = 5;

        if (u == null) {
            markInvalid(avisUserCombo, avisUserError, "Sélectionne un utilisateur.");
            return;
        }

        String titre = safe(avisTitreField.getText()).trim();
        String contenu = safe(avisContenuArea.getText()).trim();

        if (titre.length() < 3 || titre.length() > 100) {
            markInvalid(avisTitreField, avisTitreError, "Titre: 3 à 100 caractères.");
            return;
        }
        if (contenu.length() < 10 || contenu.length() > 5000) {
            markInvalid(avisContenuArea, avisContenuError, "Contenu: 10 à 5000 caractères.");
            return;
        }

        Avis a = new Avis(u.getId(), r, titre, contenu);

        try {
            avisService.ajouter(a);
            avisTitreField.clear();
            avisContenuArea.clear();
            avisRatingCombo.getSelectionModel().select(Integer.valueOf(5));
            avisUserCombo.getSelectionModel().clearSelection();
            onRefresh();
        } catch (ValidationException ve) {
            AlertUtils.error("Validation", ve.getMessage());
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
        }
    }

    @FXML
    public void onAddCommentaire() {
        clearAllErrors();

        Avis selectedAvis = avisTable.getSelectionModel().getSelectedItem();
        if (selectedAvis == null) {
            AlertUtils.error("Commentaires", "Sélectionne un avis d'abord.");
            return;
        }

        user u = comUserCombo.getSelectionModel().getSelectedItem();
        if (u == null) {
            markInvalid(comUserCombo, comUserError, "Sélectionne un utilisateur.");
            return;
        }

        String contenu = safe(comContenuArea.getText()).trim();
        if (contenu.length() < 3 || contenu.length() > 2000) {
            markInvalid(comContenuArea, comContenuError, "Contenu: 3 à 2000 caractères.");
            return;
        }

        Commentaire c = new Commentaire(selectedAvis.getId(), u.getId(), contenu);

        try {
            commentaireService.ajouter(c);
            comContenuArea.clear();
            comUserCombo.getSelectionModel().clearSelection();
            loadCommentairesForSelectedAvis();
            Tab t = findTab("tabCommentaires");
            if (t != null) centerTabs.getSelectionModel().select(t);
        } catch (ValidationException ve) {
            AlertUtils.error("Validation", ve.getMessage());
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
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
                    AlertUtils.error("DB", e.getMessage());
                }
            });
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
        }
    }

    private void deleteAvis() {
        Avis selected = avisTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!AlertUtils.confirm("Suppression", "Supprimer l'avis #" + selected.getId() + " ? (CASCADE commentaires)")) return;

        try {
            avisService.supprimer(selected.getId());
            onRefresh();
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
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
                    AlertUtils.error("DB", e.getMessage());
                }
            });
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
        }
    }

    private void deleteCommentaire() {
        Commentaire selected = comTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!AlertUtils.confirm("Suppression", "Supprimer commentaire #" + selected.getId() + " ?")) return;

        try {
            commentaireService.supprimer(selected.getId());
            loadCommentairesForSelectedAvis();
        } catch (SQLException e) {
            AlertUtils.error("DB", e.getMessage());
        }
    }

    private Tab findTab(String id) {
        for (Tab t : centerTabs.getTabs()) {
            if (Objects.equals(t.getId(), id)) return t;
        }
        return null;
    }

    // ===========================
    // ✅ Auto-correct (API locale)
    // ===========================
    private void onTypingSpellcheck(TextArea area, KeyEvent e) {
        String t = area.getText();
        if (t == null || t.length() < 8) return;

        String c = e.getText();
        boolean boundary = " ".equals(c) || ".".equals(c) || ",".equals(c) || ";".equals(c) || ":".equals(c) || "!".equals(c) || "?".equals(c);
        if (!boundary) return;

        long now = System.currentTimeMillis();
        if (now - lastSpellcheckAt < 450) return;
        lastSpellcheckAt = now;

        spellcheckAsync(area);
    }

    private void spellcheckAsync(TextArea area) {
        try {
            String text = area.getText();
            String json = "{\"text\":" + jsonString(text) + ",\"language\":\"fr\"}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("http://127.0.0.1:8090/api/spellcheck"))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            http.sendAsync(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                    .thenAccept(res -> {
                        if (res.statusCode() != 200) return;
                        String corrected = extractCorrectedText(res.body());
                        if (corrected == null || corrected.isBlank()) return;

                        Platform.runLater(() -> {
                            if (!corrected.equals(area.getText())) {
                                int caret = area.getCaretPosition();
                                area.setText(corrected);
                                area.positionCaret(Math.min(caret, corrected.length()));
                            }
                        });
                    })
                    .exceptionally(ex -> null);

        } catch (Exception ignored) {
        }
    }

    private String extractCorrectedText(String body) {
        String key = "\"correctedText\":";
        int i = body.indexOf(key);
        if (i < 0) return null;
        int start = body.indexOf('"', i + key.length());
        if (start < 0) return null;
        int end = findJsonStringEnd(body, start + 1);
        if (end < 0) return null;
        return unescapeJson(body.substring(start + 1, end));
    }

    private int findJsonStringEnd(String s, int from) {
        boolean esc = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) { esc = false; continue; }
            if (c == '\\') { esc = true; continue; }
            if (c == '"') return i;
        }
        return -1;
    }

    private String jsonString(String s) {
        return "\"" + escapeJson(s) + "\"";
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String unescapeJson(String s) {
        return s.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    // ===========================
    // ✅ Validation helpers (cadre rouge + label)
    // ===========================
    private void clearAllErrors() {
        clearInvalid(fullNameField, fullNameError);
        clearInvalid(emailField, emailError);
        clearInvalid(messageArea, messageError);

        if (ratingError != null) {
            ratingError.setText("");
            ratingError.setManaged(false);
            ratingError.setVisible(false);
        }

        clearInvalid(avisUserCombo, avisUserError);
        clearInvalid(avisTitreField, avisTitreError);
        clearInvalid(avisContenuArea, avisContenuError);

        clearInvalid(comUserCombo, comUserError);
        clearInvalid(comContenuArea, comContenuError);
    }

    private void markInvalid(Control field, Label error, String msg) {
        if (field != null && !field.getStyleClass().contains("invalid")) field.getStyleClass().add("invalid");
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

    // ===========================
    // ✅ Utils
    // ===========================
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