package com.pi.entity;

import com.pi.entities.user;
import com.pi.utils.mydatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class userservice implements icrud<user>{
    Connection con;

    public userservice() {
        con = mydatabase.getInstance().getConnection();
    }
    @Override
    public void ajouter(user user) throws SQLException {
        String sql = "INSERT INTO `users`(`prenom`, `nom`, `email`) VALUES ('"+user.getPrenom()+"','"+user.getName() +"','"+user.getEmail()+"')";
        Statement st = con.createStatement();
        st.executeUpdate(sql);
        System.out.println("Ajouter avec succes");
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM `users` WHERE `id`=?";
        PreparedStatement preparedStatement = con.prepareStatement(sql);
        preparedStatement.setInt(1,id);
        preparedStatement.executeUpdate();
        System.out.println("Supprimer avec succes");
    }

    @Override
    public void modifier(int id) throws SQLException {
        String sql = "UPDATE users SET prenom=?, nom=?, email=? WHERE id=?";
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, "NouveauPrenom");
        ps.setString(2, "NouveauNom");
        ps.setString(3, "nouveau@email.com");
        ps.setInt(4, id);

        ps.executeUpdate();
        System.out.println("Utilisateur modifié avec succès");

    }

    @Override
    public List<user> afficher () throws SQLException {
        List<user> users = new ArrayList<user>();
        String sql = "SELECT * FROM `users`";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        while (rs.next()) {
            user user = new user();
            user.setId(rs.getInt("id"));
            user.setPrenom(rs.getString("prenom"));
            user.setName(rs.getString("nom"));
            user.setEmail(rs.getString("email"));
            users.add(user);

        }
        return users;
    }
}

