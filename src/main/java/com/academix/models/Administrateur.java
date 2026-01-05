package com.academix.models;

import com.academix.enums.Role;


public class Administrateur extends Personne {
    
    private String permissions;
    
    /**
     * Constructeur par défaut
     */
    public Administrateur() {
        super();
        this.role = Role.ADMINISTRATEUR;
    }
    
    /**
     * Constructeur avec paramètres
     */
    public Administrateur(String nom, String prenom, String email) {
        super(nom, prenom, email, Role.ADMINISTRATEUR);
        this.permissions = "ALL"; // Par défaut, tous les droits
    }
    
    /**
     * Constructeur complet
     */
    public Administrateur(String nom, String prenom, String email, String permissions) {
        super(nom, prenom, email, Role.ADMINISTRATEUR);
        this.permissions = permissions;
    }
    
    
    
    /**
     * Vérifie si l'administrateur a une permission spécifique
     */
    public boolean aPermission(String permission) {
        return permissions != null && 
               (permissions.equals("ALL") || permissions.contains(permission));
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public String getPermissions() {
        return permissions;
    }
    
    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }
    
    @Override
    public String toString() {
        return "Administrateur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", permissions='" + permissions + '\'' +
                '}';
    }
}
