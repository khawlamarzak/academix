package com.academix;

import com.academix.dao.*;
import com.academix.models.*;
import com.academix.enums.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Initialisation complète de toutes les données de test dans PostgreSQL
 */
public class InitAllDataPostgreSQL {
    
    public static void main(String[] args) {
        System.out.println("🔄 Initialisation complète des données dans PostgreSQL...\n");
        
        // Initialiser les DAO
        UserDAO userDAO = new UserDAO();
        ProjetDAO projetDAO = new ProjetDAO();
        GroupeDAO groupeDAO = new GroupeDAO();
        MembreGroupeDAO membreGroupeDAO = new MembreGroupeDAO();
        DocumentDAO documentDAO = new DocumentDAO();
        SuiviAvancementDAO suiviDAO = new SuiviAvancementDAO();
        EvaluationDAO evaluationDAO = new EvaluationDAO();
        NotificationDAO notificationDAO = new NotificationDAO();
        
        // ==================================================
        // 1. CRÉER LES UTILISATEURS
        // ==================================================
        System.out.println("👥 Création des utilisateurs...\n");
        
        // Admin
        Administrateur admin = new Administrateur("Alami", "Hassan", "h.alami@academix.ma");
        admin.setPassword("admin123");
        admin = (Administrateur) userDAO.save(admin);
        
        // Professeurs
        Professeur prof1 = new Professeur("Bennani", "Fatima", "f.bennani@academix.ma", "Génie Logiciel");
        prof1.setPassword("prof123");
        prof1.setDepartement("Informatique");
        prof1 = (Professeur) userDAO.save(prof1);
        
        Professeur prof2 = new Professeur("Tazi", "Mohammed", "m.tazi@academix.ma", "Intelligence Artificielle");
        prof2.setPassword("prof123");
        prof2.setDepartement("Informatique");
        prof2 = (Professeur) userDAO.save(prof2);
        
        // Étudiants
        List<Etudiant> etudiants = new ArrayList<>();
        String[][] etudiantsData = {
            {"Idrissi", "Karim", "k.idrissi@etu.ma", "2024001"},
            {"Amrani", "Sara", "s.amrani@etu.ma", "2024002"},
            {"Tazi", "Youssef", "y.tazi@etu.ma", "2024003"},
            {"El Alaoui", "Fatima", "f.elalaoui@etu.ma", "2024004"},
            {"Benjelloun", "Mohamed", "m.benjelloun@etu.ma", "2024005"},
            {"Alaoui", "Amina", "a.alaoui@etu.ma", "2024006"},
            {"Berrada", "Omar", "o.berrada@etu.ma", "2024007"},
            {"Fassi", "Leila", "l.fassi@etu.ma", "2024008"}
        };
        
        for (String[] etu : etudiantsData) {
            Etudiant etudiant = new Etudiant(etu[0], etu[1], "etu123", etu[2], etu[3], NiveauEtudiant.MASTER2);
            etudiant.setFiliere("Génie Logiciel");
            etudiant = (Etudiant) userDAO.save(etudiant);
            etudiants.add(etudiant);
        }
        
        System.out.println("✅ " + userDAO.findAll().size() + " utilisateurs créés\n");
        
        // ==================================================
        // 2. CRÉER LES PROJETS
        // ==================================================
        System.out.println("📚 Création des projets...\n");
        
        Projet projet1 = new Projet();
        projet1.setTitre("Plateforme E-Learning");
        projet1.setSujet("Développement Web");
        projet1.setDescription("Création d'une plateforme d'apprentissage en ligne avec gestion des cours, quiz et certifications");
        projet1.setNiveau(NiveauEtudiant.MASTER2);
        projet1.setDateDebut(LocalDate.now().minusMonths(1));
        projet1.setDateFin(LocalDate.now().plusMonths(2));
        projet1.setCapaciteGroupes(4);
        projet1.setTailleMinGroupe(3);
        projet1.setTailleMaxGroupe(5);
        projet1.setStatut(StatutProjet.EN_COURS);
        projet1.setEncadrantId(prof1.getId());
        projet1 = projetDAO.save(projet1);
        
        Projet projet2 = new Projet();
        projet2.setTitre("Système de Reconnaissance Faciale");
        projet2.setSujet("Intelligence Artificielle");
        projet2.setDescription("Développement d'un système de reconnaissance faciale utilisant le Deep Learning");
        projet2.setNiveau(NiveauEtudiant.MASTER2);
        projet2.setDateDebut(LocalDate.now().minusMonths(1));
        projet2.setDateFin(LocalDate.now().plusMonths(3));
        projet2.setCapaciteGroupes(3);
        projet2.setTailleMinGroupe(3);
        projet2.setTailleMaxGroupe(4);
        projet2.setStatut(StatutProjet.EN_COURS);
        projet2.setEncadrantId(prof2.getId());
        projet2 = projetDAO.save(projet2);
        
        Projet projet3 = new Projet();
        projet3.setTitre("Application Mobile de Gestion de Tâches");
        projet3.setSujet("Développement Mobile");
        projet3.setDescription("Application React Native pour la gestion collaborative de projets et tâches");
        projet3.setNiveau(NiveauEtudiant.MASTER2);
        projet3.setDateDebut(LocalDate.now());
        projet3.setDateFin(LocalDate.now().plusMonths(4));
        projet3.setCapaciteGroupes(3);
        projet3.setTailleMinGroupe(2);
        projet3.setTailleMaxGroupe(4);
        projet3.setStatut(StatutProjet.EN_ATTENTE);
        projet3.setEncadrantId(prof1.getId());
        projet3 = projetDAO.save(projet3);
        
        System.out.println("✅ " + projetDAO.findAll().size() + " projets créés\n");
        
        // ==================================================
        // 3. CRÉER LES GROUPES
        // ==================================================
        System.out.println("👥 Création des groupes...\n");
        
        Groupe groupe1 = new Groupe("Alpha Team", 4, etudiants.get(0).getId(), projet1.getId());
        groupe1 = groupeDAO.save(groupe1);
        membreGroupeDAO.ajouterMembre(groupe1.getId(), etudiants.get(0).getId());
        membreGroupeDAO.ajouterMembre(groupe1.getId(), etudiants.get(1).getId());
        membreGroupeDAO.ajouterMembre(groupe1.getId(), etudiants.get(2).getId());
        
        Groupe groupe2 = new Groupe("Beta Squad", 4, etudiants.get(3).getId(), projet1.getId());
        groupe2 = groupeDAO.save(groupe2);
        membreGroupeDAO.ajouterMembre(groupe2.getId(), etudiants.get(3).getId());
        membreGroupeDAO.ajouterMembre(groupe2.getId(), etudiants.get(4).getId());
        
        Groupe groupe3 = new Groupe("AI Pioneers", 4, etudiants.get(5).getId(), projet2.getId());
        groupe3 = groupeDAO.save(groupe3);
        membreGroupeDAO.ajouterMembre(groupe3.getId(), etudiants.get(5).getId());
        membreGroupeDAO.ajouterMembre(groupe3.getId(), etudiants.get(6).getId());
        membreGroupeDAO.ajouterMembre(groupe3.getId(), etudiants.get(7).getId());
        
        System.out.println("✅ " + groupeDAO.findAll().size() + " groupes créés\n");
        
        // ==================================================
        // 4. CRÉER LES DOCUMENTS
        // ==================================================
        System.out.println("📄 Création des documents...\n");
        
        Document doc1 = new Document("Cahier_des_charges.pdf", TypeDocument.RAPPORT, 
                                    "/uploads/groupe1/cdc.pdf", 524288L, groupe1.getId(), etudiants.get(0).getId());
        doc1.setDescription("Cahier des charges du projet E-Learning");
        doc1 = documentDAO.save(doc1);
        
        Document doc2 = new Document("Presentation_Intermediaire.pptx", TypeDocument.PRESENTATION,
                                    "/uploads/groupe1/pres.pptx", 1048576L, groupe1.getId(), etudiants.get(1).getId());
        doc2.setDescription("Présentation de l'avancement du projet");
        doc2 = documentDAO.save(doc2);
        
        Document doc3 = new Document("Code_Source_v1.zip", TypeDocument.CODE_SOURCE,
                                    "/uploads/groupe3/code.zip", 2097152L, groupe3.getId(), etudiants.get(5).getId());
        doc3.setDescription("Code source du système de reconnaissance faciale");
        doc3 = documentDAO.save(doc3);
        
        System.out.println("✅ " + documentDAO.findAll().size() + " documents créés\n");
        
        // ==================================================
        // 5. CRÉER LES SUIVIS D'AVANCEMENT
        // ==================================================
        System.out.println("📊 Création des suivis d'avancement...\n");
        
        SuiviAvancement suivi1 = new SuiviAvancement();
        suivi1.setGroupeId(groupe1.getId());
        suivi1.setEtudiantId(etudiants.get(0).getId());
        suivi1.setPourcentage(65);
        suivi1.setTachesEffectuees("Interface utilisateur terminée, Backend en cours");
        suivi1.setObstacles("Problèmes d'authentification OAuth");
        suivi1.setFeedbackProfesseur("Bon travail, continuez ainsi. Pensez à tester l'authentification.");
        suivi1 = suiviDAO.save(suivi1);
        
        SuiviAvancement suivi2 = new SuiviAvancement();
        suivi2.setGroupeId(groupe2.getId());
        suivi2.setEtudiantId(etudiants.get(3).getId());
        suivi2.setPourcentage(40);
        suivi2.setTachesEffectuees("Maquettes terminées, début du développement");
        suivi2.setObstacles("Manque d'expérience en React");
        suivi2 = suiviDAO.save(suivi2);
        
        SuiviAvancement suivi3 = new SuiviAvancement();
        suivi3.setGroupeId(groupe3.getId());
        suivi3.setEtudiantId(etudiants.get(5).getId());
        suivi3.setPourcentage(75);
        suivi3.setTachesEffectuees("Modèle de CNN entraîné, précision 92%");
        suivi3.setObstacles("Dataset trop petit pour certaines conditions d'éclairage");
        suivi3.setFeedbackProfesseur("Excellent travail ! Augmentez le dataset avec data augmentation.");
        suivi3 = suiviDAO.save(suivi3);
        
        System.out.println("✅ " + suiviDAO.findAll().size() + " suivis créés\n");
        
        // ==================================================
        // 6. CRÉER LES ÉVALUATIONS
        // ==================================================
        System.out.println("⭐ Création des évaluations...\n");
        
        Evaluation eval1 = new Evaluation();
        eval1.setProjetId(projet1.getId());
        eval1.setGroupeId(groupe1.getId());
        eval1.setProfesseurId(prof1.getId());
        eval1.setNote(16.5);
        eval1.setCommentaire("Excellent travail d'équipe. Interface très professionnelle.");
        eval1.setCriteres("Qualité du code, UI/UX, Documentation");
        eval1.setValidee(true);
        eval1 = evaluationDAO.save(eval1);
        
        Evaluation eval2 = new Evaluation();
        eval2.setProjetId(projet2.getId());
        eval2.setGroupeId(groupe3.getId());
        eval2.setProfesseurId(prof2.getId());
        eval2.setNote(17.0);
        eval2.setCommentaire("Très bon projet, résultats impressionnants. Continuez !");
        eval2.setCriteres("Innovation, Performance du modèle, Rapport");
        eval2.setValidee(true);
        eval2 = evaluationDAO.save(eval2);
        
        System.out.println("✅ " + evaluationDAO.findAll().size() + " évaluations créées\n");
        
        // ==================================================
        // 7. CRÉER LES NOTIFICATIONS
        // ==================================================
        System.out.println("🔔 Création des notifications...\n");
        
        if (suivi1 != null) {
            Notification notif1 = new Notification();
            notif1.setDestinataireId(etudiants.get(0).getId());
            notif1.setType(TypeNotification.FEEDBACK_RECU);
            notif1.setTitre("Nouveau feedback du professeur");
            notif1.setMessage("Pr. Bennani a ajouté un feedback sur votre suivi d'avancement");
            notif1.setLienAction("/suivis/" + suivi1.getId());
            notif1 = notificationDAO.save(notif1);
        }
        
        Notification notif2 = new Notification();
        notif2.setDestinataireId(etudiants.get(1).getId());
        notif2.setType(TypeNotification.DEADLINE_APPROCHE);
        notif2.setTitre("Deadline approche !");
        notif2.setMessage("Il reste 7 jours avant la deadline du projet E-Learning");
        notif2.setLienAction("/projets/" + projet1.getId());
        notif2 = notificationDAO.save(notif2);
        
        if (eval2 != null) {
            Notification notif3 = new Notification();
            notif3.setDestinataireId(etudiants.get(5).getId());
            notif3.setType(TypeNotification.NOTE_PUBLIEE);
            notif3.setTitre("Note disponible");
            notif3.setMessage("Votre note pour le projet IA a été publiée : 17/20");
            notif3.setLienAction("/evaluations/" + eval2.getId());
            notif3 = notificationDAO.save(notif3);
        }
        
        System.out.println("✅ " + notificationDAO.findAll().size() + " notifications créées\n");
        
        // ==================================================
        // RÉSUMÉ FINAL
        // ==================================================
        System.out.println("\n🎉 Base de données complètement initialisée !\n");
        System.out.println("📊 RÉSUMÉ :");
        System.out.println("   👥 Utilisateurs : " + userDAO.findAll().size());
        System.out.println("   📚 Projets : " + projetDAO.findAll().size());
        System.out.println("   👥 Groupes : " + groupeDAO.findAll().size());
        System.out.println("   📄 Documents : " + documentDAO.findAll().size());
        System.out.println("   📊 Suivis : " + suiviDAO.findAll().size());
        System.out.println("   ⭐ Évaluations : " + evaluationDAO.findAll().size());
        System.out.println("   🔔 Notifications : " + notificationDAO.findAll().size());
        
        System.out.println("\n📋 Comptes de test disponibles :");
        System.out.println("   Admin : h.alami@academix.ma / admin123");
        System.out.println("   Prof  : f.bennani@academix.ma / prof123");
        System.out.println("   Étu   : k.idrissi@etu.ma / etu123");
    }
}
