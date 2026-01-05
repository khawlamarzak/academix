package com.academix;

import com.academix.services.*;
import com.academix.enums.*;

/**
 * Script pour créer des notifications de test
 */
public class TestNotifications {
    
    public static void main(String[] args) {
        System.out.println("🔔 Création de notifications de test...\n");
        
        NotificationService notificationService = new NotificationService();
        
        // Notifications pour l'étudiant ID 3 (Karim)
        notificationService.envoyerNotification(
            3L,
            TypeNotification.NOUVEAU_PROJET,
            "Nouveau projet disponible",
            "Le projet 'Application Mobile' est maintenant disponible",
            "/projets/2"
        );
        
        notificationService.envoyerNotification(
            3L,
            TypeNotification.MEMBRE_REJOINT,
            "Nouveau membre",
            "Sara Amrani a rejoint votre groupe 'alpha'",
            null
        );
        
        notificationService.envoyerNotification(
            3L,
            TypeNotification.DEADLINE_APPROCHE,
            "⏰ Deadline approchant !",
            "Le projet 'Plateforme E-Learning' se termine dans 7 jours",
            null
        );
        
        notificationService.envoyerNotification(
            3L,
            TypeNotification.FEEDBACK_RECU,
            "Nouveau feedback disponible",
            "Votre professeur a commenté votre avancement",
            "/projets/1"
        );
        
        System.out.println("\n✅ 4 notifications créées pour l'étudiant Karim (ID: 3)");
        System.out.println("🎉 Tu peux maintenant tester l'interface Notifications !\n");
    }
}
