package com.academix.controllers;

import com.academix.models.*;
import com.academix.services.*;
import com.academix.utils.SceneManager;
import com.academix.enums.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour le dashboard administrateur
 */
public class DashboardAdminController {
    
    @FXML private Label nomAdminLabel;
    @FXML private VBox contentArea;
    
    private Administrateur adminConnecte;
    
    // Services
    private UserService userService = new UserService();
    private ProjetService projetService = new ProjetService();
    private GroupeService groupeService = new GroupeService();
    private EvaluationService evaluationService = new EvaluationService();
    
    public void initialiser(Administrateur admin) {
        this.adminConnecte = admin;
        nomAdminLabel.setText(admin.getNomComplet());
        
        System.out.println("✅ Dashboard Admin initialisé pour : " + admin.getNomComplet());
        
        // Afficher l'accueil par défaut
        afficherAccueil();
    }
    
    @FXML
    private void initialize() {
        System.out.println("⚙️ Dashboard Admin chargé");
    }
    
    // ========== NAVIGATION ==========
    
    @FXML
    private void afficherAccueil() {
        System.out.println("🏠 Affichage Vue d'ensemble");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueAccueil());
    }
    
    @FXML
    private void afficherUtilisateurs() {
        System.out.println("👥 Affichage Utilisateurs");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueUtilisateurs());
    }
    
    @FXML
    private void afficherProjets() {
        System.out.println("📚 Affichage Projets");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueProjets());
    }
    
    @FXML
    private void afficherGroupes() {
        System.out.println("👥 Affichage Groupes");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueGroupes());
    }
    
    @FXML
    private void afficherStatistiques() {
        System.out.println("📊 Affichage Statistiques");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueStatistiques());
    }
    
    @FXML
    private void handleLogout() {
        System.out.println("🔓 Déconnexion...");
        SceneManager.loadScene("views/login.fxml", "AcademiX - Connexion");
    }
    
    // ========== VUES ==========
    
    private VBox creerVueAccueil() {
        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.TOP_CENTER);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("🏠 Vue d'ensemble du Système");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        // Statistiques globales
        HBox stats1 = new HBox(20);
        stats1.setAlignment(Pos.CENTER);
        
        List<Personne> utilisateurs = userService.listerTous();
        long nbAdmins = utilisateurs.stream().filter(u -> u.getRole() == Role.ADMINISTRATEUR).count();
        long nbProfs = utilisateurs.stream().filter(u -> u.getRole() == Role.PROFESSEUR).count();
        long nbEtudiants = utilisateurs.stream().filter(u -> u.getRole() == Role.ETUDIANT).count();
        
        VBox statsUsers = creerCarte("👥", "Utilisateurs", String.valueOf(utilisateurs.size()), "#3498db");
        VBox statsProfs = creerCarte("👨‍🏫", "Professeurs", String.valueOf(nbProfs), "#9b59b6");
        VBox statsEtudiants = creerCarte("🎓", "Étudiants", String.valueOf(nbEtudiants), "#2ecc71");
        
        stats1.getChildren().addAll(statsUsers, statsProfs, statsEtudiants);
        
        HBox stats2 = new HBox(20);
        stats2.setAlignment(Pos.CENTER);
        
        int nbProjets = projetService.listerTous().size();
        int nbGroupes = groupeService.listerTous().size();
        List<Evaluation> evals = evaluationService.listerTous();
        int nbEvaluations = evals.size();
        
        VBox statsProjets = creerCarte("📚", "Projets", String.valueOf(nbProjets), "#e67e22");
        VBox statsGroupes = creerCarte("👥", "Groupes", String.valueOf(nbGroupes), "#1abc9c");
        VBox statsEvals = creerCarte("⭐", "Évaluations", String.valueOf(nbEvaluations), "#f39c12");
        
        stats2.getChildren().addAll(statsProjets, statsGroupes, statsEvals);
        
        vbox.getChildren().addAll(titre, stats1, stats2);
        
        return vbox;
    }
    
    private VBox creerVueUtilisateurs() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label("👥 Gestion des Utilisateurs");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnAjouter = new Button("➕ Ajouter Utilisateur");
        btnAjouter.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
        btnAjouter.setOnAction(e -> afficherDialogAjouterUtilisateur());
        
        header.getChildren().addAll(titre, spacer, btnAjouter);
        
        // Liste simple des utilisateurs (pas de tableau complexe)
        VBox listeUsers = new VBox(10);
        listeUsers.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        List<Personne> utilisateurs = userService.listerTous();
        
        for (Personne user : utilisateurs) {
            HBox ligneUser = creerLigneUtilisateur(user);
            listeUsers.getChildren().add(ligneUser);
        }
        
        ScrollPane scroll = new ScrollPane(listeUsers);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        
        vbox.getChildren().addAll(header, new Separator(), scroll);
        
        return vbox;
    }
    
    private VBox creerVueProjets() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("📚 Tous les Projets");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        VBox listeProjets = new VBox(15);
        
        List<Projet> projets = projetService.listerTous();
        
        if (projets.isEmpty()) {
            Label aucun = new Label("Aucun projet");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeProjets.getChildren().add(aucun);
        } else {
            for (Projet projet : projets) {
                listeProjets.getChildren().add(creerCarteProjetAdmin(projet));
            }
        }
        
        ScrollPane scroll = new ScrollPane(listeProjets);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        
        vbox.getChildren().addAll(titre, new Separator(), scroll);
        
        return vbox;
    }
    
    private VBox creerVueGroupes() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("👥 Tous les Groupes");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        VBox listeGroupes = new VBox(15);
        
        List<Groupe> groupes = groupeService.listerTous();
        
        if (groupes.isEmpty()) {
            Label aucun = new Label("Aucun groupe");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeGroupes.getChildren().add(aucun);
        } else {
            for (Groupe groupe : groupes) {
                listeGroupes.getChildren().add(creerCarteGroupeAdmin(groupe));
            }
        }
        
        ScrollPane scroll = new ScrollPane(listeGroupes);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        
        vbox.getChildren().addAll(titre, new Separator(), scroll);
        
        return vbox;
    }
    
    private VBox creerVueStatistiques() {
        VBox vbox = new VBox(20);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("📊 Statistiques Avancées");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        // Stats par niveau
        VBox statsNiveau = new VBox(15);
        statsNiveau.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        Label titreNiveau = new Label("📈 Projets par Niveau");
        titreNiveau.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        List<Projet> projets = projetService.listerTous();
        
        if (projets.isEmpty()) {
            Label aucun = new Label("Aucun projet disponible");
            aucun.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 20;");
            statsNiveau.getChildren().addAll(titreNiveau, aucun);
        } else {
            statsNiveau.getChildren().add(titreNiveau);
            
            for (NiveauEtudiant niveau : NiveauEtudiant.values()) {
                long count = projets.stream().filter(p -> p.getNiveau() == niveau).count();
                
                HBox statNiveau = new HBox(10);
                statNiveau.setAlignment(Pos.CENTER_LEFT);
                
                Label labelNiveau = new Label(niveau.getLibelle() + " :");
                labelNiveau.setStyle("-fx-font-size: 14px; -fx-min-width: 150;");
                
                ProgressBar bar = new ProgressBar(count / (double) Math.max(projets.size(), 1));
                bar.setPrefWidth(300);
                bar.setStyle("-fx-accent: #3498db;");
                
                Label valeur = new Label(count + " projet" + (count > 1 ? "s" : ""));
                valeur.setStyle("-fx-font-size: 14px; -fx-min-width: 100;");
                
                statNiveau.getChildren().addAll(labelNiveau, bar, valeur);
                statsNiveau.getChildren().add(statNiveau);
            }
        }
        
        // Stats évaluations
        VBox statsEval = new VBox(15);
        statsEval.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        Label titreEval = new Label("⭐ Répartition des Mentions");
        titreEval.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        List<Evaluation> evaluations = evaluationService.listerTous();
        int nbTotal = evaluations.size();
        
        if (nbTotal == 0) {
            Label aucune = new Label("Aucune évaluation disponible");
            aucune.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 20;");
            statsEval.getChildren().addAll(titreEval, aucune);
        } else {
            statsEval.getChildren().add(titreEval);
            
            long nbExcellent = evaluations.stream().filter(e -> e.getNote() >= 16).count();
            long nbTresBien = evaluations.stream().filter(e -> e.getNote() >= 14 && e.getNote() < 16).count();
            long nbBien = evaluations.stream().filter(e -> e.getNote() >= 12 && e.getNote() < 14).count();
            long nbPassable = evaluations.stream().filter(e -> e.getNote() >= 10 && e.getNote() < 12).count();
            
            statsEval.getChildren().addAll(
                creerStatMention("Excellent (≥16)", nbExcellent, nbTotal, "#27ae60"),
                creerStatMention("Très Bien (14-16)", nbTresBien, nbTotal, "#2ecc71"),
                creerStatMention("Bien (12-14)", nbBien, nbTotal, "#3498db"),
                creerStatMention("Passable (10-12)", nbPassable, nbTotal, "#f39c12")
            );
        }
        
        vbox.getChildren().addAll(titre, new Separator(), statsNiveau, statsEval);
        
        return vbox;
    }
    
    // ========== CARTES ==========
    
    private VBox creerCarte(String icone, String titre, String valeur, String couleur) {
        VBox carte = new VBox(10);
        carte.setAlignment(Pos.CENTER);
        carte.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 10; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); -fx-min-width: 180;");
        
        Label labelIcone = new Label(icone);
        labelIcone.setStyle("-fx-font-size: 48px;");
        
        Label labelValeur = new Label(valeur);
        labelValeur.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");
        
        Label labelTitre = new Label(titre);
        labelTitre.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        
        carte.getChildren().addAll(labelIcone, labelValeur, labelTitre);
        
        return carte;
    }
    
    private HBox creerLigneUtilisateur(Personne user) {
        HBox ligne = new HBox(15);
        ligne.setStyle("-fx-padding: 15; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
        ligne.setAlignment(Pos.CENTER_LEFT);
        
        VBox infos = new VBox(5);
        HBox.setHgrow(infos, Priority.ALWAYS);
        
        Label nom = new Label(user.getNomComplet());
        nom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label details = new Label(user.getEmail() + " • " + user.getRole().getLibelle());
        details.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        infos.getChildren().addAll(nom, details);
        
        HBox actions = new HBox(5);
        
        Button btnModifier = new Button("✏️ Modifier");
        btnModifier.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 8 15; -fx-cursor: hand;");
        btnModifier.setOnAction(e -> afficherDialogModifierUtilisateur(user));
        
        Button btnSupprimer = new Button("🗑️ Supprimer");
        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 8 15; -fx-cursor: hand;");
        btnSupprimer.setOnAction(e -> confirmerSuppression(user));
        
        actions.getChildren().addAll(btnModifier, btnSupprimer);
        
        ligne.getChildren().addAll(infos, actions);
        
        return ligne;
    }
    
    private VBox creerCarteProjetAdmin(Projet projet) {
        VBox carte = new VBox(10);
        carte.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label(projet.getTitre());
        titre.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label niveau = new Label(projet.getNiveau().getLibelle());
        niveau.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 5 10; -fx-background-radius: 15; -fx-font-size: 11px;");
        
        header.getChildren().addAll(titre, spacer, niveau);
        
        Label infos = new Label("👥 " + projet.getGroupeIds().size() + " groupes • ⏰ Fin: " + projet.getDateFin());
        infos.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        carte.getChildren().addAll(header, infos);
        
        return carte;
    }
    
    private HBox creerCarteGroupeAdmin(Groupe groupe) {
        HBox carte = new HBox(15);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        VBox infos = new VBox(5);
        HBox.setHgrow(infos, Priority.ALWAYS);
        
        Label nom = new Label(groupe.getNom() + " (" + groupe.getCode() + ")");
        nom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label details = new Label("👥 " + groupe.getNombreMembres() + "/" + groupe.getCapaciteMax() + " membres");
        details.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        infos.getChildren().addAll(nom, details);
        
        carte.getChildren().add(infos);
        
        return carte;
    }
    
    private HBox creerStatMention(String mention, long nombre, int total, String couleur) {
        HBox stat = new HBox(10);
        stat.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label(mention + " :");
        label.setStyle("-fx-font-size: 14px; -fx-min-width: 150;");
        
        double pourcentage = (nombre * 100.0) / total;
        ProgressBar bar = new ProgressBar(nombre / (double) total);
        bar.setPrefWidth(300);
        bar.setStyle("-fx-accent: " + couleur + ";");
        
        Label valeur = new Label(nombre + " (" + String.format("%.1f%%", pourcentage) + ")");
        valeur.setStyle("-fx-font-size: 14px; -fx-min-width: 120;");
        
        stat.getChildren().addAll(label, bar, valeur);
        
        return stat;
    }
    
    // ========== DIALOGS ==========
    
    private void afficherDialogAjouterUtilisateur() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un Utilisateur");
        dialog.setHeaderText("Créer un nouvel utilisateur");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nomField = new TextField();
        nomField.setPromptText("Nom");
        
        TextField prenomField = new TextField();
        prenomField.setPromptText("Prénom");
        
        TextField emailField = new TextField();
        emailField.setPromptText("email@exemple.com");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        
        ComboBox<Role> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(Role.values());
        roleCombo.setValue(Role.ETUDIANT);
        
        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom :"), 0, 1);
        grid.add(prenomField, 1, 1);
        grid.add(new Label("Email :"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Mot de passe :"), 0, 3);
        grid.add(passwordField, 1, 3);
        grid.add(new Label("Rôle :"), 0, 4);
        grid.add(roleCombo, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            Role role = roleCombo.getValue();
            
            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty()) {
                afficherErreur("Tous les champs sont obligatoires");
                return;
            }
            
            Personne user = userService.creerUtilisateur(nom, prenom, email, password, role);
            
            if (user != null) {
                afficherSucces("✅ Utilisateur créé avec succès !");
                afficherUtilisateurs();
            } else {
                afficherErreur("Erreur lors de la création de l'utilisateur");
            }
        }
    }
    
    private void afficherDialogModifierUtilisateur(Personne user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier l'Utilisateur");
        dialog.setHeaderText("Modification de : " + user.getNomComplet());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nomField = new TextField(user.getNom());
        TextField prenomField = new TextField(user.getPrenom());
        TextField emailField = new TextField(user.getEmail());
        
        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Prénom :"), 0, 1);
        grid.add(prenomField, 1, 1);
        grid.add(new Label("Email :"), 0, 2);
        grid.add(emailField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            user.setNom(nomField.getText().trim());
            user.setPrenom(prenomField.getText().trim());
            user.setEmail(emailField.getText().trim());
            
            boolean success = userService.modifierUtilisateur(user);
            
            if (success) {
                afficherSucces("✅ Utilisateur modifié avec succès !");
                afficherUtilisateurs();
            } else {
                afficherErreur("Erreur lors de la modification");
            }
        }
    }
    
    private void confirmerSuppression(Personne user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmer la suppression");
        alert.setHeaderText("Supprimer l'utilisateur ?");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer " + user.getNomComplet() + " ?\nCette action est irréversible.");
        
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = userService.supprimerUtilisateur(user.getId());
            
            if (success) {
                afficherSucces("✅ Utilisateur supprimé avec succès !");
                afficherUtilisateurs();
            } else {
                afficherErreur("Erreur lors de la suppression");
            }
        }
    }
    
    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
