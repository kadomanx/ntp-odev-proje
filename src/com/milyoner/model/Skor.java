package com.milyoner.model;

import java.time.LocalDateTime;

/**
 * Bir yarışma oturumunun (run) genel sonuç kaydını temsil eden model sınıfı.
 */
public class Skor {

    private int id;
    private String oyuncuAdi;
    private String oyunModu;
    private int kazanilanOdul;
    private int ulasilanSoru;
    private LocalDateTime tarih;

    public Skor() {
    }

    public Skor(String oyuncuAdi, String oyunModu, int kazanilanOdul, int ulasilanSoru) {
        this.oyuncuAdi = oyuncuAdi;
        this.oyunModu = oyunModu;
        this.kazanilanOdul = kazanilanOdul;
        this.ulasilanSoru = ulasilanSoru;
    }

    public Skor(int id, String oyuncuAdi, String oyunModu, int kazanilanOdul,
                int ulasilanSoru, LocalDateTime tarih) {
        this.id = id;
        this.oyuncuAdi = oyuncuAdi;
        this.oyunModu = oyunModu;
        this.kazanilanOdul = kazanilanOdul;
        this.ulasilanSoru = ulasilanSoru;
        this.tarih = tarih;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOyuncuAdi() {
        return oyuncuAdi;
    }

    public void setOyuncuAdi(String oyuncuAdi) {
        this.oyuncuAdi = oyuncuAdi;
    }

    public String getOyunModu() {
        return oyunModu;
    }

    public void setOyunModu(String oyunModu) {
        this.oyunModu = oyunModu;
    }

    public int getKazanilanOdul() {
        return kazanilanOdul;
    }

    public void setKazanilanOdul(int kazanilanOdul) {
        this.kazanilanOdul = kazanilanOdul;
    }

    public int getUlasilanSoru() {
        return ulasilanSoru;
    }

    public void setUlasilanSoru(int ulasilanSoru) {
        this.ulasilanSoru = ulasilanSoru;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %,d TL | %d. Soru",
                oyuncuAdi, oyunModu, kazanilanOdul, ulasilanSoru);
    }
}
