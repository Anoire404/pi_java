package com.pi;

import com.pi.api.SpellcheckServer;
import com.pi.api.ToxicityDetectionAPI;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class mainfx extends Application {

    private static final SpellcheckServer SPELLCHECK_SERVER = new SpellcheckServer();
    private static final ToxicityDetectionAPI TOXICITY_API = new ToxicityDetectionAPI();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        startSpellcheckServer();
        initializeToxicityAPI();

        Parent root = FXMLLoader.load(getClass().getResource("/loginne.fxml"));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("NEXORA");
        stage.show();
    }

    private void startSpellcheckServer() {
        try {
            SPELLCHECK_SERVER.start(8090);
            System.out.println("[SpellcheckServer] Démarré sur le port 8090");
        } catch (IOException e) {
            System.err.println("[SpellcheckServer] Échec du démarrage: " + e.getMessage());
            System.err.println("[SpellcheckServer] L'application continuera sans correction orthographique");
        }
    }

    private void initializeToxicityAPI() {
        try {
            // Test de connexion à l'API (optionnel)
            System.out.println("[ToxicityAPI] API de détection de toxicité initialisée");
            System.out.println("[ToxicityAPI] Configuration: Hugging Face Toxic-BERT");
        } catch (Exception e) {
            System.err.println("[ToxicityAPI] Avertissement: " + e.getMessage());
            System.err.println("[ToxicityAPI] L'application continuera sans détection de toxicité");
        }
    }

    @Override
    public void stop() {
        SPELLCHECK_SERVER.stop();
        System.out.println("[Application] Arrêt propre de tous les services");
    }
}