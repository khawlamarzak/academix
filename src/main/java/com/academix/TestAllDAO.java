package com.academix;

import com.academix.dao.*;
import com.academix.models.*;
import com.academix.enums.*;

import java.util.List;

/**
 * Classe de test pour tous les DAO
 */
public class TestAllDAO {

    public static void main(String[] args) {
        System.out.println("🧪 Tests des DAO...\n");

        testUserDAO();
        testProjetDAO();
        testGroupeDAO();
        testDocumentDAO();
        testSuiviDAO();
        testEvaluationDAO();
        testNotificationDAO();

        System.out.println("\n✅ Tous les tests terminés !");
    }

    private static void testUserDAO() {
        System.out.println("=== TEST UserDAO ===");
        UserDAO dao = new UserDAO();

        List<Personne> users = dao.findAll();
        System.out.println("📊 Nombre d'utilisateurs : " + users.size());

        List<Personne> etudiants = dao.findByRole(Role.ETUDIANT);
        System.out.println("👨‍🎓 Nombre d'étudiants : " + etudiants.size());

        System.out.println();
    }

    private static void testProjetDAO() {
        System.out.println("=== TEST ProjetDAO ===");
        ProjetDAO dao = new ProjetDAO();

        List<Projet> projets = dao.findAll();
        System.out.println("📚 Nombre de projets : " + projets.size());

        if (!projets.isEmpty()) {
            Projet p = projets.get(0);
            System.out.println("📌 Premier projet : " + p.getTitre());
            System.out.println("   Statut : " + p.getStatut());
            System.out.println("   Niveau : " + p.getNiveau());
        }

        System.out.println();
    }

    private static void testGroupeDAO() {
        System.out.println("=== TEST GroupeDAO ===");
        GroupeDAO dao = new GroupeDAO();

        List<Groupe> groupes = dao.findAll();
        System.out.println("👥 Nombre de groupes : " + groupes.size());

        if (!groupes.isEmpty()) {
            Groupe g = groupes.get(0);
            System.out.println("📌 Premier groupe : " + g.getNom());
            System.out.println("   Code : " + g.getCode());
            System.out.println("   Membres : " + g.getNombreMembres());
        }

        System.out.println();
    }

    private static void testDocumentDAO() {
        System.out.println("=== TEST DocumentDAO ===");
        DocumentDAO dao = new DocumentDAO();

        List<Document> docs = dao.findAll();
        System.out.println("📄 Nombre de documents : " + docs.size());

        if (!docs.isEmpty()) {
            Document d = docs.get(0);
            System.out.println("📌 Premier document : " + d.getNom());
            System.out.println("   Type : " + d.getType());
            System.out.println("   Taille : " + d.getTailleFormatee());
        }

        System.out.println();
    }

    private static void testSuiviDAO() {
        System.out.println("=== TEST SuiviAvancementDAO ===");
        SuiviAvancementDAO dao = new SuiviAvancementDAO();

        List<SuiviAvancement> suivis = dao.findAll();
        System.out.println("📊 Nombre de suivis : " + suivis.size());

        if (!suivis.isEmpty()) {
            SuiviAvancement s = suivis.get(0);
            System.out.println("📌 Premier suivi :");
            System.out.println("   Pourcentage : " + s.getPourcentage() + "%");
            System.out.println("   Niveau : " + s.getNiveauProgression());
        }

        System.out.println();
    }

    private static void testEvaluationDAO() {
        System.out.println("=== TEST EvaluationDAO ===");
        EvaluationDAO dao = new EvaluationDAO();

        List<Evaluation> evals = dao.findAll();
        System.out.println("⭐ Nombre d'évaluations : " + evals.size());

        if (!evals.isEmpty()) {
            Evaluation e = evals.get(0);
            System.out.println("📌 Première évaluation :");
            System.out.println("   Note : " + e.getNote() + "/20");
            System.out.println("   Mention : " + e.getMention());
        }

        System.out.println();
    }

    private static void testNotificationDAO() {
        System.out.println("=== TEST NotificationDAO ===");
        NotificationDAO dao = new NotificationDAO();

        List<Notification> notifs = dao.findAll();
        System.out.println("🔔 Nombre de notifications : " + notifs.size());

        if (!notifs.isEmpty()) {
            Notification n = notifs.get(0);
            System.out.println("📌 Première notification :");
            System.out.println("   Titre : " + n.getTitre());
            System.out.println("   Lue : " + n.getLue());
        }

        System.out.println();
    }
}