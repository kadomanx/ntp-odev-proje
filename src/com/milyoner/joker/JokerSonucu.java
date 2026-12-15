package com.milyoner.joker;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Bir joker kullanımının arayüze bağımsız sonucunu taşıyan model sınıfı.
 */
public class JokerSonucu {

    private final String jokerAdi;
    private final String mesaj;
    private final Set<Character> elenenSiklar;
    private final Map<Character, Integer> yuzdeDagilimi;

    public JokerSonucu(String jokerAdi, String mesaj,
                       Set<Character> elenenSiklar,
                       Map<Character, Integer> yuzdeDagilimi) {
        this.jokerAdi = jokerAdi;
        this.mesaj = mesaj;
        this.elenenSiklar = elenenSiklar == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(elenenSiklar));
        this.yuzdeDagilimi = yuzdeDagilimi == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(yuzdeDagilimi));
    }

    public String getJokerAdi() {
        return jokerAdi;
    }

    public String getMesaj() {
        return mesaj;
    }

    public Set<Character> getElenenSiklar() {
        return elenenSiklar;
    }

    public Map<Character, Integer> getYuzdeDagilimi() {
        return yuzdeDagilimi;
    }

    @Override
    public String toString() {
        return jokerAdi + ": " + mesaj;
    }
}
