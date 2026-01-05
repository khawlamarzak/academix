package com.academix.dao;

import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * DAO pour la gestion de la table membres_groupes
 */
public class MembreGroupeDAO {

    /**
     * Ajouter un membre à un groupe
     */
    public boolean ajouterMembre(Long groupeId, Long etudiantId) {
        String sql = "INSERT INTO membres_groupes (groupe_id, etudiant_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupeId);
            pstmt.setLong(2, etudiantId);
            pstmt.executeUpdate();

            System.out.println("✅ Membre ajouté au groupe (Groupe: " + groupeId + ", Étudiant: " + etudiantId + ")");
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'ajout du membre : " + e.getMessage());
            return false;
        }
    }

    /**
     * Retirer un membre d'un groupe
     */
    public boolean retirerMembre(Long groupeId, Long etudiantId) {
        String sql = "DELETE FROM membres_groupes WHERE groupe_id = ? AND etudiant_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupeId);
            pstmt.setLong(2, etudiantId);
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Membre retiré du groupe (Groupe: " + groupeId + ", Étudiant: " + etudiantId + ")");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du retrait du membre : " + e.getMessage());
        }

        return false;
    }

    /**
     * Vérifier si un étudiant est membre d'un groupe
     */
    public boolean estMembre(Long groupeId, Long etudiantId) {
        String sql = "SELECT COUNT(*) FROM membres_groupes WHERE groupe_id = ? AND etudiant_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupeId);
            pstmt.setLong(2, etudiantId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur estMembre : " + e.getMessage());
        }

        return false;
    }

    /**
     * Compter le nombre de membres d'un groupe
     */
    public int compterMembres(Long groupeId) {
        String sql = "SELECT COUNT(*) FROM membres_groupes WHERE groupe_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur compterMembres : " + e.getMessage());
        }

        return 0;
    }
}