package com.academix.models;

import com.academix.enums.NiveauEtudiant;
import com.academix.enums.Role;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un étudiant
 * Hérite de Personne
 */
public class Etudiant extends Personne {

    private String matricule;
    private NiveauEtudiant niveau;
    private String filiere;
    private String specialite;
    private Double moyenneGenerale;
    private List<Long> groupeIds; // IDs des groupes auxquels l'étudiant appartient

    /**
     * Constructeur par défaut
     */
    public Etudiant() {
        super();
        this.role = Role.ETUDIANT;
        this.groupeIds = new ArrayList<>();
    }

    /**
     * Constructeur avec paramètres (incluant password)
     */
    public Etudiant(String nom, String prenom, String password, String email,
                    String matricule, NiveauEtudiant niveau) {
        super(nom, prenom, email, Role.ETUDIANT);
        this.password = password;
        this.matricule = matricule;
        this.niveau = niveau;
        this.groupeIds = new ArrayList<>();
    }

    /**
     * Constructeur complet
     */
    public Etudiant(String nom, String prenom, String email,
                    String matricule, NiveauEtudiant niveau,
                    String filiere, String specialite) {
        super(nom, prenom, email, Role.ETUDIANT);
        this.matricule = matricule;
        this.niveau = niveau;
        this.filiere = filiere;
        this.specialite = specialite;
        this.groupeIds = new ArrayList<>();
    }

    // ========== MÉTHODES SPÉCIFIQUES ==========

    /**
     * Ajoute un groupe à la liste
     */
    public void ajouterGroupe(Long groupeId) {
        if (!groupeIds.contains(groupeId)) {
            groupeIds.add(groupeId);
        }
    }

    /**
     * Retire un groupe de la liste
     */
    public void retirerGroupe(Long groupeId) {
        groupeIds.remove(groupeId);
    }

    /**
     * Retourne le nombre de groupes
     */
    public int getNombreGroupes() {
        return groupeIds.size();
    }

    /**
     * Vérifie si l'étudiant a une bonne moyenne (>= 12)
     */
    public boolean aBonneMoyenne() {
        return moyenneGenerale != null && moyenneGenerale >= 12.0;
    }

    // ========== GETTERS ET SETTERS ==========

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public NiveauEtudiant getNiveau() {
        return niveau;
    }

    public void setNiveau(NiveauEtudiant niveau) {
        this.niveau = niveau;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public Double getMoyenneGenerale() {
        return moyenneGenerale;
    }

    public void setMoyenneGenerale(Double moyenneGenerale) {
        this.moyenneGenerale = moyenneGenerale;
    }

    public List<Long> getGroupeIds() {
        return groupeIds;
    }

    public void setGroupeIds(List<Long> groupeIds) {
        this.groupeIds = groupeIds;
    }

    @Override
    public String toString() {
        return "Etudiant{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", matricule='" + matricule + '\'' +
                ", niveau=" + niveau +
                ", filiere='" + filiere + '\'' +
                ", moyenneGenerale=" + moyenneGenerale +
                ", nombreGroupes=" + groupeIds.size() +
                '}';
    }
}