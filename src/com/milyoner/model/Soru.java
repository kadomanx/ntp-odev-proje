package com.milyoner.model;

/**
 * Yarışma sorusunu, şıklarını, doğru cevabını ve zorluk seviyesini tutan model sınıfı.
 */
public class Soru {

    private int id;
    private int kategoriId;
    private String kategoriAdi;
    private String soruMetni;
    private String sikA;
    private String sikB;
    private String sikC;
    private String sikD;
    private char dogruSik;
    private int seviye;

    public Soru() {
    }

    public Soru(int kategoriId, String soruMetni, String sikA, String sikB,
                String sikC, String sikD, char dogruSik, int seviye) {
        this.kategoriId = kategoriId;
        this.soruMetni = soruMetni;
        this.sikA = sikA;
        this.sikB = sikB;
        this.sikC = sikC;
        this.sikD = sikD;
        this.dogruSik = Character.toUpperCase(dogruSik);
        this.seviye = seviye;
    }

    public Soru(int id, int kategoriId, String kategoriAdi, String soruMetni,
                String sikA, String sikB, String sikC, String sikD,
                char dogruSik, int seviye) {
        this.id = id;
        this.kategoriId = kategoriId;
        this.kategoriAdi = kategoriAdi;
        this.soruMetni = soruMetni;
        this.sikA = sikA;
        this.sikB = sikB;
        this.sikC = sikC;
        this.sikD = sikD;
        this.dogruSik = Character.toUpperCase(dogruSik);
        this.seviye = seviye;
    }

    /**
     * Verilen şık harfine ('A'-'D') karşılık gelen seçenek metnini döndürür.
     */
    public String getSikMetni(char sik) {
        return switch (Character.toUpperCase(sik)) {
            case 'A' -> sikA;
            case 'B' -> sikB;
            case 'C' -> sikC;
            case 'D' -> sikD;
            default -> "";
        };
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getKategoriAdi() {
        return kategoriAdi;
    }

    public void setKategoriAdi(String kategoriAdi) {
        this.kategoriAdi = kategoriAdi;
    }

    public String getSoruMetni() {
        return soruMetni;
    }

    public void setSoruMetni(String soruMetni) {
        this.soruMetni = soruMetni;
    }

    public String getSikA() {
        return sikA;
    }

    public void setSikA(String sikA) {
        this.sikA = sikA;
    }

    public String getSikB() {
        return sikB;
    }

    public void setSikB(String sikB) {
        this.sikB = sikB;
    }

    public String getSikC() {
        return sikC;
    }

    public void setSikC(String sikC) {
        this.sikC = sikC;
    }

    public String getSikD() {
        return sikD;
    }

    public void setSikD(String sikD) {
        this.sikD = sikD;
    }

    public char getDogruSik() {
        return dogruSik;
    }

    public void setDogruSik(char dogruSik) {
        this.dogruSik = Character.toUpperCase(dogruSik);
    }

    public int getSeviye() {
        return seviye;
    }

    public void setSeviye(int seviye) {
        this.seviye = seviye;
    }

    @Override
    public String toString() {
        return String.format("[%d] (Seviye %d - %s) %s", id, seviye,
                kategoriAdi != null ? kategoriAdi : "Kategori #" + kategoriId, soruMetni);
    }
}
