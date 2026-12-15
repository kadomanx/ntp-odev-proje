package com.milyoner.model;

/**
 * Bir oyun oturumunda yanıtlanan her bir soruya ait detay kaydını tutan model sınıfı.
 * verilenCevap değerleri: 'A', 'B', 'C', 'D', 'T' (süre doldu), 'W' (çekildi).
 */
public class OyunDetayi {

    private int id;
    private int skorId;
    private int soruId;
    private char verilenCevap;
    private boolean dogruMu;
    private int cevapSuresiSn;
    private String kullanilanJoker;

    public OyunDetayi() {
    }

    public OyunDetayi(int soruId, char verilenCevap, boolean dogruMu,
                      int cevapSuresiSn, String kullanilanJoker) {
        this.soruId = soruId;
        this.verilenCevap = Character.toUpperCase(verilenCevap);
        this.dogruMu = dogruMu;
        this.cevapSuresiSn = cevapSuresiSn;
        this.kullanilanJoker = kullanilanJoker;
    }

    public OyunDetayi(int id, int skorId, int soruId, char verilenCevap,
                      boolean dogruMu, int cevapSuresiSn, String kullanilanJoker) {
        this.id = id;
        this.skorId = skorId;
        this.soruId = soruId;
        this.verilenCevap = Character.toUpperCase(verilenCevap);
        this.dogruMu = dogruMu;
        this.cevapSuresiSn = cevapSuresiSn;
        this.kullanilanJoker = kullanilanJoker;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSkorId() {
        return skorId;
    }

    public void setSkorId(int skorId) {
        this.skorId = skorId;
    }

    public int getSoruId() {
        return soruId;
    }

    public void setSoruId(int soruId) {
        this.soruId = soruId;
    }

    public char getVerilenCevap() {
        return verilenCevap;
    }

    public void setVerilenCevap(char verilenCevap) {
        this.verilenCevap = Character.toUpperCase(verilenCevap);
    }

    public boolean isDogruMu() {
        return dogruMu;
    }

    public void setDogruMu(boolean dogruMu) {
        this.dogruMu = dogruMu;
    }

    public int getCevapSuresiSn() {
        return cevapSuresiSn;
    }

    public void setCevapSuresiSn(int cevapSuresiSn) {
        this.cevapSuresiSn = cevapSuresiSn;
    }

    public String getKullanilanJoker() {
        return kullanilanJoker;
    }

    public void setKullanilanJoker(String kullanilanJoker) {
        this.kullanilanJoker = kullanilanJoker;
    }

    @Override
    public String toString() {
        return String.format("Soru #%d | Cevap: %c | Doğru: %s | Süre: %d sn | Joker: %s",
                soruId, verilenCevap, dogruMu ? "Evet" : "Hayır",
                cevapSuresiSn, kullanilanJoker != null ? kullanilanJoker : "Yok");
    }
}
