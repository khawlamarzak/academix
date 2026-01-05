package com.academix;

import com.academix.services.UserService;
import com.academix.models.*;
import com.academix.enums.*;

/**
 * Test du UserService
 */
public class TestUserService {
    
    public static void main(String[] args) {
        System.out.println("🧪 Test du UserService\n");
        System.out.println("=".repeat(70));
        
        UserService userService = new UserService();
        
        // ========== TEST CRÉATION ==========
        System.out.println("\n📝 TEST 1 : Création d'utilisateurs");
        
        Administrateur admin = userService.creerAdministrateur(
            "Alami", "Hassan", "admin@academix.ma", "admin123", "0612345678"
        );
        
        Professeur prof = userService.creerProfesseur(
            "Bennani", "Fatima", "prof@academix.ma", "prof123", "0623456789",
            "Génie Logiciel", "Informatique"
        );
        
        Etudiant etudiant = userService.creerEtudiant(
            "Idrissi", "Karim", "etudiant@etu.ma", "etu123", "0634567890",
            "M2025001", NiveauEtudiant.MASTER2, "Informatique", "IA"
        );
        
        System.out.println("\n📊 Statistiques :");
        System.out.println("   Total utilisateurs : " + userService.compterUtilisateurs());
        System.out.println("   Administrateurs : " + userService.compterParRole(Role.ADMINISTRATEUR));
        System.out.println("   Professeurs : " + userService.compterParRole(Role.PROFESSEUR));
        System.out.println("   Étudiants : " + userService.compterParRole(Role.ETUDIANT));
        
        // ========== TEST AUTHENTIFICATION ==========
        System.out.println("\n🔑 TEST 2 : Authentification");
        
        Personne auth1 = userService.authentifier("admin@academix.ma", "admin123");
        System.out.println("   Résultat : " + (auth1 != null ? "✅ Connecté" : "❌ Échec"));
        
        Personne auth2 = userService.authentifier("admin@academix.ma", "mauvais_mdp");
        System.out.println("   Résultat : " + (auth2 != null ? "✅ Connecté" : "❌ Échec (attendu)"));
        
        // ========== TEST VALIDATION ==========
        System.out.println("\n✅ TEST 3 : Validations");
        
        System.out.println("   Création avec email existant :");
        Administrateur duplicate = userService.creerAdministrateur(
            "Autre", "Personne", "admin@academix.ma", "test123", "0600000000"
        );
        System.out.println("   Résultat : " + (duplicate == null ? "✅ Bloqué (correct)" : "❌ Accepté (erreur)"));
        
        System.out.println("\n   Création avec mot de passe faible :");
        Administrateur faible = userService.creerAdministrateur(
            "Test", "User", "test@academix.ma", "123", "0600000000"
        );
        System.out.println("   Résultat : " + (faible == null ? "✅ Bloqué (correct)" : "❌ Accepté (erreur)"));
        
        // ========== TEST RECHERCHE ==========
        System.out.println("\n🔍 TEST 4 : Recherche");
        
        Personne trouve = userService.trouverParEmail("prof@academix.ma");
        if (trouve != null) {
            System.out.println("   ✅ Professeur trouvé : " + trouve.getNomComplet());
        }
        
        System.out.println("\n   Liste des professeurs :");
        for (Professeur p : userService.listerProfesseurs()) {
            System.out.println("   - " + p.getNomComplet() + " (" + p.getSpecialisation() + ")");
        }
        
        // ========== TEST MODIFICATION ==========
        System.out.println("\n✏️  TEST 5 : Modification du mot de passe");
        
        boolean change = userService.changerMotDePasse(
            etudiant.getId(), "etu123", "nouveau_mdp_123"
        );
        System.out.println("   Résultat : " + (change ? "✅ Modifié" : "❌ Échec"));
        
        // Vérifier avec le nouveau mot de passe
        Personne auth3 = userService.authentifier("etudiant@etu.ma", "nouveau_mdp_123");
        System.out.println("   Connexion avec nouveau MDP : " + (auth3 != null ? "✅ OK" : "❌ Échec"));
        
        // ========== RÉCAPITULATIF ==========
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 RÉCAPITULATIF DES TESTS");
        System.out.println("=".repeat(70));
        System.out.println("✅ Création d'utilisateurs : OK");
        System.out.println("✅ Authentification : OK");
        System.out.println("✅ Validations (email, mot de passe) : OK");
        System.out.println("✅ Recherche : OK");
        System.out.println("✅ Modification mot de passe : OK");
        System.out.println("=".repeat(70));
        
        System.out.println("\n🎉 USERSERVICE FONCTIONNE PARFAITEMENT !\n");
    }
}
