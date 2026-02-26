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

public class StatistiquesPartenaireController {

    @FXML private Label totalProduitsLabel;
    @FXML private Label enStockLabel;
    @FXML private Label ruptureLabel;
    @FXML private Label commandesLabel;
    @FXML private Label revenuLabel;
    @FXML private Label produitPlusVenduLabel;
    @FXML private Label quantiteVendueLabel;
    @FXML private VBox graphiqueVentes;

    private user currentUser;
    private StatistiquesService statsService = new StatistiquesService();

    public void setUser(user user) {
        this.currentUser = user;
        System.out.println("📊 Chargement des statistiques pour partenaire: " + user.getName());
        loadStatistiques();
    }

    @FXML
    public void initialize() {
        System.out.println("🔧 Initialisation StatistiquesPartenaireController");
    }

    private void loadStatistiques() {
        try {
            if (currentUser == null) {
                System.out.println("⚠️ Utilisateur non défini");
                return;
            }

            int partenaireId = currentUser.getId();
            System.out.println("🔍 DEBUG - Chargement statistiques pour partenaire ID: " + partenaireId);

            // Charger les statistiques
            int totalProduits = statsService.getNombreProduits(partenaireId);
            System.out.println("  📦 Total produits: " + totalProduits);
            
            int enStock = statsService.getProduitsEnStock(partenaireId);
            System.out.println("  ✅ En stock: " + enStock);
            
            int rupture = statsService.getProduitsRupture(partenaireId);
            System.out.println("  ⚠️ Rupture: " + rupture);
            
            int commandes = statsService.getNombreCommandesPartenaire(partenaireId);
            System.out.println("  🛒 Commandes: " + commandes);
            
            double revenu = statsService.getRevenuTotal(partenaireId);
            System.out.println("  💰 Revenu: " + revenu + " TND");

            // Afficher les statistiques
            totalProduitsLabel.setText(String.valueOf(totalProduits));
            enStockLabel.setText(String.valueOf(enStock));
            ruptureLabel.setText(String.valueOf(rupture));
            commandesLabel.setText(String.valueOf(commandes));
            revenuLabel.setText(String.format("%.3f TND", revenu));

            // Produit le plus vendu
            Map<String, Object> produitPlusVendu = statsService.getProduitPlusVendu(partenaireId);
            System.out.println("  🏆 Produit plus vendu: " + produitPlusVendu.get("nom") + " (" + produitPlusVendu.get("quantite") + ")");
            
            produitPlusVenduLabel.setText((String) produitPlusVendu.get("nom"));
            quantiteVendueLabel.setText(String.valueOf(produitPlusVendu.get("quantite")));

            // Graphique des ventes
            loadGraphiqueVentes(partenaireId);

            System.out.println("✅ Statistiques chargées avec succès");

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadGraphiqueVentes(int partenaireId) throws SQLException {
        graphiqueVentes.getChildren().clear();

        Map<String, Double> ventes = statsService.getVentesParMois(partenaireId);

        if (ventes.isEmpty()) {
            Label noData = new Label("Aucune vente enregistrée pour les 3 derniers mois");
            noData.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 14px;");
            graphiqueVentes.getChildren().add(noData);
            return;
        }

        // Trouver le maximum pour l'échelle
        double maxVente = ventes.values().stream().max(Double::compare).orElse(1.0);

        // Créer les barres
        for (Map.Entry<String, Double> entry : ventes.entrySet()) {
            String mois = entry.getKey();
            double montant = entry.getValue();

            VBox barContainer = new VBox(6);
            barContainer.setAlignment(Pos.BOTTOM_LEFT);

            // Barre
            HBox barBox = new HBox();
            barBox.setAlignment(Pos.CENTER_LEFT);
            
            double barWidth = (montant / maxVente) * 400; // Max 400px
            Rectangle bar = new Rectangle(barWidth, 30);
            bar.setFill(Color.web("#667eea"));
            bar.setArcWidth(6);
            bar.setArcHeight(6);

            Label montantLabel = new Label(String.format("%.2f TND", montant));
            montantLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 0 0 0 10;");

            barBox.getChildren().addAll(bar, montantLabel);

            // Label du mois
            Label moisLabel = new Label(formatMois(mois));
            moisLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 13px; -fx-font-weight: 600;");

            barContainer.getChildren().addAll(moisLabel, barBox);
            graphiqueVentes.getChildren().add(barContainer);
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
        System.out.println("🔄 Actualisation des statistiques...");
        loadStatistiques();
    }
}
