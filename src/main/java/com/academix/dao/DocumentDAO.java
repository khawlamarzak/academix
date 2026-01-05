package com.academix.dao;

import com.academix.models.Document;
import com.academix.enums.TypeDocument;
import com.academix.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des documents avec PostgreSQL
 */
public class DocumentDAO {
    
    /**
     * Sauvegarder un document
     */
    public Document save(Document document) {
        String sql = "INSERT INTO documents (nom, type, chemin, taille, version, description, groupe_id, uploader_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, document.getNom());
            pstmt.setString(2, document.getType().name());
            pstmt.setString(3, document.getCheminFichier());
            pstmt.setLong(4, document.getTailleFichier());
            pstmt.setInt(5, document.getVersion());
            pstmt.setString(6, document.getDescription());
            pstmt.setLong(7, document.getGroupeId());
            pstmt.setLong(8, document.getUploaderId());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                document.setId(rs.getLong("id"));
                System.out.println("✅ Document sauvegardé : " + document.getNom() + " (ID: " + document.getId() + ")");
                return document;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la sauvegarde du document : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Mettre à jour un document
     */
    public void update(Document document) {
        String sql = "UPDATE documents SET nom = ?, type = ?, chemin = ?, taille = ?, " +
                    "version = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, document.getNom());
            pstmt.setString(2, document.getType().name());
            pstmt.setString(3, document.getCheminFichier());
            pstmt.setLong(4, document.getTailleFichier());
            pstmt.setInt(5, document.getVersion());
            pstmt.setString(6, document.getDescription());
            pstmt.setLong(7, document.getId());
            
            pstmt.executeUpdate();
            System.out.println("✅ Document mis à jour : " + document.getNom());
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour du document : " + e.getMessage());
        }
    }
    
    /**
     * Supprimer un document
     */
    public void delete(Long id) {
        String sql = "DELETE FROM documents WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Document supprimé (ID: " + id + ")");
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du document : " + e.getMessage());
        }
    }
    
    /**
     * Trouver par ID
     */
    public Document findById(Long id) {
        String sql = "SELECT * FROM documents WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDocument(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findById : " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lister tous les documents
     */
    public List<Document> findAll() {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents ORDER BY date_upload DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                documents.add(mapResultSetToDocument(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findAll : " + e.getMessage());
        }
        
        return documents;
    }
    
    /**
     * Trouver par groupe
     */
    public List<Document> findByGroupe(Long groupeId) {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE groupe_id = ? ORDER BY date_upload DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, groupeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documents.add(mapResultSetToDocument(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByGroupe : " + e.getMessage());
        }
        
        return documents;
    }
    
    /**
     * Trouver par type
     */
    public List<Document> findByType(TypeDocument type) {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE type = ? ORDER BY date_upload DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, type.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documents.add(mapResultSetToDocument(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByType : " + e.getMessage());
        }
        
        return documents;
    }
    
    /**
     * Trouver par uploader
     */
    public List<Document> findByUploader(Long uploaderId) {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE uploader_id = ? ORDER BY date_upload DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, uploaderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documents.add(mapResultSetToDocument(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findByUploader : " + e.getMessage());
        }
        
        return documents;
    }
    
    /**
     * Trouver les documents récents (dernières 24h)
     */
    public List<Document> findRecents(int limit) {
        List<Document> documents = new ArrayList<>();
        String sql = "SELECT * FROM documents WHERE date_upload > NOW() - INTERVAL '24 hours' " +
                    "ORDER BY date_upload DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                documents.add(mapResultSetToDocument(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur findRecents : " + e.getMessage());
        }
        
        return documents;
    }
    
    /**
     * Compter le nombre total de documents
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM documents";
        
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
     * Mapper ResultSet vers Document
     */
    private Document mapResultSetToDocument(ResultSet rs) throws SQLException {
        Document document = new Document();
        
        document.setId(rs.getLong("id"));
        document.setNom(rs.getString("nom"));
        document.setType(TypeDocument.valueOf(rs.getString("type")));
        document.setCheminFichier(rs.getString("chemin"));
        document.setTailleFichier(rs.getLong("taille"));
        document.setVersion(rs.getInt("version"));
        document.setDescription(rs.getString("description"));
        
        Timestamp dateUpload = rs.getTimestamp("date_upload");
        if (dateUpload != null) {
            document.setDateUpload(dateUpload.toLocalDateTime());
        }
        
        document.setGroupeId(rs.getLong("groupe_id"));
        document.setUploaderId(rs.getLong("uploader_id"));
        
        return document;
    }
}
