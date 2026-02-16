// CommandeService.java - CRUD simple
package com.pi.service;

import com.pi.entities.commande;
import com.pi.utils.mydatabase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeService {

    private Connection connection;

    public CommandeService() {
        connection = mydatabase.getInstance().getConnection();
    }

    // CREATE - Ajouter une commande
    public void add(commande commande) throws SQLException {
        String sql = "INSERT INTO commande (client_nom, date_commande, total, statut) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commande.getClientNom());
            ps.setDate(2, new java.sql.Date(commande.getDateCommande().getTime()));
            ps.setDouble(3, commande.getTotal());
            ps.setString(4, commande.getStatut());

            ps.executeUpdate();
            System.out.println("Commande ajoutée");
        }
    }

    // READ - Lire toutes les commandes
    public List<commande> getAll() throws SQLException {
        List<commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                commande c = new commande();
                c.setId(rs.getInt("id"));
                c.setClientNom(rs.getString("client_nom"));
                c.setDateCommande(rs.getDate("date_commande"));
                c.setTotal(rs.getDouble("total"));
                c.setStatut(rs.getString("statut"));

                commandes.add(c);
            }
        }
        return commandes;
    }

    // READ - Lire une commande par ID
    public commande getById(int id) throws SQLException {
        String sql = "SELECT * FROM commande WHERE id = ?";
        commande commande = null;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                commande = new commande();
                commande.setId(rs.getInt("id"));
                commande.setClientNom(rs.getString("client_nom"));
                commande.setDateCommande(rs.getDate("date_commande"));
                commande.setTotal(rs.getDouble("total"));
                commande.setStatut(rs.getString("statut"));
            }
        }
        return commande;
    }

    // UPDATE - Modifier une commande
    public void update(commande commande) throws SQLException {
        String sql = "UPDATE commande SET client_nom = ?, total = ?, statut = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, commande.getClientNom());
            ps.setDouble(2, commande.getTotal());
            ps.setString(3, commande.getStatut());
            ps.setInt(4, commande.getId());

            ps.executeUpdate();
            System.out.println("Commande modifiée");
        }
    }

    // DELETE - Supprimer une commande
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM commande WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Commande supprimée");
        }
    }
}