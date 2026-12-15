package com.milyoner.database;

import com.milyoner.model.OyunDetayi;
import com.milyoner.model.Skor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Tasarım Deseni: DAO (Data Access Object) Pattern & SQL Transaction.
 * skorlar ve oyun_detaylari tablolarını yönetir; oyun sonu skor ve soru detaylarını
 * setAutoCommit(false), commit() ve rollback() ile tek bir atomik işlemde kaydeder.
 */
public class SkorDAO {

    /**
     * Oyun sonucunu ve soruya özel tüm detay kayıtlarını tek bir SQL transaction içinde kaydeder.
     */
    public int skorVeDetaylariKaydet(Skor skor, List<OyunDetayi> detaylar) throws SQLException {
        String skorSql = "INSERT INTO skorlar (oyuncu_adi, oyun_modu, kazanilan_odul, ulasilan_soru) "
                + "VALUES (?, ?, ?, ?) RETURNING id, tarih";
        String detaySql = "INSERT INTO oyun_detaylari "
                + "(skor_id, soru_id, verilen_cevap, dogru_mu, cevap_suresi_sn, kullanilan_joker) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getInstance().getConnection();
        conn.setAutoCommit(false);

        try {
            int skorId;
            try (PreparedStatement psSkor = conn.prepareStatement(skorSql)) {
                psSkor.setString(1, skor.getOyuncuAdi());
                psSkor.setString(2, skor.getOyunModu());
                psSkor.setInt(3, skor.getKazanilanOdul());
                psSkor.setInt(4, skor.getUlasilanSoru());

                try (ResultSet rs = psSkor.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Skor kaydedilemedi, kimlik (id) alınamadı.");
                    }
                    skorId = rs.getInt("id");
                    skor.setId(skorId);
                    Timestamp ts = rs.getTimestamp("tarih");
                    if (ts != null) {
                        skor.setTarih(ts.toLocalDateTime());
                    }
                }
            }

            if (detaylar != null && !detaylar.isEmpty()) {
                try (PreparedStatement psDetay = conn.prepareStatement(detaySql)) {
                    for (OyunDetayi detay : detaylar) {
                        detay.setSkorId(skorId);
                        psDetay.setInt(1, skorId);
                        psDetay.setInt(2, detay.getSoruId());
                        psDetay.setString(3, String.valueOf(Character.toUpperCase(detay.getVerilenCevap())));
                        psDetay.setBoolean(4, detay.isDogruMu());
                        psDetay.setInt(5, detay.getCevapSuresiSn());
                        if (detay.getKullanilanJoker() == null || detay.getKullanilanJoker().isBlank()) {
                            psDetay.setNull(6, Types.VARCHAR);
                        } else {
                            psDetay.setString(6, detay.getKullanilanJoker().trim());
                        }
                        psDetay.addBatch();
                    }
                    psDetay.executeBatch();
                }
            }

            conn.commit();
            return skorId;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<Skor> liderlikTablosunuGetir(int limit) throws SQLException {
        String sql = "SELECT id, oyuncu_adi, oyun_modu, kazanilan_odul, ulasilan_soru, tarih "
                + "FROM skorlar "
                + "ORDER BY kazanilan_odul DESC, ulasilan_soru DESC, tarih DESC "
                + "LIMIT ?";
        List<Skor> skorlar = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("tarih");
                    skorlar.add(new Skor(
                            rs.getInt("id"),
                            rs.getString("oyuncu_adi"),
                            rs.getString("oyun_modu"),
                            rs.getInt("kazanilan_odul"),
                            rs.getInt("ulasilan_soru"),
                            ts != null ? ts.toLocalDateTime() : null
                    ));
                }
            }
        }
        return skorlar;
    }
}
