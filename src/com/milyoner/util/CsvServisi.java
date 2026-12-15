package com.milyoner.util;

import com.milyoner.database.KategoriDAO;
import com.milyoner.database.SoruDAO;
import com.milyoner.model.Kategori;
import com.milyoner.model.Skor;
import com.milyoner.model.Soru;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * File I/O (UTF-8 / BOM) & RFC 4180 CSV Servisi.
 * Liderlik tablosunu Excel uyumlu UTF-8 BOM CSV olarak dışa aktarır ve
 * tırnaklı CSV dosyalarından otomatik kategori oluşturmalı toplu soru içe aktarımı yapar.
 */
public class CsvServisi {

    private static final String UTF8_BOM = "\uFEFF";
    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Liderlik tablosu skorlarını Excel uyumlu UTF-8 BOM CSV dosyasına yazar.
     */
    public void liderlikTablosunuDisaAktar(List<Skor> skorlar, File hedefDosya) throws IOException {
        if (hedefDosya == null) {
            throw new IllegalArgumentException("Hedef dosya seçilmelidir.");
        }

        File ustKlasor = hedefDosya.getParentFile();
        if (ustKlasor != null && !ustKlasor.exists()) {
            ustKlasor.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(hedefDosya), StandardCharsets.UTF_8))) {
            writer.write(UTF8_BOM);
            writer.write("Sira,Oyuncu,OyunModu,KazanilanOdul,UlasilanSoru,Tarih");
            writer.newLine();

            if (skorlar != null) {
                int sira = 1;
                for (Skor skor : skorlar) {
                    String tarihStr = skor.getTarih() != null ? skor.getTarih().format(TARIH_FORMATI) : "";
                    String satir = String.join(",",
                            String.valueOf(sira++),
                            csvKacis(skor.getOyuncuAdi()),
                            csvKacis(skor.getOyunModu()),
                            String.valueOf(skor.getKazanilanOdul()),
                            String.valueOf(skor.getUlasilanSoru()),
                            csvKacis(tarihStr)
                    );
                    writer.write(satir);
                    writer.newLine();
                }
            }
        }
    }

    /**
     * UTF-8 CSV dosyasından soruları okur, eksik kategorileri oluşturur ve veritabanına ekler.
     */
    public int sorulariIceAktar(File kaynakDosya, KategoriDAO kategoriDAO, SoruDAO soruDAO) throws IOException {
        if (kaynakDosya == null || !kaynakDosya.isFile()) {
            throw new IOException("Geçerli bir CSV dosyası bulunamadı.");
        }
        if (kategoriDAO == null || soruDAO == null) {
            throw new IllegalArgumentException("DAO nesneleri boş olamaz.");
        }

        List<String[]> gecerliSatirlar = gecerliSatirlariOku(kaynakDosya);
        if (gecerliSatirlar.isEmpty()) {
            return 0;
        }

        try {
            Map<String, Integer> kategoriOnbellegi = new HashMap<>();
            for (Kategori k : kategoriDAO.tumKategorileriGetir()) {
                kategoriOnbellegi.put(k.getAd().trim().toLowerCase(Locale.ROOT), k.getId());
            }

            List<Soru> eklenecekSorular = new ArrayList<>();
            for (String[] sutunlar : gecerliSatirlar) {
                String kategoriAdi = sutunlar[0].trim();
                String kategoriAnahtar = kategoriAdi.toLowerCase(Locale.ROOT);

                Integer kategoriId = kategoriOnbellegi.get(kategoriAnahtar);
                if (kategoriId == null) {
                    Kategori mevcut = kategoriDAO.adIleGetir(kategoriAdi);
                    if (mevcut != null) {
                        kategoriId = mevcut.getId();
                    } else {
                        kategoriId = kategoriDAO.ekle(kategoriAdi);
                    }
                    kategoriOnbellegi.put(kategoriAnahtar, kategoriId);
                }

                Soru soru = new Soru(
                        kategoriId,
                        sutunlar[1].trim(),
                        sutunlar[2].trim(),
                        sutunlar[3].trim(),
                        sutunlar[4].trim(),
                        sutunlar[5].trim(),
                        sutunlar[6].trim().toUpperCase(Locale.ROOT).charAt(0),
                        Integer.parseInt(sutunlar[7].trim())
                );
                eklenecekSorular.add(soru);
            }

            return soruDAO.topluEkle(eklenecekSorular);
        } catch (SQLException e) {
            throw new IOException("Sorular veritabanına aktarılırken hata oluştu: " + e.getMessage(), e);
        }
    }

    /**
     * CSV dosyasındaki başlık ve geçersiz satırları ayıklayıp geçerli 8 sütunlu satırları döndürür.
     */
    public List<String[]> gecerliSatirlariOku(File kaynakDosya) throws IOException {
        List<String[]> sonuc = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(kaynakDosya), StandardCharsets.UTF_8))) {
            String satir;
            boolean ilkSatir = true;

            while ((satir = reader.readLine()) != null) {
                if (ilkSatir) {
                    if (satir.startsWith(UTF8_BOM)) {
                        satir = satir.substring(1);
                    }
                    ilkSatir = false;
                }

                if (satir.trim().isEmpty()) {
                    continue;
                }

                List<String> parcalar = satiriAyristir(satir);
                if (parcalar.size() != 8) {
                    continue;
                }

                // Başlık satırını atla
                if (parcalar.get(0).trim().equalsIgnoreCase("kategori")
                        && parcalar.get(1).trim().equalsIgnoreCase("soru_metni")) {
                    continue;
                }

                if (satirGecerliMi(parcalar)) {
                    sonuc.add(parcalar.toArray(new String[0]));
                }
            }
        }
        return sonuc;
    }

    /**
     * Tırnak içindeki virgülleri ve çift tırnak kaçışlarını ("") destekleyen RFC 4180 CSV ayrıştırıcısı.
     */
    public List<String> satiriAyristir(String satir) {
        List<String> alanlar = new ArrayList<>();
        StringBuilder mevcut = new StringBuilder();
        boolean tirnakIcinde = false;

        for (int i = 0; i < satir.length(); i++) {
            char c = satir.charAt(i);
            if (c == '"') {
                if (tirnakIcinde && i + 1 < satir.length() && satir.charAt(i + 1) == '"') {
                    mevcut.append('"');
                    i++;
                } else {
                    tirnakIcinde = !tirnakIcinde;
                }
            } else if (c == ',' && !tirnakIcinde) {
                alanlar.add(mevcut.toString());
                mevcut.setLength(0);
            } else {
                mevcut.append(c);
            }
        }
        alanlar.add(mevcut.toString());
        return alanlar;
    }

    private boolean satirGecerliMi(List<String> parcalar) {
        for (int i = 0; i < 6; i++) {
            if (parcalar.get(i).trim().isEmpty()) {
                return false;
            }
        }

        String dogruSik = parcalar.get(6).trim().toUpperCase(Locale.ROOT);
        if (dogruSik.length() != 1 || "ABCD".indexOf(dogruSik.charAt(0)) < 0) {
            return false;
        }

        try {
            int seviye = Integer.parseInt(parcalar.get(7).trim());
            return seviye >= 1 && seviye <= 3;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String csvKacis(String deger) {
        if (deger == null) {
            return "";
        }
        boolean ozelKarakterVar = deger.contains(",") || deger.contains("\"")
                || deger.contains("\n") || deger.contains("\r");
        if (!ozelKarakterVar) {
            return deger;
        }
        return "\"" + deger.replace("\"", "\"\"") + "\"";
    }
}
