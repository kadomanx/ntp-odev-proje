package com.milyoner.joker;

import com.milyoner.model.Soru;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * OOP İlkeleri: Inheritance & Polymorphism (Joker alt sınıfı).
 * uygula() metodunu ezerek soru zorluğuna bağlı doğruluk olasılığıyla arkadaş önerisi üretir.
 */
public class TelefonJoker extends Joker {

    private final Random random = new Random();

    @Override
    public String getAd() {
        return "Telefon Jokeri";
    }

    @Override
    public String getKod() {
        return "Telefon";
    }

    @Override
    protected JokerSonucu uygula(Soru soru, Set<Character> mevcutElenenSiklar) {
        char dogruSik = Character.toUpperCase(soru.getDogruSik());
        List<Character> aktifler = aktifSiklariGetir(mevcutElenenSiklar);

        List<Character> aktifYanlislar = new ArrayList<>();
        for (char sik : aktifler) {
            if (sik != dogruSik) {
                aktifYanlislar.add(sik);
            }
        }

        int dogruOlasiYuzde = switch (soru.getSeviye()) {
            case 1 -> 90;
            case 2 -> 75;
            default -> 60;
        };

        boolean dogruOner = aktifYanlislar.isEmpty() || random.nextInt(100) < dogruOlasiYuzde;
        char onerilenSik = dogruOner
                ? dogruSik
                : aktifYanlislar.get(random.nextInt(aktifYanlislar.size()));

        String cumleBaslangici = switch (soru.getSeviye()) {
            case 1 -> "Alo! Bu sorudan oldukça eminim:";
            case 2 -> "Alo! Biraz düşündüm ama cevabım:";
            default -> "Alo! Zor bir soruymuş ama tahminim:";
        };

        String mesaj = String.format("%s Bence doğru cevap %c (%s).",
                cumleBaslangici, onerilenSik, soru.getSikMetni(onerilenSik));

        return new JokerSonucu(getAd(), mesaj, Collections.emptySet(), Collections.emptyMap());
    }
}
