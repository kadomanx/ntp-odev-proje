package com.milyoner.mode;

import com.milyoner.database.SoruDAO;
import com.milyoner.model.Soru;
import java.util.List;

/**
 * Tasarım Deseni: Strategy Pattern (Somut Strateji).
 * 12 soruyu soru başına 15 saniyelik hızlı tempoda sunan zamana karşı moddur.
 */
public class ZamanaKarsiMod implements OyunModu {

    @Override
    public String getModAdi() {
        return "Zamana Karşı";
    }

    @Override
    public int getSoruSuresiSn() {
        return 15;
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
