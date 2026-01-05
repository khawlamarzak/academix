package com.academix.services;

import com.academix.dao.SuiviAvancementDAO;
import com.academix.dao.GroupeDAO;
import com.academix.dao.ProjetDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer le suivi de l'avancement des projets
 */
public class SuiviAvancementService {
    
    private final SuiviAvancementDAO suiviDAO;
    private final GroupeDAO groupeDAO;
    private final ProjetDAO projetDAO;
    private final UserDAO userDAO;
    
    public SuiviAvancementService() {
        this.suiviDAO = new SuiviAvancementDAO();
        this.groupeDAO = new GroupeDAO();
        this.projetDAO = new ProjetDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== CRÉATION ==========
    
    /**
     * Enregistre un nouveau suivi d'avancement
     */
    public SuiviAvancement enregistrerSuivi(Long groupeId, Long projetId, Integer pourcentage,
                                           String tachesEffectuees, String tachesEnCours,
                                           String obstacles, String commentairesEtudiant,
                                           Long etudiantId) {
        // Validations
        if (groupeId == null || projetId == null) {
            System.out.println("❌ Groupe et projet obligatoires");
            return null;
        }
        
        if (pourcentage == null || pourcentage < 0 || pourcentage > 100) {
            System.out.println("❌ Le pourcentage doit être entre 0 et 100");
            return null;
        }
        
        // Vérifier que le groupe existe
        Groupe groupe = groupeDAO.findById(groupeId);
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return null;
        }
        
        // Vérifier que l'étudiant est membre du groupe
        if (!groupe.estMembre(etudiantId)) {
            System.out.println("❌ Seuls les membres du groupe peuvent enregistrer l'avancement");
            return null;
        }
        
        // Créer le suivi
        SuiviAvancement suivi = new SuiviAvancement(groupeId, projetId, pourcentage);
        suivi.setTachesEffectuees(tachesEffectuees);
        suivi.setTachesEnCours(tachesEnCours);
        suivi.setObstacles(obstacles);
        suivi.setCommentairesEtudiant(commentairesEtudiant);
        
        // Sauvegarder
        suiviDAO.save(suivi);
        
        System.out.println("✅ Suivi d'avancement enregistré : " + pourcentage + "% (" + suivi.getNiveauProgression() + ")");
        return suivi;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve un suivi par ID
     */
    public SuiviAvancement trouverParId(Long id) {
        return suiviDAO.findById(id);
    }
    
    /**
     * Liste tous les suivis
     */
    public List<SuiviAvancement> listerTous() {
        return suiviDAO.findAll();
    }
    
    /**
     * Liste les suivis d'un groupe (historique)
     */
    public List<SuiviAvancement> listerParGroupe(Long groupeId) {
        return suiviDAO.findByGroupe(groupeId);
    }
    
    /**
     * Liste les suivis d'un projet
     */
    public List<SuiviAvancement> listerParProjet(Long projetId) {
        return suiviDAO.findByProjet(projetId);
    }
    
    /**
     * Obtient le dernier suivi d'un groupe
     */
    public SuiviAvancement obtenirDernierSuivi(Long groupeId) {
        List<SuiviAvancement> suivis = suiviDAO.findByGroupe(groupeId);
        
        if (suivis.isEmpty()) {
            return null;
        }
        
        // Retourner le plus récent
        return suivis.stream()
                .max((s1, s2) -> s1.getDateSuivi().compareTo(s2.getDateSuivi()))
                .orElse(null);
    }
    
    /**
     * Liste les groupes en retard (pourcentage < seuil)
     */
    public List<SuiviAvancement> listerGroupesEnRetard(int seuilMinimum) {
        return suiviDAO.findAll().stream()
                .filter(s -> s.estEnRetard(seuilMinimum))
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les groupes avec obstacles
     */
    public List<SuiviAvancement> listerGroupesAvecObstacles() {
        return suiviDAO.findAll().stream()
                .filter(SuiviAvancement::aObstacles)
                .collect(Collectors.toList());
    }
    
    // ========== FEEDBACK PROFESSEUR ==========
    
    /**
     * Ajoute un feedback du professeur
     */
    public boolean ajouterFeedback(Long suiviId, String feedback, Long professeurId) {
        SuiviAvancement suivi = suiviDAO.findById(suiviId);
        
        if (suivi == null) {
            System.out.println("❌ Suivi non trouvé");
            return false;
        }
        
        // Vérifier que c'est bien un professeur
        Personne personne = userDAO.findById(professeurId);
        if (!(personne instanceof Professeur)) {
            System.out.println("❌ Seul un professeur peut donner du feedback");
            return false;
        }
        
        // Vérifier que le professeur encadre ce projet
        Projet projet = projetDAO.findById(suivi.getProjetId());
        if (projet == null || !projet.getEncadrantId().equals(professeurId)) {
            System.out.println("❌ Vous n'encadrez pas ce projet");
            return false;
        }
        
        suivi.ajouterFeedback(feedback);
        suiviDAO.update(suivi);
        
        System.out.println("✅ Feedback ajouté au suivi");
        return true;
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Met à jour le pourcentage
     */
    public boolean mettreAJourPourcentage(Long suiviId, Integer nouveauPourcentage, Long etudiantId) {
        SuiviAvancement suivi = suiviDAO.findById(suiviId);
        
        if (suivi == null) {
            System.out.println("❌ Suivi non trouvé");
            return false;
        }
        
        // Vérifier les permissions
        Groupe groupe = groupeDAO.findById(suivi.getGroupeId());
        if (groupe == null || !groupe.estMembre(etudiantId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à modifier ce suivi");
            return false;
        }
        
        suivi.mettreAJourPourcentage(nouveauPourcentage);
        suiviDAO.update(suivi);
        
        System.out.println("✅ Pourcentage mis à jour : " + nouveauPourcentage + "%");
        return true;
    }
    
    /**
     * Modifie les informations d'un suivi
     */
    public void mettreAJour(SuiviAvancement suivi) {
        suiviDAO.update(suivi);
        System.out.println("✅ Suivi mis à jour");
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime un suivi
     */
    public boolean supprimer(Long suiviId, Long utilisateurId) {
        SuiviAvancement suivi = suiviDAO.findById(suiviId);
        
        if (suivi == null) {
            System.out.println("❌ Suivi non trouvé");
            return false;
        }
        
        // Vérifier les permissions (leader du groupe)
        Groupe groupe = groupeDAO.findById(suivi.getGroupeId());
        if (groupe == null || !groupe.estLeader(utilisateurId)) {
            System.out.println("❌ Seul le leader du groupe peut supprimer un suivi");
            return false;
        }
        
        suiviDAO.delete(suiviId);
        System.out.println("✅ Suivi supprimé");
        return true;
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total de suivis
     */
    public int compterSuivis() {
        return suiviDAO.count();
    }
    
    /**
     * Calcule le pourcentage moyen d'avancement pour un projet
     */
    public double calculerPourcentageMoyen(Long projetId) {
        List<SuiviAvancement> suivis = suiviDAO.findByProjet(projetId);
        
        if (suivis.isEmpty()) {
            return 0.0;
        }
        
        return suivis.stream()
                .filter(s -> s.getPourcentage() != null)
                .mapToInt(SuiviAvancement::getPourcentage)
                .average()
                .orElse(0.0);
    }
}
