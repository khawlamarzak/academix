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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour le dashboard professeur
 */
public class DashboardProfesseurController {
    
    @FXML private Label nomProfesseurLabel;
    @FXML private Label departementLabel;
    @FXML private VBox contentArea;
    
    private Professeur professeurConnecte;
    
    // Services
    private UserService userService = new UserService();
    private ProjetService projetService = new ProjetService();
    private GroupeService groupeService = new GroupeService();
    private DocumentService documentService = new DocumentService();
    private SuiviAvancementService suiviService = new SuiviAvancementService();
    private EvaluationService evaluationService = new EvaluationService();
    private NotificationService notificationService = new NotificationService();
    
    public void initialiser(Professeur professeur) {
        this.professeurConnecte = professeur;
        
        nomProfesseurLabel.setText(professeur.getNomComplet());
        departementLabel.setText(professeur.getDepartement() + " • " + professeur.getSpecialisation());
        
        System.out.println("✅ Dashboard Professeur initialisé pour : " + professeur.getNomComplet());
        
        // Afficher l'accueil par défaut
        afficherAccueil();
    }
    
    @FXML
    private void initialize() {
        System.out.println("👨‍🏫 Dashboard Professeur chargé");
    }
    
    // ========== NAVIGATION ==========
    
    @FXML
    private void afficherAccueil() {
        System.out.println("🏠 Affichage Accueil");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueAccueil());
    }
    
    @FXML
    private void afficherCreerProjet() {
        System.out.println("➕ Affichage Créer Projet");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueCreerProjet());
    }
    
    @FXML
    private void afficherMesProjets() {
        System.out.println("📚 Affichage Mes Projets");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueMesProjets());
    }
    
    @FXML
    private void afficherGroupes() {
        System.out.println("👥 Affichage Groupes");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueGroupes());
    }
    
    @FXML
    private void afficherSuivis() {
        System.out.println("📊 Affichage Suivis");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueSuivis());
    }
    
    @FXML
    private void afficherEvaluations() {
        System.out.println("⭐ Affichage Évaluations");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueEvaluations());
    }
    
    @FXML
    private void afficherDocuments() {
        System.out.println("📄 Affichage Documents");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(creerVueDocuments());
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
        
        Label titre = new Label("🏠 Tableau de Bord");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");
        
        // Statistiques rapides
        HBox stats = new HBox(20);
        stats.setAlignment(Pos.CENTER);
        
        // Mes projets
        // Mes projets
        int nbProjets = projetService.listerParEncadrant(professeurConnecte.getId()).size();
        VBox statsProjets = creerCarte("📚", "Mes Projets", String.valueOf(nbProjets), "#3498db");
        // Groupes total
        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());
        int nbGroupes = 0;
        for (Projet p : projets) {
            nbGroupes += p.getGroupeIds().size();
        }
        VBox statsGroupes = creerCarte("👥", "Groupes", String.valueOf(nbGroupes), "#2ecc71");
        
        // Évaluations en attente
        int nbEvalAttente = 0;
        for (Projet p : projets) {
            for (Long groupeId : p.getGroupeIds()) {
                Evaluation eval = evaluationService.trouverParGroupe(groupeId);
                if (eval == null) nbEvalAttente++;
            }
        }
        VBox statsEval = creerCarte("⭐", "À Évaluer", String.valueOf(nbEvalAttente), "#f39c12");
        
        stats.getChildren().addAll(statsProjets, statsGroupes, statsEval);
        
        vbox.getChildren().addAll(titre, stats);
        
        return vbox;
    }
    
    private VBox creerVueCreerProjet() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("➕ Créer un Nouveau Projet");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");
        
        // Formulaire
        VBox formulaire = new VBox(15);
        formulaire.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 10; " +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); -fx-max-width: 600;");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        
        // Titre du projet
        TextField titreField = new TextField();
        titreField.setPromptText("Ex: Plateforme E-Learning");
        titreField.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
        
        // Sujet
        TextField sujetField = new TextField();
        sujetField.setPromptText("Ex: Développement Web");
        sujetField.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
        
        // Description
        TextArea descArea = new TextArea();
        descArea.setPromptText("Description détaillée du projet...");
        descArea.setPrefRowCount(4);
        descArea.setStyle("-fx-font-size: 14px;");
        
        // Niveau
        ComboBox<NiveauEtudiant> niveauCombo = new ComboBox<>();
        niveauCombo.getItems().addAll(NiveauEtudiant.values());
        niveauCombo.setValue(NiveauEtudiant.MASTER2);
        niveauCombo.setStyle("-fx-font-size: 14px;");
        
        // Date fin
        DatePicker dateFin = new DatePicker(LocalDate.now().plusMonths(3));
        dateFin.setStyle("-fx-font-size: 14px;");
        
        // Capacité groupes
        Spinner<Integer> capaciteSpinner = new Spinner<>(1, 20, 5);
        
        // Taille min/max
        Spinner<Integer> tailleMinSpinner = new Spinner<>(1, 10, 2);
        Spinner<Integer> tailleMaxSpinner = new Spinner<>(1, 10, 4);
        
        grid.add(new Label("Titre :"), 0, 0);
        grid.add(titreField, 1, 0);
        
        grid.add(new Label("Sujet :"), 0, 1);
        grid.add(sujetField, 1, 1);
        
        grid.add(new Label("Description :"), 0, 2);
        grid.add(descArea, 1, 2);
        
        grid.add(new Label("Niveau :"), 0, 3);
        grid.add(niveauCombo, 1, 3);
        
        grid.add(new Label("Date de fin :"), 0, 4);
        grid.add(dateFin, 1, 4);
        
        grid.add(new Label("Capacité groupes :"), 0, 5);
        grid.add(capaciteSpinner, 1, 5);
        
        HBox tailleBox = new HBox(10);
        tailleBox.getChildren().addAll(
            new Label("Min:"), tailleMinSpinner,
            new Label("Max:"), tailleMaxSpinner
        );
        grid.add(new Label("Taille groupe :"), 0, 6);
        grid.add(tailleBox, 1, 6);
        
        // Boutons
        HBox boutons = new HBox(15);
        boutons.setAlignment(Pos.CENTER_RIGHT);
        
        Button btnAnnuler = new Button("Annuler");
        btnAnnuler.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 30; -fx-cursor: hand;");
        btnAnnuler.setOnAction(e -> afficherMesProjets());
        
        Button btnCreer = new Button("✓ Créer le Projet");
        btnCreer.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 30; -fx-cursor: hand;");
        btnCreer.setOnAction(e -> {
            String titreProjet = titreField.getText().trim();
            String sujet = sujetField.getText().trim();
            String description = descArea.getText().trim();
            
            if (titreProjet.isEmpty() || sujet.isEmpty() || description.isEmpty()) {
                afficherErreur("Tous les champs obligatoires doivent être remplis");
                return;
            }
            
            Projet projet = projetService.creerProjet(
                titreProjet,
                sujet,
                description,
                LocalDate.now(),
                dateFin.getValue(),
                capaciteSpinner.getValue(),
                tailleMinSpinner.getValue(),
                tailleMaxSpinner.getValue(),
                niveauCombo.getValue(),
                professeurConnecte.getId()
            );
            
            if (projet != null) {
                afficherSucces("✅ Projet créé avec succès !");
                afficherMesProjets();
            } else {
                afficherErreur("Erreur lors de la création du projet");
            }
        });
        
        boutons.getChildren().addAll(btnAnnuler, btnCreer);
        
        formulaire.getChildren().addAll(grid, boutons);
        
        vbox.getChildren().addAll(titre, new Separator(), formulaire);
        
        return vbox;
    }
    
    private VBox creerVueMesProjets() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label("📚 Mes Projets");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnNouveau = new Button("➕ Nouveau Projet");
        btnNouveau.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
        btnNouveau.setOnAction(e -> afficherCreerProjet());
        
        header.getChildren().addAll(titre, spacer, btnNouveau);
        
        // Liste des projets
        VBox listeProjets = new VBox(15);
        
        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());
        
        if (projets.isEmpty()) {
            Label aucun = new Label("Aucun projet créé");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeProjets.getChildren().add(aucun);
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
        
        Label titre = new Label("👥 Groupes Assignés");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");
        
        VBox listeGroupes = new VBox(20);
        
        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());
        
        if (projets.isEmpty()) {
            Label aucun = new Label("Aucun projet créé");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeGroupes.getChildren().add(aucun);
        } else {
            for (Projet projet : projets) {
                VBox sectionProjet = creerSectionGroupesProjet(projet);
                listeGroupes.getChildren().add(sectionProjet);
            }
        }
        
        vbox.getChildren().addAll(titre, new Separator(), listeGroupes);
        
        return vbox;
    }
    
    private VBox creerSectionGroupesProjet(Projet projet) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        Label nomProjet = new Label("📚 " + projet.getTitre());
        nomProjet.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        VBox listeGroupes = new VBox(10);
        
        if (projet.getGroupeIds().isEmpty()) {
            Label aucun = new Label("Aucun groupe assigné");
            aucun.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 10;");
            listeGroupes.getChildren().add(aucun);
        } else {
            for (Long groupeId : projet.getGroupeIds()) {
                Groupe groupe = groupeService.trouverParId(groupeId);
                if (groupe != null) {
                    listeGroupes.getChildren().add(creerCarteGroupe(groupe));
                }
            }
        }
        
        section.getChildren().addAll(nomProjet, new Separator(), listeGroupes);
        
        return section;
    }
    
    private VBox creerVueSuivis() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        
        Label titre = new Label("📊 Suivis d'Avancement");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");
        
        VBox listeSuivis = new VBox(20);
        
        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());
        
        for (Projet projet : projets) {
            for (Long groupeId : projet.getGroupeIds()) {
                List<SuiviAvancement> suivis = suiviService.listerParGroupe(groupeId);
                if (!suivis.isEmpty()) {
                    VBox sectionGroupe = creerSectionSuivis(groupeId, suivis);
                    listeSuivis.getChildren().add(sectionGroupe);
                }
            }
        }
        
        if (listeSuivis.getChildren().isEmpty()) {
            Label aucun = new Label("Aucun suivi enregistré");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeSuivis.getChildren().add(aucun);
        }
        
        vbox.getChildren().addAll(titre, new Separator(), listeSuivis);
        
        return vbox;
    }
    
    private VBox creerSectionSuivis(Long groupeId, List<SuiviAvancement> suivis) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        Groupe groupe = groupeService.trouverParId(groupeId);
        
        Label nomGroupe = new Label("👥 " + (groupe != null ? groupe.getNom() : "Groupe #" + groupeId));
        nomGroupe.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        VBox listeSuivis = new VBox(10);
        
        for (SuiviAvancement suivi : suivis) {
            listeSuivis.getChildren().add(creerCarteSuivi(suivi));
        }
        
        section.getChildren().addAll(nomGroupe, new Separator(), listeSuivis);
        
        return section;
    }
    

    private VBox creerVueEvaluations() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titre = new Label("⭐ Évaluations");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");

        VBox listeEvaluations = new VBox(20);

        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());

        for (Projet projet : projets) {
            VBox sectionProjet = creerSectionEvaluationsProjet(projet);
            listeEvaluations.getChildren().add(sectionProjet);
        }

        if (listeEvaluations.getChildren().isEmpty()) {
            Label aucun = new Label("Aucun projet à évaluer");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeEvaluations.getChildren().add(aucun);
        }

        vbox.getChildren().addAll(titre, new Separator(), listeEvaluations);

        return vbox;
    }

    private VBox creerSectionEvaluationsProjet(Projet projet) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        Label nomProjet = new Label("📚 " + projet.getTitre());
        nomProjet.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox listeGroupes = new VBox(10);

        if (projet.getGroupeIds().isEmpty()) {
            Label aucun = new Label("Aucun groupe assigné");
            aucun.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 10;");
            listeGroupes.getChildren().add(aucun);
        } else {
            for (Long groupeId : projet.getGroupeIds()) {
                Groupe groupe = groupeService.trouverParId(groupeId);
                if (groupe != null) {
                    listeGroupes.getChildren().add(creerCarteEvaluation(groupe, projet));
                }
            }
        }

        section.getChildren().addAll(nomProjet, new Separator(), listeGroupes);

        return section;
    }

    private HBox creerCarteEvaluation(Groupe groupe, Projet projet) {
        HBox carte = new HBox(15);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");

        VBox infos = new VBox(5);
        HBox.setHgrow(infos, Priority.ALWAYS);

        Label nom = new Label(groupe.getNom() + " (" + groupe.getCode() + ")");
        nom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label membres = new Label("👥 " + groupe.getNombreMembres() + " membres");
        membres.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        infos.getChildren().addAll(nom, membres);

        // Vérifier si déjà évalué
        Evaluation evaluation = evaluationService.trouverParGroupe(groupe.getId());

        VBox actions = new VBox(5);

        if (evaluation == null) {
            // Pas encore évalué
            Button btnEvaluer = new Button("⭐ Évaluer");
            btnEvaluer.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 20; -fx-cursor: hand;");
            btnEvaluer.setOnAction(e -> afficherDialogEvaluer(groupe, projet));
            actions.getChildren().add(btnEvaluer);
        } else {
            // Déjà évalué
            VBox evalBox = new VBox(3);
            evalBox.setAlignment(Pos.CENTER_RIGHT);

            Label note = new Label(String.format("%.1f/20", evaluation.getNote()));
            note.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

            Label mention = new Label(evaluation.getMention());
            mention.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

            Label statut = new Label(evaluation.getValidee() ? "✓ Validée" : "⏳ En attente");
            statut.setStyle("-fx-font-size: 10px; -fx-text-fill: " + (evaluation.getValidee() ? "#27ae60" : "#f39c12"));

            Button btnModifier = new Button("✏️");
            btnModifier.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 10; -fx-cursor: hand;");
            btnModifier.setOnAction(e -> afficherDialogModifierEvaluation(evaluation, groupe, projet));

            evalBox.getChildren().addAll(note, mention, statut, btnModifier);
            actions.getChildren().add(evalBox);
        }

        carte.getChildren().addAll(infos, actions);

        return carte;
    }

    private VBox creerVueDocuments() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label titre = new Label("📄 Documents des Groupes");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3498db;");

        VBox listeDocuments = new VBox(20);

        List<Projet> projets = projetService.listerParEncadrant(professeurConnecte.getId());

        for (Projet projet : projets) {
            VBox sectionProjet = creerSectionDocumentsProjet(projet);
            listeDocuments.getChildren().add(sectionProjet);
        }

        if (listeDocuments.getChildren().isEmpty()) {
            Label aucun = new Label("Aucun document disponible");
            aucun.setStyle("-fx-font-size: 16px; -fx-text-fill: #999; -fx-padding: 50;");
            listeDocuments.getChildren().add(aucun);
        }

        vbox.getChildren().addAll(titre, new Separator(), listeDocuments);

        return vbox;
    }

    private VBox creerSectionDocumentsProjet(Projet projet) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        Label nomProjet = new Label("📚 " + projet.getTitre());
        nomProjet.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox contenu = new VBox(15);

        if (projet.getGroupeIds().isEmpty()) {
            Label aucun = new Label("Aucun groupe assigné");
            aucun.setStyle("-fx-font-size: 14px; -fx-text-fill: #999; -fx-padding: 10;");
            contenu.getChildren().add(aucun);
        } else {
            for (Long groupeId : projet.getGroupeIds()) {
                Groupe groupe = groupeService.trouverParId(groupeId);
                if (groupe != null) {
                    VBox sectionGroupe = creerSectionDocumentsGroupe(groupe);
                    contenu.getChildren().add(sectionGroupe);
                }
            }
        }

        section.getChildren().addAll(nomProjet, new Separator(), contenu);

        return section;
    }

    private VBox creerSectionDocumentsGroupe(Groupe groupe) {
        VBox section = new VBox(10);
        section.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");

        Label nomGroupe = new Label("👥 " + groupe.getNom() + " (" + groupe.getCode() + ")");
        nomGroupe.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        List<Document> documents = documentService.listerParGroupe(groupe.getId());

        if (documents.isEmpty()) {
            Label aucun = new Label("Aucun document uploadé");
            aucun.setStyle("-fx-font-size: 12px; -fx-text-fill: #999; -fx-padding: 10;");
            section.getChildren().addAll(nomGroupe, aucun);
        } else {
            VBox listeDoc = new VBox(8);
            for (Document doc : documents) {
                listeDoc.getChildren().add(creerCarteDocument(doc));
            }
            section.getChildren().addAll(nomGroupe, listeDoc);
        }

        return section;
    }

    private HBox creerCarteDocument(Document doc) {
        HBox carte = new HBox(10);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-background-radius: 3;");

        // Icône selon le type
        String icone = switch (doc.getType()) {
            case RAPPORT -> "📄";
            case PRESENTATION -> "📊";
            case CODE_SOURCE -> "💻";
            case DOCUMENTATION -> "📖";
            default -> "📄";
        };

        Label labelIcone = new Label(icone);
        labelIcone.setStyle("-fx-font-size: 24px;");

        VBox infos = new VBox(3);
        HBox.setHgrow(infos, Priority.ALWAYS);

        Label nom = new Label(doc.getNom() + " (v" + doc.getVersion() + ")");
        nom.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Label details = new Label(doc.getType().name() + " • " + doc.getTailleFormatee() + " • " +
                doc.getDateUpload().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        details.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");

        infos.getChildren().addAll(nom, details);

        if (doc.getDescription() != null && !doc.getDescription().isEmpty()) {
            Label description = new Label(doc.getDescription());
            description.setStyle("-fx-font-size: 11px; -fx-text-fill: #888; -fx-font-style: italic;");
            description.setWrapText(true);
            infos.getChildren().add(description);
        }

        carte.getChildren().addAll(labelIcone, infos);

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
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titre = new Label(projet.getTitre());
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label statut = new Label(projet.getStatut().name());
        statut.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15; -fx-font-size: 12px;");
        
        header.getChildren().addAll(titre, spacer, statut);
        
        Label description = new Label(projet.getDescription());
        description.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
        description.setWrapText(true);
        
        HBox infos = new HBox(30);
        infos.setAlignment(Pos.CENTER_LEFT);
        
        Label niveau = new Label("🎓 " + projet.getNiveau().getLibelle());
        Label groupes = new Label("👥 " + projet.getGroupeIds().size() + " groupes");
        Label deadline = new Label("⏰ Fin : " + projet.getDateFin());
        
        infos.getChildren().addAll(niveau, groupes, deadline);
        
        carte.getChildren().addAll(header, description, infos);
        
        return carte;
    }
    
    private HBox creerCarteGroupe(Groupe groupe) {
        HBox carte = new HBox(15);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");
        
        VBox infos = new VBox(5);
        HBox.setHgrow(infos, Priority.ALWAYS);
        
        Label nom = new Label(groupe.getNom() + " (" + groupe.getCode() + ")");
        nom.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label membres = new Label("👥 " + groupe.getNombreMembres() + " membres");
        membres.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        infos.getChildren().addAll(nom, membres);
        
        carte.getChildren().add(infos);
        
        return carte;
    }
    
    private VBox creerCarteSuivi(SuiviAvancement suivi) {
        VBox carte = new VBox(10);
        carte.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-background-radius: 5;");
        
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label pourcentage = new Label(suivi.getPourcentage() + "%");
        pourcentage.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        
        Label date = new Label(suivi.getDateSuivi().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        date.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnFeedback = new Button("💬 Feedback");
        btnFeedback.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 15; -fx-cursor: hand;");
        btnFeedback.setOnAction(e -> afficherDialogFeedback(suivi));
        
        header.getChildren().addAll(pourcentage, date, spacer, btnFeedback);
        
        if (suivi.getTachesEffectuees() != null && !suivi.getTachesEffectuees().isEmpty()) {
            Label taches = new Label("✅ " + suivi.getTachesEffectuees());
            taches.setStyle("-fx-font-size: 13px;");
            taches.setWrapText(true);
            carte.getChildren().addAll(header, taches);
        } else {
            carte.getChildren().add(header);
        }
        
        if (suivi.aFeedback()) {
            Label feedback = new Label("💬 " + suivi.getFeedbackProfesseur());
            feedback.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60; -fx-font-style: italic;");
            feedback.setWrapText(true);
            carte.getChildren().add(feedback);
        }
        
        return carte;
    }
    
    // ========== DIALOGS ==========
    
    private void afficherDialogFeedback(SuiviAvancement suivi) {
        TextInputDialog dialog = new TextInputDialog(suivi.getFeedbackProfesseur() != null ? suivi.getFeedbackProfesseur() : "");
        dialog.setTitle("Ajouter un Feedback");
        dialog.setHeaderText("Feedback pour le suivi d'avancement");
        dialog.setContentText("Votre commentaire :");
        
        Optional<String> result = dialog.showAndWait();
        
        if (result.isPresent()) {
            String feedback = result.get().trim();
            
            if (!feedback.isEmpty()) {
                boolean success = suiviService.ajouterFeedback(suivi.getId(), feedback, professeurConnecte.getId());
                
                if (success) {
                    afficherSucces("✅ Feedback ajouté avec succès !");
                    afficherSuivis();
                } else {
                    afficherErreur("Erreur lors de l'ajout du feedback");
                }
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


    private void afficherDialogEvaluer(Groupe groupe, Projet projet) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Évaluer le Projet");
        dialog.setHeaderText("Groupe : " + groupe.getNom() + "\nProjet : " + projet.getTitre());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Note
        Spinner<Double> noteSpinner = new Spinner<>(0.0, 20.0, 10.0, 0.5);
        noteSpinner.setEditable(true);

        // Commentaire
        TextArea commentaireArea = new TextArea();
        commentaireArea.setPromptText("Commentaire sur le projet...");
        commentaireArea.setPrefRowCount(4);

        // Critères
        TextArea criteresArea = new TextArea();
        criteresArea.setPromptText("Critères d'évaluation (optionnel)...");
        criteresArea.setPrefRowCount(2);

        grid.add(new Label("Note /20 :"), 0, 0);
        grid.add(noteSpinner, 1, 0);
        grid.add(new Label("Commentaire :"), 0, 1);
        grid.add(commentaireArea, 1, 1);
        grid.add(new Label("Critères :"), 0, 2);
        grid.add(criteresArea, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            Double note = noteSpinner.getValue();
            String commentaire = commentaireArea.getText().trim();
            String criteres = criteresArea.getText().trim();

            if (commentaire.isEmpty()) {
                afficherErreur("Le commentaire est obligatoire");
                return;
            }

            Evaluation evaluation = evaluationService.creerEvaluation(
                    groupe.getId(),
                    projet.getId(),
                    professeurConnecte.getId(),
                    note,
                    commentaire,
                    criteres,
                    ""
            );

            if (evaluation != null) {
                // Valider automatiquement
                evaluationService.valider(evaluation.getId(), professeurConnecte.getId());

                afficherSucces("✅ Évaluation créée avec succès !\nNote : " + note + "/20\nMention : " + evaluation.getMention());
                afficherEvaluations();
            } else {
                afficherErreur("Erreur lors de la création de l'évaluation");
            }
        }
    }

    private void afficherDialogModifierEvaluation(Evaluation evaluation, Groupe groupe, Projet projet) {
        if (evaluation.getValidee()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Évaluation Validée");
            alert.setHeaderText("Cette évaluation a déjà été validée");
            alert.setContentText("Vous ne pouvez plus modifier une évaluation validée.");
            alert.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier l'Évaluation");
        dialog.setHeaderText("Groupe : " + groupe.getNom() + "\nProjet : " + projet.getTitre());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        Spinner<Double> noteSpinner = new Spinner<>(0.0, 20.0, evaluation.getNote(), 0.5);
        noteSpinner.setEditable(true);

        TextArea commentaireArea = new TextArea(evaluation.getCommentaire());
        commentaireArea.setPrefRowCount(4);

        grid.add(new Label("Note /20 :"), 0, 0);
        grid.add(noteSpinner, 1, 0);
        grid.add(new Label("Commentaire :"), 0, 1);
        grid.add(commentaireArea, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            evaluation.setNote(noteSpinner.getValue());
            evaluation.setCommentaire(commentaireArea.getText().trim());

            boolean success = evaluationService.modifier(
                    evaluation.getId(),
                    noteSpinner.getValue(),
                    commentaireArea.getText().trim(),
                    professeurConnecte.getId()
            );

            if (success) {
                afficherSucces("✅ Évaluation modifiée avec succès !");
                afficherEvaluations();
            } else {
                afficherErreur("Erreur lors de la modification");
            }
        }
    }
}
