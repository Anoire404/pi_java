package com.pi;

import com.pi.entities.user;
import com.pi.entity.userservice;
import com.pi.utils.mydatabase;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        userservice user = new userservice();
        try {
            //user.ajouter(new user("Douiri","anouerdouiri7050@gmail.com","Anouer"));
            //user.supprimer(1);
            user.modifier(2);
            System.out.println(user.afficher());
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
    }
}