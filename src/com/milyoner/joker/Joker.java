package com.milyoner.joker;

import com.milyoner.model.Soru;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * OOP İlkeleri: Abstraction & Template Method Pattern.
 * Tüm joker türleri için ortak sözleşmeyi tanımlar; final calistir() metodu
 * tek seferlik kullanım kuralını garanti edip alt sınıfların uygula() metodunu çağırır.
 */
public abstract class Joker {

    private static final char[] TUM_SIKLAR = {'A', 'B', 'C', 'D'};

    protected boolean kullanildiMi;

    public abstract String getAd();

    public abstract String getKod();

    public boolean isKullanildiMi() {
        return kullanildiMi;
    }

    public void sifirla() {
        this.kullanildiMi = false;
    }

    /**
     * Jokeri tek seferlik kullanım kuralına göre çalıştırır ve alt sınıfın uygulamasını çağırır.
     */
    public final JokerSonucu calistir(Soru soru, Set<Character> mevcutElenenSiklar) {
        if (soru == null) {
            throw new IllegalArgumentException("Joker çalıştırmak için geçerli bir soru gereklidir.");
        }
        if (kullanildiMi) {
            throw new IllegalStateException(getAd() + " jokeri zaten kullanıldı.");
        }
        kullanildiMi = true;
        Set<Character> guvenliElenen = mevcutElenenSiklar == null
                ? Collections.emptySet()
                : mevcutElenenSiklar;
        return uygula(soru, guvenliElenen);
    }

    protected abstract JokerSonucu uygula(Soru soru, Set<Character> mevcutElenenSiklar);

    protected List<Character> aktifSiklariGetir(Set<Character> mevcutElenenSiklar) {
        List<Character> aktifler = new ArrayList<>();
        for (char sik : TUM_SIKLAR) {
            if (mevcutElenenSiklar == null || !mevcutElenenSiklar.contains(sik)) {
                aktifler.add(sik);
            }
        }
        return aktifler;
    }
}
