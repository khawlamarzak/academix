package com.academix;

import javafx.application.Application;
import javafx.stage.Stage;
import com.academix.utils.SceneManager;

/**
 * Classe principale de l'application AcademiX
 */
public class Main extends Application {

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de AcademiX...\n");
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        System.out.println("✅ Application démarrée\n");
        
        // Initialiser le gestionnaire de scènes
        SceneManager.setPrimaryStage(primaryStage);
        
        // Configuration de la fenêtre
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);
        primaryStage.setResizable(true);
        
        // Charger l'écran de connexion
        SceneManager.loadScene("views/login.fxml", "AcademiX - Connexion");
        
        // Afficher la fenêtre
        primaryStage.show();
        
        System.out.println("📊 Interface graphique affichée\n");
    }
}
