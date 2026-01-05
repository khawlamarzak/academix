package com.academix.services;

import com.academix.dao.ProjetDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.enums.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les projets
 */
public class ProjetService {
    
    private final ProjetDAO projetDAO;
    private final UserDAO userDAO;
    
    public ProjetService() {
        this.projetDAO = new ProjetDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== CRÉATION ==========
    
    /**
     * Crée un nouveau projet
     */
    public Projet creerProjet(String titre, String sujet, String description,
                             LocalDate dateDebut, LocalDate dateFin,
                             int capaciteGroupes, int tailleMinGroupe, int tailleMaxGroupe,
                             NiveauEtudiant niveau, Long encadrantId) {
        
        // Validations
        if (titre == null || titre.trim().isEmpty()) {
            System.out.println("❌ Le titre est obligatoire");
            return null;
        }
        
        if (dateDebut == null || dateFin == null) {
            System.out.println("❌ Les dates sont obligatoires");
            return null;
        }
        
        if (dateDebut.isAfter(dateFin)) {
            System.out.println("❌ La date de début doit être avant la date de fin");
            return null;
        }
        
        if (capaciteGroupes <= 0) {
            System.out.println("❌ La capacité doit être supérieure à 0");
            return null;
        }
        
        if (tailleMinGroupe > tailleMaxGroupe) {
            System.out.println("❌ Taille min ne peut pas être > taille max");
            return null;
        }
        
        // Vérifier que l'encadrant existe et est un professeur
        Personne encadrant = userDAO.findById(encadrantId);
        if (encadrant == null || !(encadrant instanceof Professeur)) {
            System.out.println("❌ L'encadrant doit être un professeur valide");
            return null;
        }
        
        // Créer le projet
        Projet projet = new Projet();
        projet.setTitre(titre);
        projet.setSujet(sujet);
        projet.setDescription(description);
        projet.setDateDebut(dateDebut);
        projet.setDateFin(dateFin);
        projet.setCapaciteGroupes(capaciteGroupes);
        projet.setTailleMinGroupe(tailleMinGroupe);
        projet.setTailleMaxGroupe(tailleMaxGroupe);
        projet.setNiveau(niveau);
        projet.setEncadrantId(encadrantId);
        
        // Sauvegarder
        projetDAO.save(projet);
        
        // Ajouter le projet au professeur
        Professeur prof = (Professeur) encadrant;
        prof.ajouterProjet(projet.getId());
        userDAO.update(prof);
        
        System.out.println("✅ Projet créé : " + projet.getTitre() + " (ID: " + projet.getId() + ")");
        return projet;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve un projet par ID
     */
    public Projet trouverParId(Long id) {
        return projetDAO.findById(id);
    }
    
    /**
     * Liste tous les projets
     */
    public List<Projet> listerTous() {
        return projetDAO.findAll();
    }
    
    /**
     * Liste les projets d'un encadrant
     */
    public List<Projet> listerParEncadrant(Long encadrantId) {
        return projetDAO.findByEncadrant(encadrantId);
    }
    
    /**
     * Liste les projets par niveau
     */
    public List<Projet> listerParNiveau(NiveauEtudiant niveau) {
        return projetDAO.findByNiveau(niveau);
    }
    
    /**
     * Liste les projets disponibles (statut EN_ATTENTE et places disponibles)
     */
    public List<Projet> listerProjetsDisponibles() {
        return projetDAO.findAll().stream()
                .filter(Projet::estDisponible)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les projets en cours
     */
    public List<Projet> listerProjetsEnCours() {
        return projetDAO.findAll().stream()
                .filter(Projet::estEnCours)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les projets terminés
     */
    public List<Projet> listerProjetsTermines() {
        return projetDAO.findAll().stream()
                .filter(Projet::estTermine)
                .collect(Collectors.toList());
    }
    
    // ========== GESTION DES GROUPES ==========
    
    /**
     * Assigne un groupe à un projet
     */
    public boolean assignerGroupe(Long projetId, Long groupeId) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        if (!projet.estDisponible()) {
            System.out.println("❌ Le projet n'est plus disponible");
            return false;
        }
        
        projet.ajouterGroupe(groupeId);
        projetDAO.update(projet);
        
        System.out.println("✅ Groupe " + groupeId + " assigné au projet : " + projet.getTitre());
        return true;
    }
    
    /**
     * Retire un groupe d'un projet
     */
    public boolean retirerGroupe(Long projetId, Long groupeId) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        projet.retirerGroupe(groupeId);
        projetDAO.update(projet);
        
        System.out.println("✅ Groupe " + groupeId + " retiré du projet : " + projet.getTitre());
        return true;
    }
    
    // ========== GESTION DU CYCLE DE VIE ==========
    
    /**
     * Démarre un projet
     */
    public boolean demarrerProjet(Long projetId) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        projet.demarrer();
        projetDAO.update(projet);
        
        return true;
    }
    
    /**
     * Termine un projet
     */
    public boolean terminerProjet(Long projetId) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        projet.terminer();
        projetDAO.update(projet);
        
        return true;
    }
    
    /**
     * Évalue un projet
     */
    public boolean evaluerProjet(Long projetId, Double note, String commentaires) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        if (note == null || note < 0 || note > 20) {
            System.out.println("❌ La note doit être entre 0 et 20");
            return false;
        }
        
        projet.evaluer(note, commentaires);
        projetDAO.update(projet);
        
        return true;
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Modifie les informations d'un projet
     */
    public void mettreAJour(Projet projet) {
        projetDAO.update(projet);
        System.out.println("✅ Projet mis à jour : " + projet.getTitre());
    }
    
    /**
     * Modifie le cahier des charges
     */
    public boolean modifierCahierDesCharges(Long projetId, String cahierDesCharges) {
        Projet projet = projetDAO.findById(projetId);
        
        if (projet == null) {
            System.out.println("❌ Projet non trouvé");
            return false;
        }
        
        projet.setCahierDesCharges(cahierDesCharges);
        projetDAO.update(projet);
        
        System.out.println("✅ Cahier des charges mis à jour");
        return true;
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime un projet
     */
    public void supprimer(Long projetId) {
        projetDAO.delete(projetId);
        System.out.println("✅ Projet supprimé (ID: " + projetId + ")");
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total de projets
     */
    public int compterProjets() {
        return projetDAO.count();
    }
    
    /**
     * Compte les projets par statut
     */
    public int compterParStatut(StatutProjet statut) {
        return (int) projetDAO.findAll().stream()
                .filter(p -> p.getStatut() == statut)
                .count();
    }
    
    /**
     * Vérifie si un projet approche de sa deadline
     */
    public List<Projet> listerProjetsDeadlineApproche() {
        return projetDAO.findAll().stream()
                .filter(Projet::deadlineApproche)
                .collect(Collectors.toList());
    }
}
