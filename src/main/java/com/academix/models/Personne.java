package com.academix.models;

import com.academix.enums.Role;
import java.time.LocalDate;

/**
 * Classe abstraite représentant une personne dans le système
 * Classe parent pour Administrateur, Professeur et Etudiant
 */
public abstract class Personne {
    
    // Attributs communs à toutes les personnes
    protected Long id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String password;
    protected String telephone;
    protected LocalDate dateInscription;
    protected Role role;
    
    /**
     * Constructeur par défaut
     */
    public Personne() {
        this.dateInscription = LocalDate.now();
    }
    
    /**
     * Constructeur avec paramètres de base
     */
    public Personne(String nom, String prenom, String email, Role role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.dateInscription = LocalDate.now();
    }
    
    /**
     * Retourne le nom complet (nom + prénom)
     */
    public String getNomComplet() {
        return prenom + " " + nom;
    }
    
    /**
     * Vérifie si un mot de passe correspond au mot de passe hashé
     * @param password Le mot de passe à vérifier
     * @return true si le mot de passe est correct
     */
    public boolean verifierMotDePasse(String password) {
        // Pour l'instant, comparaison simple
        // Plus tard, on utilisera BCrypt pour hasher
        return this.password != null && this.password.equals(password);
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
    
    public String getPrenom() {
        return prenom;
    }
    
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getTelephone() {
        return telephone;
    }
    
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
    
    public LocalDate getDateInscription() {
        return dateInscription;
    }
    
    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return "Personne{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", dateInscription=" + dateInscription +
                '}';
    }
}
