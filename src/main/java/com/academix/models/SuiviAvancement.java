package com.academix.models;

import java.time.LocalDateTime;

/**
 * Classe représentant le suivi de l'avancement d'un groupe sur un projet
 */
public class SuiviAvancement {
    
    private Long id;
    private Integer pourcentage; // 0 à 100
    private String tachesEffectuees;
    private String tachesEnCours;
    private String prochaineTaches;
    private String obstacles;
    private String commentairesEtudiant;
    private String feedbackProfesseur;
    private LocalDateTime dateSuivi;
    private LocalDateTime dateFeedback;
    
    // Relations
    private Long groupeId;
    private Long projetId;
    private Long etudiantId; // ID de l'étudiant qui a soumis le suivi
    
    /**
     * Constructeur par défaut
     */
    public SuiviAvancement() {
        this.dateSuivi = LocalDateTime.now();
        this.pourcentage = 0;
    }
    
    /**
     * Constructeur avec paramètres de base
     */
    public SuiviAvancement(Long groupeId, Long projetId, Integer pourcentage) {
        this();
        this.groupeId = groupeId;
        this.projetId = projetId;
        this.pourcentage = pourcentage;
    }
    
    /**
     * Constructeur complet
     */
    public SuiviAvancement(Long groupeId, Long projetId, Integer pourcentage,
                          String tachesEffectuees, String tachesEnCours,
                          String obstacles) {
        this(groupeId, projetId, pourcentage);
        this.tachesEffectuees = tachesEffectuees;
        this.tachesEnCours = tachesEnCours;
        this.obstacles = obstacles;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Vérifie si le projet est terminé (100%)
     */
    public boolean estTermine() {
        return pourcentage != null && pourcentage >= 100;
    }
    
    /**
     * Vérifie si le projet est en retard (pourcentage faible)
     */
    public boolean estEnRetard(int seuilMinimum) {
        return pourcentage != null && pourcentage < seuilMinimum;
    }
    
    /**
     * Vérifie si le projet progresse bien (>50%)
     */
    public boolean progresseBien() {
        return pourcentage != null && pourcentage >= 50;
    }
    
    /**
     * Met à jour le pourcentage
     */
    public void mettreAJourPourcentage(Integer nouveauPourcentage) {
        if (nouveauPourcentage != null && nouveauPourcentage >= 0 && nouveauPourcentage <= 100) {
            this.pourcentage = nouveauPourcentage;
            this.dateSuivi = LocalDateTime.now();
        }
    }
    
    /**
     * Ajoute un feedback du professeur
     */
    public void ajouterFeedback(String feedback) {
        this.feedbackProfesseur = feedback;
        this.dateFeedback = LocalDateTime.now();
    }
    
    /**
     * Vérifie si un feedback a été donné
     */
    public boolean aFeedback() {
        return feedbackProfesseur != null && !feedbackProfesseur.trim().isEmpty();
    }
    
    /**
     * Vérifie si des obstacles sont mentionnés
     */
    public boolean aObstacles() {
        return obstacles != null && !obstacles.trim().isEmpty();
    }
    
    /**
     * Retourne le niveau de progression en texte
     */
    public String getNiveauProgression() {
        if (pourcentage == null) return "Non démarré";
        if (pourcentage == 0) return "Non démarré";
        if (pourcentage < 25) return "Début";
        if (pourcentage < 50) return "En cours";
        if (pourcentage < 75) return "Avancé";
        if (pourcentage < 100) return "Presque terminé";
        return "Terminé";
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getPourcentage() {
        return pourcentage;
    }
    
    public void setPourcentage(Integer pourcentage) {
        this.pourcentage = pourcentage;
    }
    
    public String getTachesEffectuees() {
        return tachesEffectuees;
    }
    
    public void setTachesEffectuees(String tachesEffectuees) {
        this.tachesEffectuees = tachesEffectuees;
    }
    
    public String getTachesEnCours() {
        return tachesEnCours;
    }
    
    public void setTachesEnCours(String tachesEnCours) {
        this.tachesEnCours = tachesEnCours;
    }
    
    public String getProchaineTaches() {
        return prochaineTaches;
    }
    
    public void setProchaineTaches(String prochaineTaches) {
        this.prochaineTaches = prochaineTaches;
    }
    
    public String getObstacles() {
        return obstacles;
    }
    
    public void setObstacles(String obstacles) {
        this.obstacles = obstacles;
    }
    
    public String getCommentairesEtudiant() {
        return commentairesEtudiant;
    }
    
    public void setCommentairesEtudiant(String commentairesEtudiant) {
        this.commentairesEtudiant = commentairesEtudiant;
    }
    
    public String getFeedbackProfesseur() {
        return feedbackProfesseur;
    }
    
    public void setFeedbackProfesseur(String feedbackProfesseur) {
        this.feedbackProfesseur = feedbackProfesseur;
    }
    
    public LocalDateTime getDateSuivi() {
        return dateSuivi;
    }
    
    public void setDateSuivi(LocalDateTime dateSuivi) {
        this.dateSuivi = dateSuivi;
    }
    
    public LocalDateTime getDateFeedback() {
        return dateFeedback;
    }
    
    public void setDateFeedback(LocalDateTime dateFeedback) {
        this.dateFeedback = dateFeedback;
    }
    
    public Long getGroupeId() {
        return groupeId;
    }
    
    public void setGroupeId(Long groupeId) {
        this.groupeId = groupeId;
    }
    
    public Long getProjetId() {
        return projetId;
    }
    
    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }
    
    public Long getEtudiantId() {
        return etudiantId;
    }
    
    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }
    
    @Override
    public String toString() {
        return "SuiviAvancement{" +
                "id=" + id +
                ", pourcentage=" + pourcentage + "%" +
                ", niveau='" + getNiveauProgression() + '\'' +
                ", aFeedback=" + aFeedback() +
                ", aObstacles=" + aObstacles() +
                ", dateSuivi=" + dateSuivi +
                ", groupeId=" + groupeId +
                '}';
    }
}
