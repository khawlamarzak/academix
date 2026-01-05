package com.academix.dao;

import com.academix.models.Evaluation;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des évaluations avec PostgreSQL
 */
public class EvaluationDAO {
    
    /**
     * Sauvegarder une évaluation
     */
    public Evaluation save(Evaluation evaluation) {
        String sql = "INSERT INTO evaluations (groupe_id, projet_id, evaluateur_id, note, " +
                    "commentaire, criteres, validee) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, evaluation.getGroupeId());
            pstmt.setLong(2, evaluation.getProjetId());
            pstmt.setLong(3, evaluation.getProfesseurId());
            pstmt.setDouble(4, evaluation.getNote());
            pstmt.setString(5, evaluation.getCommentaire());
            pstmt.setString(6, evaluation.getCriteres());
            pstmt.setBoolean(7, evaluation.getValidee());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                evaluation.setId(rs.getLong("id"));
                System.out.println("✅ Évaluation sauvegardée (ID: " + evaluation.getId() + ")");
                return evaluation;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde de l'évaluation : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour une évaluation
     */
    public void update(Evaluation evaluation) {
        String sql = "UPDATE evaluations SET note = ?, commentaire = ?, criteres = ?, validee = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, evaluation.getNote());
            pstmt.setString(2, evaluation.getCommentaire());
            pstmt.setString(3, evaluation.getCriteres());
            pstmt.setBoolean(4, evaluation.getValidee());
            pstmt.setLong(5, evaluation.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Évaluation mise à jour (ID: " + evaluation.getId() + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour de l'évaluation : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer une évaluation
     */
    public void delete(Long id) {
        String sql = "DELETE FROM evaluations WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Évaluation supprimée (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression de l'évaluation : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public Evaluation findById(Long id) {
        String sql = "SELECT * FROM evaluations WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEvaluation(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister toutes les évaluations
     */
    public List<Evaluation> findAll() {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT * FROM evaluations ORDER BY date_evaluation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                evaluations.add(mapResultSetToEvaluation(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return evaluations;
    }
    
    /**
     * Trouver par groupe
     */
    public Evaluation findByGroupe(Long groupeId) {
        String sql = "SELECT * FROM evaluations WHERE groupe_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEvaluation(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByGroupe : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Trouver par projet
     */
    public List<Evaluation> findByProjet(Long projetId) {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT * FROM evaluations WHERE projet_id = ? ORDER BY date_evaluation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, projetId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                evaluations.add(mapResultSetToEvaluation(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByProjet : " + e.getMessage());
        }
        
        return evaluations;
    }
    
    /**
     * Trouver par évaluateur (professeur)
     */
    public List<Evaluation> findByEvaluateur(Long evaluateurId) {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT * FROM evaluations WHERE evaluateur_id = ? ORDER BY date_evaluation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, evaluateurId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                evaluations.add(mapResultSetToEvaluation(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByEvaluateur : " + e.getMessage());
        }
        
        return evaluations;
    }
    
    /**
     * Trouver les évaluations validées
     */
    public List<Evaluation> findValidees() {
        List<Evaluation> evaluations = new ArrayList<>();
        String sql = "SELECT * FROM evaluations WHERE validee = true ORDER BY date_evaluation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                evaluations.add(mapResultSetToEvaluation(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findValidees : " + e.getMessage());
        }
        
        return evaluations;
    }
    
    /**
     * Calculer la moyenne d'un projet
     */
    public Double getMoyenneProjet(Long projetId) {
        String sql = "SELECT AVG(note) as moyenne FROM evaluations WHERE projet_id = ? AND validee = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, projetId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("moyenne");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur getMoyenneProjet : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Compter le nombre total d'évaluations
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM evaluations";
        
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
     * Mapper ResultSet vers Evaluation
     */
    private Evaluation mapResultSetToEvaluation(ResultSet rs) throws SQLException {
        Evaluation evaluation = new Evaluation();
        
        evaluation.setId(rs.getLong("id"));
        evaluation.setGroupeId(rs.getLong("groupe_id"));
        evaluation.setProjetId(rs.getLong("projet_id"));
        evaluation.setProfesseurId(rs.getLong("evaluateur_id"));
        evaluation.setNote(rs.getDouble("note"));
        evaluation.setCommentaire(rs.getString("commentaire"));
        evaluation.setCriteres(rs.getString("criteres"));
        evaluation.setValidee(rs.getBoolean("validee"));
        
        Timestamp dateEvaluation = rs.getTimestamp("date_evaluation");
        if (dateEvaluation != null) {
            evaluation.setDateEvaluation(dateEvaluation.toLocalDateTime());
        }
        
        return evaluation;
    }
}
