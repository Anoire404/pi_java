package com.pi;

import com.pi.entities.user;
import controller.DashboardClientController;  // ← Seul import nécessaire
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainfx extends Application {
    public static void main(String[] args){
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        // ✅ Charger DashboardClient.fxml
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/DashboardClient.fxml"));
        Parent root = loader.load();

        // Créer un utilisateur de test
        user testUser = new user();
        testUser.setId(2);  // ID pour client
        testUser.setName("Client");
        testUser.setPrenom("Test");
        testUser.setEmail("client1@test.com");
        testUser.setRole("client");

        // ✅ Cast correct vers DashboardClientController
        DashboardClientController controller = loader.getController();
        controller.setUser(testUser);

        stage.setTitle("NEX-ORA - Dashboard Client");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
/*package com.pi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainfx extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Charger la première interface (liste des activités utilisateur)
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/homeutilisateur.fxml")
        );

        Scene scene = new Scene(loader.load(), 900, 600);

        stage.setTitle("Gestion des Activités");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}*/
