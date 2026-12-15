package com.milyoner.game;

import com.milyoner.database.SkorDAO;
import com.milyoner.database.SoruDAO;
import com.milyoner.joker.Joker;
import com.milyoner.joker.JokerSonucu;
import com.milyoner.joker.SeyirciJoker;
import com.milyoner.joker.TelefonJoker;
import com.milyoner.joker.YariYariyaJoker;
import com.milyoner.mode.OyunModu;
import com.milyoner.model.OyunDetayi;
import com.milyoner.model.Skor;
import com.milyoner.model.Soru;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Mimari İlke: Separation of Concerns (İş Mantığı Katmanı — Swing bağımsız).
 * 12 basamaklı ödül ağacını, 2. ve 7. soru baraj kurallarını, joker kullanımını,
 * süre/çekilme durumlarını ve oyun sonu skor+detay DB kaydını yönetir.
 */
public class OyunMotoru {

    public static final int[] ODUL_AGACI = {
            1000, 2000, 5000, 7500, 10000, 20000,
            50000, 100000, 200000, 300000, 500000, 1000000
    };

    private static final int BIRINCI_BARAJ_SORU = 2;
    private static final int IKINCI_BARAJ_SORU = 7;

    private final SoruDAO soruDAO;
    private final SkorDAO skorDAO;
    private final List<Joker> jokerler;
    private final List<OyunDetayi> oyunDetaylari;
    private final Set<Character> mevcutElenenSiklar;

    private String oyuncuAdi;
    private OyunModu oyunModu;
    private List<Soru> sorular;
    private int mevcutSoruIndeksi;
    private int dogruBilinenSayisi;
    private int kazanilanFinalOdul;
    private OyunDurumu durum;
    private boolean soruCevaplandiMi;
    private boolean skorKaydedildiMi;
    private int sonKaydedilenSkorId;
    private String buSorudaKullanilanJoker;

    public OyunMotoru() {
        this(new SoruDAO(), new SkorDAO());
    }

    public OyunMotoru(SoruDAO soruDAO, SkorDAO skorDAO) {
        if (soruDAO == null || skorDAO == null) {
            throw new IllegalArgumentException("DAO bağımlılıkları boş olamaz.");
        }
        this.soruDAO = soruDAO;
        this.skorDAO = skorDAO;
        this.jokerler = new ArrayList<>();
        this.oyunDetaylari = new ArrayList<>();
        this.mevcutElenenSiklar = new LinkedHashSet<>();
        this.sorular = new ArrayList<>();
        this.sonKaydedilenSkorId = -1;
    }

    /**
     * Seçilen oyuncu adı ve oyun modu stratejisi ile yeni bir yarışma oturumu başlatır.
     */
    public void baslat(String oyuncuAdi, OyunModu mod) {
        if (mod == null) {
            throw new IllegalArgumentException("Oyun modu seçilmelidir.");
        }

        List<Soru> hazirlananSorular = mod.sorulariHazirla(soruDAO);
        if (hazirlananSorular == null || hazirlananSorular.isEmpty()) {
            throw new IllegalStateException("Seçilen mod (" + mod.getModAdi()
                    + ") için veritabanında hiç soru bulunamadı.\n"
                    + "Admin panelinden soru ekleyebilir veya farklı bir mod seçebilirsiniz.");
        }

        this.oyuncuAdi = (oyuncuAdi == null || oyuncuAdi.trim().isEmpty())
                ? "Misafir"
                : oyuncuAdi.trim();
        this.oyunModu = mod;
        this.sorular = new ArrayList<>(hazirlananSorular);

        this.jokerler.clear();
        this.jokerler.add(new YariYariyaJoker());
        this.jokerler.add(new SeyirciJoker());
        this.jokerler.add(new TelefonJoker());

        this.oyunDetaylari.clear();
        this.mevcutElenenSiklar.clear();
        this.mevcutSoruIndeksi = 0;
        this.dogruBilinenSayisi = 0;
        this.kazanilanFinalOdul = 0;
        this.soruCevaplandiMi = false;
        this.skorKaydedildiMi = false;
        this.sonKaydedilenSkorId = -1;
        this.buSorudaKullanilanJoker = null;
        this.durum = OyunDurumu.DEVAM_EDIYOR;
    }

    /**
     * Belirtilen indeksteki jokeri polimorfik olarak çalıştırır.
     */
    public JokerSonucu jokerKullan(int jokerIndex) {
        aktifSoruyuKontrolEt();
        if (jokerIndex < 0 || jokerIndex >= jokerler.size()) {
            throw new IllegalArgumentException("Geçersiz joker indeksi: " + jokerIndex);
        }

        Joker joker = jokerler.get(jokerIndex);
        JokerSonucu sonuc = joker.calistir(getMevcutSoru(), mevcutElenenSiklar);
        mevcutElenenSiklar.addAll(sonuc.getElenenSiklar());
        jokerKaydiniEkle(joker.getKod());
        return sonuc;
    }

    /**
     * Oyuncunun şık seçimini değerlendirir, detayı kaydeder ve gerekirse oyunu sonlandırır.
     */
    public CevapSonucu cevapVer(char secilenSik, int gecenSureSn) {
        aktifSoruyuKontrolEt();
        char normalized = Character.toUpperCase(secilenSik);
        if (normalized < 'A' || normalized > 'D') {
            throw new IllegalArgumentException("Geçersiz şık seçimi: " + secilenSik);
        }

        Soru mevcutSoru = getMevcutSoru();
        char dogruSik = Character.toUpperCase(mevcutSoru.getDogruSik());
        boolean dogruMu = (normalized == dogruSik);

        oyunDetaylari.add(new OyunDetayi(
                mevcutSoru.getId(),
                normalized,
                dogruMu,
                Math.max(0, gecenSureSn),
                buSorudaKullanilanJoker
        ));
        soruCevaplandiMi = true;

        if (dogruMu) {
            dogruBilinenSayisi++;
            int guncelOdul = hesaplaBasamakOdulu(dogruBilinenSayisi);
            if (mevcutSoruIndeksi >= sorular.size() - 1) {
                durum = OyunDurumu.KAZANDI;
                kazanilanFinalOdul = guncelOdul;
                skoruKaydet();
                return new CevapSonucu(true, dogruSik, kazanilanFinalOdul, durum,
                        String.format("Tebrikler! Tüm soruları bilerek %,d TL kazandınız!", kazanilanFinalOdul));
            }
            return new CevapSonucu(true, dogruSik, guncelOdul, durum,
                    String.format("Doğru cevap! Güncel ödülünüz: %,d TL", guncelOdul));
        }

        durum = OyunDurumu.ELENDI;
        kazanilanFinalOdul = getBarajOdulu();
        skoruKaydet();
        return new CevapSonucu(false, dogruSik, kazanilanFinalOdul, durum,
                String.format("Yanlış cevap! Doğru şık %c idi. Kazandığınız ödül: %,d TL",
                        dogruSik, kazanilanFinalOdul));
    }

    /**
     * Soru süresi dolduğunda oyunu baraj ödülüyle sonlandırır ve DB'ye kaydeder.
     */
    public CevapSonucu sureBitti(int gecenSureSn) {
        int barajOdul = getBarajOdulu();
        return oyunuSonlandir(
                'T',
                OyunDurumu.SURE_BITTI,
                barajOdul,
                gecenSureSn,
                String.format("Süreniz doldu! Kazandığınız baraj ödülü: %,d TL", barajOdul)
        );
    }

    /**
     * Oyuncu yarışmadan çekildiğinde o ana kadar garantilediği ödülle oyunu sonlandırır.
     */
    public CevapSonucu cekil(int gecenSureSn) {
        int garantiOdul = hesaplaBasamakOdulu(dogruBilinenSayisi);
        return oyunuSonlandir(
                'W',
                OyunDurumu.CEKILDI,
                garantiOdul,
                gecenSureSn,
                String.format("Yarışmadan çekildiniz. Kazandığınız ödül: %,d TL", garantiOdul)
        );
    }

    /**
     * Doğru yanıt gösteriminden sonra bir sonraki soruya geçiş yapar.
     */
    public boolean sonrakiSoruyaGec() {
        if (durum != OyunDurumu.DEVAM_EDIYOR || !soruCevaplandiMi) {
            return false;
        }
        if (mevcutSoruIndeksi >= sorular.size() - 1) {
            return false;
        }
        mevcutSoruIndeksi++;
        soruCevaplandiMi = false;
        buSorudaKullanilanJoker = null;
        mevcutElenenSiklar.clear();
        return true;
    }

    public Soru getMevcutSoru() {
        if (sorular.isEmpty() || mevcutSoruIndeksi < 0 || mevcutSoruIndeksi >= sorular.size()) {
            return null;
        }
        return sorular.get(mevcutSoruIndeksi);
    }

    public int getMevcutSoruIndeksi() {
        return mevcutSoruIndeksi;
    }

    public int getToplamSoruSayisi() {
        return sorular.size();
    }

    public int getGuncelOdul() {
        if (durum == OyunDurumu.DEVAM_EDIYOR) {
            return hesaplaBasamakOdulu(dogruBilinenSayisi);
        }
        return kazanilanFinalOdul;
    }

    public int getBarajOdulu() {
        if (dogruBilinenSayisi >= IKINCI_BARAJ_SORU) {
            return ODUL_AGACI[IKINCI_BARAJ_SORU - 1];
        }
        if (dogruBilinenSayisi >= BIRINCI_BARAJ_SORU) {
            return ODUL_AGACI[BIRINCI_BARAJ_SORU - 1];
        }
        return 0;
    }

    public int[] getOdulAgaci() {
        return ODUL_AGACI.clone();
    }

    public List<Joker> getJokerler() {
        return Collections.unmodifiableList(jokerler);
    }

    public OyunDurumu getDurum() {
        return durum;
    }

    public String getOyuncuAdi() {
        return oyuncuAdi;
    }

    public OyunModu getOyunModu() {
        return oyunModu;
    }

    public Set<Character> getMevcutElenenSiklar() {
        return Collections.unmodifiableSet(mevcutElenenSiklar);
    }

    public int getSonKaydedilenSkorId() {
        return sonKaydedilenSkorId;
    }

    private CevapSonucu oyunuSonlandir(char islemKodu, OyunDurumu yeniDurum, int odul,
                                       int gecenSureSn, String mesaj) {
        aktifSoruyuKontrolEt();
        Soru mevcutSoru = getMevcutSoru();
        char dogruSik = Character.toUpperCase(mevcutSoru.getDogruSik());

        oyunDetaylari.add(new OyunDetayi(
                mevcutSoru.getId(),
                islemKodu,
                false,
                Math.max(0, gecenSureSn),
                buSorudaKullanilanJoker
        ));
        soruCevaplandiMi = true;
        durum = yeniDurum;
        kazanilanFinalOdul = odul;
        skoruKaydet();

        return new CevapSonucu(false, dogruSik, kazanilanFinalOdul, durum, mesaj);
    }

    private void aktifSoruyuKontrolEt() {
        if (durum != OyunDurumu.DEVAM_EDIYOR || getMevcutSoru() == null) {
            throw new IllegalStateException("Aktif bir yarışma oturumu bulunmuyor.");
        }
        if (soruCevaplandiMi) {
            throw new IllegalStateException("Bu soru zaten yanıtlandı; bir sonraki soruya geçilmelidir.");
        }
    }

    private int hesaplaBasamakOdulu(int bilinenSayisi) {
        if (bilinenSayisi <= 0) {
            return 0;
        }
        int guvenliIndeks = Math.min(bilinenSayisi, ODUL_AGACI.length) - 1;
        return ODUL_AGACI[guvenliIndeks];
    }

    private void jokerKaydiniEkle(String jokerKodu) {
        if (buSorudaKullanilanJoker == null) {
            buSorudaKullanilanJoker = kisalt(jokerKodu, 30);
        } else {
            buSorudaKullanilanJoker = kisalt(buSorudaKullanilanJoker + "," + jokerKodu, 30);
        }
    }

    private void skoruKaydet() {
        if (skorKaydedildiMi) {
            return;
        }
        Skor skor = new Skor(
                kisalt(oyuncuAdi, 50),
                kisalt(oyunModu.getModAdi(), 30),
                kazanilanFinalOdul,
                mevcutSoruIndeksi + 1
        );
        try {
            this.sonKaydedilenSkorId = skorDAO.skorVeDetaylariKaydet(skor, oyunDetaylari);
            this.skorKaydedildiMi = true;
        } catch (SQLException e) {
            throw new IllegalStateException("Skor veritabanına kaydedilirken hata oluştu: " + e.getMessage(), e);
        }
    }

    private String kisalt(String metin, int maxUzunluk) {
        if (metin == null) {
            return "";
        }
        return metin.length() <= maxUzunluk ? metin : metin.substring(0, maxUzunluk);
    }
}
