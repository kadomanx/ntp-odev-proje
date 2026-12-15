package com.milyoner.mode;

import com.milyoner.database.SoruDAO;
import com.milyoner.model.Kategori;
import com.milyoner.model.Soru;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/**
 * Tasarım Deseni: Strategy Pattern (Somut Strateji).
 * Kullanıcının seçtiği kategoriden en fazla 12 soruyu kolaydan zora sıralayıp 25 sn süre verir.
 */
public class KategoriModu implements OyunModu {

    private final Kategori kategori;

    public KategoriModu(Kategori kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori modu için bir kategori seçilmelidir.");
        }
        this.kategori = kategori;
    }

    public Kategori getKategori() {
        return kategori;
    }

    @Override
    public String getModAdi() {
        return "Kategori: " + kategori.getAd();
    }

    @Override
    public int getSoruSuresiSn() {
        return 25;
    }

    @Override
    public List<Soru> sorulariHazirla(SoruDAO soruDAO) {
        if (soruDAO == null) {
            throw new IllegalArgumentException("SoruDAO boş olamaz.");
        }
        try {
            List<Soru> sorular = soruDAO.kategoriyeGoreRastgeleGetir(kategori.getId(), 12);
            sorular.sort(Comparator.comparingInt(Soru::getSeviye));
            return sorular;
        } catch (SQLException e) {
            throw new IllegalStateException("Kategori soruları hazırlanırken hata oluştu: " + e.getMessage(), e);
        }
    }

    @Override
    public String toString() {
        return getModAdi();
    }
}
