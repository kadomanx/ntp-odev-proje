package com.milyoner.database;

import com.milyoner.model.Soru;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tasarım Deseni: DAO (Data Access Object) Pattern.
 * sorular tablosu üzerinde PreparedStatement ile SQL Injection'a karşı güvenli CRUD,
 * kategoriler ile JOIN, rastgele soru seçimi ve Transaction destekli toplu ekleme yapar.
 */
public class SoruDAO {

    private static final String TEMEL_SELECT =
            "SELECT s.id, s.kategori_id, k.ad AS kategori_adi, s.soru_metni, "
            + "s.sik_a, s.sik_b, s.sik_c, s.sik_d, s.dogru_sik, s.seviye "
            + "FROM sorular s "
            + "JOIN kategoriler k ON s.kategori_id = k.id ";

    private Soru resultSettenSoruOlustur(ResultSet rs) throws SQLException {
        return new Soru(
                rs.getInt("id"),
                rs.getInt("kategori_id"),
                rs.getString("kategori_adi"),
                rs.getString("soru_metni"),
                rs.getString("sik_a"),
                rs.getString("sik_b"),
                rs.getString("sik_c"),
                rs.getString("sik_d"),
                rs.getString("dogru_sik").charAt(0),
                rs.getInt("seviye")
        );
    }

    public List<Soru> tumSorulariGetir() throws SQLException {
        String sql = TEMEL_SELECT + "ORDER BY s.id ASC";
        List<Soru> sorular = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sorular.add(resultSettenSoruOlustur(rs));
            }
        }
        return sorular;
    }

    public List<Soru> seviyeyeGoreRastgeleGetir(int seviye, int adet) throws SQLException {
        String sql = TEMEL_SELECT + "WHERE s.seviye = ? ORDER BY RANDOM() LIMIT ?";
        List<Soru> sorular = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seviye);
            ps.setInt(2, adet);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sorular.add(resultSettenSoruOlustur(rs));
                }
            }
        }
        return sorular;
    }

    public List<Soru> kategoriyeGoreRastgeleGetir(int kategoriId, int adet) throws SQLException {
        String sql = TEMEL_SELECT + "WHERE s.kategori_id = ? ORDER BY RANDOM() LIMIT ?";
        List<Soru> sorular = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kategoriId);
            ps.setInt(2, adet);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sorular.add(resultSettenSoruOlustur(rs));
                }
            }
        }
        return sorular;
    }

    public int ekle(Soru soru) throws SQLException {
        String sql = "INSERT INTO sorular (kategori_id, soru_metni, sik_a, sik_b, sik_c, sik_d, dogru_sik, seviye) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            soruParametreleriniDoldur(ps, soru);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int yeniId = rs.getInt("id");
                    soru.setId(yeniId);
                    return yeniId;
                }
            }
        }
        throw new SQLException("Soru eklenemedi, kimlik (id) alınamadı.");
    }

    public boolean guncelle(Soru soru) throws SQLException {
        String sql = "UPDATE sorular SET kategori_id = ?, soru_metni = ?, sik_a = ?, sik_b = ?, "
                + "sik_c = ?, sik_d = ?, dogru_sik = ?, seviye = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            soruParametreleriniDoldur(ps, soru);
            ps.setInt(9, soru.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sil(int id) throws SQLException {
        String sql = "DELETE FROM sorular WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Verilen soru listesini tek bir transaction içinde toplu olarak veritabanına ekler.
     */
    public int topluEkle(List<Soru> sorular) throws SQLException {
        if (sorular == null || sorular.isEmpty()) {
            return 0;
        }

        String sql = "INSERT INTO sorular (kategori_id, soru_metni, sik_a, sik_b, sik_c, sik_d, dogru_sik, seviye) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        Connection conn = DBConnection.getInstance().getConnection();
        int eklenenSayisi = 0;

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Soru soru : sorular) {
                soruParametreleriniDoldur(ps, soru);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        soru.setId(rs.getInt("id"));
                        eklenenSayisi++;
                    }
                }
            }
            conn.commit();
            return eklenenSayisi;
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

    private void soruParametreleriniDoldur(PreparedStatement ps, Soru soru) throws SQLException {
        ps.setInt(1, soru.getKategoriId());
        ps.setString(2, soru.getSoruMetni());
        ps.setString(3, soru.getSikA());
        ps.setString(4, soru.getSikB());
        ps.setString(5, soru.getSikC());
        ps.setString(6, soru.getSikD());
        ps.setString(7, String.valueOf(Character.toUpperCase(soru.getDogruSik())));
        ps.setInt(8, soru.getSeviye());
    }
}
