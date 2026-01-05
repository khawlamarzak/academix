package com.academix.dao;

import com.academix.models.Groupe;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des groupes avec PostgreSQL
 */
public class GroupeDAO {
    
    /**
     * Sauvegarder un groupe
     */
    public Groupe save(Groupe groupe) {
        String sql = "INSERT INTO groupes (nom, code, capacite_max, date_creation, leader_id, projet_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, groupe.getNom());
            pstmt.setString(2, groupe.getCode());
            pstmt.setInt(3, groupe.getCapaciteMax());
            pstmt.setDate(4, Date.valueOf(groupe.getDateCreation()));
            pstmt.setLong(5, groupe.getLeaderId());
            pstmt.setLong(6, groupe.getProjetId());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                groupe.setId(rs.getLong("id"));
                System.out.println("✅ Groupe sauvegardé : " + groupe.getNom() + " (ID: " + groupe.getId() + ")");
                return groupe;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde du groupe : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour un groupe
     */
    public void update(Groupe groupe) {
        String sql = "UPDATE groupes SET nom = ?, capacite_max = ?, leader_id = ?, projet_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, groupe.getNom());
            pstmt.setInt(2, groupe.getCapaciteMax());
            pstmt.setLong(3, groupe.getLeaderId());
            pstmt.setLong(4, groupe.getProjetId());
            pstmt.setLong(5, groupe.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Groupe mis à jour : " + groupe.getNom());
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour du groupe : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer un groupe
     */
    public void delete(Long id) {
        String sql = "DELETE FROM groupes WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Groupe supprimé (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du groupe : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public Groupe findById(Long id) {
        String sql = "SELECT * FROM groupes WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToGroupe(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Trouver par code
     */
    public Groupe findByCode(String code) {
        String sql = "SELECT * FROM groupes WHERE code = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, code);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToGroupe(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByCode : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister tous les groupes
     */
    public List<Groupe> findAll() {
        List<Groupe> groupes = new ArrayList<>();
        String sql = "SELECT * FROM groupes ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                groupes.add(mapResultSetToGroupe(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return groupes;
    }
    
    /**
     * Trouver par projet
     */
    public List<Groupe> findByProjet(Long projetId) {
        List<Groupe> groupes = new ArrayList<>();
        String sql = "SELECT * FROM groupes WHERE projet_id = ? ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, projetId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                groupes.add(mapResultSetToGroupe(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByProjet : " + e.getMessage());
        }
        
        return groupes;
    }
    
    /**
     * Trouver les groupes d'un étudiant
     */
    public List<Groupe> findByEtudiant(Long etudiantId) {
        List<Groupe> groupes = new ArrayList<>();
        String sql = "SELECT g.* FROM groupes g " +
                    "INNER JOIN membres_groupes mg ON g.id = mg.groupe_id " +
                    "WHERE mg.etudiant_id = ? " +
                    "ORDER BY g.date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, etudiantId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                groupes.add(mapResultSetToGroupe(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByEtudiant : " + e.getMessage());
        }
        
        return groupes;
    }
    
    /**
     * Charger les membres d'un groupe
     */
    public List<Long> loadMembres(Long groupeId) {
        List<Long> membreIds = new ArrayList<>();
        String sql = "SELECT etudiant_id FROM membres_groupes WHERE groupe_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                membreIds.add(rs.getLong("etudiant_id"));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur loadMembres : " + e.getMessage());
        }
        
        return membreIds;
    }
    
    /**
     * Compter le nombre total de groupes
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM groupes";
        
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
     * Mapper ResultSet vers Groupe
     */
    private Groupe mapResultSetToGroupe(ResultSet rs) throws SQLException {
        Groupe groupe = new Groupe();
        
        groupe.setId(rs.getLong("id"));
        groupe.setNom(rs.getString("nom"));
        groupe.setCode(rs.getString("code"));
        groupe.setCapaciteMax(rs.getInt("capacite_max"));
        
        Date dateCreation = rs.getDate("date_creation");
        if (dateCreation != null) {
            groupe.setDateCreation(dateCreation.toLocalDate());
        }
        
        groupe.setLeaderId(rs.getLong("leader_id"));
        groupe.setProjetId(rs.getLong("projet_id"));
        
        // Charger les membres
        groupe.setMembreIds(loadMembres(groupe.getId()));
        
        return groupe;
    }
}
