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


        String sql = "INSERT INTO `users`(`prenom`, `nom`, `email`, `num`, `role`) VALUES ('"+user.getPrenom()+"','"+user.getName()+"','"+user.getEmail()+"','"+user.getNum()+"','"+user.getRole()+"')";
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
            user.setNum(rs.getInt("num"));
            user.setRole(rs.getString("role"));

            users.add(user);

        }
        return users;
    }
}

