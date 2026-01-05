package com.academix.enums;

/**
 * Énumération des types de notifications
 */
public enum TypeNotification {
    NOUVEAU_PROJET("Nouveau projet assigné"),
    DOCUMENT_SOUMIS("Document soumis"),
    FEEDBACK_RECU("Feedback reçu"),
    NOTE_PUBLIEE("Note publiée"),
    DEADLINE_APPROCHE("Date limite approchant"),
    MEMBRE_REJOINT("Membre a rejoint le groupe"),
    GROUPE_ASSIGNE("Groupe assigné au projet");

    private final String libelle;

    /**
     * Constructeur
     * @param libelle La description de la notification
     */
    TypeNotification(String libelle) {
        this.libelle = libelle;
    }

    /**
     * Retourne la description de la notification
     * @return Le libellé de la notification
     */
    public String getLibelle() {
        return libelle;
    }
}
