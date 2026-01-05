package com.academix.services;

import com.academix.dao.DocumentDAO;
import com.academix.dao.GroupeDAO;
import com.academix.dao.UserDAO;
import com.academix.models.*;
import com.academix.enums.TypeDocument;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les documents
 */
public class DocumentService {
    
    private final DocumentDAO documentDAO;
    private final GroupeDAO groupeDAO;
    private final UserDAO userDAO;
    
    public DocumentService() {
        this.documentDAO = new DocumentDAO();
        this.groupeDAO = new GroupeDAO();
        this.userDAO = new UserDAO();
    }
    
    // ========== UPLOAD DE DOCUMENTS ==========
    
    /**
     * Upload un nouveau document
     */
    public Document uploaderDocument(String nom, TypeDocument type, String cheminFichier,
                                    Long tailleFichier, String description,
                                    Long groupeId, Long uploaderId) {
        // Validations
        if (nom == null || nom.trim().isEmpty()) {
            System.out.println("❌ Le nom du document est obligatoire");
            return null;
        }
        
        if (type == null) {
            System.out.println("❌ Le type de document est obligatoire");
            return null;
        }
        
        // Vérifier que le groupe existe
        Groupe groupe = groupeDAO.findById(groupeId);
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return null;
        }
        
        // Vérifier que l'uploader est membre du groupe
        if (!groupe.estMembre(uploaderId)) {
            System.out.println("❌ Seuls les membres du groupe peuvent uploader des documents");
            return null;
        }
        
        // Créer le document
        Document document = new Document(nom, type, cheminFichier, tailleFichier, groupeId, uploaderId);
        document.setDescription(description);
        
        // Vérifier l'extension
        if (!document.extensionValide()) {
            System.out.println("⚠️  Extension non recommandée pour ce type de document");
        }
        
        // Vérifier la taille (limite 50 MB)
        if (document.depasseTailleMax(50)) {
            System.out.println("❌ Le fichier dépasse la taille maximale de 50 MB");
            return null;
        }
        
        // Sauvegarder
        documentDAO.save(document);
        
        System.out.println("✅ Document uploadé : " + document.getNom() + " (" + document.getTailleFormatee() + ")");
        return document;
    }
    
    /**
     * Upload une nouvelle version d'un document existant
     */
    public Document uploaderNouvelleVersion(Long documentId, String cheminFichier, 
                                           Long tailleFichier, Long uploaderId) {
        Document ancienDoc = documentDAO.findById(documentId);
        
        if (ancienDoc == null) {
            System.out.println("❌ Document original non trouvé");
            return null;
        }
        
        // Vérifier que l'uploader est membre du groupe
        Groupe groupe = groupeDAO.findById(ancienDoc.getGroupeId());
        if (groupe == null || !groupe.estMembre(uploaderId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à modifier ce document");
            return null;
        }
        
        // Créer nouvelle version
        ancienDoc.incrementerVersion();
        ancienDoc.setCheminFichier(cheminFichier);
        ancienDoc.setTailleFichier(tailleFichier);
        ancienDoc.setUploaderId(uploaderId);
        
        documentDAO.update(ancienDoc);
        
        System.out.println("✅ Nouvelle version uploadée : v" + ancienDoc.getVersion());
        return ancienDoc;
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouve un document par ID
     */
    public Document trouverParId(Long id) {
        return documentDAO.findById(id);
    }
    
    /**
     * Liste tous les documents
     */
    public List<Document> listerTous() {
        return documentDAO.findAll();
    }
    
    /**
     * Liste les documents d'un groupe
     */
    public List<Document> listerParGroupe(Long groupeId) {
        return documentDAO.findByGroupe(groupeId);
    }
    
    /**
     * Liste les documents par type
     */
    public List<Document> listerParType(TypeDocument type) {
        return documentDAO.findAll().stream()
                .filter(d -> d.getType() == type)
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les documents uploadés par un étudiant
     */
    public List<Document> listerParUploader(Long uploaderId) {
        return documentDAO.findAll().stream()
                .filter(d -> d.getUploaderId().equals(uploaderId))
                .collect(Collectors.toList());
    }
    
    /**
     * Liste les nouveaux documents (version 1)
     */
    public List<Document> listerNouveauxDocuments() {
        return documentDAO.findAll().stream()
                .filter(Document::estNouveauDocument)
                .collect(Collectors.toList());
    }
    
    // ========== MODIFICATION ==========
    
    /**
     * Modifie les informations d'un document
     */
    public void mettreAJour(Document document) {
        documentDAO.update(document);
        System.out.println("✅ Document mis à jour : " + document.getNom());
    }
    
    /**
     * Modifie la description d'un document
     */
    public boolean modifierDescription(Long documentId, String nouvelleDescription, Long utilisateurId) {
        Document document = documentDAO.findById(documentId);
        
        if (document == null) {
            System.out.println("❌ Document non trouvé");
            return false;
        }
        
        // Vérifier les permissions
        Groupe groupe = groupeDAO.findById(document.getGroupeId());
        if (groupe == null || !groupe.estMembre(utilisateurId)) {
            System.out.println("❌ Vous n'êtes pas autorisé à modifier ce document");
            return false;
        }
        
        document.setDescription(nouvelleDescription);
        documentDAO.update(document);
        
        System.out.println("✅ Description mise à jour");
        return true;
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprime un document
     */
    public boolean supprimer(Long documentId, Long utilisateurId) {
        Document document = documentDAO.findById(documentId);
        
        if (document == null) {
            System.out.println("❌ Document non trouvé");
            return false;
        }
        
        // Vérifier les permissions (uploader ou leader du groupe)
        Groupe groupe = groupeDAO.findById(document.getGroupeId());
        if (groupe == null) {
            System.out.println("❌ Groupe non trouvé");
            return false;
        }
        
        if (!document.getUploaderId().equals(utilisateurId) && !groupe.estLeader(utilisateurId)) {
            System.out.println("❌ Seul l'uploader ou le leader peut supprimer ce document");
            return false;
        }
        
        documentDAO.delete(documentId);
        System.out.println("✅ Document supprimé : " + document.getNom());
        return true;
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compte le nombre total de documents
     */
    public int compterDocuments() {
        return documentDAO.count();
    }
    
    /**
     * Compte les documents par type
     */
    public int compterParType(TypeDocument type) {
        return (int) documentDAO.findAll().stream()
                .filter(d -> d.getType() == type)
                .count();
    }
    
    /**
     * Calcule l'espace total utilisé par les documents
     */
    public String calculerEspaceTotalUtilise() {
        long totalOctets = documentDAO.findAll().stream()
                .filter(d -> d.getTailleFichier() != null)
                .mapToLong(Document::getTailleFichier)
                .sum();
        
        if (totalOctets < 1024) {
            return totalOctets + " B";
        } else if (totalOctets < 1024 * 1024) {
            return String.format("%.2f KB", totalOctets / 1024.0);
        } else if (totalOctets < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", totalOctets / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", totalOctets / (1024.0 * 1024.0 * 1024.0));
        }
    }
}
