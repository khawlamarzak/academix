package com.academix.controllers;

import com.academix.dao.UserDAO;
import com.academix.models.Personne;
import com.academix.models.Etudiant;
import com.academix.models.Administrateur;
import com.academix.enums.Role;
import com.academix.utils.SceneManager;
import com.academix.models.Professeur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;

/**
 * Contrôleur pour l'écran de connexion
 */
public class LoginController {
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Label errorLabel;
    
    @FXML
    private Button loginButton;
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * Initialisation du contrôleur
     */
    @FXML
    public void initialize() {
        System.out.println("🔑 Écran de connexion chargé");
        
        // Permettre la connexion avec la touche Entrée
        passwordField.setOnAction(event -> handleLogin());
    }
    
    /**
     * Gère la connexion de l'utilisateur
     */
    @FXML
    private void handleLogin() {
        // Récupérer les valeurs
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        // Réinitialiser le message d'erreur
        errorLabel.setText("");
        
        // Validation des champs
        if (email.isEmpty() || password.isEmpty()) {
            afficherErreur("⚠️ Veuillez remplir tous les champs");
            return;
        }
        
        // Rechercher l'utilisateur par email
        Personne utilisateur = userDAO.findByEmail(email);
        
        if (utilisateur == null) {
            afficherErreur("❌ Email incorrect");
            return;
        }
        
        // Vérifier le mot de passe
        if (!utilisateur.verifierMotDePasse(password)) {
            afficherErreur("❌ Mot de passe incorrect");
            return;
        }
        
        // Connexion réussie !
        System.out.println("✅ Connexion réussie : " + utilisateur.getNomComplet());
        System.out.println("   Rôle : " + utilisateur.getRole().getLibelle());
        
        // Rediriger selon le rôle
        redirectionSelonRole(utilisateur);
    }
    
    /**
     * Redirige l'utilisateur vers son dashboard selon son rôle
     */
    private void redirectionSelonRole(Personne utilisateur) {
        Role role = utilisateur.getRole();
        
        if (role == Role.ADMINISTRATEUR) {
            System.out.println("📊 Redirection vers le dashboard Admin...");
            chargerDashboardAdmin((Administrateur) utilisateur);
            
        } else if (role == Role.PROFESSEUR) {
            System.out.println("📊 Redirection vers le dashboard Professeur...");
            chargerDashboardProfesseur((Professeur) utilisateur);
            
        } else if (role == Role.ETUDIANT) {
            System.out.println("📊 Redirection vers le dashboard Étudiant...");
            chargerDashboardEtudiant((Etudiant) utilisateur);
        }
    }
    private void chargerDashboardProfesseur(Professeur professeur) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard_professeur.fxml"));
            Parent root = loader.load();

            DashboardProfesseurController controller = loader.getController();
            controller.initialiser(professeur);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setTitle("AcademiX - Dashboard Professeur");

            System.out.println("✅ Dashboard Professeur chargé");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement du dashboard professeur : " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void chargerDashboardAdmin(Administrateur admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard_admin.fxml"));
            Parent root = loader.load();

            DashboardAdminController controller = loader.getController();
            controller.initialiser(admin);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setTitle("AcademiX - Dashboard Admin");

            System.out.println("✅ Dashboard Admin chargé");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement du dashboard admin : " + e.getMessage());
            e.printStackTrace();
        }
    }
    /**
     * Charge le dashboard étudiant avec les informations de l'étudiant connecté
     */
    private void chargerDashboardEtudiant(Etudiant etudiant) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dashboard_etudiant.fxml"));
            Parent root = loader.load();
            
            // Récupérer le contrôleur et initialiser avec l'étudiant
            DashboardEtudiantController controller = loader.getController();
            controller.initialiser(etudiant);
            
            Scene scene = new Scene(root);
            SceneManager.getPrimaryStage().setScene(scene);
            SceneManager.getPrimaryStage().setTitle("AcademiX - Dashboard Étudiant");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement du dashboard étudiant");
            e.printStackTrace();
        }
    }
    
    /**
     * Affiche un message d'erreur
     */
    private void afficherErreur(String message) {
        errorLabel.setText(message);
        
        // Animation : faire vibrer les champs
        emailField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
        passwordField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
        
        // Retirer la couleur rouge après 2 secondes
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                javafx.application.Platform.runLater(() -> {
                    emailField.setStyle("");
                    passwordField.setStyle("");
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
