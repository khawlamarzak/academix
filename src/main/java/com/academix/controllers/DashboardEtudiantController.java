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

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour le dashboard étudiant
 */
public class DashboardEtudiantController {
    
    @FXML private Label nomEtudiantLabel;
    @FXML private Label matriculeLabel;
    @FXML private Label niveauLabel;
    @FXML private VBox contentArea;
    
    private Etudiant etudiantConnecte;
    
    // Services
    private UserService userService = new UserService();
    private ProjetService projetService = new ProjetService();
    private GroupeService groupeService = new GroupeService();
    private DocumentService documentService = new DocumentService();
    private SuiviAvancementService suiviService = new SuiviAvancementService();
    private EvaluationService evaluationService = new EvaluationService();
    private NotificationService notificationService = new NotificationService();
    
    public void initialiser(Etudiant etudiant) {
        this.etudiantConnecte = etudiant;
        
        nomEtudiantLabel.setText(etudiant.getNomComplet());
        matriculeLabel.setText("Matricule : " + etudiant.getMatricule());
        niveauLabel.setText(etudiant.getNiveau().getLibelle());
        
        System.out.println("✅ Dashboard initialisé pour : " + etudiant.getNomComplet());
    }
    
    @FXML
    private void initialize() {
        System.out.println("🎓 Dashboard Étudiant chargé");
    }
    
    // ========== NAVIGATION ==========
    
    @FXML
    private void afficherAccueil() {
        System.out.println("🏠 Affichage Accueil");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueAccueil());
    }
    
    @FXML
    private void afficherProjets() {
        System.out.println("📚 Affichage Projets");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueProjets());
    }

    @FXML
private void afficherNotifications() {
    System.out.println("🔔 Affichage Notifications");
    contentArea.getChildren().clear();
    contentArea.getChildren().add(creerVueNotifications());
}

  @FXML
private void afficherEvaluation() {
    System.out.println("⭐ Affichage Évaluation");
    contentArea.getChildren().clear();
    contentArea.getChildren().add(creerVueEvaluation());
}
    
    @FXML
    private void afficherGroupes() {
        System.out.println("👥 Affichage Groupes");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueGroupes());
    }
    
    @FXML
    private void afficherDocuments() {
        System.out.println("📄 Affichage Documents");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueDocuments());
    }
    
    @FXML
    private void afficherAvancement() {
        System.out.println("📊 Affichage Avancement");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueAvancement());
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
        
        Label titre = new Label("🏠 Accueil");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        HBox stats = new HBox(20);
        stats.setAlignment(Pos.CENTER);
        
        VBox statsGroupe = creerCarte("👥", "Mes Groupes", 
            String.valueOf(etudiantConnecte.getNombreGroupes()), "#3498db");
        
        int nbProjetsDisponibles = projetService.listerTous().size();
        VBox statsProjets = creerCarte("📚", "Projets Disponibles", 
            String.valueOf(nbProjetsDisponibles), "#2ecc71");
        
        int nbNotifs = notificationService.compterNonLues(etudiantConnecte.getId());
        VBox statsNotifs = creerCarte("🔔", "Notifications", 
            String.valueOf(nbNotifs), "#e74c3c");
        
        stats.getChildren().addAll(statsGroupe, statsProjets, statsNotifs);
        
        vbox.getChildren().addAll(titre, stats);
        
        return vbox;
    }
    
    private VBox creerVueProjets() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label("📚 Projets Disponibles");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label info = new Label("Niveau : " + etudiantConnecte.getNiveau().getLibelle());
        info.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        
        header.getChildren().addAll(titre, spacer, info);
        
        VBox listeProjets = new VBox(15);
        List<Projet> projets = projetService.listerTous();
        
        if (projets.isEmpty()) {
            Label aucunProjet = new Label("Aucun projet disponible");
            aucunProjet.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeProjets.getChildren().add(aucunProjet);
        } else {
            for (Projet projet : projets) {
                listeProjets.getChildren().add(creerCarteProjet(projet));
            }
        }
        
        vbox.getChildren().addAll(header, new Separator(), listeProjets);
        return vbox;
    }
    
    private VBox creerVueGroupes() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label("👥 Mes Groupes");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnRejoindre = new Button("🔗 Rejoindre un Groupe");
        btnRejoindre.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
        btnRejoindre.setOnAction(e -> afficherDialogRejoindreGroupe());
        
        header.getChildren().addAll(titre, spacer, btnRejoindre);
        
        VBox listeGroupes = new VBox(15);
        List<Groupe> groupes = groupeService.listerGroupesEtudiant(etudiantConnecte.getId());
        
        if (groupes.isEmpty()) {
            Label aucunGroupe = new Label("Vous n'êtes membre d'aucun groupe");
            aucunGroupe.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeGroupes.getChildren().add(aucunGroupe);
        } else {
            for (Groupe groupe : groupes) {
                listeGroupes.getChildren().add(creerCarteGroupe(groupe));
            }
        }
        
        vbox.getChildren().addAll(header, new Separator(), listeGroupes);
        return vbox;
    }
    
    private VBox creerVueDocuments() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label("📄 Mes Documents");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(titre, spacer);
        
        // Obtenir les groupes de l'étudiant
        List<Groupe> groupes = groupeService.listerGroupesEtudiant(etudiantConnecte.getId());
        
        VBox contenu = new VBox(20);
        
        if (groupes.isEmpty()) {
            Label message = new Label("Vous devez d'abord rejoindre un groupe pour uploader des documents");
            message.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            contenu.getChildren().add(message);
        } else {
            // Pour chaque groupe, afficher ses documents
            for (Groupe groupe : groupes) {
                VBox sectionGroupe = creerSectionDocumentsGroupe(groupe);
                contenu.getChildren().add(sectionGroupe);
            }
        }
        
        vbox.getChildren().addAll(header, new Separator(), contenu);
        return vbox;
    }
    
    private VBox creerSectionDocumentsGroupe(Groupe groupe) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        // Header du groupe
        HBox headerGroupe = new HBox(15);
        headerGroupe.setAlignment(Pos.CENTER_LEFT);
        
        Label nomGroupe = new Label("👥 " + groupe.getNom());
        nomGroupe.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnUpload = new Button("📤 Upload Document");
        btnUpload.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
        btnUpload.setOnAction(e -> afficherDialogUploadDocument(groupe));
        
        headerGroupe.getChildren().addAll(nomGroupe, spacer, btnUpload);
        
        // Liste des documents
        List<Document> documents = documentService.listerParGroupe(groupe.getId());
        
        VBox listeDocuments = new VBox(10);
        
        if (documents.isEmpty()) {
            Label aucunDoc = new Label("Aucun document uploadé");
            aucunDoc.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 20;");
            listeDocuments.getChildren().add(aucunDoc);
        } else {
            for (Document doc : documents) {
                listeDocuments.getChildren().add(creerCarteDocument(doc));
            }
        }
        
        section.getChildren().addAll(headerGroupe, new Separator(), listeDocuments);
        
        return section;
    }
    
    private HBox creerCarteDocument(Document doc) {
        HBox carte = new HBox(15);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");
        
        // Icône selon le type
        String icone = switch (doc.getType()) {
            case RAPPORT -> "📄";
            case PRESENTATION -> "📊";
            case CODE_SOURCE -> "💻";
            case DOCUMENTATION -> "📖";
            default -> "📄";
        };
        
        Label labelIcone = new Label(icone);
        labelIcone.setStyle("-fx-font-size: 32px;");
        
        // Infos document
        VBox infos = new VBox(5);
        
        Label nom = new Label(doc.getNom() + " (v" + doc.getVersion() + ")");
        nom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label details = new Label(doc.getType().name() + " • " + doc.getTailleFormatee() + " • " + 
                                 doc.getDateUpload().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        details.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        if (doc.getDescription() != null && !doc.getDescription().isEmpty()) {
            Label description = new Label(doc.getDescription());
            description.setStyle("-fx-font-size: 12px; -fx-text-fill: #888;");
            description.setWrapText(true);
            infos.getChildren().addAll(nom, details, description);
        } else {
            infos.getChildren().addAll(nom, details);
        }
        
        HBox.setHgrow(infos, Priority.ALWAYS);
        
        carte.getChildren().addAll(labelIcone, infos);
        
        return carte;
    }
    
    private VBox creerVueAvancement() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("📊 Mon Avancement");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        // Obtenir les groupes de l'étudiant
        List<Groupe> groupes = groupeService.listerGroupesEtudiant(etudiantConnecte.getId());
        
        VBox contenu = new VBox(20);
        
        if (groupes.isEmpty()) {
            Label message = new Label("Vous devez d'abord rejoindre un groupe");
            message.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            contenu.getChildren().add(message);
        } else {
            for (Groupe groupe : groupes) {
                VBox sectionGroupe = creerSectionAvancementGroupe(groupe);
                contenu.getChildren().add(sectionGroupe);
            }
        }
        
        vbox.getChildren().addAll(titre, new Separator(), contenu);
        return vbox;
    }
    
    private VBox creerSectionAvancementGroupe(Groupe groupe) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label nomGroupe = new Label("👥 " + groupe.getNom());
        nomGroupe.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnEnregistrer = new Button("➕ Enregistrer Avancement");
        btnEnregistrer.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
        btnEnregistrer.setOnAction(e -> afficherDialogEnregistrerAvancement(groupe));
        
        header.getChildren().addAll(nomGroupe, spacer, btnEnregistrer);
        
        // Dernier suivi
        SuiviAvancement dernierSuivi = suiviService.obtenirDernierSuivi(groupe.getId());
        
        VBox contenuSuivi = new VBox(10);
        
        if (dernierSuivi == null) {
            Label aucunSuivi = new Label("Aucun avancement enregistré");
            aucunSuivi.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 20;");
            contenuSuivi.getChildren().add(aucunSuivi);
        } else {
            contenuSuivi.getChildren().add(creerCarteSuivi(dernierSuivi));
        }
        
        section.getChildren().addAll(header, new Separator(), contenuSuivi);
        
        return section;
    }
    
    private VBox creerCarteSuivi(SuiviAvancement suivi) {
        VBox carte = new VBox(10);
        carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");
        
        // Pourcentage avec barre de progression
        Label pourcentage = new Label("Progression : " + suivi.getPourcentage() + "% (" + suivi.getNiveauProgression() + ")");
        pourcentage.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        ProgressBar progressBar = new ProgressBar(suivi.getPourcentage() / 100.0);
        progressBar.setPrefWidth(400);
        progressBar.setStyle("-fx-accent: #2ecc71;");
        
        // Date
        Label date = new Label("📅 " + suivi.getDateSuivi().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        date.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        carte.getChildren().addAll(pourcentage, progressBar, date);
        
        // Tâches effectuées
        if (suivi.getTachesEffectuees() != null && !suivi.getTachesEffectuees().isEmpty()) {
            Label taches = new Label("✅ Tâches effectuées : " + suivi.getTachesEffectuees());
            taches.setStyle("-fx-font-size: 13px;");
            taches.setWrapText(true);
            carte.getChildren().add(taches);
        }
        
        // Feedback professeur
        if (suivi.aFeedback()) {
            VBox feedbackBox = new VBox(5);
            feedbackBox.setStyle("-fx-background-color: #e8f5e9; -fx-padding: 10; -fx-background-radius: 5;");
            
            Label labelFeedback = new Label("💬 Feedback du professeur :");
            labelFeedback.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
            
            Label feedback = new Label(suivi.getFeedbackProfesseur());
            feedback.setStyle("-fx-text-fill: #2c3e50;");
            feedback.setWrapText(true);
            
            feedbackBox.getChildren().addAll(labelFeedback, feedback);
            carte.getChildren().add(feedbackBox);
        }
        
        return carte;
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
    
    private VBox creerCarteProjet(Projet projet) {
        VBox carte = new VBox(15);
        carte.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        HBox headerProjet = new HBox(15);
        headerProjet.setAlignment(Pos.CENTER_LEFT);
        
        Label titreProjet = new Label(projet.getTitre());
        titreProjet.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label statut = new Label(projet.getStatut().name());
        statut.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15; -fx-font-size: 12px;");
        
        headerProjet.getChildren().addAll(titreProjet, spacer, statut);
        
        Label description = new Label(projet.getDescription());
        description.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
        description.setWrapText(true);
        
        HBox infos = new HBox(30);
        infos.setAlignment(Pos.CENTER_LEFT);
        
        Label places = new Label("📊 Places : " + projet.getPlacesDisponibles() + "/" + projet.getCapaciteGroupes());
        places.setStyle("-fx-font-size: 13px;");
        
        Label taille = new Label("👥 Taille groupe : " + projet.getTailleMinGroupe() + "-" + projet.getTailleMaxGroupe());
        taille.setStyle("-fx-font-size: 13px;");
        
        Label deadline = new Label("⏰ Fin : " + projet.getDateFin());
        deadline.setStyle("-fx-font-size: 13px;");
        
        infos.getChildren().addAll(places, taille, deadline);
        
        Button btnAction = new Button("➕ Créer un Groupe");
        btnAction.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        btnAction.setOnAction(e -> afficherDialogCreerGroupePourProjet(projet));
        
        carte.getChildren().addAll(headerProjet, description, infos, btnAction);
        
        return carte;
    }
    
    private VBox creerCarteGroupe(Groupe groupe) {
        VBox carte = new VBox(15);
        carte.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        HBox headerGroupe = new HBox(15);
        headerGroupe.setAlignment(Pos.CENTER_LEFT);
        
        Label titreGroupe = new Label(groupe.getNom());
        titreGroupe.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label code = new Label("Code: " + groupe.getCode());
        code.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15; -fx-font-size: 14px; -fx-font-family: monospace;");
        
        headerGroupe.getChildren().addAll(titreGroupe, spacer, code);
        
        HBox infos = new HBox(30);
        infos.setAlignment(Pos.CENTER_LEFT);
        
        Label membres = new Label("👥 Membres : " + groupe.getNombreMembres() + "/" + groupe.getCapaciteMax());
        membres.setStyle("-fx-font-size: 13px;");
        
        boolean estLeader = groupe.estLeader(etudiantConnecte.getId());
        Label role = new Label(estLeader ? "👑 Leader" : "👤 Membre");
        role.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + (estLeader ? "#f39c12" : "#3498db") + ";");
        
        infos.getChildren().addAll(membres, role);
        
        carte.getChildren().addAll(headerGroupe, infos);
        
        return carte;
    }
    
    // ========== DIALOGS ==========
    
    private void afficherDialogCreerGroupePourProjet(Projet projet) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Créer un Groupe");
        dialog.setHeaderText("Créer un groupe pour : " + projet.getTitre());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nomField = new TextField();
        nomField.setPromptText("Nom du groupe (ex: Team Alpha)");
        
        Spinner<Integer> capaciteSpinner = new Spinner<>(projet.getTailleMinGroupe(), projet.getTailleMaxGroupe(), projet.getTailleMaxGroupe());
        
        grid.add(new Label("Nom du groupe :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Capacité maximale :"), 0, 1);
        grid.add(capaciteSpinner, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String nom = nomField.getText().trim();
            int capacite = capaciteSpinner.getValue();
            
            if (nom.isEmpty()) {
                afficherErreur("Le nom du groupe est obligatoire");
                return;
            }
            
            Groupe groupe = groupeService.creerGroupe(nom, capacite, etudiantConnecte.getId(), projet.getId());
            
            if (groupe != null) {
                projetService.assignerGroupe(projet.getId(), groupe.getId());
                afficherSucces("✅ Groupe créé avec succès !\nCode: " + groupe.getCode());
                afficherGroupes();
            } else {
                afficherErreur("Erreur lors de la création du groupe");
            }
        }
    }
    
    private void afficherDialogRejoindreGroupe() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rejoindre un Groupe");
        dialog.setHeaderText("Rejoindre un groupe existant");
        dialog.setContentText("Code du groupe (6 caractères) :");
        
        Optional<String> result = dialog.showAndWait();
        
        if (result.isPresent()) {
            String code = result.get().trim().toUpperCase();
            
            if (code.length() != 6) {
                afficherErreur("Le code doit contenir exactement 6 caractères");
                return;
            }
            
            boolean rejoint = groupeService.rejoindreParCode(code, etudiantConnecte.getId());
            
            if (rejoint) {
                afficherSucces("✅ Vous avez rejoint le groupe avec succès !");
                afficherGroupes();
            } else {
                afficherErreur("Impossible de rejoindre le groupe\nVérifiez le code ou vos permissions");
            }
        }
    }
    
    private void afficherDialogUploadDocument(Groupe groupe) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Upload Document");
        dialog.setHeaderText("Uploader un document pour : " + groupe.getNom());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nomField = new TextField();
        nomField.setPromptText("Nom du document (ex: Rapport_Final.pdf)");
        
        ComboBox<TypeDocument> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(TypeDocument.values());
        typeCombo.setValue(TypeDocument.RAPPORT);
        
        TextArea descArea = new TextArea();
        descArea.setPromptText("Description (optionnel)");
        descArea.setPrefRowCount(3);
        
        grid.add(new Label("Nom du document :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Type :"), 0, 1);
        grid.add(typeCombo, 1, 1);
        grid.add(new Label("Description :"), 0, 2);
        grid.add(descArea, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String nom = nomField.getText().trim();
            TypeDocument type = typeCombo.getValue();
            String description = descArea.getText().trim();
            
            if (nom.isEmpty()) {
                afficherErreur("Le nom du document est obligatoire");
                return;
            }
            
            // Simuler un upload (chemin fictif)
            String cheminFichier = "/uploads/" + groupe.getId() + "/" + nom;
            Long taille = 1024L * 512; // 512 KB simulé
            
            Document doc = documentService.uploaderDocument(nom, type, cheminFichier, taille, description, groupe.getId(), etudiantConnecte.getId());
            
            if (doc != null) {
                afficherSucces("✅ Document uploadé avec succès !");
                afficherDocuments();
            } else {
                afficherErreur("Erreur lors de l'upload du document");
            }
        }
    }
    
    private void afficherDialogEnregistrerAvancement(Groupe groupe) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Enregistrer l'Avancement");
        dialog.setHeaderText("Groupe : " + groupe.getNom());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        Spinner<Integer> pourcentageSpinner = new Spinner<>(0, 100, 50, 5);
        
        TextArea tachesEffectueesArea = new TextArea();
        tachesEffectueesArea.setPromptText("Tâches effectuées...");
        tachesEffectueesArea.setPrefRowCount(2);
        
        TextArea obstaclesArea = new TextArea();
        obstaclesArea.setPromptText("Obstacles rencontrés (optionnel)...");
        obstaclesArea.setPrefRowCount(2);
        
        grid.add(new Label("Pourcentage :"), 0, 0);
        grid.add(pourcentageSpinner, 1, 0);
        grid.add(new Label("Tâches effectuées :"), 0, 1);
        grid.add(tachesEffectueesArea, 1, 1);
        grid.add(new Label("Obstacles :"), 0, 2);
        grid.add(obstaclesArea, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int pourcentage = pourcentageSpinner.getValue();
            String tachesEffectuees = tachesEffectueesArea.getText().trim();
            String obstacles = obstaclesArea.getText().trim();
            
            if (tachesEffectuees.isEmpty()) {
                afficherErreur("Veuillez décrire les tâches effectuées");
                return;
            }
            
            SuiviAvancement suivi = suiviService.enregistrerSuivi(
                groupe.getId(),
                groupe.getProjetId(),
                pourcentage,
                tachesEffectuees,
                "",
                obstacles,
                "",
                etudiantConnecte.getId()
            );
            
            if (suivi != null) {
                afficherSucces("✅ Avancement enregistré avec succès !");
                afficherAvancement();
            } else {
                afficherErreur("Erreur lors de l'enregistrement");
            }
        }
    }
    
    // ========== HELPERS ==========
    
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

  private VBox creerVueNotifications() {
    VBox vbox = new VBox(15);
    vbox.setPadding(new Insets(20));
    
    HBox header = new HBox(20);
    header.setAlignment(Pos.CENTER_LEFT);
    
    Label titre = new Label("🔔 Notifications");
    titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    Button btnMarquerToutesLues = new Button("✅ Tout marquer comme lu");
    btnMarquerToutesLues.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
    btnMarquerToutesLues.setOnAction(e -> {
        notificationService.marquerToutesCommeLues(etudiantConnecte.getId());
        afficherSucces("✅ Toutes les notifications ont été marquées comme lues");
        afficherNotifications();
    });
    
    header.getChildren().addAll(titre, spacer, btnMarquerToutesLues);
    
    // Liste des notifications
    List<Notification> notifications = notificationService.listerParDestinataire(etudiantConnecte.getId());
    
    VBox listeNotifs = new VBox(10);
    
    if (notifications.isEmpty()) {
        Label aucune = new Label("Aucune notification");
        aucune.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
        listeNotifs.getChildren().add(aucune);
    } else {
        // Séparer non lues et lues
        List<Notification> nonLues = notifications.stream()
            .filter(n -> !n.getLue())
            .collect(java.util.stream.Collectors.toList());
        
        List<Notification> lues = notifications.stream()
            .filter(Notification::getLue)
            .collect(java.util.stream.Collectors.toList());
        
        // Afficher non lues en premier
        if (!nonLues.isEmpty()) {
            Label labelNonLues = new Label("📬 Non lues (" + nonLues.size() + ")");
            labelNonLues.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
            listeNotifs.getChildren().add(labelNonLues);
            
            for (Notification notif : nonLues) {
                listeNotifs.getChildren().add(creerCarteNotification(notif, false));
            }
        }
        
        // Puis les lues
        if (!lues.isEmpty()) {
            Label labelLues = new Label("📭 Lues (" + lues.size() + ")");
            labelLues.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #95a5a6; -fx-padding: 20 0 0 0;");
            listeNotifs.getChildren().add(labelLues);
            
            for (Notification notif : lues) {
                listeNotifs.getChildren().add(creerCarteNotification(notif, true));
            }
        }
    }
    
    vbox.getChildren().addAll(header, new Separator(), listeNotifs);
    return vbox;
}

private HBox creerCarteNotification(Notification notif, boolean estLue) {
    HBox carte = new HBox(15);
    carte.setAlignment(Pos.CENTER_LEFT);
    carte.setStyle("-fx-background-color: " + (estLue ? "#f8f9fa" : "#fff3cd") + 
                   "; -fx-padding: 15; -fx-background-radius: 5; " +
                   (estLue ? "" : "-fx-border-color: #ffc107; -fx-border-width: 2; -fx-border-radius: 5;"));
    
    // Icône
    Label icone = new Label(notif.getIcone());
    icone.setStyle("-fx-font-size: 32px;");
    
    // Contenu
    VBox contenu = new VBox(5);
    HBox.setHgrow(contenu, Priority.ALWAYS);
    
    Label titre = new Label(notif.getTitre());
    titre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
    
    Label message = new Label(notif.getMessage());
    message.setStyle("-fx-font-size: 13px; -fx-text-fill: #666;");
    message.setWrapText(true);
    
    Label temps = new Label(notif.getTempsEcoule());
    temps.setStyle("-fx-font-size: 11px; -fx-text-fill: #999;");
    
    contenu.getChildren().addAll(titre, message, temps);
    
    // Bouton marquer comme lu
    VBox actions = new VBox(5);
    
    if (!estLue) {
        Button btnMarquerLu = new Button("✓");
        btnMarquerLu.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; " +
                             "-fx-min-width: 35; -fx-min-height: 35; -fx-cursor: hand; -fx-background-radius: 50%;");
        btnMarquerLu.setOnAction(e -> {
            notificationService.marquerCommeLue(notif.getId(), etudiantConnecte.getId());
            afficherNotifications();
        });
        actions.getChildren().add(btnMarquerLu);
    }
    
    carte.getChildren().addAll(icone, contenu, actions);
    
    return carte;
}

private VBox creerVueEvaluation() {
    VBox vbox = new VBox(15);
    vbox.setPadding(new Insets(20));
    
    Label titre = new Label("⭐ Mon Évaluation");
    titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
    
    // Obtenir les groupes de l'étudiant
    List<Groupe> groupes = groupeService.listerGroupesEtudiant(etudiantConnecte.getId());
    
    VBox contenu = new VBox(20);
    
    if (groupes.isEmpty()) {
        Label message = new Label("Vous devez d'abord rejoindre un groupe");
        message.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
        contenu.getChildren().add(message);
    } else {
        for (Groupe groupe : groupes) {
            VBox sectionGroupe = creerSectionEvaluationGroupe(groupe);
            contenu.getChildren().add(sectionGroupe);
        }
    }
    
    vbox.getChildren().addAll(titre, new Separator(), contenu);
    return vbox;
}

private VBox creerSectionEvaluationGroupe(Groupe groupe) {
    VBox section = new VBox(15);
    section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
    
    // Header du groupe
    Label nomGroupe = new Label("👥 " + groupe.getNom());
    nomGroupe.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    
    // Chercher l'évaluation
    Evaluation evaluation = evaluationService.trouverParGroupe(groupe.getId());
    
    VBox contenuEval = new VBox(15);
    
    if (evaluation == null) {
        VBox carteEnAttente = new VBox(10);
        carteEnAttente.setAlignment(Pos.CENTER);
        carteEnAttente.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 40; -fx-background-radius: 5;");
        
        Label icone = new Label("⏳");
        icone.setStyle("-fx-font-size: 48px;");
        
        Label message = new Label("Évaluation en attente");
        message.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        
        Label detail = new Label("Votre projet n'a pas encore été évalué par le professeur");
        detail.setStyle("-fx-font-size: 13px; -fx-text-fill: #999;");
        
        carteEnAttente.getChildren().addAll(icone, message, detail);
        contenuEval.getChildren().add(carteEnAttente);
    } else {
        contenuEval.getChildren().add(creerCarteEvaluation(evaluation));
    }
    
    section.getChildren().addAll(nomGroupe, new Separator(), contenuEval);
    
    return section;
}

private VBox creerCarteEvaluation(Evaluation evaluation) {
    VBox carte = new VBox(20);
    carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 25; -fx-background-radius: 5;");
    
    // Note avec couleur selon la valeur
    HBox noteBox = new HBox(20);
    noteBox.setAlignment(Pos.CENTER);
    
    String couleurNote = evaluation.getNote() >= 16 ? "#27ae60" :
                         evaluation.getNote() >= 14 ? "#3498db" :
                         evaluation.getNote() >= 12 ? "#f39c12" :
                         evaluation.getNote() >= 10 ? "#e67e22" : "#e74c3c";
    
    VBox noteCircle = new VBox(5);
    noteCircle.setAlignment(Pos.CENTER);
    noteCircle.setStyle("-fx-background-color: " + couleurNote + 
                       "; -fx-background-radius: 50%; -fx-min-width: 120; -fx-min-height: 120;");
    
    Label noteValeur = new Label(String.format("%.1f", evaluation.getNote()));
    noteValeur.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: white;");
    
    Label noteSur = new Label("/ 20");
    noteSur.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
    
    noteCircle.getChildren().addAll(noteValeur, noteSur);
    
    // Mention
    VBox mentionBox = new VBox(10);
    mentionBox.setAlignment(Pos.CENTER_LEFT);
    
    Label mention = new Label(evaluation.getMention());
    mention.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + couleurNote + ";");
    
    Label statut = new Label(evaluation.getValidee() ? "✓ Validée" : "⏳ En attente de validation");
    statut.setStyle("-fx-font-size: 14px; -fx-text-fill: " + 
                   (evaluation.getValidee() ? "#27ae60" : "#f39c12") + ";");
    
    Label dateEval = new Label("Évaluée le : " + 
        evaluation.getDateEvaluation().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    dateEval.setStyle("-fx-font-size: 13px; -fx-text-fill: #666;");
    
    mentionBox.getChildren().addAll(mention, statut, dateEval);
    
    noteBox.getChildren().addAll(noteCircle, mentionBox);
    
    // Commentaires
    if (evaluation.getCommentaire() != null && !evaluation.getCommentaire().isEmpty()) {
        VBox commentBox = new VBox(10);
        commentBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 5;");
        
        Label labelComment = new Label("💬 Commentaires du professeur :");
        labelComment.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label commentaire = new Label(evaluation.getCommentaire());
        commentaire.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        commentaire.setWrapText(true);
        
        commentBox.getChildren().addAll(labelComment, commentaire);
        
        carte.getChildren().addAll(noteBox, commentBox);
    } else {
        carte.getChildren().add(noteBox);
    }
    
    return carte;
}
}
