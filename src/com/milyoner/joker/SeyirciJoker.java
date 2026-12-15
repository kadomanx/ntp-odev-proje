package com.milyoner.joker;

import com.milyoner.model.Soru;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * OOP İlkeleri: Inheritance & Polymorphism (Joker alt sınıfı).
 * uygula() metodunu ezerek soru zorluğuna göre toplamı %100 olan seyirci dağılımı üretir.
 */
public class SeyirciJoker extends Joker {

    private static final char[] TUM_SIKLAR = {'A', 'B', 'C', 'D'};
    private final Random random = new Random();

    @Override
    public String getAd() {
        return "Seyirciye Sor";
    }

    @Override
    public String getKod() {
        return "Seyirci";
    }

    @Override
    protected JokerSonucu uygula(Soru soru, Set<Character> mevcutElenenSiklar) {
        char dogruSik = Character.toUpperCase(soru.getDogruSik());
        List<Character> aktifler = aktifSiklariGetir(mevcutElenenSiklar);

        Map<Character, Integer> dagilim = new LinkedHashMap<>();
        for (char sik : TUM_SIKLAR) {
            dagilim.put(sik, 0);
        }

        List<Character> aktifYanlislar = new ArrayList<>();
        for (char sik : aktifler) {
            if (sik != dogruSik) {
                aktifYanlislar.add(sik);
            }
        }

        if (aktifYanlislar.isEmpty()) {
            if (aktifler.contains(dogruSik)) {
                dagilim.put(dogruSik, 100);
            }
        } else {
            int dogruYuzde = dogruYuzdesiSec(soru.getSeviye());
            dagilim.put(dogruSik, dogruYuzde);

            int kalan = 100 - dogruYuzde;
            for (int i = 0; i < aktifYanlislar.size(); i++) {
                char yanlisSik = aktifYanlislar.get(i);
                if (i == aktifYanlislar.size() - 1) {
                    dagilim.put(yanlisSik, kalan);
                } else {
                    int pay = kalan > 0 ? random.nextInt(kalan + 1) : 0;
                    dagilim.put(yanlisSik, pay);
                    kalan -= pay;
                }
            }
        }

        StringBuilder ozet = new StringBuilder("Seyirci oylaması: ");
        boolean ilk = true;
        for (Map.Entry<Character, Integer> entry : dagilim.entrySet()) {
            if (!ilk) {
                ozet.append(" | ");
            }
            ozet.append(entry.getKey()).append(": %").append(entry.getValue());
            ilk = false;
        }

        return new JokerSonucu(getAd(), ozet.toString(), Collections.emptySet(), dagilim);
    }

    private int dogruYuzdesiSec(int seviye) {
        return switch (seviye) {
            case 1 -> 65 + random.nextInt(21); // %65 - %85
            case 2 -> 50 + random.nextInt(21); // %50 - %70
            default -> 35 + random.nextInt(21); // %35 - %55
        };
    }
}
