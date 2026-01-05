package com.academix.services;

import com.academix.dao.EvaluationDAO;
import com.academix.dao.GroupeDAO;
import com.academix.dao.ProjetDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les évaluations
 */
public class EvaluationService {
    
    private final EvaluationDAO evaluationDAO;
    private final GroupeDAO groupeDAO;
    private final ProjetDAO projetDAO;
    private final UserDAO userDAO;
    
    public EvaluationService() {
        this.evaluationDAO = new EvaluationDAO();
        this.groupeDAO = new GroupeDAO();
        this.projetDAO = new ProjetDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== CRÉATION ==========
    
    /**
     * Crée une nouvelle évaluation
     */
    public Evaluation creerEvaluation(Long projetId, Long groupeId, Long professeurId,
                                     Double note, String commentaire, String pointsForts,
                                     String pointsAmeliorer) {
        // Validations
        if (note == null || note < 0 || note > 20) {
            System.out.println("❌ La note doit être entre 0 et 20");
            return null;
        }
        
        if (commentaire == null || commentaire.trim().isEmpty()) {
            System.out.println("❌ Le commentaire est obligatoire");
            return null;
        }
        
        // Vérifier que c'est un professeur
        Personne personne = userDAO.findById(professeurId);
        if (!(personne instanceof Professeur)) {
            System.out.println("❌ Seul un professeur peut créer une évaluation");
            return null;
        }
        
        // Vérifier que le professeur encadre ce projet
        Projet projet = projetDAO.findById(projetId);
        if (projet == null || !projet.getEncadrantId().equals(professeurId)) {
            System.out.println("❌ Vous n'encadrez pas ce projet");
            return null;
        }
        
        // Vérifier que le groupe n'a pas déjà une évaluation
        Evaluation existante = evaluationDAO.findByGroupe(groupeId);
        if (existante != null) {
            System.out.println("❌ Ce groupe a déjà été évalué");
            return null;
        }
        
        // Créer l'évaluation
        Evaluation evaluation = new Evaluation(projetId, groupeId, professeurId, note, commentaire);
        evaluation.setPointsForts(pointsForts);
        evaluation.setPointsAmeliorer(pointsAmeliorer);
        
        // Sauvegarder
        evaluationDAO.save(evaluation);
        
        System.out.println("✅ Évaluation créée : " + note + "/20 (" + evaluation.getMention() + ")");
        return evaluation;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve une évaluation par ID
     */
    public Evaluation trouverParId(Long id) {
        return evaluationDAO.findById(id);
    }
    
    /**
     * Liste toutes les évaluations
     */
    public List<Evaluation> listerTous() {
        return evaluationDAO.findAll();
    }
    
    /**
     * Trouve l'évaluation d'un groupe
     */
    public Evaluation trouverParGroupe(Long groupeId) {
        return evaluationDAO.findByGroupe(groupeId);
    }
    
    /**
     * Liste les évaluations d'un projet
     */
    public List<Evaluation> listerParProjet(Long projetId) {
        return evaluationDAO.findByProjet(projetId);
    }
    
    /**
     * Liste les évaluations validées
     */
    public List<Evaluation> listerValidees() {
        return evaluationDAO.findAll().stream()
                .filter(e -> e.getValidee() != null && e.getValidee())
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les évaluations non validées
     */
    public List<Evaluation> listerNonValidees() {
        return evaluationDAO.findAll().stream()
                .filter(e -> e.getValidee() == null || !e.getValidee())
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les évaluations excellentes (>= 16)
     */
    public List<Evaluation> listerExcellentes() {
        return evaluationDAO.findAll().stream()
                .filter(Evaluation::estExcellente)
                .collect(Collectors.toList());
    }
    
    // ========== VALIDATION ==========
    
    /**
     * Valide une évaluation
     */
    public boolean valider(Long evaluationId, Long professeurId) {
        Evaluation evaluation = evaluationDAO.findById(evaluationId);
        
        if (evaluation == null) {
            System.out.println("❌ Évaluation non trouvée");
            return false;
        }
        
        // Vérifier que c'est le professeur qui a créé l'évaluation
        if (!evaluation.getProfesseurId().equals(professeurId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à valider cette évaluation");
            return false;
        }
        
        evaluation.valider();
        evaluationDAO.update(evaluation);
        
        // Mettre à jour la note du projet
        Projet projet = projetDAO.findById(evaluation.getProjetId());
        if (projet != null) {
            projet.evaluer(evaluation.getNote(), evaluation.getCommentaire());
            projetDAO.update(projet);
        }
        
        return true;
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Modifie une évaluation (seulement si non validée)
     */
    public boolean modifier(Long evaluationId, Double nouvelleNote, String nouveauCommentaire,
                           Long professeurId) {
        Evaluation evaluation = evaluationDAO.findById(evaluationId);
        
        if (evaluation == null) {
            System.out.println("❌ Évaluation non trouvée");
            return false;
        }
        
        // Vérifier que c'est le professeur qui a créé l'évaluation
        if (!evaluation.getProfesseurId().equals(professeurId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à modifier cette évaluation");
            return false;
        }
        
        boolean modifie = evaluation.modifierNote(nouvelleNote);
        if (modifie) {
            evaluation.setCommentaire(nouveauCommentaire);
            evaluationDAO.update(evaluation);
            System.out.println("✅ Évaluation modifiée");
        }
        
        return modifie;
    }
    
    /**
     * Met à jour une évaluation
     */
    public void mettreAJour(Evaluation evaluation) {
        evaluationDAO.update(evaluation);
        System.out.println("✅ Évaluation mise à jour");
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime une évaluation (seulement si non validée)
     */
    public boolean supprimer(Long evaluationId, Long professeurId) {
        Evaluation evaluation = evaluationDAO.findById(evaluationId);
        
        if (evaluation == null) {
            System.out.println("❌ Évaluation non trouvée");
            return false;
        }
        
        // Vérifier que c'est le professeur qui a créé l'évaluation
        if (!evaluation.getProfesseurId().equals(professeurId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à supprimer cette évaluation");
            return false;
        }
        
        // Vérifier qu'elle n'est pas validée
        if (evaluation.getValidee() != null && evaluation.getValidee()) {
            System.out.println("❌ Impossible de supprimer une évaluation validée");
            return false;
        }
        
        evaluationDAO.delete(evaluationId);
        System.out.println("✅ Évaluation supprimée");
        return true;
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total d'évaluations
     */
    public int compterEvaluations() {
        return evaluationDAO.count();
    }
    
    /**
     * Calcule la note moyenne d'un projet
     */
    public double calculerNoteMoyenne(Long projetId) {
        List<Evaluation> evaluations = evaluationDAO.findByProjet(projetId);
        
        if (evaluations.isEmpty()) {
            return 0.0;
        }
        
        return evaluations.stream()
                .filter(e -> e.getNote() != null)
                .mapToDouble(Evaluation::getNote)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Obtient la répartition des mentions pour un projet
     */
    public String obtenirRepartitionMentions(Long projetId) {
        List<Evaluation> evaluations = evaluationDAO.findByProjet(projetId);
        
        if (evaluations.isEmpty()) {
            return "Aucune évaluation";
        }
        
        long excellent = evaluations.stream().filter(e -> e.getNote() >= 18).count();
        long tresBien = evaluations.stream().filter(e -> e.getNote() >= 16 && e.getNote() < 18).count();
        long bien = evaluations.stream().filter(e -> e.getNote() >= 14 && e.getNote() < 16).count();
        long assezBien = evaluations.stream().filter(e -> e.getNote() >= 12 && e.getNote() < 14).count();
        long passable = evaluations.stream().filter(e -> e.getNote() >= 10 && e.getNote() < 12).count();
        long insuffisant = evaluations.stream().filter(e -> e.getNote() < 10).count();
        
        return String.format("Excellent: %d | Très Bien: %d | Bien: %d | Assez Bien: %d | Passable: %d | Insuffisant: %d",
                            excellent, tresBien, bien, assezBien, passable, insuffisant);
    }
}
