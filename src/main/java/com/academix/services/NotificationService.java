package com.academix.services;

import com.academix.dao.NotificationDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.enums.TypeNotification;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les notifications
 */
public class NotificationService {
    
    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;
    
    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== ENVOI DE NOTIFICATIONS ==========
    
    /**
     * Envoie une notification à un utilisateur
     */
    public Notification envoyerNotification(Long destinataireId, TypeNotification type,
                                           String titre, String message, String lienAction) {
        // Vérifier que le destinataire existe
        Personne destinataire = userDAO.findById(destinataireId);
        if (destinataire == null) {
            System.out.println("❌ Destinataire non trouvé");
            return null;
        }
        
        // Créer la notification
        Notification notification = new Notification(destinataireId, type, titre, message, lienAction);
        
        // Sauvegarder
        notificationDAO.save(notification);
        
        System.out.println("🔔 Notification envoyée à " + destinataire.getNomComplet());
        return notification;
    }
    
    /**
     * Envoie une notification à plusieurs utilisateurs
     */
    public void envoyerNotificationGroupee(List<Long> destinataireIds, TypeNotification type,
                                          String titre, String message, String lienAction) {
        for (Long destinataireId : destinataireIds) {
            envoyerNotification(destinataireId, type, titre, message, lienAction);
        }
        
        System.out.println("🔔 " + destinataireIds.size() + " notifications envoyées");
    }
    
    /**
     * Notifie tous les membres d'un groupe
     */
    public void notifierGroupe(Long groupeId, TypeNotification type, String titre, String message) {
        // Cette méthode nécessiterait d'avoir accès au GroupeDAO
        // Pour l'instant, on la laisse comme exemple
        System.out.println("🔔 Notification de groupe (à implémenter avec GroupeDAO)");
    }
    
    // ========== NOTIFICATIONS PRÉDÉFINIES ==========
    
    /**
     * Notifie qu'un nouveau projet a été créé
     */
    public void notifierNouveauProjet(Long etudiantId, String titreProjet, Long projetId) {
        envoyerNotification(
            etudiantId,
            TypeNotification.NOUVEAU_PROJET,
            "Nouveau projet disponible",
            "Le projet '" + titreProjet + "' est maintenant disponible.",
            "/projets/" + projetId
        );
    }
    
    /**
     * Notifie qu'un document a été soumis
     */
    public void notifierDocumentSoumis(Long professeurId, String nomDocument, Long groupeId) {
        envoyerNotification(
            professeurId,
            TypeNotification.DOCUMENT_SOUMIS,
            "Nouveau document soumis",
            "Le document '" + nomDocument + "' a été soumis.",
            "/groupes/" + groupeId
        );
    }
    
    /**
     * Notifie qu'un feedback a été reçu
     */
    public void notifierFeedbackRecu(Long etudiantId, Long projetId) {
        envoyerNotification(
            etudiantId,
            TypeNotification.FEEDBACK_RECU,
            "Nouveau feedback disponible",
            "Votre professeur a commenté votre avancement.",
            "/projets/" + projetId
        );
    }
    
    /**
     * Notifie qu'une note a été publiée
     */
    public void notifierNotePubliee(Long etudiantId, Double note, Long projetId) {
        envoyerNotification(
            etudiantId,
            TypeNotification.NOTE_PUBLIEE,
            "Note publiée",
            "Votre projet a été évalué : " + note + "/20",
            "/projets/" + projetId
        );
    }
    
    /**
     * Notifie qu'une deadline approche
     */
    public void notifierDeadlineApproche(Long etudiantId, String titreProjet, int joursRestants) {
        envoyerNotification(
            etudiantId,
            TypeNotification.DEADLINE_APPROCHE,
            "⏰ Deadline approchant !",
            "Le projet '" + titreProjet + "' se termine dans " + joursRestants + " jour(s).",
            null
        );
    }
    
    /**
     * Notifie qu'un nouveau membre a rejoint le groupe
     */
    public void notifierMembreRejoint(Long leaderId, String nomMembre, String nomGroupe) {
        envoyerNotification(
            leaderId,
            TypeNotification.MEMBRE_REJOINT,
            "Nouveau membre",
            nomMembre + " a rejoint le groupe '" + nomGroupe + "'.",
            null
        );
    }
    
    /**
     * Notifie qu'un groupe a été assigné à un projet
     */
    public void notifierGroupeAssigne(Long etudiantId, String nomGroupe, String titreProjet) {
        envoyerNotification(
            etudiantId,
            TypeNotification.GROUPE_ASSIGNE,
            "Groupe assigné au projet",
            "Le groupe '" + nomGroupe + "' a été assigné au projet '" + titreProjet + "'.",
            null
        );
    }
    
    // ========== LECTURE ==========
    
    /**
     * Marque une notification comme lue
     */
    public boolean marquerCommeLue(Long notificationId, Long utilisateurId) {
        Notification notification = notificationDAO.findById(notificationId);
        
        if (notification == null) {
            System.out.println("❌ Notification non trouvée");
            return false;
        }
        
        // Vérifier que c'est bien le destinataire
        if (!notification.getDestinataireId().equals(utilisateurId)) {
            System.out.println("❌ Cette notification ne vous est pas destinée");
            return false;
        }
        
        notification.marquerCommeLue();
        notificationDAO.update(notification);
        
        return true;
    }
    
    /**
     * Marque toutes les notifications d'un utilisateur comme lues
     */
    public void marquerToutesCommeLues(Long utilisateurId) {
        List<Notification> notifications = notificationDAO.findByDestinataire(utilisateurId);
        
        int compteur = 0;
        for (Notification notification : notifications) {
            if (!notification.getLue()) {
                notification.marquerCommeLue();
                notificationDAO.update(notification);
                compteur++;
            }
        }
        
        System.out.println("✅ " + compteur + " notification(s) marquée(s) comme lue(s)");
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve une notification par ID
     */
    public Notification trouverParId(Long id) {
        return notificationDAO.findById(id);
    }
    
    /**
     * Liste toutes les notifications
     */
    public List<Notification> listerTous() {
        return notificationDAO.findAll();
    }
    
    /**
     * Liste les notifications d'un utilisateur
     */
    public List<Notification> listerParDestinataire(Long destinataireId) {
        return notificationDAO.findByDestinataire(destinataireId);
    }
    
    /**
     * Liste les notifications non lues d'un utilisateur
     */
    public List<Notification> listerNonLues(Long destinataireId) {
        return notificationDAO.findNonLues(destinataireId);
    }
    
    /**
     * Liste les notifications récentes (dernières 24h)
     */
    public List<Notification> listerRecentes(Long destinataireId) {
        return notificationDAO.findByDestinataire(destinataireId).stream()
                .filter(Notification::estRecente)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les notifications urgentes
     */
    public List<Notification> listerUrgentes(Long destinataireId) {
        return notificationDAO.findByDestinataire(destinataireId).stream()
                .filter(Notification::estUrgente)
                .collect(Collectors.toList());
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime une notification
     */
    public boolean supprimer(Long notificationId, Long utilisateurId) {
        Notification notification = notificationDAO.findById(notificationId);
        
        if (notification == null) {
            System.out.println("❌ Notification non trouvée");
            return false;
        }
        
        // Vérifier que c'est bien le destinataire
        if (!notification.getDestinataireId().equals(utilisateurId)) {
            System.out.println("❌ Cette notification ne vous est pas destinée");
            return false;
        }
        
        notificationDAO.delete(notificationId);
        System.out.println("✅ Notification supprimée");
        return true;
    }
    
    /**
     * Supprime toutes les notifications lues d'un utilisateur
     */
    public void supprimerLues(Long utilisateurId) {
        List<Notification> notifications = notificationDAO.findByDestinataire(utilisateurId);
        
        int compteur = 0;
        for (Notification notification : notifications) {
            if (notification.getLue()) {
                notificationDAO.delete(notification.getId());
                compteur++;
            }
        }
        
        System.out.println("✅ " + compteur + " notification(s) lue(s) supprimée(s)");
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total de notifications
     */
    public int compterNotifications() {
        return notificationDAO.count();
    }
    
    /**
     * Compte les notifications non lues d'un utilisateur
     */
    public int compterNonLues(Long destinataireId) {
        return notificationDAO.countNonLues(destinataireId);
    }
}
