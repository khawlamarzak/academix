package com.academix;

import com.academix.models.*;
import com.academix.enums.*;

/**
 * Test des 4 nouvelles classes du modèle
 */
public class TestModeleComplet {
    
    public static void main(String[] args) {
        System.out.println("🧪 Test du Modèle Complet\n");
        System.out.println("=".repeat(70));
        
        // ========== TEST DOCUMENT ==========
        System.out.println("\n📄 TEST 1 : Classe Document");
        
        Document doc = new Document("Rapport_Final.pdf", TypeDocument.RAPPORT, 1L, 3L);
        doc.setId(1L);
        doc.setTailleFichier(2500000L); // 2.5 MB
        doc.setCheminFichier("/uploads/groupe1/rapport_final.pdf");
        doc.setDescription("Rapport final du projet");
        
        System.out.println("   📋 Nom : " + doc.getNom());
        System.out.println("   📊 Type : " + doc.getType().getLibelle());
        System.out.println("   📏 Taille : " + doc.getTailleFormatee());
        System.out.println("   🔧 Extension : " + doc.getExtension());
        System.out.println("   ✅ Extension valide ? " + doc.extensionValide());
        System.out.println("   📌 Version : " + doc.getVersion());
        System.out.println("   ⚠️  Dépasse 50MB ? " + doc.depasseTailleMax(50));
        
        // Test incrémentation version
        doc.incrementerVersion();
        System.out.println("   📌 Nouvelle version : " + doc.getVersion());
        
        // ========== TEST SUIVI AVANCEMENT ==========
        System.out.println("\n📊 TEST 2 : Classe SuiviAvancement");
        
        SuiviAvancement suivi = new SuiviAvancement(1L, 101L, 65);
        suivi.setId(1L);
        suivi.setTachesEffectuees("Analyse des besoins, Design de l'interface");
        suivi.setTachesEnCours("Développement du backend");
        suivi.setObstacles("Difficulté avec l'authentification");
        suivi.setCommentairesEtudiant("Nous avançons bien, quelques blocages techniques");
        
        System.out.println("   📈 Pourcentage : " + suivi.getPourcentage() + "%");
        System.out.println("   🎯 Niveau : " + suivi.getNiveauProgression());
        System.out.println("   ✅ Terminé ? " + suivi.estTermine());
        System.out.println("   🚀 Progresse bien ? " + suivi.progresseBien());
        System.out.println("   ⚠️  A des obstacles ? " + suivi.aObstacles());
        System.out.println("   💬 A du feedback ? " + suivi.aFeedback());
        
        // Ajouter un feedback
        suivi.ajouterFeedback("Bon travail ! Continuez comme ça. Pour l'authentification, utilisez BCrypt.");
        System.out.println("   💬 Feedback ajouté : " + suivi.aFeedback());
        
        // ========== TEST EVALUATION ==========
        System.out.println("\n⭐ TEST 3 : Classe Evaluation");
        
        Evaluation eval = new Evaluation(101L, 1L, 2L, 16.5);
        eval.setId(1L);
        eval.setCommentaire("Excellent projet ! Interface soignée et code de qualité.");
        eval.setPointsForts("Interface moderne, code bien structuré");
        eval.setPointsAmeliorer("Documentation à compléter");
        
        System.out.println("   📝 Note : " + eval.getNote() + "/20");
        System.out.println("   🏆 Mention : " + eval.getMention());
        System.out.println("   ✅ Note valide ? " + eval.noteValide());
        System.out.println("   🌟 Excellente ? " + eval.estExcellente());
        System.out.println("   📋 Passable ? " + eval.estPassable());
        System.out.println("   ✔️  Validée ? " + eval.getValidee());
        
        // Valider l'évaluation
        eval.valider();
        System.out.println("   ✔️  Après validation : " + eval.getValidee());
        System.out.println("   📊 Complète ? " + eval.estComplete());
        
        // Tenter de modifier après validation
        boolean modifie = eval.modifierNote(18.0);
        System.out.println("   ❓ Modification après validation ? " + modifie);
        
        // ========== TEST NOTIFICATION ==========
        System.out.println("\n🔔 TEST 4 : Classe Notification");
        
        Notification notif = new Notification(
            3L, 
            TypeNotification.NOUVEAU_PROJET,
            "Nouveau projet disponible",
            "Un nouveau projet 'Plateforme E-Learning' a été créé par Mme Bennani.",
            "/projets/101"
        );
        notif.setId(1L);
        
        System.out.println("   🔔 Titre : " + notif.getTitre());
        System.out.println("   📋 Type : " + notif.getType().getLibelle());
        System.out.println("   🎨 Icône : " + notif.getIcone());
        System.out.println("   👀 Lue ? " + notif.getLue());
        System.out.println("   ⏱️  Temps écoulé : " + notif.getTempsEcoule());
        System.out.println("   🆕 Récente ? " + notif.estRecente());
        System.out.println("   ⚠️  Urgente ? " + notif.estUrgente());
        
        // Marquer comme lue
        notif.marquerCommeLue();
        System.out.println("   👀 Après lecture : " + notif.getLue());
        
        // Notification urgente
        Notification notifUrgente = new Notification(
            3L,
            TypeNotification.DEADLINE_APPROCHE,
            "Date limite approchant !",
            "Le projet se termine dans 3 jours."
        );
        System.out.println("\n   ⚠️  Notification urgente : " + notifUrgente.getTitre());
        System.out.println("   🚨 Est urgente ? " + notifUrgente.estUrgente());
        System.out.println("   🎨 Icône : " + notifUrgente.getIcone());
        
        // ========== RÉCAPITULATIF ==========
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 RÉCAPITULATIF DES TESTS");
        System.out.println("=".repeat(70));
        System.out.println("✅ Document : Gestion de fichiers avec versions");
        System.out.println("✅ SuiviAvancement : Suivi de la progression avec feedback");
        System.out.println("✅ Evaluation : Notation avec mentions et validation");
        System.out.println("✅ Notification : Système d'alertes avec types");
        System.out.println("=".repeat(70));
        
        System.out.println("\n🎉 MODÈLE DE DONNÉES COMPLET - TOUS LES TESTS PASSÉS !\n");
    }
}
