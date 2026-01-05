cat > src/main/java/com/academix/Main.java << 'EOF'
package com.academix;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Classe principale de l'application AcademiX
 * Point d'entrée de l'application JavaFX
 */
public class Main extends Application {

    /**
     * Méthode principale - Lance l'application
     */
    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de AcademiX...");
        launch(args);
    }

    /**
     * Méthode start - Appelée automatiquement par JavaFX
     * @param primaryStage La fenêtre principale de l'application
     */
    @Override
    public void start(Stage primaryStage) {
        System.out.println("✅ Application démarrée avec succès !");
        
        // Créer un label de bienvenue
        Label welcomeLabel = new Label("🎓 Bienvenue dans AcademiX !");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Créer un conteneur
        StackPane root = new StackPane();
        root.getChildren().add(welcomeLabel);
        
        // Créer la scène
        Scene scene = new Scene(root, 800, 600);
        
        // Configuration de la fenêtre principale
        primaryStage.setTitle("AcademiX - Gestion de Projets Académiques");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        System.out.println("📊 Fenêtre affichée");
    }
}
EOF