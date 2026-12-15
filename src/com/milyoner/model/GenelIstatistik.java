package com.milyoner.model;

/**
 * Uygulama genelindeki toplam oyun, ortalama ödül, süre ve joker kullanım özeti DTO sınıfı.
 */
public class GenelIstatistik {

    private int toplamOyunSayisi;
    private double ortalamaOdul;
    private double ortalamaCevapSuresiSn;
    private String enCokKullanilanJoker;

    public GenelIstatistik() {
    }

    public GenelIstatistik(int toplamOyunSayisi, double ortalamaOdul,
                           double ortalamaCevapSuresiSn, String enCokKullanilanJoker) {
        this.toplamOyunSayisi = toplamOyunSayisi;
        this.ortalamaOdul = ortalamaOdul;
        this.ortalamaCevapSuresiSn = ortalamaCevapSuresiSn;
        this.enCokKullanilanJoker = enCokKullanilanJoker;
    }

    public int getToplamOyunSayisi() {
        return toplamOyunSayisi;
    }

    public void setToplamOyunSayisi(int toplamOyunSayisi) {
        this.toplamOyunSayisi = toplamOyunSayisi;
    }

    public double getOrtalamaOdul() {
        return ortalamaOdul;
    }

    public void setOrtalamaOdul(double ortalamaOdul) {
        this.ortalamaOdul = ortalamaOdul;
    }

    public double getOrtalamaCevapSuresiSn() {
        return ortalamaCevapSuresiSn;
    }

    public void setOrtalamaCevapSuresiSn(double ortalamaCevapSuresiSn) {
        this.ortalamaCevapSuresiSn = ortalamaCevapSuresiSn;
    }

    public String getEnCokKullanilanJoker() {
        return enCokKullanilanJoker;
    }

    public void setEnCokKullanilanJoker(String enCokKullanilanJoker) {
        this.enCokKullanilanJoker = enCokKullanilanJoker;
    }

    @Override
    public String toString() {
        return String.format("Toplam Oyun: %d | Ort. Ödül: %,.0f TL | Ort. Süre: %.1f sn | En Çok Joker: %s",
                toplamOyunSayisi, ortalamaOdul, ortalamaCevapSuresiSn,
                enCokKullanilanJoker != null ? enCokKullanilanJoker : "Yok");
    }
}
