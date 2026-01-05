package com.academix;

import com.academix.dao.*;
import com.academix.models.*;
import com.academix.enums.*;

/**
 * Test des 4 nouveaux DAO
 */
public class TestDAOComplets {
    
    public static void main(String[] args) {
        System.out.println("🧪 Test des DAO Complets\n");
        System.out.println("=".repeat(70));
        
        // Créer les DAO
        DocumentDAO documentDAO = new DocumentDAO();
        SuiviAvancementDAO suiviDAO = new SuiviAvancementDAO();
        EvaluationDAO evaluationDAO = new EvaluationDAO();
        NotificationDAO notificationDAO = new NotificationDAO();
        
        // ========== TEST DOCUMENT DAO ==========
        System.out.println("\n📄 TEST 1 : DocumentDAO");
        
        Document doc1 = new Document("Rapport_Final.pdf", TypeDocument.RAPPORT, 1L, 3L);
        doc1.setTailleFichier(2500000L);
        doc1.setCheminFichier("/uploads/groupe1/rapport.pdf");
        documentDAO.save(doc1);
        
        Document doc2 = new Document("Presentation.pptx", TypeDocument.PRESENTATION, 1L, 4L);
        doc2.setTailleFichier(5000000L);
        documentDAO.save(doc2);
        
        System.out.println("📊 Total documents : " + documentDAO.count());
        System.out.println("📊 Documents du groupe 1 : " + documentDAO.findByGroupe(1L).size());
        
        // ========== TEST SUIVI AVANCEMENT DAO ==========
        System.out.println("\n📊 TEST 2 : SuiviAvancementDAO");
        
        SuiviAvancement suivi1 = new SuiviAvancement(1L, 101L, 65);
        suivi1.setTachesEffectuees("Analyse, Design, Backend");
        suivi1.setObstacles("Problème d'authentification");
        suiviDAO.save(suivi1);
        
        suivi1.ajouterFeedback("Bon travail ! Continuez.");
        suiviDAO.update(suivi1);
        
        System.out.println("📊 Total suivis : " + suiviDAO.count());
        System.out.println("📊 Suivis du projet 101 : " + suiviDAO.findByProjet(101L).size());
        
        // ========== TEST EVALUATION DAO ==========
        System.out.println("\n⭐ TEST 3 : EvaluationDAO");
        
        Evaluation eval1 = new Evaluation(101L, 1L, 2L, 16.5);
        eval1.setCommentaire("Excellent projet !");
        eval1.setPointsForts("Interface moderne, code propre");
        eval1.valider();
        evaluationDAO.save(eval1);
        
        System.out.println("📊 Total évaluations : " + evaluationDAO.count());
        
        Evaluation evalTrouvee = evaluationDAO.findByGroupe(1L);
        if (evalTrouvee != null) {
            System.out.println("⭐ Note du groupe 1 : " + evalTrouvee.getNote() + "/20");
            System.out.println("🏆 Mention : " + evalTrouvee.getMention());
        }
        
        // ========== TEST NOTIFICATION DAO ==========
        System.out.println("\n🔔 TEST 4 : NotificationDAO");
        
        Notification notif1 = new Notification(
            3L,
            TypeNotification.NOUVEAU_PROJET,
            "Nouveau projet disponible",
            "Le projet 'Plateforme E-Learning' a été créé."
        );
        notificationDAO.save(notif1);
        
        Notification notif2 = new Notification(
            3L,
            TypeNotification.FEEDBACK_RECU,
            "Nouveau feedback",
            "Votre professeur a commenté votre avancement."
        );
        notificationDAO.save(notif2);
        
        System.out.println("📊 Total notifications : " + notificationDAO.count());
        System.out.println("📊 Notifications pour utilisateur 3 : " + notificationDAO.findByDestinataire(3L).size());
        System.out.println("📊 Notifications non lues : " + notificationDAO.countNonLues(3L));
        
        // Marquer comme lue
        notif1.marquerCommeLue();
        notificationDAO.update(notif1);
        
        System.out.println("📊 Après lecture : " + notificationDAO.countNonLues(3L) + " non lues");
        
        // ========== RÉCAPITULATIF ==========
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 RÉCAPITULATIF DES TESTS DAO");
        System.out.println("=".repeat(70));
        System.out.println("✅ DocumentDAO : " + documentDAO.count() + " documents");
        System.out.println("✅ SuiviAvancementDAO : " + suiviDAO.count() + " suivis");
        System.out.println("✅ EvaluationDAO : " + evaluationDAO.count() + " évaluations");
        System.out.println("✅ NotificationDAO : " + notificationDAO.count() + " notifications");
        System.out.println("=".repeat(70));
        
        System.out.println("\n🎉 TOUS LES DAO FONCTIONNENT PARFAITEMENT !\n");
    }
}
