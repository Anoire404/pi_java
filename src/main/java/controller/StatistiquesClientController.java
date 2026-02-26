package controller;

import com.pi.entities.user;
import com.pi.entity.StatistiquesService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.sql.SQLException;
import java.util.Map;

public class StatistiquesClientController {

    @FXML private Label welcomeLabel;
    @FXML private Label totalCommandesLabel;
    @FXML private Label totalArticlesLabel;
    @FXML private Label enAttenteLabel;
    @FXML private Label totalDepenseLabel;
    @FXML private Label produitPrefereLabel;
    @FXML private Label nombreAchatsLabel;
    @FXML private VBox graphiqueDepenses;

    private user currentUser;
    private StatistiquesService statsService = new StatistiquesService();

    public void setUser(user user) {
        if (user == null) {
            System.err.println("❌ ERREUR: setUser() appelé avec user = NULL!");
            return;
        }
        
        this.currentUser = user;
        welcomeLabel.setText("Bienvenue, " + user.getPrenom() + " " + user.getName() + "!");
        System.out.println("📊 Chargement des statistiques pour client: " + user.getName());
        System.out.println("   ID: " + user.getId());
        System.out.println("   Prénom: " + user.getPrenom());
        System.out.println("   Nom: " + user.getName());
        loadStatistiques();
    }

    @FXML
    public void initialize() {
        System.out.println("🔧 Initialisation StatistiquesClientController");
    }

    private void loadStatistiques() {
        try {
            if (currentUser == null) {
                System.out.println("⚠️ Utilisateur non défini");
                return;
            }

            String clientNom = currentUser.getPrenom() + " " + currentUser.getName();

            // Charger les statistiques
            int totalCommandes = statsService.getNombreCommandesClient(clientNom);
            int totalArticles = statsService.getNombreArticlesAchetes(clientNom);
            int enAttente = statsService.getCommandesEnAttente(clientNom);
            double totalDepense = statsService.getMontantTotalDepense(clientNom);

            // Afficher les statistiques
            totalCommandesLabel.setText(String.valueOf(totalCommandes));
            totalArticlesLabel.setText(String.valueOf(totalArticles));
            enAttenteLabel.setText(String.valueOf(enAttente));
            totalDepenseLabel.setText(String.format("%.3f TND", totalDepense));

            // Produit préféré
            Map<String, Object> produitPrefere = statsService.getProduitPlusAchete(clientNom);
            produitPrefereLabel.setText((String) produitPrefere.get("nom"));
            nombreAchatsLabel.setText(String.valueOf(produitPrefere.get("quantite")));

            // Graphique des dépenses
            loadGraphiqueDepenses(clientNom);

            System.out.println("✅ Statistiques client chargées avec succès");

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadGraphiqueDepenses(String clientNom) throws SQLException {
        graphiqueDepenses.getChildren().clear();

        Map<String, Double> depenses = statsService.getDepensesParMois(clientNom);

        if (depenses.isEmpty()) {
            Label noData = new Label("Aucune commande enregistrée pour les 3 derniers mois");
            noData.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 14px;");
            graphiqueDepenses.getChildren().add(noData);
            return;
        }

        // Trouver le maximum pour l'échelle
        double maxDepense = depenses.values().stream().max(Double::compare).orElse(1.0);

        // Créer les barres
        for (Map.Entry<String, Double> entry : depenses.entrySet()) {
            String mois = entry.getKey();
            double montant = entry.getValue();

            VBox barContainer = new VBox(6);
            barContainer.setAlignment(Pos.BOTTOM_LEFT);

            // Barre
            HBox barBox = new HBox();
            barBox.setAlignment(Pos.CENTER_LEFT);
            
            double barWidth = (montant / maxDepense) * 400; // Max 400px
            Rectangle bar = new Rectangle(barWidth, 30);
            bar.setFill(Color.web("#f5576c"));
            bar.setArcWidth(6);
            bar.setArcHeight(6);

            Label montantLabel = new Label(String.format("%.2f TND", montant));
            montantLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 0 0 0 10;");

            barBox.getChildren().addAll(bar, montantLabel);

            // Label du mois
            Label moisLabel = new Label(formatMois(mois));
            moisLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 13px; -fx-font-weight: 600;");

            barContainer.getChildren().addAll(moisLabel, barBox);
            graphiqueDepenses.getChildren().add(barContainer);
        }
    }

    private String formatMois(String mois) {
        String[] parts = mois.split("-");
        if (parts.length == 2) {
            String[] moisNoms = {"", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
            int moisNum = Integer.parseInt(parts[1]);
            return moisNoms[moisNum] + " " + parts[0];
        }
        return mois;
    }

    @FXML
    public void handleRefresh() {
        if (currentUser == null) {
            System.err.println("❌ ERREUR: currentUser est NULL lors du refresh!");
            System.err.println("   Cela ne devrait pas arriver. L'utilisateur devrait être défini via setUser()");
            return;
        }
        System.out.println("🔄 Actualisation des statistiques pour: " + currentUser.getPrenom() + " " + currentUser.getName());
        loadStatistiques();
    }
}
