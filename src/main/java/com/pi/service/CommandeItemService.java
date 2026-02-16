package com.pi.service;

import com.pi.entities.CommandeItem;
import com.pi.utils.mydatabase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeItemService {

    private Connection connection;

    public CommandeItemService() {
        connection = mydatabase.getInstance().getConnection();
    }

    // CREATE - Ajouter un item
    public void add(CommandeItem item) throws SQLException {
        String sql = "INSERT INTO commande_item (commande_id, produit_nom, quantite, prix_unitaire, sous_total) VALUES (?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, item.getCommandeId());
        ps.setString(2, item.getProduitNom());
        ps.setInt(3, item.getQuantite());
        ps.setDouble(4, item.getPrixUnitaire());
        ps.setDouble(5, item.getSousTotal());

        ps.executeUpdate();
        ps.close();
    }

    // READ - Lire tous les items d'une commande
    public List<CommandeItem> getByCommandeId(int commandeId) throws SQLException {
        List<CommandeItem> items = new ArrayList<>();
        String sql = "SELECT * FROM commande_item WHERE commande_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, commandeId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            CommandeItem item = new CommandeItem();
            item.setId(rs.getInt("id"));
            item.setCommandeId(rs.getInt("commande_id"));
            item.setProduitNom(rs.getString("produit_nom"));
            item.setQuantite(rs.getInt("quantite"));
            item.setPrixUnitaire(rs.getDouble("prix_unitaire"));
            item.setSousTotal(rs.getDouble("sous_total"));

            items.add(item);
        }

        rs.close();
        ps.close();
        return items;
    }

    // UPDATE - Modifier un item
    public void update(CommandeItem item) throws SQLException {
        String sql = "UPDATE commande_item SET quantite = ?, prix_unitaire = ?, sous_total = ? WHERE id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, item.getQuantite());
        ps.setDouble(2, item.getPrixUnitaire());
        ps.setDouble(3, item.getSousTotal());
        ps.setInt(4, item.getId());

        ps.executeUpdate();
        ps.close();
    }

    // DELETE - Supprimer un item
    public void delete(int itemId) throws SQLException {
        String sql = "DELETE FROM commande_item WHERE id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, itemId);
        ps.executeUpdate();
        ps.close();
    }

    // Supprimer tous les items d'une commande
    public void deleteByCommandeId(int commandeId) throws SQLException {
        String sql = "DELETE FROM commande_item WHERE commande_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1, commandeId);
        ps.executeUpdate();
        ps.close();
    }
}