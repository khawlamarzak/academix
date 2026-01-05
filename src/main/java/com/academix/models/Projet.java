package com.academix.models;

import com.academix.enums.NiveauEtudiant;
import com.academix.enums.StatutProjet;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un projet académique
 */
public class Projet {
    
    private Long id;
    private String titre;
    private String sujet;
    private String description;
    private String cahierDesCharges;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateCreation;
    private Integer capaciteGroupes;
    private Integer tailleMinGroupe;
    private Integer tailleMaxGroupe;
    private NiveauEtudiant niveau;
    private StatutProjet statut;
    private Double note;
    private String commentaires;
    
    // Relations
    private Long encadrantId;
    private List<Long> groupeIds;
    
    /**
     * Constructeur par défaut
     */
    public Projet() {
        this.dateCreation = LocalDate.now();
        this.statut = StatutProjet.EN_ATTENTE;
        this.groupeIds = new ArrayList<>();
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Vérifie si le projet est en cours
     */
    public boolean estEnCours() {
        return statut == StatutProjet.EN_COURS;
    }
    
    /**
     * Vérifie si le projet est terminé
     */
    public boolean estTermine() {
        return statut == StatutProjet.TERMINE || statut == StatutProjet.EVALUE || statut == StatutProjet.ARCHIVE;
    }
    
    /**
     * Vérifie si le projet est disponible pour de nouveaux groupes
     */
    public boolean estDisponible() {
        if (statut != StatutProjet.EN_ATTENTE && statut != StatutProjet.EN_COURS) {
            return false;
        }
        
        if (capaciteGroupes == null || groupeIds == null) {
            return false;
        }
        
        return groupeIds.size() < capaciteGroupes;
    }
    
    /**
     * Démarre le projet (passe en EN_COURS)
     */
    public void demarrer() {
        if (statut == StatutProjet.EN_ATTENTE) {
            this.statut = StatutProjet.EN_COURS;
            System.out.println("✅ Projet démarré : " + titre);
        }
    }
    
    /**
     * Termine le projet
     */
    public void terminer() {
        if (statut == StatutProjet.EN_COURS) {
            this.statut = StatutProjet.TERMINE;
            System.out.println("✅ Projet terminé : " + titre);
        }
    }
    
    /**
     * Évalue le projet
     */
    public void evaluer(Double note, String commentaires) {
        if (note != null && note >= 0 && note <= 20) {
            this.note = note;
            this.commentaires = commentaires;
            this.statut = StatutProjet.EVALUE;
            System.out.println("✅ Projet évalué : " + titre + " - Note : " + note + "/20");
        } else {
            System.out.println("❌ Note invalide (doit être entre 0 et 20)");
        }
    }
    
    /**
     * Ajoute un groupe au projet
     */
    public void ajouterGroupe(Long groupeId) {
        if (groupeIds == null) {
            groupeIds = new ArrayList<>();
        }
        
        if (!groupeIds.contains(groupeId)) {
            groupeIds.add(groupeId);
            System.out.println("✅ Groupe ajouté au projet : " + titre);
            
            // Si c'est le premier groupe, démarrer le projet
            if (groupeIds.size() == 1 && statut == StatutProjet.EN_ATTENTE) {
                demarrer();
            }
        }
    }
    
    /**
     * Retire un groupe du projet
     */
    public void retirerGroupe(Long groupeId) {
        if (groupeIds != null && groupeIds.contains(groupeId)) {
            groupeIds.remove(groupeId);
            System.out.println("✅ Groupe retiré du projet : " + titre);
        }
    }
    
    /**
     * Retourne le nombre de groupes assignés
     */
    public int getNombreGroupes() {
        return groupeIds != null ? groupeIds.size() : 0;
    }
    
    /**
     * Retourne le nombre de places disponibles
     */
    public int getPlacesDisponibles() {
        if (capaciteGroupes == null) return 0;
        return capaciteGroupes - getNombreGroupes();
    }
    
    /**
     * Calcule le nombre de jours restants jusqu'à la fin
     */
    public long getJoursRestants() {
        if (dateFin == null) return 0;
        LocalDate aujourdhui = LocalDate.now();
        return ChronoUnit.DAYS.between(aujourdhui, dateFin);
    }
    
    /**
     * Vérifie si la deadline approche (moins de 7 jours)
     */
    public boolean deadlineApproche() {
        long joursRestants = getJoursRestants();
        return joursRestants >= 0 && joursRestants <= 7;
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getSujet() {
        return sujet;
    }
    
    public void setSujet(String sujet) {
        this.sujet = sujet;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCahierDesCharges() {
        return cahierDesCharges;
    }
    
    public void setCahierDesCharges(String cahierDesCharges) {
        this.cahierDesCharges = cahierDesCharges;
    }
    
    public LocalDate getDateDebut() {
        return dateDebut;
    }
    
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }
    
    public LocalDate getDateFin() {
        return dateFin;
    }
    
    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }
    
    public LocalDate getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public Integer getCapaciteGroupes() {
        return capaciteGroupes;
    }
    
    public void setCapaciteGroupes(Integer capaciteGroupes) {
        this.capaciteGroupes = capaciteGroupes;
    }
    
    public Integer getTailleMinGroupe() {
        return tailleMinGroupe;
    }
    
    public void setTailleMinGroupe(Integer tailleMinGroupe) {
        this.tailleMinGroupe = tailleMinGroupe;
    }
    
    public Integer getTailleMaxGroupe() {
        return tailleMaxGroupe;
    }
    
    public void setTailleMaxGroupe(Integer tailleMaxGroupe) {
        this.tailleMaxGroupe = tailleMaxGroupe;
    }
    
    public NiveauEtudiant getNiveau() {
        return niveau;
    }
    
    public void setNiveau(NiveauEtudiant niveau) {
        this.niveau = niveau;
    }
    
    public StatutProjet getStatut() {
        return statut;
    }
    
    public void setStatut(StatutProjet statut) {
        this.statut = statut;
    }
    
    public Double getNote() {
        return note;
    }
    
    public void setNote(Double note) {
        this.note = note;
    }
    
    public String getCommentaires() {
        return commentaires;
    }
    
    public void setCommentaires(String commentaires) {
        this.commentaires = commentaires;
    }
    
    public Long getEncadrantId() {
        return encadrantId;
    }
    
    public void setEncadrantId(Long encadrantId) {
        this.encadrantId = encadrantId;
    }
    
    public List<Long> getGroupeIds() {
        return groupeIds;
    }
    
    public void setGroupeIds(List<Long> groupeIds) {
        this.groupeIds = groupeIds;
    }
    
    @Override
    public String toString() {
        return "Projet{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", niveau=" + niveau +
                ", statut=" + statut +
                ", capacite=" + capaciteGroupes +
                ", groupes=" + getNombreGroupes() +
                ", joursRestants=" + getJoursRestants() +
                '}';
    }
}
