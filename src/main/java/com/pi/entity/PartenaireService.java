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
}