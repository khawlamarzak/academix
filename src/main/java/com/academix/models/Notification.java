package com.academix.models;

import com.academix.enums.TypeNotification;
import java.time.LocalDateTime;

/**
 * Classe représentant une notification envoyée à un utilisateur
 */
public class Notification {
    
    private Long id;
    private TypeNotification type;
    private String titre;
    private String message;
    private Boolean lue;
    private LocalDateTime dateEnvoi;
    private LocalDateTime dateLecture;
    private String lienAction; // URL ou chemin pour l'action
    
    // Relations
    private Long destinataireId; // ID de l'utilisateur destinataire
    
    /**
     * Constructeur par défaut
     */
    public Notification() {
        this.dateEnvoi = LocalDateTime.now();
        this.lue = false;
    }
    
    /**
     * Constructeur avec paramètres de base
     */
    public Notification(Long destinataireId, TypeNotification type, String titre, String message) {
        this();
        this.destinataireId = destinataireId;
        this.type = type;
        this.titre = titre;
        this.message = message;
    }
    
    /**
     * Constructeur complet
     */
    public Notification(Long destinataireId, TypeNotification type, 
                       String titre, String message, String lienAction) {
        this(destinataireId, type, titre, message);
        this.lienAction = lienAction;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Marque la notification comme lue
     */
    public void marquerCommeLue() {
        if (!lue) {
            this.lue = true;
            this.dateLecture = LocalDateTime.now();
            System.out.println("✅ Notification marquée comme lue");
        }
    }
    
    /**
     * Marque la notification comme non lue
     */
    public void marquerCommeNonLue() {
        this.lue = false;
        this.dateLecture = null;
    }
    
    /**
     * Vérifie si la notification est récente (moins de 24h)
     */
    public boolean estRecente() {
        if (dateEnvoi == null) return false;
        LocalDateTime il24h = LocalDateTime.now().minusHours(24);
        return dateEnvoi.isAfter(il24h);
    }
    
    /**
     * Vérifie si la notification est urgente
     */
    public boolean estUrgente() {
        return type == TypeNotification.DEADLINE_APPROCHE;
    }
    
    /**
     * Retourne le temps écoulé depuis l'envoi
     */
    public String getTempsEcoule() {
        if (dateEnvoi == null) return "N/A";
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(dateEnvoi, now).toMinutes();
        
        if (minutes < 1) return "À l'instant";
        if (minutes < 60) return minutes + " min";
        
        long heures = minutes / 60;
        if (heures < 24) return heures + "h";
        
        long jours = heures / 24;
        if (jours < 7) return jours + "j";
        
        long semaines = jours / 7;
        return semaines + " sem";
    }
    
    /**
     * Retourne l'icône selon le type
     */
    public String getIcone() {
        if (type == null) return "📢";
        
        switch (type) {
            case NOUVEAU_PROJET: return "📚";
            case DOCUMENT_SOUMIS: return "📄";
            case FEEDBACK_RECU: return "💬";
            case NOTE_PUBLIEE: return "⭐";
            case DEADLINE_APPROCHE: return "⏰";
            case MEMBRE_REJOINT: return "👤";
            case GROUPE_ASSIGNE: return "👥";
            default: return "📢";
        }
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public TypeNotification getType() {
        return type;
    }
    
    public void setType(TypeNotification type) {
        this.type = type;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Boolean getLue() {
        return lue;
    }
    
    public void setLue(Boolean lue) {
        this.lue = lue;
    }
    
    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }
    
    public void setDateEnvoi(LocalDateTime dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }
    
    public LocalDateTime getDateLecture() {
        return dateLecture;
    }
    
    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }
    
    public String getLienAction() {
        return lienAction;
    }
    
    public void setLienAction(String lienAction) {
        this.lienAction = lienAction;
    }
    
    public Long getDestinataireId() {
        return destinataireId;
    }
    
    public void setDestinataireId(Long destinataireId) {
        this.destinataireId = destinataireId;
    }
    
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", type=" + type +
                ", titre='" + titre + '\'' +
                ", lue=" + lue +
                ", tempsEcoule='" + getTempsEcoule() + '\'' +
                ", destinataireId=" + destinataireId +
                '}';
    }
}
