package com.academix.models;

import java.time.LocalDateTime;

/**
 * Classe représentant l'évaluation d'un projet par un professeur
 */
public class Evaluation {
    
    private Long id;
    private Double note; // Note sur 20
    private String commentaire;
    private String criteres;
    private String pointsForts;
    private String pointsAmeliorer;
    private Boolean validee;
    private LocalDateTime dateEvaluation;
    
    // Relations
    private Long projetId;
    private Long groupeId;
    private Long professeurId;
    
    /**
     * Constructeur par défaut
     */
    public Evaluation() {
        this.dateEvaluation = LocalDateTime.now();
        this.validee = false;
    }
    
    /**
     * Constructeur avec paramètres de base
     */
    public Evaluation(Long projetId, Long groupeId, Long professeurId, Double note) {
        this();
        this.projetId = projetId;
        this.groupeId = groupeId;
        this.professeurId = professeurId;
        this.note = note;
    }
    
    /**
     * Constructeur complet
     */
    public Evaluation(Long projetId, Long groupeId, Long professeurId,
                     Double note, String commentaire) {
        this(projetId, groupeId, professeurId, note);
        this.commentaire = commentaire;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Vérifie si la note est valide (entre 0 et 20)
     */
    public boolean noteValide() {
        return note != null && note >= 0 && note <= 20;
    }
    
    /**
     * Vérifie si l'évaluation est excellente (>= 16)
     */
    public boolean estExcellente() {
        return note != null && note >= 16;
    }
    
    /**
     * Vérifie si l'évaluation est passable (>= 10)
     */
    public boolean estPassable() {
        return note != null && note >= 10;
    }
    
    /**
     * Retourne la mention selon la note
     */
    public String getMention() {
        if (note == null) return "Non évalué";
        if (note < 10) return "Insuffisant";
        if (note < 12) return "Passable";
        if (note < 14) return "Assez Bien";
        if (note < 16) return "Bien";
        if (note < 18) return "Très Bien";
        return "Excellent";
    }
    
    /**
     * Valide l'évaluation
     */
    public void valider() {
        if (noteValide() && commentaire != null && !commentaire.trim().isEmpty()) {
            this.validee = true;
            System.out.println("✅ Évaluation validée avec la note " + note + "/20");
        } else {
            System.out.println("❌ Impossible de valider : note ou commentaire manquant");
        }
    }
    
    /**
     * Modifie la note (uniquement si non validée)
     */
    public boolean modifierNote(Double nouvelleNote) {
        if (validee) {
            System.out.println("❌ Impossible de modifier : évaluation déjà validée");
            return false;
        }
        
        if (nouvelleNote == null || nouvelleNote < 0 || nouvelleNote > 20) {
            System.out.println("❌ Note invalide (doit être entre 0 et 20)");
            return false;
        }
        
        this.note = nouvelleNote;
        this.dateEvaluation = LocalDateTime.now();
        return true;
    }
    
    /**
     * Vérifie si l'évaluation est complète
     */
    public boolean estComplete() {
        return note != null && 
               commentaire != null && !commentaire.trim().isEmpty() &&
               validee != null && validee;
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Double getNote() {
        return note;
    }
    
    public void setNote(Double note) {
        this.note = note;
    }
    
    public String getCommentaire() {
        return commentaire;
    }
    
    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
    
    public String getCriteres() {
        return criteres;
    }
    
    public void setCriteres(String criteres) {
        this.criteres = criteres;
    }
    
    public String getPointsForts() {
        return pointsForts;
    }
    
    public void setPointsForts(String pointsForts) {
        this.pointsForts = pointsForts;
    }
    
    public String getPointsAmeliorer() {
        return pointsAmeliorer;
    }
    
    public void setPointsAmeliorer(String pointsAmeliorer) {
        this.pointsAmeliorer = pointsAmeliorer;
    }
    
    public Boolean getValidee() {
        return validee;
    }
    
    public void setValidee(Boolean validee) {
        this.validee = validee;
    }
    
    public LocalDateTime getDateEvaluation() {
        return dateEvaluation;
    }
    
    public void setDateEvaluation(LocalDateTime dateEvaluation) {
        this.dateEvaluation = dateEvaluation;
    }
    
    public Long getProjetId() {
        return projetId;
    }
    
    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }
    
    public Long getGroupeId() {
        return groupeId;
    }
    
    public void setGroupeId(Long groupeId) {
        this.groupeId = groupeId;
    }
    
    public Long getProfesseurId() {
        return professeurId;
    }
    
    public void setProfesseurId(Long professeurId) {
        this.professeurId = professeurId;
    }
    
    @Override
    public String toString() {
        return "Evaluation{" +
                "id=" + id +
                ", note=" + note + "/20" +
                ", mention='" + getMention() + '\'' +
                ", validee=" + validee +
                ", dateEvaluation=" + dateEvaluation +
                ", projetId=" + projetId +
                ", groupeId=" + groupeId +
                '}';
    }
}
