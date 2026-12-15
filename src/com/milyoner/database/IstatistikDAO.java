package com.milyoner.database;

import com.milyoner.model.GenelIstatistik;
import com.milyoner.model.KategoriIstatistik;
import com.milyoner.model.ZorSoruIstatistik;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tasarım Deseni: DAO (Data Access Object) Pattern.
 * oyun_detaylari, sorular ve kategoriler tablolarını JOIN, GROUP BY, AVG ve HAVING
 * sorgularıyla birleştirerek kategori başarı oranlarını ve en zor soruları analiz eder.
 */
public class IstatistikDAO {

    public List<KategoriIstatistik> kategoriBazliIstatistikleriGetir() throws SQLException {
        String sql = "SELECT k.ad AS kategori_adi, "
                + "COUNT(od.id) AS toplam_cevap, "
                + "SUM(CASE WHEN od.dogru_mu THEN 1 ELSE 0 END) AS dogru_sayisi, "
                + "ROUND(100.0 * SUM(CASE WHEN od.dogru_mu THEN 1 ELSE 0 END) / COUNT(od.id), 2) AS basari_yuzdesi, "
                + "ROUND(AVG(od.cevap_suresi_sn), 2) AS ortalama_sure_sn "
                + "FROM oyun_detaylari od "
                + "JOIN sorular s ON od.soru_id = s.id "
                + "JOIN kategoriler k ON s.kategori_id = k.id "
                + "GROUP BY k.id, k.ad "
                + "ORDER BY basari_yuzdesi DESC, toplam_cevap DESC";

        List<KategoriIstatistik> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new KategoriIstatistik(
                        rs.getString("kategori_adi"),
                        rs.getInt("toplam_cevap"),
                        rs.getInt("dogru_sayisi"),
                        rs.getDouble("basari_yuzdesi"),
                        rs.getDouble("ortalama_sure_sn")
                ));
            }
        }
        return liste;
    }

    public List<ZorSoruIstatistik> enCokElenilenSorulariGetir(int limit) throws SQLException {
        String sql = "SELECT s.id AS soru_id, s.soru_metni, k.ad AS kategori_adi, s.seviye, "
                + "COUNT(od.id) AS toplam_sorulma, "
                + "SUM(CASE WHEN NOT od.dogru_mu THEN 1 ELSE 0 END) AS yanlis_sayisi, "
                + "ROUND(100.0 * SUM(CASE WHEN NOT od.dogru_mu THEN 1 ELSE 0 END) / COUNT(od.id), 2) AS elenme_orani "
                + "FROM oyun_detaylari od "
                + "JOIN sorular s ON od.soru_id = s.id "
                + "JOIN kategoriler k ON s.kategori_id = k.id "
                + "GROUP BY s.id, s.soru_metni, k.ad, s.seviye "
                + "HAVING COUNT(od.id) > 0 "
                + "ORDER BY elenme_orani DESC, yanlis_sayisi DESC, toplam_sorulma DESC "
                + "LIMIT ?";

        List<ZorSoruIstatistik> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new ZorSoruIstatistik(
                            rs.getInt("soru_id"),
                            rs.getString("soru_metni"),
                            rs.getString("kategori_adi"),
                            rs.getInt("seviye"),
                            rs.getInt("toplam_sorulma"),
                            rs.getInt("yanlis_sayisi"),
                            rs.getDouble("elenme_orani")
                    ));
                }
            }
        }
        return liste;
    }

    public GenelIstatistik genelIstatistikGetir() throws SQLException {
        String skorSql = "SELECT COUNT(*) AS toplam_oyun, COALESCE(AVG(kazanilan_odul), 0) AS ortalama_odul FROM skorlar";
        String sureSql = "SELECT COALESCE(AVG(cevap_suresi_sn), 0) AS ortalama_sure FROM oyun_detaylari";
        String jokerSql = "SELECT kullanilan_joker, COUNT(*) AS adet "
                + "FROM oyun_detaylari "
                + "WHERE kullanilan_joker IS NOT NULL AND TRIM(kullanilan_joker) <> '' "
                + "GROUP BY kullanilan_joker "
                + "ORDER BY adet DESC, kullanilan_joker ASC "
                + "LIMIT 1";

        Connection conn = DBConnection.getInstance().getConnection();

        int toplamOyun = 0;
        double ortalamaOdul = 0;
        double ortalamaSure = 0;
        String enCokJoker = "Yok";

        try (PreparedStatement ps = conn.prepareStatement(skorSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                toplamOyun = rs.getInt("toplam_oyun");
                ortalamaOdul = rs.getDouble("ortalama_odul");
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(sureSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ortalamaSure = rs.getDouble("ortalama_sure");
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(jokerSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                enCokJoker = rs.getString("kullanilan_joker");
            }
        }

        return new GenelIstatistik(toplamOyun, ortalamaOdul, ortalamaSure, enCokJoker);
    }
}
