package com.milyoner.game;

/**
 * Oyuncunun bir soruya verdiği yanıt, süre dolumu veya çekilme sonrası oluşan sonucu taşır.
 */
public class CevapSonucu {

    private final boolean dogruMu;
    private final char dogruSik;
    private final int kazanilanGuncelOdul;
    private final OyunDurumu yeniDurum;
    private final String ozetMesaj;

    public CevapSonucu(boolean dogruMu, char dogruSik, int kazanilanGuncelOdul,
                       OyunDurumu yeniDurum, String ozetMesaj) {
        this.dogruMu = dogruMu;
        this.dogruSik = Character.toUpperCase(dogruSik);
        this.kazanilanGuncelOdul = kazanilanGuncelOdul;
        this.yeniDurum = yeniDurum;
        this.ozetMesaj = ozetMesaj;
    }

    public boolean isDogruMu() {
        return dogruMu;
    }

    public char getDogruSik() {
        return dogruSik;
    }

    public int getKazanilanGuncelOdul() {
        return kazanilanGuncelOdul;
    }

    public OyunDurumu getYeniDurum() {
        return yeniDurum;
    }

    public String getOzetMesaj() {
        return ozetMesaj;
    }

    @Override
    public String toString() {
        return String.format("[%s] Doğru Şık: %c | Ödül: %,d TL | %s",
                yeniDurum, dogruSik, kazanilanGuncelOdul, ozetMesaj);
    }
}
