package com.academix.dao;

import com.academix.models.*;
import com.academix.enums.Role;
import com.academix.enums.NiveauEtudiant;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des utilisateurs avec PostgreSQL
 */
public class UserDAO {

    /**
     * Sauvegarder un utilisateur
     */
    public Personne save(Personne user) {
        String sql = "INSERT INTO users (nom, prenom, email, mot_de_passe, role, date_inscription, " +
                "departement, specialisation, niveau, filiere, promotion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getNom());
            pstmt.setString(2, user.getPrenom());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPassword());
            pstmt.setString(5, user.getRole().name());
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            // Champs spécifiques selon le rôle
            if (user instanceof Professeur) {
                Professeur prof = (Professeur) user;
                pstmt.setString(7, prof.getDepartement());
                pstmt.setString(8, prof.getSpecialisation());
                pstmt.setNull(9, Types.VARCHAR);
                pstmt.setNull(10, Types.VARCHAR);
                pstmt.setNull(11, Types.VARCHAR);
            } else if (user instanceof Etudiant) {
                Etudiant etu = (Etudiant) user;
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setString(9, etu.getNiveau().name());
                pstmt.setString(10, etu.getFiliere());
                pstmt.setString(11, etu.getMatricule());
            } else {
                // Administrateur
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setNull(9, Types.VARCHAR);
                pstmt.setNull(10, Types.VARCHAR);
                pstmt.setNull(11, Types.VARCHAR);
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                user.setId(rs.getLong("id"));
                System.out.println("✅ Utilisateur sauvegardé : " + user.getNomComplet() + " (ID: " + user.getId() + ")");
                return user;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde : " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Mettre à jour un utilisateur
     */
    public void update(Personne user) {
        String sql = "UPDATE users SET nom = ?, prenom = ?, email = ?, " +
                "departement = ?, specialisation = ?, niveau = ?, filiere = ?, promotion = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getNom());
            pstmt.setString(2, user.getPrenom());
            pstmt.setString(3, user.getEmail());

            if (user instanceof Professeur) {
                Professeur prof = (Professeur) user;
                pstmt.setString(4, prof.getDepartement());
                pstmt.setString(5, prof.getSpecialisation());
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
            } else if (user instanceof Etudiant) {
                Etudiant etu = (Etudiant) user;
                pstmt.setNull(4, Types.VARCHAR);
                pstmt.setNull(5, Types.VARCHAR);
                pstmt.setString(6, etu.getNiveau().name());
                pstmt.setString(7, etu.getFiliere());
                pstmt.setString(8, etu.getMatricule());
            } else {
                pstmt.setNull(4, Types.VARCHAR);
                pstmt.setNull(5, Types.VARCHAR);
                pstmt.setNull(6, Types.VARCHAR);
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setNull(8, Types.VARCHAR);
            }

            pstmt.setLong(9, user.getId());

            pstmt.executeUpdate();
            System.out.println("✅ Utilisateur mis à jour : " + user.getNomComplet());

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour : " + e.getMessage());
        }
    }

    /**
     * Supprimer un utilisateur
     */
    public void delete(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Utilisateur supprimé (ID: " + id + ")");

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
        }
    }

    /**
     * Trouver par ID
     */
    public Personne findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }

        return null;
    }

    /**
     * Trouver par email
     */
    public Personne findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur findByEmail : " + e.getMessage());
        }

        return null;
    }

    /**
     * Lister tous les utilisateurs
     */
    public List<Personne> findAll() {
        List<Personne> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }

        return users;
    }

    /**
     * Lister par rôle
     */
    public List<Personne> findByRole(Role role) {
        List<Personne> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur findByRole : " + e.getMessage());
        }

        return users;
    }

    /**
     * Mapper ResultSet vers Personne
     */
    private Personne mapResultSetToUser(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String motDePasse = rs.getString("mot_de_passe");
        String roleStr = rs.getString("role");
        Timestamp timestamp = rs.getTimestamp("date_inscription");

        Role role = Role.valueOf(roleStr);

        Personne user;

        switch (role) {
            case ADMINISTRATEUR:
                user = new Administrateur(nom, prenom, email);
                user.setPassword(motDePasse);  // ✅ Définir le mot de passe après
                break;

            case PROFESSEUR:
                String departement = rs.getString("departement");
                String specialisation = rs.getString("specialisation");
                user = new Professeur(nom, prenom, email, specialisation);
                user.setPassword(motDePasse);  // ✅ Définir le mot de passe après
                ((Professeur) user).setDepartement(departement);
                break;

            case ETUDIANT:
                String niveauStr = rs.getString("niveau");
                String filiere = rs.getString("filiere");
                String promotion = rs.getString("promotion");
                NiveauEtudiant niveau = NiveauEtudiant.valueOf(niveauStr);

                // Créer l'étudiant avec le constructeur approprié
                user = new Etudiant(nom, prenom, email, promotion, niveau, filiere, null);
                user.setPassword(motDePasse);  // ✅ Définir le mot de passe après
                break;

            default:
                throw new IllegalStateException("Rôle inconnu : " + roleStr);
        }

        user.setId(id);
        if (timestamp != null) {
            user.setDateInscription(timestamp.toLocalDateTime().toLocalDate());
        }

        return user;
    }
}