package com.academix.dao;

import com.academix.models.SuiviAvancement;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des suivis d'avancement avec PostgreSQL
 */
public class SuiviAvancementDAO {
    
    /**
     * Sauvegarder un suivi d'avancement
     */
    public SuiviAvancement save(SuiviAvancement suivi) {
        String sql = "INSERT INTO suivis_avancement (groupe_id, pourcentage, taches_effectuees, " +
                    "obstacles, feedback_professeur, etudiant_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, suivi.getGroupeId());
            pstmt.setInt(2, suivi.getPourcentage());
            pstmt.setString(3, suivi.getTachesEffectuees());
            pstmt.setString(4, suivi.getObstacles());
            pstmt.setString(5, suivi.getFeedbackProfesseur());
            pstmt.setLong(6, suivi.getEtudiantId());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                suivi.setId(rs.getLong("id"));
                System.out.println("✅ Suivi d'avancement sauvegardé (ID: " + suivi.getId() + ")");
                return suivi;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde du suivi : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour un suivi d'avancement
     */
    public void update(SuiviAvancement suivi) {
        String sql = "UPDATE suivis_avancement SET pourcentage = ?, taches_effectuees = ?, " +
                    "obstacles = ?, feedback_professeur = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, suivi.getPourcentage());
            pstmt.setString(2, suivi.getTachesEffectuees());
            pstmt.setString(3, suivi.getObstacles());
            pstmt.setString(4, suivi.getFeedbackProfesseur());
            pstmt.setLong(5, suivi.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Suivi d'avancement mis à jour (ID: " + suivi.getId() + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour du suivi : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer un suivi
     */
    public void delete(Long id) {
        String sql = "DELETE FROM suivis_avancement WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Suivi supprimé (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du suivi : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public SuiviAvancement findById(Long id) {
        String sql = "SELECT * FROM suivis_avancement WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToSuivi(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister tous les suivis
     */
    public List<SuiviAvancement> findAll() {
        List<SuiviAvancement> suivis = new ArrayList<>();
        String sql = "SELECT * FROM suivis_avancement ORDER BY date_suivi DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                suivis.add(mapResultSetToSuivi(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return suivis;
    }
    
    /**
     * Trouver par groupe
     */
    public List<SuiviAvancement> findByGroupe(Long groupeId) {
        List<SuiviAvancement> suivis = new ArrayList<>();
        String sql = "SELECT * FROM suivis_avancement WHERE groupe_id = ? ORDER BY date_suivi DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                suivis.add(mapResultSetToSuivi(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByGroupe : " + e.getMessage());
        }
        
        return suivis;
    }
    
    /**
     * Trouver par projet
     */
    public List<SuiviAvancement> findByProjet(Long projetId) {
        List<SuiviAvancement> suivis = new ArrayList<>();
        String sql = "SELECT sa.* FROM suivis_avancement sa " +
                    "INNER JOIN groupes g ON sa.groupe_id = g.id " +
                    "WHERE g.projet_id = ? " +
                    "ORDER BY sa.date_suivi DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, projetId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                suivis.add(mapResultSetToSuivi(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByProjet : " + e.getMessage());
        }
        
        return suivis;
    }
    
    /**
     * Trouver le dernier suivi d'un groupe
     */
    public SuiviAvancement findLastByGroupe(Long groupeId) {
        String sql = "SELECT * FROM suivis_avancement WHERE groupe_id = ? " +
                    "ORDER BY date_suivi DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToSuivi(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findLastByGroupe : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Trouver les suivis sans feedback
     */
    public List<SuiviAvancement> findSansFeedback() {
        List<SuiviAvancement> suivis = new ArrayList<>();
        String sql = "SELECT * FROM suivis_avancement WHERE feedback_professeur IS NULL " +
                    "ORDER BY date_suivi DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                suivis.add(mapResultSetToSuivi(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findSansFeedback : " + e.getMessage());
        }
        
        return suivis;
    }
    
    /**
     * Compter le nombre total de suivis
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM suivis_avancement";
        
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
     * Mapper ResultSet vers SuiviAvancement
     */
    private SuiviAvancement mapResultSetToSuivi(ResultSet rs) throws SQLException {
        SuiviAvancement suivi = new SuiviAvancement();
        
        suivi.setId(rs.getLong("id"));
        suivi.setGroupeId(rs.getLong("groupe_id"));
        suivi.setPourcentage(rs.getInt("pourcentage"));
        suivi.setTachesEffectuees(rs.getString("taches_effectuees"));
        suivi.setObstacles(rs.getString("obstacles"));
        suivi.setFeedbackProfesseur(rs.getString("feedback_professeur"));
        suivi.setEtudiantId(rs.getLong("etudiant_id"));
        
        Timestamp dateSuivi = rs.getTimestamp("date_suivi");
        if (dateSuivi != null) {
            suivi.setDateSuivi(dateSuivi.toLocalDateTime());
        }
        
        return suivi;
    }
}
