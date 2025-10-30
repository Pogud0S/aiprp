/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.util;

import java.sql.*;


public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/dictionary_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public String translateWord(String word, String lang0,String lang1) {
        String translated = null;
        String sql = "SELECT "+lang1+" FROM translations WHERE "+lang0+" = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, word.toLowerCase());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                translated = rs.getString(lang1);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        } 
        
        return translated;
    }

    
}