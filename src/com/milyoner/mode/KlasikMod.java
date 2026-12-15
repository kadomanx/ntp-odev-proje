package com.milyoner.mode;

import com.milyoner.database.SoruDAO;
import com.milyoner.model.Soru;
import java.util.List;

/**
 * Tasarım Deseni: Strategy Pattern (Somut Strateji).
 * Seviye 1, 2 ve 3'ten dörder soru (toplam 12 soru) ve 30 sn süre sunan klasik moddur.
 */
public class KlasikMod implements OyunModu {

    @Override
    public String getModAdi() {
        return "Klasik Mod";
    }

    @Override
    public int getSoruSuresiSn() {
        return 30;
    }

    @Override
    public List<Soru> sorulariHazirla(SoruDAO soruDAO) {
        return OyunModu.seviyeliSorulariGetir(soruDAO);
    }

    @Override
    public String toString() {
        return getModAdi();
    }
}
