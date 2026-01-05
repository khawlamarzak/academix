package com.academix.dao;

import com.academix.models.Notification;
import com.academix.enums.TypeNotification;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des notifications avec PostgreSQL
 */
public class NotificationDAO {
    
    /**
     * Sauvegarder une notification
     */
    public Notification save(Notification notification) {
        String sql = "INSERT INTO notifications (destinataire_id, type, titre, message, lien, lue) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, notification.getDestinataireId());
            pstmt.setString(2, notification.getType().name());
            pstmt.setString(3, notification.getTitre());
            pstmt.setString(4, notification.getMessage());
            pstmt.setString(5, notification.getLienAction());
            pstmt.setBoolean(6, notification.getLue());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                notification.setId(rs.getLong("id"));
                System.out.println("✅ Notification sauvegardée (ID: " + notification.getId() + ")");
                return notification;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde de la notification : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour une notification
     */
    public void update(Notification notification) {
        String sql = "UPDATE notifications SET lue = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, notification.getLue());
            pstmt.setLong(2, notification.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Notification mise à jour (ID: " + notification.getId() + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour de la notification : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer une notification
     */
    public void delete(Long id) {
        String sql = "DELETE FROM notifications WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Notification supprimée (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression de la notification : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public Notification findById(Long id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToNotification(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister toutes les notifications
     */
    public List<Notification> findAll() {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Trouver par destinataire
     */
    public List<Notification> findByDestinataire(Long destinataireId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE destinataire_id = ? ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, destinataireId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByDestinataire : " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Trouver les notifications non lues d'un utilisateur
     */
    public List<Notification> findNonLues(Long destinataireId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE destinataire_id = ? AND lue = false " +
                    "ORDER BY date_creation DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, destinataireId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findNonLues : " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Compter les notifications non lues d'un utilisateur
     */
    public int countNonLues(Long destinataireId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE destinataire_id = ? AND lue = false";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, destinataireId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur countNonLues : " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Marquer une notification comme lue
     */
    public void marquerCommeLue(Long id) {
        String sql = "UPDATE notifications SET lue = true WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Notification marquée comme lue (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur marquerCommeLue : " + e.getMessage());
        }
    }
    
    /**
     * Marquer toutes les notifications d'un utilisateur comme lues
     */
    public void marquerToutCommeLues(Long destinataireId) {
        String sql = "UPDATE notifications SET lue = true WHERE destinataire_id = ? AND lue = false";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, destinataireId);
            int rows = pstmt.executeUpdate();
            System.out.println("✅ " + rows + " notifications marquées comme lues");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur marquerToutCommeLues : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer les notifications anciennes (plus de 30 jours)
     */
    public void supprimerAnciennes() {
        String sql = "DELETE FROM notifications WHERE date_creation < NOW() - INTERVAL '30 days'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            int rows = stmt.executeUpdate(sql);
            System.out.println("✅ " + rows + " anciennes notifications supprimées");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur supprimerAnciennes : " + e.getMessage());
        }
    }
    
    /**
     * Compter le nombre total de notifications
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM notifications";
        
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
     * Mapper ResultSet vers Notification
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        
        notification.setId(rs.getLong("id"));
        notification.setDestinataireId(rs.getLong("destinataire_id"));
        notification.setType(TypeNotification.valueOf(rs.getString("type")));
        notification.setTitre(rs.getString("titre"));
        notification.setMessage(rs.getString("message"));
        notification.setLienAction(rs.getString("lien"));
        notification.setLue(rs.getBoolean("lue"));
        
        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            notification.setDateEnvoi(dateCreation.toLocalDateTime());
        }
        
        return notification;
    }
}
