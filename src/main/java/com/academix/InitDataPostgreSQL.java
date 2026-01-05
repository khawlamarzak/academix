package com.academix;

import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.enums.*;

/**
 * Initialisation des données directement dans PostgreSQL
 */
public class InitDataPostgreSQL {

    public static void main(String[] args) {
        System.out.println("🔄 Initialisation des données dans PostgreSQL...\n");

        UserDAO userDAO = new UserDAO();

        // Créer les utilisateurs
        System.out.println("👥 Création des utilisateurs...\n");

        // 1. Admin
        Administrateur admin = new Administrateur(
                "Alami",
                "Hassan",
                "h.alami@academix.ma"
        );
        admin.setPassword("admin123");  // ✅ Utiliser setPassword
        userDAO.save(admin);

        // 2. Professeur
        Professeur prof = new Professeur(
                "Bennani",
                "Fatima",
                "f.bennani@academix.ma",
                "Génie Logiciel"
        );
        prof.setPassword("prof123");  // ✅ Utiliser setPassword
        prof.setDepartement("Informatique");
        userDAO.save(prof);

        // 3-8. Étudiants
        String[][] etudiants = {
                {"Idrissi", "Karim", "k.idrissi@etu.ma", "2024"},
                {"Amrani", "Sara", "s.amrani@etu.ma", "2024"},
                {"Tazi", "Youssef", "y.tazi@etu.ma", "2024"},
                {"El Alaoui", "Fatima", "f.elalaoui@etu.ma", "2024"},
                {"Benjelloun", "Mohamed", "m.benjelloun@etu.ma", "2024"},
                {"Alaoui", "Amina", "a.alaoui@etu.ma", "2024"}
        };

        for (String[] etu : etudiants) {
            // Utiliser le constructeur avec password (ordre bizarre: nom, prenom, password, email, matricule, niveau)
            Etudiant etudiant = new Etudiant(
                    etu[0],           // nom
                    etu[1],           // prenom
                    "etu123",         // password (3ème position!)
                    etu[2],           // email
                    etu[3],           // matricule
                    NiveauEtudiant.MASTER2  // niveau
            );
            etudiant.setFiliere("Génie Logiciel");
            userDAO.save(etudiant);
        }

        System.out.println("\n✅ " + userDAO.findAll().size() + " utilisateurs créés");
        System.out.println("\n🎉 Base de données initialisée avec succès !");
        System.out.println("\n📋 Comptes disponibles :");
        System.out.println("   Admin : h.alami@academix.ma / admin123");
        System.out.println("   Prof  : f.bennani@academix.ma / prof123");
        System.out.println("   Étu   : k.idrissi@etu.ma / etu123");
    }
}