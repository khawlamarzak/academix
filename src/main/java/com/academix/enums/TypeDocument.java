package com.academix.enums;

/**
 * Énumération des types de documents
 */
public enum TypeDocument {
    RAPPORT("Rapport"),
    PRESENTATION("Présentation"),
    CODE_SOURCE("Code source"),
    DOCUMENTATION("Documentation"),
    AUTRE("Autre");

    private final String libelle;

    /**
     * Constructeur
     * @param libelle Le nom du type de document
     */
    TypeDocument(String libelle) {
        this.libelle = libelle;
    }

    /**
     * Retourne le nom du type de document
     * @return Le libellé du type
     */
    public String getLibelle() {
        return libelle;
    }
}
