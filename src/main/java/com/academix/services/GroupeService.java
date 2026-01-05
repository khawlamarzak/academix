package com.academix.services;

import com.academix.dao.GroupeDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les groupes
 */
public class GroupeService {
    
    private final GroupeDAO groupeDAO;
    private final UserDAO userDAO;
    
    public GroupeService() {
        this.groupeDAO = new GroupeDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== CRÉATION ==========
    
    /**
     * Crée un nouveau groupe
     */
    public Groupe creerGroupe(String nom, int capaciteMax, Long leaderId, Long projetId) {
        // Validations
        if (nom == null || nom.trim().isEmpty()) {
            System.out.println("❌ Le nom du groupe est obligatoire");
            return null;
        }
        
        if (capaciteMax < 2) {
            System.out.println("❌ Un groupe doit contenir au moins 2 membres");
            return null;
        }
        
        // Vérifier que le leader existe et est un étudiant
        Personne leader = userDAO.findById(leaderId);
        if (leader == null || !(leader instanceof Etudiant)) {
            System.out.println("❌ Le leader doit être un étudiant valide");
            return null;
        }
        
        // Vérifier que l'étudiant n'est pas déjà dans un autre groupe pour ce projet
        Etudiant etudiant = (Etudiant) leader;
        if (etudiant.getGroupeIds() != null && !etudiant.getGroupeIds().isEmpty()) {
            // Vérifier si un de ses groupes est pour le même projet
            for (Long groupeId : etudiant.getGroupeIds()) {
                Groupe g = groupeDAO.findById(groupeId);
                if (g != null && g.getProjetId().equals(projetId)) {
                    System.out.println("❌ L'étudiant est déjà dans un groupe pour ce projet");
                    return null;
                }
            }
        }
        
        // Créer le groupe
        Groupe groupe = new Groupe(nom, capaciteMax, leaderId);
        groupe.setProjetId(projetId);
        
        // Sauvegarder
        groupeDAO.save(groupe);
        
        // Ajouter le groupe à l'étudiant
        etudiant.ajouterGroupe(groupe.getId());
        userDAO.update(etudiant);
        
        System.out.println("✅ Groupe créé : " + groupe.getNom() + " (Code: " + groupe.getCode() + ")");
        return groupe;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve un groupe par ID
     */
    public Groupe trouverParId(Long id) {
        return groupeDAO.findById(id);
    }
    
    /**
     * Trouve un groupe par code
     */
    public Groupe trouverParCode(String code) {
        return groupeDAO.findByCode(code);
    }
    
    /**
     * Liste tous les groupes
     */
    public List<Groupe> listerTous() {
        return groupeDAO.findAll();
    }
    
    /**
     * Liste les groupes d'un projet
     */
    public List<Groupe> listerParProjet(Long projetId) {
        return groupeDAO.findByProjet(projetId);
    }
    
    /**
     * Liste les groupes où un étudiant est membre
     */
    public List<Groupe> listerGroupesEtudiant(Long etudiantId) {
        return groupeDAO.findAll().stream()
                .filter(g -> g.estMembre(etudiantId))
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les groupes non complets
     */
    public List<Groupe> listerGroupesDisponibles() {
        return groupeDAO.findAll().stream()
                .filter(g -> !g.estComplet())
                .collect(Collectors.toList());
    }
    
    // ========== GESTION DES MEMBRES ==========
    
    /**
     * Ajoute un membre à un groupe (via code)
     */
    public boolean rejoindreParCode(String code, Long etudiantId) {
        // Trouver le groupe
        Groupe groupe = groupeDAO.findByCode(code);
        
        if (groupe == null) {
            System.out.println("❌ Code de groupe invalide");
            return false;
        }
        
        return ajouterMembre(groupe.getId(), etudiantId);
    }
    
    /**
     * Ajoute un membre à un groupe
     */
    public boolean ajouterMembre(Long groupeId, Long etudiantId) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return false;
        }
        
        if (groupe.estComplet()) {
            System.out.println("❌ Le groupe est complet");
            return false;
        }
        
        // Vérifier que c'est un étudiant
        Personne personne = userDAO.findById(etudiantId);
        if (personne == null || !(personne instanceof Etudiant)) {
            System.out.println("❌ Seuls les étudiants peuvent rejoindre un groupe");
            return false;
        }
        
        Etudiant etudiant = (Etudiant) personne;
        
        // Vérifier qu'il n'est pas déjà dans ce groupe
        if (groupe.estMembre(etudiantId)) {
            System.out.println("❌ L'étudiant est déjà dans ce groupe");
            return false;
        }
        
        // Vérifier qu'il n'est pas dans un autre groupe pour le même projet
        if (etudiant.getGroupeIds() != null) {
            for (Long gId : etudiant.getGroupeIds()) {
                Groupe g = groupeDAO.findById(gId);
                if (g != null && g.getProjetId().equals(groupe.getProjetId())) {
                    System.out.println("❌ L'étudiant est déjà dans un autre groupe pour ce projet");
                    return false;
                }
            }
        }
        
        // Ajouter le membre
        groupe.ajouterMembre(etudiantId);
        groupeDAO.update(groupe);
        
        // Ajouter le groupe à l'étudiant
        etudiant.ajouterGroupe(groupeId);
        userDAO.update(etudiant);
        
        System.out.println("✅ " + etudiant.getNomComplet() + " a rejoint le groupe : " + groupe.getNom());
        return true;
    }
    
    /**
     * Retire un membre d'un groupe
     */
    public boolean retirerMembre(Long groupeId, Long etudiantId) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return false;
        }
        
        // Ne pas retirer le leader
        if (groupe.estLeader(etudiantId)) {
            System.out.println("❌ Impossible de retirer le leader du groupe");
            return false;
        }
        
        if (!groupe.estMembre(etudiantId)) {
            System.out.println("❌ L'étudiant n'est pas membre de ce groupe");
            return false;
        }
        
        // Retirer le membre
        groupe.retirerMembre(etudiantId);
        groupeDAO.update(groupe);
        
        // Retirer le groupe de l'étudiant
        Personne personne = userDAO.findById(etudiantId);
        if (personne instanceof Etudiant) {
            Etudiant etudiant = (Etudiant) personne;
            etudiant.retirerGroupe(groupeId);
            userDAO.update(etudiant);
        }
        
        System.out.println("✅ Membre retiré du groupe : " + groupe.getNom());
        return true;
    }
    
    /**
     * Change le leader d'un groupe
     */
    public boolean changerLeader(Long groupeId, Long nouveauLeaderId) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return false;
        }
        
        if (!groupe.estMembre(nouveauLeaderId)) {
            System.out.println("❌ Le nouveau leader doit être membre du groupe");
            return false;
        }
        
        groupe.setLeaderId(nouveauLeaderId);
        groupeDAO.update(groupe);
        
        System.out.println("✅ Leader du groupe modifié");
        return true;
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Modifie les informations d'un groupe
     */
    public void mettreAJour(Groupe groupe) {
        groupeDAO.update(groupe);
        System.out.println("✅ Groupe mis à jour : " + groupe.getNom());
    }
    
    /**
     * Modifie le nom d'un groupe
     */
    public boolean modifierNom(Long groupeId, String nouveauNom) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return false;
        }
        
        groupe.setNom(nouveauNom);
        groupeDAO.update(groupe);
        
        System.out.println("✅ Nom du groupe modifié : " + nouveauNom);
        return true;
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime un groupe
     */
    public void supprimer(Long groupeId) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe != null) {
            // Retirer le groupe de tous les membres
            for (Long membreId : groupe.getMembreIds()) {
                Personne personne = userDAO.findById(membreId);
                if (personne instanceof Etudiant) {
                    Etudiant etudiant = (Etudiant) personne;
                    etudiant.retirerGroupe(groupeId);
                    userDAO.update(etudiant);
                }
            }
        }
        
        groupeDAO.delete(groupeId);
        System.out.println("✅ Groupe supprimé (ID: " + groupeId + ")");
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total de groupes
     */
    public int compterGroupes() {
        return groupeDAO.count();
    }
    
    /**
     * Obtient la liste des membres d'un groupe avec leurs détails
     */
    public List<Etudiant> obtenirMembres(Long groupeId) {
        Groupe groupe = groupeDAO.findById(groupeId);
        
        if (groupe == null) {
            return List.of();
        }
        
        return groupe.getMembreIds().stream()
                .map(userDAO::findById)
                .filter(p -> p instanceof Etudiant)
                .map(p -> (Etudiant) p)
                .collect(Collectors.toList());
    }
}
