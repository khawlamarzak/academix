package com.academix;

import com.academix.services.*;
import com.academix.dao.*;
import com.academix.models.*;

/**
 * Script pour créer une évaluation de test
 */
public class TestEvaluation {
    
    public static void main(String[] args) {
        System.out.println("⭐ Création d'une évaluation de test...\n");
        
        EvaluationService evaluationService = new EvaluationService();
        GroupeDAO groupeDAO = new GroupeDAO();
        
        // Obtenir le groupe "alpha" (ID: 1)
        Groupe groupe = groupeDAO.findById(1L);
        
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return;
        }
        
        System.out.println("👥 Groupe trouvé : " + groupe.getNom());
        System.out.println("📚 Projet ID : " + groupe.getProjetId());
        
        // CORRECTION : Utiliser l'ID du professeur (ID: 2)
        Evaluation evaluation = evaluationService.creerEvaluation(
            groupe.getId(),              // groupeId
            groupe.getProjetId(),        // projetId
            2L,                          // evaluateurId (PROFESSEUR ID: 2)
            16.5,                        // note
            "Excellent travail ! Le projet est bien structuré et les fonctionnalités sont complètes.",
            "",                          // criteres
            "Très bon projet, continuez ainsi !"  // commentaire
        );
        
        if (evaluation != null) {
            System.out.println("\n✅ Évaluation créée avec succès !");
            System.out.println("   Note : " + evaluation.getNote() + "/20");
            System.out.println("   Mention : " + evaluation.getMention());
            
            // Valider l'évaluation
            boolean validee = evaluationService.valider(evaluation.getId(), 2L);
            
            if (validee) {
                System.out.println("   Statut : Validée ✓");
            }
        } else {
            System.out.println("\n❌ Erreur lors de la création de l'évaluation");
        }
        
        System.out.println("\n🎉 Tu peux maintenant consulter ton évaluation dans l'interface !\n");
    }
}
