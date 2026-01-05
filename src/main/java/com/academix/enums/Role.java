package com.academix.enums;

/**
 * Énumération des rôles possibles dans l'application
 */
public enum Role {
    ADMINISTRATEUR("Administrateur"),
    PROFESSEUR("Professeur"),
    ETUDIANT("Étudiant");

    private final String libelle;

    /**
     * Constructeur
     * @param libelle Le nom complet du rôle
     */
    Role(String libelle) {
        this.libelle = libelle;
    }

    /**
     * Retourne le nom complet du rôle
     * @return Le libellé du rôle
     */
    public String getLibelle() {
        return libelle;
    }
}
