package controller;

import com.pi.api.SimpleToxicityDetector;
import com.pi.entities.Avis;
import com.pi.entities.user;
import com.pi.entity.AvisService;
import com.pi.entity.EmailService;
import com.pi.entity.UserWarningService;
import com.pi.entity.userservice;
import com.pi.utils.AlertUtils;
import com.pi.validation.ValidationException;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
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
import java.util.List;
import java.util.Locale;

public class AjouterAvisController {
    
    @FXML private BorderPane rootPane;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextArea messageArea;
    @FXML private Button star1, star2, star3, star4, star5;
    @FXML private Button themeToggleBtn;
    
    @FXML private Label fullNameError;
    @FXML private Label emailError;
    @FXML private Label messageError;
    @FXML private Label ratingError;
    @FXML private Label toxicityWarning;
    
    private int rating = 0;
    private boolean isDarkMode = false;
    private PauseTransition spellcheckPause;
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    
    private final AvisService avisService = new AvisService();
    private final userservice userService = new userservice();
    private final UserWarningService warningService = new UserWarningService();
    private final EmailService emailService = new EmailService();
    
    @FXML
    public void initialize() {
        setRating(0);
        clearAllErrors();
        
        // Charger le CSS immédiatement sur le rootPane
        if (rootPane != null) {
            rootPane.getStylesheets().clear();
            try {
                rootPane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            } catch (Exception e) {
                System.err.println("Erreur chargement CSS: " + e.getMessage());
            }
        }
        
        // Configurer la correction orthographique automatique
        setupAutoSpellcheck();
    }
    
    private void setupAutoSpellcheck() {
        if (messageArea == null) return;
        
        // Créer une pause de 2 secondes après la dernière frappe
        spellcheckPause = new PauseTransition(Duration.seconds(2));
        spellcheckPause.setOnFinished(event -> autoCorrectText());
        
        // Écouter les changements dans le TextArea
        messageArea.textProperty().addListener((observable, oldValue, newValue) -> {
            // Redémarrer le timer à chaque frappe
            spellcheckPause.stop();
            if (newValue != null && !newValue.trim().isEmpty() && newValue.length() > 3) {
                spellcheckPause.playFromStart();
            }
        });
        
        System.out.println("✅ Correction orthographique automatique activée");
    }
    
    private void autoCorrectText() {
        String text = messageArea.getText();
        if (text == null || text.trim().isEmpty()) return;
        
        // Appeler l'API de correction en arrière-plan
        new Thread(() -> {
            try {
                String correctedText = callSpellcheckAPI(text);
                if (correctedText != null && !correctedText.equals(text)) {
                    // Mettre à jour le texte sur le thread JavaFX
                    Platform.runLater(() -> {
                        int caretPosition = messageArea.getCaretPosition();
                        messageArea.setText(correctedText);
                        // Restaurer la position du curseur (approximativement)
                        if (caretPosition <= correctedText.length()) {
                            messageArea.positionCaret(caretPosition);
                        }
                        System.out.println("✓ Texte corrigé automatiquement");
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
    
    @FXML
    public void onStar(javafx.event.ActionEvent e) {
        Button b = (Button) e.getSource();
        int value = (b == star1) ? 1 : (b == star2) ? 2 : (b == star3) ? 3 : (b == star4) ? 4 : 5;
        setRating(value);
    }
    
    private void setRating(int value) {
        rating = value;
        List<Button> stars = List.of(star1, star2, star3, star4, star5);
        for (int i = 0; i < stars.size(); i++) {
            Button s = stars.get(i);
            s.getStyleClass().remove("selected");
            if (i < value) s.getStyleClass().add("selected");
        }
    }
    
    @FXML
    public void onSubmit() {
        clearAllErrors();
        
        String fullName = safe(fullNameField.getText()).trim();
        String email = safe(emailField.getText()).trim();
        String message = safe(messageArea.getText()).trim();
        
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
            
            // Vérifier si l'utilisateur est bloqué
            if (warningService.isUserBlocked(u.getId())) {
                AlertUtils.error("Compte bloqué", 
                    "Votre compte a été bloqué suite à des violations répétées. " +
                    "Contactez le support pour plus d'informations.");
                return;
            }
            
            // Analyse de toxicité avec détecteur local
            try {
                System.out.println("🔍 Analyse de toxicité du message: " + message.substring(0, Math.min(50, message.length())));
                
                // Utiliser le détecteur simple local
                SimpleToxicityDetector.ToxicityResult toxicity = SimpleToxicityDetector.analyze(message);
                
                System.out.println("✅ Analyse terminée - Toxicité: " + (toxicity.isToxic() ? "OUI" : "NON") + 
                                 " - Score: " + (toxicity.getToxicityScore() * 100) + "%");
                
                if (toxicity.isToxic()) {
                    System.out.println("⚠️ Contenu toxique détecté! Mots: " + toxicity.getDetectedWord());
                    int warningCount = warningService.getWarningCount(u.getId());
                    warningService.addWarning(u.getId());
                    
                    int newWarningCount = warningCount + 1;
                    
                    // Envoi email (désactivé si non configuré)
                    try {
                        emailService.sendWarningEmail(u, newWarningCount, message);
                    } catch (Exception emailEx) {
                        System.err.println("Email non envoyé: " + emailEx.getMessage());
                    }
                    
                    if (newWarningCount >= 3) {
                        AlertUtils.error("Compte bloqué", 
                            "Votre compte a été bloqué suite à des violations répétées des règles.");
                        return;
                    }
                    
                    String warningMsg = String.format(
                        "⚠️ Contenu potentiellement inapproprié détecté (%.0f%% toxicité).\n" +
                        "Mots détectés: %s\n" +
                        "Avertissement %d/3.",
                        toxicity.getToxicityScore() * 100,
                        toxicity.getDetectedWord(),
                        newWarningCount
                    );
                    
                    if (toxicityWarning != null) {
                        toxicityWarning.setText(warningMsg);
                        toxicityWarning.setManaged(true);
                        toxicityWarning.setVisible(true);
                    }
                    
                    boolean proceed = AlertUtils.confirm("Contenu inapproprié", 
                        warningMsg + "\n\nVoulez-vous quand même soumettre cet avis ?");
                    
                    if (!proceed) return;
                } else {
                    System.out.println("✅ Contenu OK - Pas de toxicité détectée");
                }
            } catch (Exception apiEx) {
                // Erreur - continuer sans vérification
                System.err.println("❌ Détection toxicité erreur: " + apiEx.getClass().getSimpleName() + " - " + apiEx.getMessage());
                apiEx.printStackTrace();
            }
            
            String titre = buildAutoTitle(fullName, rating, message);
            Avis a = new Avis(u.getId(), rating, titre, message);
            
            avisService.ajouter(a);
            
            AlertUtils.info("Succès", "Votre avis a été soumis avec succès !");
            
            navigateToAffichage();
            
        } catch (ValidationException ve) {
            AlertUtils.error("Validation", ve.getMessage());
        } catch (SQLException e) {
            AlertUtils.error("Erreur BD", e.getMessage());
        } catch (Exception e) {
            AlertUtils.error("Erreur", "Erreur lors de l'analyse: " + e.getMessage());
        }
    }
    
    @FXML
    public void onCancel() {
        fullNameField.clear();
        emailField.clear();
        messageArea.clear();
        setRating(0);
        clearAllErrors();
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
            messageArea.insertText(messageArea.getCaretPosition(), emoji);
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
            File file = fileChooser.showOpenDialog(messageArea.getScene().getWindow());
            if (file != null) {
                String imagePath = file.getAbsolutePath();
                String imageTag = "\n[IMAGE: " + file.getName() + " - " + imagePath + "]\n";
                messageArea.insertText(messageArea.getCaretPosition(), imageTag);
                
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
                messageArea.insertText(messageArea.getCaretPosition(), 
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
    
    private void navigateToAffichage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AfficherAvis.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
        } catch (IOException e) {
            AlertUtils.error("Erreur", "Impossible de charger la page d'affichage.");
        }
    }
    
    private user findUserByEmail(String email) throws SQLException {
        String target = safe(email).trim().toLowerCase(Locale.ROOT);
        List<user> users = userService.afficher();
        
        for (user u : users) {
            if (u.getEmail() != null && 
                u.getEmail().trim().toLowerCase(Locale.ROOT).equals(target)) {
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
    
    private void clearAllErrors() {
        clearInvalid(fullNameField, fullNameError);
        clearInvalid(emailField, emailError);
        clearInvalid(messageArea, messageError);
        
        if (ratingError != null) {
            ratingError.setText("");
            ratingError.setManaged(false);
            ratingError.setVisible(false);
        }
        
        if (toxicityWarning != null) {
            toxicityWarning.setText("");
            toxicityWarning.setManaged(false);
            toxicityWarning.setVisible(false);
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
    
    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
