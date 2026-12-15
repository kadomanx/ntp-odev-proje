package com.milyoner.model;

/**
 * Kategori bazlı doğruluk oranı ve ortalama cevap süresi analizini tutan DTO sınıfı.
 */
public class KategoriIstatistik {

    private String kategoriAdi;
    private int toplamCevap;
    private int dogruSayisi;
    private double basariYuzdesi;
    private double ortalamaSureSn;

    public KategoriIstatistik() {
    }

    public KategoriIstatistik(String kategoriAdi, int toplamCevap, int dogruSayisi,
                              double basariYuzdesi, double ortalamaSureSn) {
        this.kategoriAdi = kategoriAdi;
        this.toplamCevap = toplamCevap;
        this.dogruSayisi = dogruSayisi;
        this.basariYuzdesi = basariYuzdesi;
        this.ortalamaSureSn = ortalamaSureSn;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public void setKategoriAdi(String kategoriAdi) {
        this.kategoriAdi = kategoriAdi;
    }

    public int getToplamCevap() {
        return toplamCevap;
    }

    public void setToplamCevap(int toplamCevap) {
        this.toplamCevap = toplamCevap;
    }

    public int getDogruSayisi() {
        return dogruSayisi;
    }

    public void setDogruSayisi(int dogruSayisi) {
        this.dogruSayisi = dogruSayisi;
    }

    public double getBasariYuzdesi() {
        return basariYuzdesi;
    }

    public void setBasariYuzdesi(double basariYuzdesi) {
        this.basariYuzdesi = basariYuzdesi;
    }

    public double getOrtalamaSureSn() {
        return ortalamaSureSn;
    }

    public void setOrtalamaSureSn(double ortalamaSureSn) {
        this.ortalamaSureSn = ortalamaSureSn;
    }

    @Override
    public String toString() {
        return String.format("%s: %d/%d doğru (%%%.1f) | Ort. Süre: %.1f sn",
                kategoriAdi, dogruSayisi, toplamCevap, basariYuzdesi, ortalamaSureSn);
    }
}
