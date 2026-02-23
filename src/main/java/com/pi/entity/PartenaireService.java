package com.pi.entity;

import com.pi.entities.Partenaire;
import com.pi.utils.mydatabase;
import java.sql.*;

public class PartenaireService {

    private Connection connection;

    public PartenaireService() {
        connection = mydatabase.getInstance().getConnection();
    }

    // ✅ Récupérer un partenaire à partir de user_id
    public Partenaire getByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM partenaire WHERE user_id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Partenaire p = new Partenaire();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setNomEntreprise(rs.getString("nom_entreprise"));
            p.setResponsableNom(rs.getString("responsable_nom"));
            p.setStatut(rs.getString("statut"));
            // Ajoute d'autres champs si nécessaire
            return p;
        }
        return null;
    }

    // ✅ Récupérer un partenaire par son ID (optionnel)
    public Partenaire getById(int id) throws SQLException {
        String sql = "SELECT * FROM partenaire WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Partenaire p = new Partenaire();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setNomEntreprise(rs.getString("nom_entreprise"));
            p.setResponsableNom(rs.getString("responsable_nom"));
            return p;
        }
        return null;
    }

    // ✅ Supprimer un partenaire, ses activités ET son utilisateur (CASCADE COMPLET)
    public void supprimer(int partenaireId) throws SQLException {
        System.out.println("🗑️ Suppression du partenaire #" + partenaireId + ", ses activités et son utilisateur...");
        
        // 0. Récupérer le user_id avant de supprimer le partenaire
        Partenaire partenaire = getById(partenaireId);
        int userId = 0;
        if (partenaire != null) {
            userId = partenaire.getUserId();
            System.out.println("📌 User ID associé: " + userId);
        }
        
        // 1. Supprimer d'abord toutes les activités du partenaire
        ActiviteService activiteService = new ActiviteService();
        activiteService.supprimerParPartenaire(partenaireId);
        
        // 2. Supprimer le partenaire
        String sql = "DELETE FROM partenaire WHERE id = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, partenaireId);
        int result = ps.executeUpdate();
        
        if (result > 0) {
            System.out.println("✅ Partenaire #" + partenaireId + " supprimé avec succès");
            
            // 3. Supprimer l'utilisateur associé
            if (userId > 0) {
                userservice userService = new userservice();
                String sqlUser = "DELETE FROM users WHERE id = ?";
                PreparedStatement psUser = connection.prepareStatement(sqlUser);
                psUser.setInt(1, userId);
                int userResult = psUser.executeUpdate();
                
                if (userResult > 0) {
                    System.out.println("✅ Utilisateur #" + userId + " supprimé avec succès");
                } else {
                    System.out.println("⚠️ Aucun utilisateur trouvé avec l'ID #" + userId);
                }
            }
        } else {
            System.out.println("⚠️ Aucun partenaire trouvé avec l'ID #" + partenaireId);
        }
    }

    // ✅ Supprimer un partenaire par user_id
    public void supprimerParUserId(int userId) throws SQLException {
        Partenaire partenaire = getByUserId(userId);
        if (partenaire != null) {
            supprimer(partenaire.getId());
        } else {
            System.out.println("⚠️ Aucun partenaire trouvé pour user_id #" + userId);
        }
    }
}