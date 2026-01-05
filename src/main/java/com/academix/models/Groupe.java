package com.academix.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Classe représentant un groupe d'étudiants
 */
public class Groupe {
    
    private Long id;
    private String nom;
    private String code; // Code unique pour rejoindre le groupe
    private Integer capaciteMax;
    private LocalDate dateCreation;
    
    // Relations
    private Long projetId; // ID du projet assigné
    private Long leaderId; // ID de l'étudiant leader
    private List<Long> membreIds; // IDs des étudiants membres
    
    /**
     * Constructeur par défaut
     */
    public Groupe() {
        this.dateCreation = LocalDate.now();
        this.membreIds = new ArrayList<>();
        this.code = genererCode();
    }
    
    /**
     * Constructeur avec paramètres
     */
    public Groupe(String nom, Integer capaciteMax, Long leaderId) {
        this.nom = nom;
        this.capaciteMax = capaciteMax;
        this.leaderId = leaderId;
        this.dateCreation = LocalDate.now();
        this.membreIds = new ArrayList<>();
        this.code = genererCode();
        
        // Le leader fait automatiquement partie des membres
        this.membreIds.add(leaderId);
    }
    
    /**
     * Constructeur complet
     */
    public Groupe(String nom, Integer capaciteMax, Long leaderId, Long projetId) {
        this(nom, capaciteMax, leaderId);
        this.projetId = projetId;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Génère un code unique aléatoire pour le groupe (6 caractères)
     * Format : ABC123
     */
    public static String genererCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return code.toString();
    }
    
    /**
     * Ajoute un étudiant au groupe
     * @param etudiantId L'ID de l'étudiant à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean ajouterMembre(Long etudiantId) {
        // Vérifier si le groupe n'est pas complet
        if (estComplet()) {
            System.out.println("❌ Le groupe est complet !");
            return false;
        }
        
        // Vérifier si l'étudiant n'est pas déjà membre
        if (membreIds.contains(etudiantId)) {
            System.out.println("❌ L'étudiant est déjà membre du groupe !");
            return false;
        }
        
        // Ajouter l'étudiant
        membreIds.add(etudiantId);
        System.out.println("✅ Étudiant ajouté au groupe !");
        return true;
    }
    
    /**
     * Retire un étudiant du groupe
     * @param etudiantId L'ID de l'étudiant à retirer
     * @return true si le retrait a réussi, false sinon
     */
    public boolean retirerMembre(Long etudiantId) {
        // Empêcher le retrait du leader
        if (etudiantId.equals(leaderId)) {
            System.out.println("❌ Impossible de retirer le leader du groupe !");
            return false;
        }
        
        boolean removed = membreIds.remove(etudiantId);
        if (removed) {
            System.out.println("✅ Étudiant retiré du groupe !");
        }
        return removed;
    }
    
    /**
     * Vérifie si le groupe est complet
     */
    public boolean estComplet() {
        return capaciteMax != null && membreIds.size() >= capaciteMax;
    }
    
    /**
     * Vérifie si un étudiant est membre du groupe
     */
    public boolean estMembre(Long etudiantId) {
        return membreIds.contains(etudiantId);
    }
    
    /**
     * Vérifie si un étudiant est le leader
     */
    public boolean estLeader(Long etudiantId) {
        return leaderId != null && leaderId.equals(etudiantId);
    }
    
    /**
     * Retourne le nombre de membres
     */
    public int getNombreMembres() {
        return membreIds.size();
    }
    
    /**
     * Retourne le nombre de places disponibles
     */
    public int getPlacesDisponibles() {
        if (capaciteMax == null) return 999;
        return capaciteMax - membreIds.size();
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public Integer getCapaciteMax() {
        return capaciteMax;
    }
    
    public void setCapaciteMax(Integer capaciteMax) {
        this.capaciteMax = capaciteMax;
    }
    
    public LocalDate getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public Long getProjetId() {
        return projetId;
    }
    
    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }
    
    public Long getLeaderId() {
        return leaderId;
    }
    
    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }
    
    public List<Long> getMembreIds() {
        return membreIds;
    }
    
    public void setMembreIds(List<Long> membreIds) {
        this.membreIds = membreIds;
    }
    
    @Override
    public String toString() {
        return "Groupe{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", code='" + code + '\'' +
                ", capaciteMax=" + capaciteMax +
                ", nombreMembres=" + membreIds.size() +
                ", placesDisponibles=" + getPlacesDisponibles() +
                ", projetId=" + projetId +
                ", leaderId=" + leaderId +
                '}';
    }
}
