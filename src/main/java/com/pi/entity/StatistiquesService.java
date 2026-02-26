package com.pi.entity;

import com.pi.utils.mydatabase;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class StatistiquesService {
    private Connection con;

    public StatistiquesService() {
        con = mydatabase.getInstance().getConnection();
    }

    // ==================== STATISTIQUES PARTENAIRE ====================
    
    /**
     * Nombre total de produits du partenaire
     */
    public int getNombreProduits(int partenaireId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM produits WHERE partenaire_id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }

    /**
     * Nombre de produits en stock
     */
    public int getProduitsEnStock(int partenaireId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM produits WHERE partenaire_id = ? AND quantite > 0";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }

    /**
     * Nombre de produits en rupture de stock
     */
    public int getProduitsRupture(int partenaireId) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM produits WHERE partenaire_id = ? AND quantite = 0";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }

    /**
     * Nombre total de commandes contenant les produits du partenaire
     */
    public int getNombreCommandesPartenaire(int partenaireId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT ci.commande_id) as total " +
                    "FROM commande_item ci " +
                    "JOIN produits p ON ci.produit_nom = p.nom " +
                    "WHERE p.partenaire_id = ?";
        
        System.out.println("🔍 SQL getNombreCommandesPartenaire - partenaireId: " + partenaireId);
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            int total = rs.getInt("total");
            System.out.println("  ✓ Résultat: " + total + " commandes");
            return total;
        }
        return 0;
    }

    /**
     * Revenu total du partenaire
     */
    public double getRevenuTotal(int partenaireId) throws SQLException {
        String sql = "SELECT SUM(ci.sous_total) as total " +
                    "FROM commande_item ci " +
                    "JOIN produits p ON ci.produit_nom = p.nom " +
                    "WHERE p.partenaire_id = ?";
        
        System.out.println("🔍 SQL getRevenuTotal - partenaireId: " + partenaireId);
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            double total = rs.getDouble("total");
            System.out.println("  ✓ Résultat: " + total + " TND");
            return total;
        }
        return 0.0;
    }

    /**
     * Produit le plus vendu du partenaire
     */
    public Map<String, Object> getProduitPlusVendu(int partenaireId) throws SQLException {
        String sql = "SELECT ci.produit_nom, SUM(ci.quantite) as total_vendu " +
                    "FROM commande_item ci " +
                    "JOIN produits p ON ci.produit_nom = p.nom " +
                    "WHERE p.partenaire_id = ? " +
                    "GROUP BY ci.produit_nom " +
                    "ORDER BY total_vendu DESC " +
                    "LIMIT 1";
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        Map<String, Object> result = new HashMap<>();
        if (rs.next()) {
            result.put("nom", rs.getString("produit_nom"));
            result.put("quantite", rs.getInt("total_vendu"));
        } else {
            result.put("nom", "Aucun");
            result.put("quantite", 0);
        }
        return result;
    }

    /**
     * Ventes par mois (3 derniers mois)
     */
    public Map<String, Double> getVentesParMois(int partenaireId) throws SQLException {
        String sql = "SELECT DATE_FORMAT(c.date_commande, '%Y-%m') as mois, " +
                    "SUM(ci.sous_total) as total " +
                    "FROM commande c " +
                    "JOIN commande_item ci ON c.id = ci.commande_id " +
                    "JOIN produits p ON ci.produit_nom = p.nom " +
                    "WHERE p.partenaire_id = ? " +
                    "AND c.date_commande >= DATE_SUB(NOW(), INTERVAL 3 MONTH) " +
                    "GROUP BY mois " +
                    "ORDER BY mois";
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();
        
        Map<String, Double> ventes = new HashMap<>();
        while (rs.next()) {
            ventes.put(rs.getString("mois"), rs.getDouble("total"));
        }
        return ventes;
    }

    // ==================== STATISTIQUES CLIENT ====================

    /**
     * Nombre total de commandes du client
     */
    public int getNombreCommandesClient(String clientNom) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM commande WHERE client_nom LIKE ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }

    /**
     * Montant total dépensé par le client
     */
    public double getMontantTotalDepense(String clientNom) throws SQLException {
        String sql = "SELECT SUM(total) as total FROM commande WHERE client_nom LIKE ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getDouble("total");
        }
        return 0.0;
    }

    /**
     * Nombre d'articles achetés par le client
     */
    public int getNombreArticlesAchetes(String clientNom) throws SQLException {
        String sql = "SELECT SUM(ci.quantite) as total " +
                    "FROM commande_item ci " +
                    "JOIN commande c ON ci.commande_id = c.id " +
                    "WHERE c.client_nom LIKE ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }

    /**
     * Produit le plus acheté par le client
     */
    public Map<String, Object> getProduitPlusAchete(String clientNom) throws SQLException {
        String sql = "SELECT ci.produit_nom, SUM(ci.quantite) as total_achete " +
                    "FROM commande_item ci " +
                    "JOIN commande c ON ci.commande_id = c.id " +
                    "WHERE c.client_nom LIKE ? " +
                    "GROUP BY ci.produit_nom " +
                    "ORDER BY total_achete DESC " +
                    "LIMIT 1";
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        Map<String, Object> result = new HashMap<>();
        if (rs.next()) {
            result.put("nom", rs.getString("produit_nom"));
            result.put("quantite", rs.getInt("total_achete"));
        } else {
            result.put("nom", "Aucun");
            result.put("quantite", 0);
        }
        return result;
    }

    /**
     * Dépenses par mois (3 derniers mois)
     */
    public Map<String, Double> getDepensesParMois(String clientNom) throws SQLException {
        String sql = "SELECT DATE_FORMAT(date_commande, '%Y-%m') as mois, " +
                    "SUM(total) as total " +
                    "FROM commande " +
                    "WHERE client_nom LIKE ? " +
                    "AND date_commande >= DATE_SUB(NOW(), INTERVAL 3 MONTH) " +
                    "GROUP BY mois " +
                    "ORDER BY mois";
        
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        Map<String, Double> depenses = new HashMap<>();
        while (rs.next()) {
            depenses.put(rs.getString("mois"), rs.getDouble("total"));
        }
        return depenses;
    }

    /**
     * Commandes en attente du client
     */
    public int getCommandesEnAttente(String clientNom) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM commande " +
                    "WHERE client_nom LIKE ? AND statut = 'EN_ATTENTE'";
        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + clientNom + "%");
        ResultSet rs = st.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
        return 0;
    }
}
