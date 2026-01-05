package com.academix.dao;

import com.academix.models.Projet;
import com.academix.enums.NiveauEtudiant;
import com.academix.enums.StatutProjet;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des projets avec PostgreSQL
 */
public class ProjetDAO {
    
    /**
     * Sauvegarder un projet
     */
    public Projet save(Projet projet) {
        String sql = "INSERT INTO projets (titre, sujet, description, niveau, date_debut, date_fin, " +
                    "capacite_groupes, taille_min_groupe, taille_max_groupe, statut, encadrant_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, projet.getTitre());
            pstmt.setString(2, projet.getSujet());
            pstmt.setString(3, projet.getDescription());
            pstmt.setString(4, projet.getNiveau().name());
            pstmt.setDate(5, Date.valueOf(projet.getDateDebut()));
            pstmt.setDate(6, Date.valueOf(projet.getDateFin()));
            pstmt.setInt(7, projet.getCapaciteGroupes());
            pstmt.setInt(8, projet.getTailleMinGroupe());
            pstmt.setInt(9, projet.getTailleMaxGroupe());
            pstmt.setString(10, projet.getStatut().name());
            pstmt.setLong(11, projet.getEncadrantId());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                projet.setId(rs.getLong("id"));
                System.out.println("✅ Projet sauvegardé : " + projet.getTitre() + " (ID: " + projet.getId() + ")");
                return projet;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde du projet : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour un projet
     */
    public void update(Projet projet) {
        String sql = "UPDATE projets SET titre = ?, sujet = ?, description = ?, niveau = ?, " +
                    "date_debut = ?, date_fin = ?, capacite_groupes = ?, taille_min_groupe = ?, " +
                    "taille_max_groupe = ?, statut = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, projet.getTitre());
            pstmt.setString(2, projet.getSujet());
            pstmt.setString(3, projet.getDescription());
            pstmt.setString(4, projet.getNiveau().name());
            pstmt.setDate(5, Date.valueOf(projet.getDateDebut()));
            pstmt.setDate(6, Date.valueOf(projet.getDateFin()));
            pstmt.setInt(7, projet.getCapaciteGroupes());
            pstmt.setInt(8, projet.getTailleMinGroupe());
            pstmt.setInt(9, projet.getTailleMaxGroupe());
            pstmt.setString(10, projet.getStatut().name());
            pstmt.setLong(11, projet.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Projet mis à jour : " + projet.getTitre());
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour du projet : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer un projet
     */
    public void delete(Long id) {
        String sql = "DELETE FROM projets WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Projet supprimé (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du projet : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public Projet findById(Long id) {
        String sql = "SELECT * FROM projets WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProjet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister tous les projets
     */
    public List<Projet> findAll() {
        List<Projet> projets = new ArrayList<>();
        String sql = "SELECT * FROM projets ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                projets.add(mapResultSetToProjet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return projets;
    }
    
    /**
     * Trouver par encadrant
     */
    public List<Projet> findByEncadrant(Long encadrantId) {
        List<Projet> projets = new ArrayList<>();
        String sql = "SELECT * FROM projets WHERE encadrant_id = ? ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, encadrantId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                projets.add(mapResultSetToProjet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByEncadrant : " + e.getMessage());
        }
        
        return projets;
    }
    
    /**
     * Trouver par niveau
     */
    public List<Projet> findByNiveau(NiveauEtudiant niveau) {
        List<Projet> projets = new ArrayList<>();
        String sql = "SELECT * FROM projets WHERE niveau = ? ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, niveau.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                projets.add(mapResultSetToProjet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByNiveau : " + e.getMessage());
        }
        
        return projets;
    }
    
    /**
     * Trouver par statut
     */
    public List<Projet> findByStatut(StatutProjet statut) {
        List<Projet> projets = new ArrayList<>();
        String sql = "SELECT * FROM projets WHERE statut = ? ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, statut.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                projets.add(mapResultSetToProjet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByStatut : " + e.getMessage());
        }
        
        return projets;
    }
    
    /**
     * Trouver les projets disponibles (EN_ATTENTE ou EN_COURS avec places disponibles)
     */
    public List<Projet> findProjetsDisponibles(NiveauEtudiant niveau) {
        List<Projet> projets = new ArrayList<>();
        String sql = "SELECT p.*, COUNT(g.id) as nombre_groupes " +
                    "FROM projets p " +
                    "LEFT JOIN groupes g ON p.id = g.projet_id " +
                    "WHERE p.niveau = ? AND p.statut IN ('EN_ATTENTE', 'EN_COURS') " +
                    "GROUP BY p.id " +
                    "HAVING COUNT(g.id) < p.capacite_groupes " +
                    "ORDER BY p.date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, niveau.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                projets.add(mapResultSetToProjet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findProjetsDisponibles : " + e.getMessage());
        }
        
        return projets;
    }
    
    /**
     * Compter le nombre total de projets
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM projets";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur count : " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Mapper ResultSet vers Projet
     */
    private Projet mapResultSetToProjet(ResultSet rs) throws SQLException {
        Projet projet = new Projet();
        
        projet.setId(rs.getLong("id"));
        projet.setTitre(rs.getString("titre"));
        projet.setSujet(rs.getString("sujet"));
        projet.setDescription(rs.getString("description"));
        projet.setNiveau(NiveauEtudiant.valueOf(rs.getString("niveau")));
        
        Date dateDebut = rs.getDate("date_debut");
        if (dateDebut != null) {
            projet.setDateDebut(dateDebut.toLocalDate());
        }
        
        Date dateFin = rs.getDate("date_fin");
        if (dateFin != null) {
            projet.setDateFin(dateFin.toLocalDate());
        }
        
        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            projet.setDateCreation(dateCreation.toLocalDateTime().toLocalDate());
        }
        
        projet.setCapaciteGroupes(rs.getInt("capacite_groupes"));
        projet.setTailleMinGroupe(rs.getInt("taille_min_groupe"));
        projet.setTailleMaxGroupe(rs.getInt("taille_max_groupe"));
        projet.setStatut(StatutProjet.valueOf(rs.getString("statut")));
        projet.setEncadrantId(rs.getLong("encadrant_id"));
        
        return projet;
    }
}
