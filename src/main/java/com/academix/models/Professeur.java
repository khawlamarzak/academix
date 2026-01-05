package com.academix.models;

import com.academix.enums.Role;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un professeur/encadrant
 * Hérite de Personne
 */
public class Professeur extends Personne {
    
    private String specialisation;
    private String departement;
    private List<Long> projetIds; // IDs des projets encadrés
    
    /**
     * Constructeur par défaut
     */
    public Professeur() {
        super();
        this.role = Role.PROFESSEUR;
        this.projetIds = new ArrayList<>();
    }
    
    /**
     * Constructeur avec paramètres
     */
    public Professeur(String nom, String prenom, String email, String specialisation) {
        super(nom, prenom, email, Role.PROFESSEUR);
        this.specialisation = specialisation;
        this.projetIds = new ArrayList<>();
    }
    
    /**
     * Constructeur complet
     */
    public Professeur(String nom, String prenom, String email, 
                     String specialisation, String departement) {
        super(nom, prenom, email, Role.PROFESSEUR);
        this.specialisation = specialisation;
        this.departement = departement;
        this.projetIds = new ArrayList<>();
    }
    
    // ========== MÉTHODES SPÉCIFIQUES ==========
    
    /**
     * Ajoute un projet à la liste des projets encadrés
     */
    public void ajouterProjet(Long projetId) {
        if (!projetIds.contains(projetId)) {
            projetIds.add(projetId);
        }
    }
    
    /**
     * Retire un projet de la liste
     */
    public void retirerProjet(Long projetId) {
        projetIds.remove(projetId);
    }
    
    /**
     * Retourne le nombre de projets encadrés
     */
    public int getNombreProjets() {
        return projetIds.size();
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public String getSpecialisation() {
        return specialisation;
    }
    
    public void setSpecialisation(String specialisation) {
        this.specialisation = specialisation;
    }
    
    public String getDepartement() {
        return departement;
    }
    
    public void setDepartement(String departement) {
        this.departement = departement;
    }
    
    public List<Long> getProjetIds() {
        return projetIds;
    }
    
    public void setProjetIds(List<Long> projetIds) {
        this.projetIds = projetIds;
    }
    
    @Override
    public String toString() {
        return "Professeur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", specialisation='" + specialisation + '\'' +
                ", departement='" + departement + '\'' +
                ", nombreProjets=" + projetIds.size() +
                '}';
    }
}
