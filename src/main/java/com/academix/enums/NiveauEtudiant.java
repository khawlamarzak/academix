package com.academix.enums;

/**
 * Énumération des niveaux d'études
 */
public enum NiveauEtudiant {
    LICENCE1("Licence 1"),
    LICENCE2("Licence 2"),
    LICENCE3("Licence 3"),
    MASTER1("Master 1"),
    MASTER2("Master 2");

    private final String libelle;

    /**
     * Constructeur
     * @param libelle Le nom complet du niveau
     */
    NiveauEtudiant(String libelle) {
        this.libelle = libelle;
    }

    /**
     * Retourne le nom complet du niveau
     * @return Le libellé du niveau
     */
    public String getLibelle() {
        return libelle;
    }
}
