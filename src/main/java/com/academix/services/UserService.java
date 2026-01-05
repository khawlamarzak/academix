package com.academix.services;

import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.enums.Role;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import com.academix.enums.NiveauEtudiant;
/**
 * Service pour gérer les utilisateurs
 */
public class UserService {
    
    private final UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    // ========== AUTHENTIFICATION ==========
    
    /**
     * Authentifie un utilisateur avec email et mot de passe
     * @return L'utilisateur si authentifié, null sinon
     */
    public Personne authentifier(String email, String password) {
        // Validation des entrées
        if (email == null || email.trim().isEmpty()) {
            System.out.println("❌ Email vide");
            return null;
        }
        
        if (password == null || password.trim().isEmpty()) {
            System.out.println("❌ Mot de passe vide");
            return null;
        }
        
        // Rechercher l'utilisateur
        Personne utilisateur = userDAO.findByEmail(email.trim());
        
        if (utilisateur == null) {
            System.out.println("❌ Utilisateur non trouvé : " + email);
            return null;
        }
        
        // Vérifier le mot de passe
        if (!utilisateur.verifierMotDePasse(password)) {
            System.out.println("❌ Mot de passe incorrect pour : " + email);
            return null;
        }
        
        System.out.println("✅ Authentification réussie : " + utilisateur.getNomComplet());
        return utilisateur;
    }
    
    // ========== CRÉATION D'UTILISATEURS ==========
    
    /**
     * Crée un nouvel administrateur
     */
    public Administrateur creerAdministrateur(String nom, String prenom, String email, 
                                             String password, String telephone) {
        // Validation
        if (!validerEmail(email)) {
            System.out.println("❌ Email invalide : " + email);
            return null;
        }
        
        if (emailExiste(email)) {
            System.out.println("❌ Email déjà utilisé : " + email);
            return null;
        }
        
        if (!validerMotDePasse(password)) {
            System.out.println("❌ Mot de passe trop faible (min 6 caractères)");
            return null;
        }
        
        // Créer l'administrateur
        Administrateur admin = new Administrateur(nom, prenom, email);
        admin.setPassword(password);
        admin.setTelephone(telephone);
        
        // Sauvegarder
        userDAO.save(admin);
        
        System.out.println("✅ Administrateur créé : " + admin.getNomComplet());
        return admin;
    }
    
    /**
     * Crée un nouveau professeur
     */
    public Professeur creerProfesseur(String nom, String prenom, String email,
                                     String password, String telephone,
                                     String specialisation, String departement) {
        // Validation
        if (!validerEmail(email)) {
            System.out.println("❌ Email invalide : " + email);
            return null;
        }
        
        if (emailExiste(email)) {
            System.out.println("❌ Email déjà utilisé : " + email);
            return null;
        }
        
        if (!validerMotDePasse(password)) {
            System.out.println("❌ Mot de passe trop faible (min 6 caractères)");
            return null;
        }
        
        // Créer le professeur
        Professeur prof = new Professeur(nom, prenom, email, specialisation, departement);
        prof.setPassword(password);
        prof.setTelephone(telephone);
        
        // Sauvegarder
        userDAO.save(prof);
        
        System.out.println("✅ Professeur créé : " + prof.getNomComplet());
        return prof;
    }
    
    /**
     * Crée un nouvel étudiant
     */
    public Etudiant creerEtudiant(String nom, String prenom, String email,
                                 String password, String telephone,
                                 String matricule, com.academix.enums.NiveauEtudiant niveau,
                                 String filiere, String specialite) {
        // Validation
        if (!validerEmail(email)) {
            System.out.println("❌ Email invalide : " + email);
            return null;
        }
        
        if (emailExiste(email)) {
            System.out.println("❌ Email déjà utilisé : " + email);
            return null;
        }
        
        if (matriculeExiste(matricule)) {
            System.out.println("❌ Matricule déjà utilisé : " + matricule);
            return null;
        }
        
        if (!validerMotDePasse(password)) {
            System.out.println("❌ Mot de passe trop faible (min 6 caractères)");
            return null;
        }
        
        // Créer l'étudiant
        Etudiant etudiant = new Etudiant(nom, prenom, email, matricule, niveau, filiere, specialite);
        etudiant.setPassword(password);
        etudiant.setTelephone(telephone);
        
        // Sauvegarder
        userDAO.save(etudiant);
        
        System.out.println("✅ Étudiant créé : " + etudiant.getNomComplet());
        return etudiant;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve un utilisateur par ID
     */
    public Personne trouverParId(Long id) {
        return userDAO.findById(id);
    }
    
    /**
     * Trouve un utilisateur par email
     */
    public Personne trouverParEmail(String email) {
        return userDAO.findByEmail(email);
    }
    
    /**
     * Liste tous les utilisateurs
     */
    public List<Personne> listerTous() {
        return userDAO.findAll();
    }
    
    /**
     * Liste tous les administrateurs
     */
    public List<Administrateur> listerAdministrateurs() {
        return userDAO.findByRole(Role.ADMINISTRATEUR).stream()
                .filter(p -> p instanceof Administrateur)
                .map(p -> (Administrateur) p)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste tous les professeurs
     */
    public List<Professeur> listerProfesseurs() {
        return userDAO.findByRole(Role.PROFESSEUR).stream()
                .filter(p -> p instanceof Professeur)
                .map(p -> (Professeur) p)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste tous les étudiants
     */
    public List<Etudiant> listerEtudiants() {
        return userDAO.findByRole(Role.ETUDIANT).stream()
                .filter(p -> p instanceof Etudiant)
                .map(p -> (Etudiant) p)
                .collect(Collectors.toList());
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Modifie le mot de passe d'un utilisateur
     */
    public boolean changerMotDePasse(Long userId, String ancienPassword, String nouveauPassword) {
        Personne utilisateur = userDAO.findById(userId);
        
        if (utilisateur == null) {
            System.out.println("❌ Utilisateur non trouvé");
            return false;
        }
        
        if (!utilisateur.verifierMotDePasse(ancienPassword)) {
            System.out.println("❌ Ancien mot de passe incorrect");
            return false;
        }
        
        if (!validerMotDePasse(nouveauPassword)) {
            System.out.println("❌ Nouveau mot de passe trop faible");
            return false;
        }
        
        utilisateur.setPassword(nouveauPassword);
        userDAO.update(utilisateur);
        
        System.out.println("✅ Mot de passe modifié pour : " + utilisateur.getNomComplet());
        return true;
    }
    
    /**
     * Met à jour les informations d'un utilisateur
     */
    public void mettreAJour(Personne utilisateur) {
        userDAO.update(utilisateur);
        System.out.println("✅ Utilisateur mis à jour : " + utilisateur.getNomComplet());
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime un utilisateur
     */
    public void supprimer(Long userId) {
        userDAO.delete(userId);
        System.out.println("✅ Utilisateur supprimé (ID: " + userId + ")");
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total d'utilisateurs
     */
    public int compterUtilisateurs() {
        int count = userDAO.findAll().size();
        return count;
    }
    
    /**
     * Compte le nombre d'utilisateurs par rôle
     */
    public int compterParRole(Role role) {
        return userDAO.findByRole(role).size();
    }
    
    // ========== VALIDATIONS PRIVÉES ==========
    
    /**
     * Valide le format de l'email
     */
    private boolean validerEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    /**
     * Vérifie si l'email existe déjà
     */
    private boolean emailExiste(String email) {
        return userDAO.findByEmail(email) != null;
    }
    
    /**
     * Vérifie si le matricule existe déjà
     */
    private boolean matriculeExiste(String matricule) {
        List<Etudiant> etudiants = listerEtudiants();
        return etudiants.stream()
                .anyMatch(e -> e.getMatricule().equals(matricule));
    }
    
    /**
     * Valide la force du mot de passe (min 6 caractères)
     */
    private boolean validerMotDePasse(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Créer un nouvel utilisateur
     *
     */
    /**
     * Créer un nouvel utilisateur
     */
    /**
     * Créer un nouvel utilisateur
     */
    public Personne creerUtilisateur(String nom, String prenom, String email, String motDePasse, Role role) {
        // Vérifier si l'email existe déjà
        if (userDAO.findByEmail(email) != null) {
            System.err.println("❌ Email déjà utilisé : " + email);
            return null;
        }

        Personne user;

        switch (role) {
            case ADMINISTRATEUR:
                user = new Administrateur(nom, prenom, email, motDePasse);
                break;

            case PROFESSEUR:
                user = new Professeur(nom, prenom, email, motDePasse, "Département");
                break;

            case ETUDIANT:
                user = new Etudiant(nom, prenom, email, motDePasse, NiveauEtudiant.MASTER2, "Filière", "Promotion");
                break;

            default:
                return null;
        }

        Personne saved = userDAO.save(user);

        if (saved != null) {
            System.out.println("✅ Utilisateur créé : " + user.getNomComplet());
            return saved;
        }

        return null;
    }
    /**
     * Modifier un utilisateur existant
     */
    public boolean modifierUtilisateur(Personne user) {
        if (user == null || user.getId() == null) {
            System.err.println("❌ Utilisateur invalide");
            return false;
        }

        try {
            userDAO.update(user);
            System.out.println("✅ Utilisateur modifié : " + user.getNomComplet());
            return true;
        } catch (Exception e) {
            System.err.println("❌ Échec de la modification de l'utilisateur : " + e.getMessage());
            return false;
        }
    }

    /**
     * Supprimer un utilisateur
     */
    public boolean supprimerUtilisateur(Long userId) {
        if (userId == null) {
            System.err.println("❌ ID utilisateur invalide");
            return false;
        }

        try {
            userDAO.delete(userId);
            System.out.println("✅ Utilisateur supprimé (ID: " + userId + ")");
            return true;
        } catch (Exception e) {
            System.err.println("❌ Échec de la suppression de l'utilisateur : " + e.getMessage());
            return false;
        }
    }
    }
