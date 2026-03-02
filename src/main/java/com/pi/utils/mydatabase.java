package com.pi.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class mydatabase {
    final String USERNAME = "root";
    final String PASSWORD = "";
    final String URL = "jdbc:mysql://localhost:3306/java?createDatabaseIfNotExist=true";


    Connection connection;
    static mydatabase instance;




//pour creer la table automatiquement
    public void createTables() {




        String sql_destination = "CREATE TABLE IF NOT EXISTS destination ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "nom VARCHAR(100) NOT NULL, "
                + "description TEXT, "
                + "localisation VARCHAR(150), "
                + "statut VARCHAR(50), "
                + "images TEXT"
                + ")";

        String sql_partenaire = "CREATE TABLE IF NOT EXISTS partenaire ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "siret VARCHAR(100), "
                + "description TEXT, "
                + "statutValidation VARCHAR(50), "
                + "dateInscription DATE, "
                + "noteMoyenne DOUBLE "
                + ")";


        String sql_activites = "CREATE TABLE IF NOT EXISTS activite ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "titre VARCHAR(100), "
                + "description TEXT, "
                + "categorie VARCHAR(100), "
                + "prix DOUBLE, "
                + "capaciteMax INT,"
                + "duree INT,"
                + "disponibilite TEXT, "
                + "noteMoyenne DOUBLE"
                + ")";


        String sql_conversation = "CREATE TABLE IF NOT EXISTS conversation ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "user1_id INT NOT NULL, "
                + "user2_id INT NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (user1_id) REFERENCES user(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (user2_id) REFERENCES user(id) ON DELETE CASCADE"
                + ")";


        String sql_images = "CREATE TABLE IF NOT EXISTS images ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "url TEXT NOT NULL, "
                + "destination_id INT, "
                + "FOREIGN KEY (destination_id) REFERENCES destination(id) ON DELETE CASCADE"
                + ")";



        try {
            Statement st = connection.createStatement();
            st.executeUpdate(sql_destination);
            st.executeUpdate(sql_partenaire);
            st.executeUpdate(sql_activites);
            st.executeUpdate(sql_images);
            st.close();
            System.out.println("Les tables sont crees verified/created successfully");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }






    private mydatabase() {
        try {
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Connected to database successfully");
            createTables();

        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public static mydatabase getInstance() {
        if (instance == null) {
            instance = new mydatabase();
        }
        return instance;

    }

    public Connection getConnection() {
        return connection;
    }
}
