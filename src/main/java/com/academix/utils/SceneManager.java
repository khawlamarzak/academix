package com.academix.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Gestionnaire de scènes pour naviguer entre les différentes vues
 */
public class SceneManager {
    
    private static Stage primaryStage;
    
    /**
     * Initialise le gestionnaire avec la fenêtre principale
     */
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }
    
    /**
     * Charge une nouvelle scène depuis un fichier FXML
     * @param fxmlPath Le chemin du fichier FXML (ex: "views/login.fxml")
     * @param title Le titre de la fenêtre
     */
    public static void loadScene(String fxmlPath, String title) {
        try {
            // Charger le fichier FXML
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/" + fxmlPath));
            Parent root = loader.load();
            
            // Créer la nouvelle scène
            Scene scene = new Scene(root);
            
            // Appliquer à la fenêtre principale
            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            
            System.out.println("✅ Scène chargée : " + fxmlPath);
            
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la scène : " + fxmlPath);
            e.printStackTrace();
        }
    }
    
    /**
     * Charge une scène et retourne le contrôleur
     * @param fxmlPath Le chemin du fichier FXML
     * @param title Le titre de la fenêtre
     * @return Le contrôleur de la vue
     */
    public static Object loadSceneWithController(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/" + fxmlPath));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            
            System.out.println("✅ Scène chargée : " + fxmlPath);
            
            // Retourner le contrôleur
            return loader.getController();
            
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la scène : " + fxmlPath);
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Retourne la fenêtre principale
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}
