package com.academix.enums;

/**
 * Énumération des statuts possibles d'un projet
 */
public enum StatutProjet {
    EN_ATTENTE("En attente d'assignation"),
    EN_COURS("En cours"),
    TERMINE("Terminé"),
    EVALUE("Évalué"),
    ARCHIVE("Archivé");

    private final String libelle;

    /**
     * Constructeur
     * @param libelle La description du statut
     */
    StatutProjet(String libelle) {
        this.libelle = libelle;
    }

    /**
     * Retourne la description du statut
     * @return Le libellé du statut
     */
    public String getLibelle() {
        return libelle;
    }
}
