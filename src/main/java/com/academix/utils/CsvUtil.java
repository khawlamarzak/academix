package com.academix.utils;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Utilitaire pour gérer les fichiers CSV
 */
public class CsvUtil {
    
    private static final String DATA_DIR = "data";
    private static final String SEPARATOR = ",";
    
    /**
     * Vérifie et crée le dossier data s'il n'existe pas
     */
    private static void verifierDossierData() {
        File dossier = new File(DATA_DIR);
        if (!dossier.exists()) {
            dossier.mkdir();
            System.out.println("📁 Dossier 'data' créé");
        }
    }
    
    /**
     * Lit un fichier CSV et retourne une liste de listes
     */
    public static List<List<String>> lire(String filename) {
        verifierDossierData();
        
        List<List<String>> donnees = new ArrayList<>();
        String cheminFichier = DATA_DIR + File.separator + filename;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(cheminFichier))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                // Utiliser split avec limite -1 pour conserver les éléments vides à la fin
                String[] valeurs = ligne.split(SEPARATOR, -1);
                donnees.add(Arrays.asList(valeurs));
            }
            System.out.println("✅ " + filename + " lu avec succès (" + donnees.size() + " lignes)");
        } catch (FileNotFoundException e) {
            System.out.println("⚠️  Fichier " + filename + " n'existe pas encore");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la lecture de " + filename);
            e.printStackTrace();
        }
        
        return donnees;
    }
    
    /**
     * Écrit des données dans un fichier CSV
     */
    public static void ecrire(String filename, List<List<String>> donnees) {
        verifierDossierData();
        
        String cheminFichier = DATA_DIR + File.separator + filename;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cheminFichier))) {
            for (List<String> ligne : donnees) {
                writer.write(String.join(SEPARATOR, ligne));
                writer.newLine();
            }
            System.out.println("✅ " + filename + " écrit avec succès (" + donnees.size() + " lignes)");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'écriture de " + filename);
            e.printStackTrace();
        }
    }
    
    /**
     * Ajoute une ligne à un fichier CSV existant
     */
    public static void ajouterLigne(String filename, List<String> ligne) {
        verifierDossierData();
        
        String cheminFichier = DATA_DIR + File.separator + filename;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cheminFichier, true))) {
            writer.write(String.join(SEPARATOR, ligne));
            writer.newLine();
            System.out.println("✅ Ligne ajoutée à " + filename);
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ajout à " + filename);
            e.printStackTrace();
        }
    }
    
    /**
     * Vérifie si un fichier CSV existe
     */
    public static boolean fichierExiste(String filename) {
        verifierDossierData();
        String cheminFichier = DATA_DIR + File.separator + filename;
        return new File(cheminFichier).exists();
    }
    
    /**
     * Supprime un fichier CSV
     */
    public static void supprimerFichier(String filename) {
        verifierDossierData();
        String cheminFichier = DATA_DIR + File.separator + filename;
        
        try {
            Files.deleteIfExists(Paths.get(cheminFichier));
            System.out.println("✅ " + filename + " supprimé");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la suppression de " + filename);
            e.printStackTrace();
        }
    }
    
    /**
     * Génère le prochain ID disponible pour un fichier
     */
    public static Long genererProchainId(String filename) {
        List<List<String>> donnees = lire(filename);
        
        if (donnees.size() <= 1) {
            return 1L;
        }
        
        Long maxId = 0L;
        for (int i = 1; i < donnees.size(); i++) {
            try {
                Long id = Long.parseLong(donnees.get(i).get(0));
                if (id > maxId) {
                    maxId = id;
                }
            } catch (NumberFormatException e) {
                // Ignorer les lignes avec des IDs invalides
            }
        }
        
        return maxId + 1;
    }
}
