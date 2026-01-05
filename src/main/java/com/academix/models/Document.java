package com.academix.models;

import com.academix.enums.TypeDocument;
import java.time.LocalDateTime;

/**
 * Classe représentant un document uploadé par un groupe
 */
public class Document {
    
    private Long id;
    private String nom;
    private TypeDocument type;
    private String cheminFichier;
    private Integer version;
    private Long tailleFichier; // en octets
    private String description;
    private LocalDateTime dateUpload;
    
    // Relations
    private Long groupeId;
    private Long uploaderId; // ID de l'étudiant qui a uploadé
    
    /**
     * Constructeur par défaut
     */
    public Document() {
        this.dateUpload = LocalDateTime.now();
        this.version = 1;
    }
    
    /**
     * Constructeur avec paramètres de base
     */
    public Document(String nom, TypeDocument type, Long groupeId, Long uploaderId) {
        this();
        this.nom = nom;
        this.type = type;
        this.groupeId = groupeId;
        this.uploaderId = uploaderId;
    }
    
    /**
     * Constructeur complet
     */
    public Document(String nom, TypeDocument type, String cheminFichier,
                   Long tailleFichier, Long groupeId, Long uploaderId) {
        this(nom, type, groupeId, uploaderId);
        this.cheminFichier = cheminFichier;
        this.tailleFichier = tailleFichier;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Retourne la taille du fichier en format lisible (KB, MB)
     */
    public String getTailleFormatee() {
        if (tailleFichier == null) return "N/A";
        
        if (tailleFichier < 1024) {
            return tailleFichier + " B";
        } else if (tailleFichier < 1024 * 1024) {
            return String.format("%.2f KB", tailleFichier / 1024.0);
        } else {
            return String.format("%.2f MB", tailleFichier / (1024.0 * 1024.0));
        }
    }
    
    /**
     * Vérifie si le document dépasse une taille maximale (en MB)
     */
    public boolean depasseTailleMax(int maxMB) {
        if (tailleFichier == null) return false;
        long maxOctets = maxMB * 1024L * 1024L;
        return tailleFichier > maxOctets;
    }
    
    /**
     * Obtient l'extension du fichier
     */
    public String getExtension() {
        if (nom == null || !nom.contains(".")) return "";
        return nom.substring(nom.lastIndexOf(".") + 1).toLowerCase();
    }
    
    /**
     * Vérifie si l'extension est valide selon le type
     */
    public boolean extensionValide() {
        String ext = getExtension();
        
        switch (type) {
            case RAPPORT:
                return ext.equals("pdf") || ext.equals("docx") || ext.equals("doc");
            case PRESENTATION:
                return ext.equals("pptx") || ext.equals("ppt") || ext.equals("pdf");
            case CODE_SOURCE:
                return ext.equals("zip") || ext.equals("rar") || ext.equals("tar") || ext.equals("gz");
            case DOCUMENTATION:
                return ext.equals("pdf") || ext.equals("docx") || ext.equals("md");
            default:
                return true; // AUTRE accepte tout
        }
    }
    
    /**
     * Incrémente la version du document
     */
    public void incrementerVersion() {
        this.version = (this.version == null ? 1 : this.version) + 1;
        this.dateUpload = LocalDateTime.now();
    }
    
    /**
     * Vérifie si c'est un nouveau document (version 1)
     */
    public boolean estNouveauDocument() {
        return version != null && version == 1;
    }
    
    // ========== GETTERS ET SETTERS ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public TypeDocument getType() {
        return type;
    }
    
    public void setType(TypeDocument type) {
        this.type = type;
    }
    
    public String getCheminFichier() {
        return cheminFichier;
    }
    
    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    public Long getTailleFichier() {
        return tailleFichier;
    }
    
    public void setTailleFichier(Long tailleFichier) {
        this.tailleFichier = tailleFichier;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getDateUpload() {
        return dateUpload;
    }
    
    public void setDateUpload(LocalDateTime dateUpload) {
        this.dateUpload = dateUpload;
    }
    
    public Long getGroupeId() {
        return groupeId;
    }
    
    public void setGroupeId(Long groupeId) {
        this.groupeId = groupeId;
    }
    
    public Long getUploaderId() {
        return uploaderId;
    }
    
    public void setUploaderId(Long uploaderId) {
        this.uploaderId = uploaderId;
    }
    
    @Override
    public String toString() {
        return "Document{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", type=" + type +
                ", version=" + version +
                ", taille=" + getTailleFormatee() +
                ", dateUpload=" + dateUpload +
                ", groupeId=" + groupeId +
                '}';
    }
}
