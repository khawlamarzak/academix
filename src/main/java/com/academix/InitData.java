package com.academix;

import com.academix.dao.*;
import com.academix.models.*;
import com.academix.enums.*;

import java.time.LocalDate;

/**
 * Script pour initialiser les données de test
 */
public class InitData {
    
    public static void main(String[] args) {
        System.out.println("🔧 Initialisation des données de test...\n");
        
        UserDAO userDAO = new UserDAO();
        ProjetDAO projetDAO = new ProjetDAO();
        
        // ========== CRÉER UTILISATEURS ==========
        System.out.println("👥 Création des utilisateurs...");
        
        // Admin
        Administrateur admin = new Administrateur("Alami", "Hassan", "h.alami@academix.ma");
        admin.setTelephone("0612345678");
        admin.setPassword("admin123");
        userDAO.save(admin);
        
        // Professeur
        Professeur prof = new Professeur("Bennani", "Fatima", "f.bennani@academix.ma",
                                         "Génie Logiciel", "Informatique");
        prof.setTelephone("0623456789");
        prof.setPassword("prof123");
        userDAO.save(prof);
        
        // Étudiants
        Etudiant etu1 = new Etudiant("Idrissi", "Karim", "k.idrissi@etu.ma",
                                     "M2024001", NiveauEtudiant.MASTER2,
                                     "Informatique", "IA");
        etu1.setTelephone("0634567890");
        etu1.setPassword("etu123");
        userDAO.save(etu1);
        
        Etudiant etu2 = new Etudiant("Amrani", "Sara", "s.amrani@etu.ma",
                                     "M2024002", NiveauEtudiant.MASTER2,
                                     "Informatique", "IA");
        etu2.setTelephone("0645678901");
        etu2.setPassword("etu123");
        userDAO.save(etu2);
        
        Etudiant etu3 = new Etudiant("Tazi", "Youssef", "y.tazi@etu.ma",
                                     "M2024003", NiveauEtudiant.MASTER2,
                                     "Informatique", "IA");
        etu3.setTelephone("0656789012");
        etu3.setPassword("etu123");
        userDAO.save(etu3);
        
        Etudiant etu4 = new Etudiant("El Alaoui", "Fatima", "f.elalaoui@etu.ma",
                                     "M2024004", NiveauEtudiant.MASTER2,
                                     "Informatique", "IA");
        etu4.setTelephone("0667890123");
        etu4.setPassword("etu123");
        userDAO.save(etu4);
        
        Etudiant etu5 = new Etudiant("Benjelloun", "Mohamed", "m.benjelloun@etu.ma",
                                     "M2024005", NiveauEtudiant.MASTER2,
                                     "Informatique", "IA");
        etu5.setTelephone("0678901234");
        etu5.setPassword("etu123");
        userDAO.save(etu5);
        
        // ========== CRÉER UN PROJET ==========
        System.out.println("\n📚 Création d'un projet...");
        
        Projet projet = new Projet();
        projet.setTitre("Plateforme E-Learning");
        projet.setSujet("Développement Web");
        // CORRECTION : Retirer la virgule de la description
        projet.setDescription("Créer une plateforme d'apprentissage en ligne moderne avec gestion des cours et des certificats");
        projet.setDateDebut(LocalDate.now());
        projet.setDateFin(LocalDate.now().plusMonths(3));
        projet.setCapaciteGroupes(5);
        projet.setTailleMinGroupe(2);
        projet.setTailleMaxGroupe(4);
        projet.setNiveau(NiveauEtudiant.MASTER2);
        projet.setEncadrantId(prof.getId());
        projetDAO.save(projet);
        
        // Ajouter le projet au professeur
        prof.ajouterProjet(projet.getId());
        userDAO.update(prof);
        
        // ========== RÉCAPITULATIF ==========
        System.out.println("\n" + "=".repeat(60));
        System.out.println("✅ DONNÉES INITIALISÉES AVEC SUCCÈS");
        System.out.println("=".repeat(60));
        System.out.println("\n📊 Comptes créés :");
        System.out.println("   👨‍💼 Admin    : h.alami@academix.ma / admin123");
        System.out.println("   👨‍🏫 Professeur: f.bennani@academix.ma / prof123");
        System.out.println("   🎓 Étudiant  : k.idrissi@etu.ma / etu123");
        System.out.println("   🎓 Étudiant  : s.amrani@etu.ma / etu123");
        System.out.println("   🎓 Étudiant  : y.tazi@etu.ma / etu123");
        System.out.println("   🎓 Étudiant  : f.elalaoui@etu.ma / etu123");
        System.out.println("   🎓 Étudiant  : m.benjelloun@etu.ma / etu123");
        System.out.println("\n📚 Projet créé : Plateforme E-Learning");
        System.out.println("\n🎉 Tu peux maintenant te connecter !\n");
    }
}
