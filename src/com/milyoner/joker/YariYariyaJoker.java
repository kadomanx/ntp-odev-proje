package com.milyoner.joker;

import com.milyoner.model.Soru;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * OOP İlkeleri: Inheritance & Polymorphism (Joker alt sınıfı).
 * uygula() metodunu ezerek doğru şık dışındaki iki yanlış şıkkı rastgele eler.
 */
public class YariYariyaJoker extends Joker {

    private final Random random = new Random();

    @Override
    public String getAd() {
        return "%50 Yarı Yarıya";
    }

    @Override
    public String getKod() {
        return "YariYariya";
    }

    @Override
    protected JokerSonucu uygula(Soru soru, Set<Character> mevcutElenenSiklar) {
        char dogruSik = Character.toUpperCase(soru.getDogruSik());
        List<Character> yanlisSiklar = new ArrayList<>();

        for (char sik : aktifSiklariGetir(mevcutElenenSiklar)) {
            if (sik != dogruSik) {
                yanlisSiklar.add(sik);
            }
        }

        Collections.shuffle(yanlisSiklar, random);
        Set<Character> elenenler = new LinkedHashSet<>();
        int elenecekAdet = Math.min(2, yanlisSiklar.size());
        for (int i = 0; i < elenecekAdet; i++) {
            elenenler.add(yanlisSiklar.get(i));
        }

        String mesaj = elenenler.isEmpty()
                ? "Elenecek uygun yanlış şık kalmadı."
                : "İki yanlış şık elendi: " + elenenler.stream()
                        .map(String::valueOf)
                        .reduce((a, b) -> a + " ve " + b)
                        .orElse("");

        return new JokerSonucu(getAd(), mesaj, elenenler, Collections.emptyMap());
    }
}
