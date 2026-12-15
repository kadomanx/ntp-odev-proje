package com.milyoner.mode;

import com.milyoner.database.SoruDAO;
import com.milyoner.model.Soru;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tasarım Deseni: Strategy (Strateji) Pattern.
 * Farklı yarışma modlarının soru hazırlama stratejisini ve soru başına süresini soyutlar;
 * OyunMotoru çalışma zamanında seçilen modu değiştirmeden bu arayüz üzerinden çalıştırır.
 */
public interface OyunModu {

    String getModAdi();

    int getSoruSuresiSn();

    List<Soru> sorulariHazirla(SoruDAO soruDAO);

    /**
     * Seviye 1, 2 ve 3'ten dörder soru çekerek 12 soruluk standart akışı hazırlar.
     */
    static List<Soru> seviyeliSorulariGetir(SoruDAO soruDAO) {
        if (soruDAO == null) {
            throw new IllegalArgumentException("SoruDAO boş olamaz.");
        }
        try {
            List<Soru> sorular = new ArrayList<>(12);
            sorular.addAll(soruDAO.seviyeyeGoreRastgeleGetir(1, 4));
            sorular.addAll(soruDAO.seviyeyeGoreRastgeleGetir(2, 4));
            sorular.addAll(soruDAO.seviyeyeGoreRastgeleGetir(3, 4));
            return sorular;
        } catch (SQLException e) {
            throw new IllegalStateException("Sorular veritabanından hazırlanırken hata oluştu: " + e.getMessage(), e);
        }
    }
}
