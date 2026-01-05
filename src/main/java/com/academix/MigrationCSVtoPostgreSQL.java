package com.academix;

import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.utils.CsvUtil;
import com.academix.enums.*;

import java.io.File;
import java.util.List;

/**
 * Script de migration des données CSV vers PostgreSQL
 */
public class MigrationCSVtoPostgreSQL {
    
    public static void main(String[] args) {
        System.out.println("🔄 Migration des données CSV vers PostgreSQL...\n");
        
        // Vérifier que les fichiers CSV existent
        File usersFile = new File("data/users.csv");
        
        if (!usersFile.exists()) {
            System.out.println("❌ Fichier users.csv introuvable");
            System.out.println("💡 Exécute d'abord : mvn exec:java -Dexec.mainClass=\"com.academix.InitData\"");
            return;
        }
        
        migrerUtilisateurs();
        
        System.out.println("\n🎉 Migration terminée avec succès !");
        System.out.println("💡 Tu peux maintenant lancer l'application avec PostgreSQL !");
    }
    
    private static void migrerUtilisateurs() {
        System.out.println("👥 Migration des utilisateurs...");
        
        UserDAO userDAO = new UserDAO();
        List<List<String>> lignes = CsvUtil.lire("data/users.csv");
        
        int count = 0;
        for (List<String> ligne : lignes) {
            try {
                String nom = ligne.get(1);
                String prenom = ligne.get(2);
                String email = ligne.get(3);
                String motDePasse = ligne.get(4);
                Role role = Role.valueOf(ligne.get(5));
                
                Personne user;
                
                switch (role) {
                    case ADMINISTRATEUR:
                        user = new Administrateur(nom, prenom, email, motDePasse);
                        break;
                        
                    case PROFESSEUR:
                        String departement = ligne.size() > 7 ? ligne.get(7) : "Département";
                        user = new Professeur(nom, prenom, email, motDePasse, departement);
                        if (ligne.size() > 8) {
                            ((Professeur) user).setSpecialisation(ligne.get(8));
                        }
                        break;
                        
                    case ETUDIANT:
                        NiveauEtudiant niveau = ligne.size() > 7 ? NiveauEtudiant.valueOf(ligne.get(7)) : NiveauEtudiant.MASTER2;
                        String filiere = ligne.size() > 8 ? ligne.get(8) : "Informatique";
                        user = new Etudiant(nom, prenom, email, motDePasse, niveau, filiere, "2024");
                        break;
                        
                    default:
                        continue;
                }
                
                // Sauvegarder dans PostgreSQL
                userDAO.save(user);
                count++;
                
            } catch (Exception e) {
                System.err.println("❌ Erreur ligne : " + ligne);
                e.printStackTrace();
            }
        }
        
        System.out.println("✅ " + count + " utilisateurs migrés");
    }
}
