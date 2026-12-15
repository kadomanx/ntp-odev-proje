package com.milyoner.database;

import com.milyoner.model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * kategoriler tablosu üzerinde veri erişim işlemlerini yürüten DAO sınıfı.
 */
public class KategoriDAO {

    public List<Kategori> tumKategorileriGetir() throws SQLException {
        String sql = "SELECT id, ad FROM kategoriler ORDER BY id ASC";
        List<Kategori> kategoriler = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                kategoriler.add(new Kategori(rs.getInt("id"), rs.getString("ad")));
            }
        }
        return kategoriler;
    }

    public Kategori idIleGetir(int id) throws SQLException {
        String sql = "SELECT id, ad FROM kategoriler WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Kategori(rs.getInt("id"), rs.getString("ad"));
                }
            }
        }
        return null;
    }

    public Kategori adIleGetir(String ad) throws SQLException {
        if (ad == null || ad.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, ad FROM kategoriler WHERE LOWER(ad) = LOWER(?)";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Kategori(rs.getInt("id"), rs.getString("ad"));
                }
            }
        }
        return null;
    }

    /**
     * Yeni kategori ekler ve veritabanının ürettiği id değerini döndürür.
     */
    public int ekle(String ad) throws SQLException {
        String sql = "INSERT INTO kategoriler (ad) VALUES (?) RETURNING id";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("Kategori eklenemedi, kimlik (id) alınamadı: " + ad);
    }
}
