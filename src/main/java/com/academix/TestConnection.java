package com.academix;

import com.academix.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    
    public static void main(String[] args) {
        System.out.println("🔌 Test de connexion PostgreSQL...\n");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            if (conn != null) {
                System.out.println("✅ Connexion établie !");
                System.out.println("   Base de données : " + conn.getCatalog());
                System.out.println("   URL : " + conn.getMetaData().getURL());
                System.out.println("   Utilisateur : " + conn.getMetaData().getUserName());
                
                // Lister les tables
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                    "SELECT tablename FROM pg_tables WHERE schemaname = 'public' ORDER BY tablename"
                );
                
                System.out.println("\n📋 Tables créées :");
                while (rs.next()) {
                    System.out.println("   - " + rs.getString("tablename"));
                }
                
                // Compter les utilisateurs
                rs = stmt.executeQuery("SELECT COUNT(*) as nb FROM users");
                if (rs.next()) {
                    System.out.println("\n📊 Nombre d'utilisateurs : " + rs.getInt("nb"));
                }
                
                System.out.println("\n🎉 Tout fonctionne parfaitement !");
                
            } else {
                System.out.println("❌ Échec de la connexion");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
