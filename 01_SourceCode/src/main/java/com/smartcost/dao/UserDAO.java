/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.dao;

import com.smartcost.model.User;
import com.smartcost.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
        public User login(String username, String plainPassword) throws SQLException {
            if (username == null || username.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
                return null;
            }

            User user = cariByUsername(username.trim());
            if (user == null) {
                return null;
            }

            if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
                return null;
            }

            return user;
        }


    public User cariByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, nama, role " +
                     "FROM users WHERE username = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        }
        return null;
    }

    public List<User> ambilSemua() throws SQLException {
        String sql = "SELECT id, username, password_hash, nama, role " +
                     "FROM users ORDER BY id ASC";
        List<User> daftarUser = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarUser.add(mapRowToUser(rs));
            }
        }
        return daftarUser;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNama(rs.getString("nama"));
        user.setRole(rs.getString("role"));
        return user;
    }
}

