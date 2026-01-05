package com.academix.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Gestionnaire de connexion à la base de données PostgreSQL
 * Utilise HikariCP pour le pool de connexions
 */
public class DatabaseConnection {
    
    private static HikariDataSource dataSource;
    
    static {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://localhost:5432/academix");
            config.setUsername("academix");
            config.setPassword("academix123");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            
            dataSource = new HikariDataSource(config);
            
            System.out.println("✅ Pool de connexions PostgreSQL initialisé");
            
        } catch (Exception e) {
            System.err.println("❌ Erreur d'initialisation du pool de connexions : " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Obtenir une connexion du pool
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    /**
     * Fermer le pool de connexions
     */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("🔒 Pool de connexions fermé");
        }
    }
    
    /**
     * Tester la connexion
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("❌ Test de connexion échoué : " + e.getMessage());
            return false;
        }
    }
}
