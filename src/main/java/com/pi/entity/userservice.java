package com.pi.entity;

import com.pi.entities.user;
import com.pi.utils.mydatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class userservice implements icrud<user> {
    private Connection con;

    public userservice() {
        con = mydatabase.getInstance().getConnection();
    }

    @Override
    public void ajouter(user user) throws SQLException {
        String sql = "INSERT INTO `users`(`prenom`, `nom`, `email`, `num`, `role`,`mdp`) VALUES (?, ?, ?, ?, ?,?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, user.getPrenom());
        ps.setString(2, user.getName());
        ps.setString(3, user.getEmail());
        ps.setInt(4, user.getNum());
        ps.setString(5, user.getRole());
        ps.setString(6,user.getMdp());
        ps.executeUpdate();
        System.out.println("Utilisateur ajouté avec succès");
    }

    @Override
    public void supprimer(int id) throws SQLException {
        System.out.println("🗑️ Suppression de l'utilisateur #" + id + "...");
        
        // 1. Vérifier si cet utilisateur est un partenaire
        PartenaireService partenaireService = new PartenaireService();
        try {
            partenaireService.supprimerParUserId(id);
        } catch (SQLException e) {
            System.out.println("⚠️ Aucun partenaire associé ou erreur: " + e.getMessage());
        }
        
        // 2. Supprimer l'utilisateur
        String sql = "DELETE FROM `users` WHERE `id` = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        int result = ps.executeUpdate();
        
        if (result > 0) {
            System.out.println("✅ Utilisateur #" + id + " supprimé avec succès");
        } else {
            System.out.println("⚠️ Aucun utilisateur trouvé avec l'ID #" + id);
        }
    }

    // surcharge pratique pour supprimer directement un objet user
    public void supprimer(user u) throws SQLException {
        supprimer(u.getId());
    }

    @Override
    public void modifier(user u) throws SQLException {

        String sql = "UPDATE users SET prenom=?, nom=?, email=?, num=?, role=? ,mdp=? WHERE id=?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, u.getPrenom());
        ps.setString(2, u.getName());
        ps.setString(3, u.getEmail());
        ps.setInt(4, u.getNum());
        ps.setString(5, u.getRole());
        ps.setInt(6, u.getId());
        ps.setString(7,u.getMdp());

        ps.executeUpdate();

        System.out.println("Utilisateur modifié avec succès");
    }


    @Override
    public List<user> afficher() throws SQLException {
        List<user> users = new ArrayList<>();
        String sql = "SELECT * FROM `users`";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        while (rs.next()) {
            user user = new user();
            user.setId(rs.getInt("id"));
            user.setPrenom(rs.getString("prenom"));
            user.setName(rs.getString("nom"));
            user.setEmail(rs.getString("email"));
            user.setNum(rs.getInt("num"));
            user.setRole(rs.getString("role"));
            user.setMdp(rs.getString("mdp"));
            users.add(user);
        }
        return users;
    }
}
