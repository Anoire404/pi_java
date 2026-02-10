// src/main/java/com/pi/entity/product/ProductService.java
package com.pi.entity;

import com.pi.entity.icrud;
import com.pi.entities.Product;
import com.pi.utils.mydatabase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductService implements icrud<Product> {
    Connection con;

    public ProductService() {
        con = mydatabase.getInstance().getConnection();
    }

    // 1. AJOUTER
    @Override
    public void ajouter(Product produits) throws SQLException {
        String sql = "INSERT INTO produits (nom, description, prix, quantite, partenaire_id, categorie, statut) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, produits.getNom());
        st.setString(2, produits.getDescription());
        st.setDouble(3, produits.getPrix());
        st.setInt(4, produits.getQuantite());
        st.setInt(5, produits.getPartenaireId());
        st.setString(6, produits.getCategorie());
        st.setString(7, produits.getStatut());

        st.executeUpdate();
        System.out.println("✅ Produit ajouté: " + produits.getNom());
    }

    // 2. SUPPRIMER
    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM produits WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, id);

        int rows = st.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Produit supprimé (ID: " + id + ")");
        }
    }

    // 3. MODIFIER
    @Override
    public void modifier(int id) throws SQLException {
        // Simple méthode pour modifier le statut
        String sql = "UPDATE produits SET statut = 'inactif' WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, id);
        st.executeUpdate();
    }

    // 4. AFFICHER
    @Override
    public List<Product> afficher() throws SQLException {
        List<Product> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits ORDER BY id DESC";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            Product p = new Product();
            p.setId(rs.getInt("id"));
            p.setNom(rs.getString("nom"));
            p.setDescription(rs.getString("description"));
            p.setPrix(rs.getDouble("prix"));
            p.setQuantite(rs.getInt("quantite"));
            p.setPartenaireId(rs.getInt("partenaire_id"));
            p.setCategorie(rs.getString("categorie"));
            p.setStatut(rs.getString("statut"));

            produits.add(p);
        }

        return produits;
    }

    // MÉTHODES SUPPLEMENTAIRES

    // Modifier produit complet
    public void modifierProduit(Product product) throws SQLException {
        String sql = "UPDATE products SET nom = ?, description = ?, prix = ?, " +
                "quantite = ?, categorie = ?, statut = ? WHERE id = ?";

        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, product.getNom());
        st.setString(2, product.getDescription());
        st.setDouble(3, product.getPrix());
        st.setInt(4, product.getQuantite());
        st.setString(5, product.getCategorie());
        st.setString(6, product.getStatut());
        st.setInt(7, product.getId());

        int rows = st.executeUpdate();
        if (rows > 0) {
            System.out.println("✅ Produit modifié: " + product.getNom());
        }
    }

    // Récupérer par ID
    public Product getById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, id);
        ResultSet rs = st.executeQuery();

        if (rs.next()) {
            Product p = new Product();
            p.setId(rs.getInt("id"));
            p.setNom(rs.getString("nom"));
            p.setDescription(rs.getString("description"));
            p.setPrix(rs.getDouble("prix"));
            p.setQuantite(rs.getInt("quantite"));
            p.setPartenaireId(rs.getInt("partenaire_id"));
            p.setCategorie(rs.getString("categorie"));
            p.setStatut(rs.getString("statut"));
            return p;
        }
        return null;
    }

    // Rechercher
    public List<Product> rechercher(String mot) throws SQLException {
        List<Product> produits = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE nom LIKE ? OR description LIKE ? OR categorie LIKE ?";

        PreparedStatement st = con.prepareStatement(sql);
        st.setString(1, "%" + mot + "%");
        st.setString(2, "%" + mot + "%");
        st.setString(3, "%" + mot + "%");

        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            Product p = new Product();
            p.setId(rs.getInt("id"));
            p.setNom(rs.getString("nom"));
            p.setDescription(rs.getString("description"));
            p.setPrix(rs.getDouble("prix"));
            p.setQuantite(rs.getInt("quantite"));
            p.setPartenaireId(rs.getInt("partenaire_id"));
            p.setCategorie(rs.getString("categorie"));
            p.setStatut(rs.getString("statut"));

            produits.add(p);
        }

        return produits;
    }

    // Mettre à jour le stock
    public void updateQuantite(int id, int nouvelleQuantite) throws SQLException {
        String sql = "UPDATE products SET quantite = ? WHERE id = ?";
        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, nouvelleQuantite);
        st.setInt(2, id);
        st.executeUpdate();
    }

    // Produits par partenaire
    public List<Product> getByPartenaire(int partenaireId) throws SQLException {
        List<Product> produits = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE partenaire_id = ?";

        PreparedStatement st = con.prepareStatement(sql);
        st.setInt(1, partenaireId);
        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            Product p = new Product();
            p.setId(rs.getInt("id"));
            p.setNom(rs.getString("nom"));
            p.setDescription(rs.getString("description"));
            p.setPrix(rs.getDouble("prix"));
            p.setQuantite(rs.getInt("quantite"));
            p.setPartenaireId(rs.getInt("partenaire_id"));
            p.setCategorie(rs.getString("categorie"));
            p.setStatut(rs.getString("statut"));

            produits.add(p);
        }

        return produits;
    }
}