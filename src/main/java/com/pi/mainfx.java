package com.pi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainfx extends Application {
    
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        
        // ========================================
        // CHOISISSEZ VOTRE MODE DE TEST
        // ========================================
        
        // MODE 1 : TEST PARTENAIRE
        // Décommentez les 4 lignes ci-dessous pour tester l'espace partenaire
        // ========================================
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/PartnerHome.fxml"));
        Parent root = loader.load();
        stage.setTitle("NEX-ORA - Espace Partenaire");

        
        // MODE 2 : TEST CLIENT (Actif par défaut)
        // ========================================
        /*FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserHome.fxml"));
        Parent root = loader.load();
        stage.setTitle("NEX-ORA - Espace Utilisateur");
        */
        // Afficher la fenêtre
        stage.setScene(new Scene(root, 900, 650));
        stage.show();
    }
}
