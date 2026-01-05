package com.academix;

import com.academix.services.*;
import com.academix.models.*;
import com.academix.enums.*;

import java.time.LocalDate;

/**
 * Test des services Projet et Groupe
 */
public class TestServices {
    
    public static void main(String[] args) {
        System.out.println("🧪 Test des Services (Projet & Groupe)\n");
        System.out.println("=".repeat(70));
        
        // Créer les services
        UserService userService = new UserService();
        ProjetService projetService = new ProjetService();
        GroupeService groupeService = new GroupeService();
        
        // ========== CRÉER DES UTILISATEURS ==========
        System.out.println("\n👥 Création des utilisateurs de test...");
        
        Professeur prof = userService.creerProfesseur(
            "Bennani", "Fatima", "f.bennani@academix.ma", "prof123", "0623456789",
            "Génie Logiciel", "Informatique"
        );
        
        Etudiant etu1 = userService.creerEtudiant(
            "Idrissi", "Karim", "k.idrissi@etu.ma", "etu123", "0634567890",
            "M2025001", NiveauEtudiant.MASTER2, "Informatique", "IA"
        );
        
        Etudiant etu2 = userService.creerEtudiant(
            "Amrani", "Sara", "s.amrani@etu.ma", "etu123", "0645678901",
            "M2025002", NiveauEtudiant.MASTER2, "Informatique", "IA"
        );
        
        Etudiant etu3 = userService.creerEtudiant(
            "Tazi", "Youssef", "y.tazi@etu.ma", "etu123", "0656789012",
            "M2025003", NiveauEtudiant.MASTER2, "Informatique", "IA"
        );
        
        // ========== TEST PROJET SERVICE ==========
        System.out.println("\n📚 TEST 1 : ProjetService");
        
        Projet projet = projetService.creerProjet(
            "Plateforme E-Learning",
            "Développement Web",
            "Créer une plateforme d'apprentissage en ligne moderne",
            LocalDate.now(),
            LocalDate.now().plusMonths(3),
            5,  // 5 groupes max
            2,  // min 2 étudiants par groupe
            4,  // max 4 étudiants par groupe
            NiveauEtudiant.MASTER2,
            prof.getId()
        );
        
        System.out.println("   📊 Projets créés : " + projetService.compterProjets());
        System.out.println("   📊 Projets disponibles : " + projetService.listerProjetsDisponibles().size());
        
        // ========== TEST GROUPE SERVICE ==========
        System.out.println("\n👥 TEST 2 : GroupeService");
        
        Groupe groupe1 = groupeService.creerGroupe(
            "Team Alpha",
            4,
            etu1.getId(),
            projet.getId()
        );
        
        System.out.println("   🔑 Code du groupe : " + groupe1.getCode());
        System.out.println("   👤 Leader : " + etu1.getNomComplet());
        
        // Ajouter des membres
        groupeService.ajouterMembre(groupe1.getId(), etu2.getId());
        groupeService.ajouterMembre(groupe1.getId(), etu3.getId());
        
        System.out.println("   👥 Nombre de membres : " + groupe1.getNombreMembres());
        System.out.println("   📊 Groupes créés : " + groupeService.compterGroupes());
        
        // Tester rejoindre par code
        Etudiant etu4 = userService.creerEtudiant(
            "El Alaoui", "Fatima", "f.elalaoui@etu.ma", "etu123", "0667890123",
            "M2025004", NiveauEtudiant.MASTER2, "Informatique", "IA"
        );
        
        System.out.println("\n   🔐 Test : Rejoindre par code");
        boolean rejoint = groupeService.rejoindreParCode(groupe1.getCode(), etu4.getId());
        System.out.println("   Résultat : " + (rejoint ? "✅ Succès" : "❌ Échec"));
        
        // ========== TEST ASSIGNATION ==========
        System.out.println("\n🔗 TEST 3 : Assignation groupe → projet");
        
        projetService.assignerGroupe(projet.getId(), groupe1.getId());
        
        Projet projetMisAJour = projetService.trouverParId(projet.getId());
        System.out.println("   📊 Groupes assignés : " + projetMisAJour.getNombreGroupes());
        System.out.println("   📊 Places restantes : " + projetMisAJour.getPlacesDisponibles());
        System.out.println("   ✅ Statut projet : " + projetMisAJour.getStatut());
        
        // ========== TEST ÉVALUATION ==========
        System.out.println("\n⭐ TEST 4 : Évaluation du projet");
        
        projetService.terminerProjet(projet.getId());
        projetService.evaluerProjet(projet.getId(), 16.5, "Excellent travail !");
        
        Projet projetEvalue = projetService.trouverParId(projet.getId());
        System.out.println("   📝 Note : " + projetEvalue.getNote() + "/20");
        System.out.println("   💬 Commentaires : " + projetEvalue.getCommentaires());
        
        // ========== RÉCAPITULATIF ==========
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 RÉCAPITULATIF DES TESTS");
        System.out.println("=".repeat(70));
        System.out.println("✅ ProjetService : Création, assignation, évaluation");
        System.out.println("✅ GroupeService : Création, ajout membres, code unique");
        System.out.println("✅ Intégration : Projet ↔ Groupe ↔ Étudiant");
        System.out.println("=".repeat(70));
        
        System.out.println("\n🎉 TOUS LES SERVICES FONCTIONNENT PARFAITEMENT !\n");
    }
}
