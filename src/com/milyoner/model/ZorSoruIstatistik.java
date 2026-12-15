package com.milyoner.model;

/**
 * En yüksek elenme / yanlış cevap oranına sahip soruların istatistik DTO sınıfı.
 */
public class ZorSoruIstatistik {

    private int soruId;
    private String soruMetni;
    private String kategoriAdi;
    private int seviye;
    private int toplamSorulma;
    private int yanlisSayisi;
    private double elenmeOrani;

    public ZorSoruIstatistik() {
    }

    public ZorSoruIstatistik(int soruId, String soruMetni, String kategoriAdi, int seviye,
                             int toplamSorulma, int yanlisSayisi, double elenmeOrani) {
        this.soruId = soruId;
        this.soruMetni = soruMetni;
        this.kategoriAdi = kategoriAdi;
        this.seviye = seviye;
        this.toplamSorulma = toplamSorulma;
        this.yanlisSayisi = yanlisSayisi;
        this.elenmeOrani = elenmeOrani;
    }

    public int getSoruId() {
        return soruId;
    }

    public void setSoruId(int soruId) {
        this.soruId = soruId;
    }

    public String getSoruMetni() {
        return soruMetni;
    }

    public void setSoruMetni(String soruMetni) {
        this.soruMetni = soruMetni;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public void setKategoriAdi(String kategoriAdi) {
        this.kategoriAdi = kategoriAdi;
    }

    public int getSeviye() {
        return seviye;
    }

    public void setSeviye(int seviye) {
        this.seviye = seviye;
    }

    public int getToplamSorulma() {
        return toplamSorulma;
    }

    public void setToplamSorulma(int toplamSorulma) {
        this.toplamSorulma = toplamSorulma;
    }

    public int getYanlisSayisi() {
        return yanlisSayisi;
    }

    public void setYanlisSayisi(int yanlisSayisi) {
        this.yanlisSayisi = yanlisSayisi;
    }

    public double getElenmeOrani() {
        return elenmeOrani;
    }

    public void setElenmeOrani(double elenmeOrani) {
        this.elenmeOrani = elenmeOrani;
    }

    @Override
    public String toString() {
        return String.format("#%d (%s, Seviye %d): %d/%d yanlış (%%%.1f) - %s",
                soruId, kategoriAdi, seviye, yanlisSayisi, toplamSorulma, elenmeOrani, soruMetni);
    }
}
