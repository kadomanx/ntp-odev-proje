package com.milyoner.ui;

import com.milyoner.game.CevapSonucu;
import com.milyoner.game.OyunDurumu;
import com.milyoner.game.OyunMotoru;
import com.milyoner.joker.Joker;
import com.milyoner.joker.JokerSonucu;
import com.milyoner.mode.OyunModu;
import com.milyoner.model.Soru;
import com.milyoner.util.SesMotoru;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Aktif yarışma oturumunu yöneten oyun ekranı. Tüm kurallar ve ödül hesapları OyunMotoru'na delege edilir.
 */
public class OyunEkrani extends Tema.StudyoPanel {

    private static final long serialVersionUID = 1L;
    private static final char[] SIK_HARFLERI = {'A', 'B', 'C', 'D'};

    private final AnaPencere anaPencere;
    private final transient OyunMotoru motor;

    private final JLabel oyuncuModEtiketi;
    private final DaireselSayac daireselSayac;
    private final JLabel soruSayacEtiketi;
    private final JLabel kategoriZorlukEtiketi;
    private final SoruAltiGenPaneli soruAltiGenPaneli;

    private final Tema.YuvarlakButon sesButonu;
    private final Tema.YuvarlakButon[] jokerButonlari = new Tema.YuvarlakButon[3];
    private final Tema.YuvarlakButon cekilButonu;
    private final Tema.YuvarlakButon menuButonu;
    private final MilyonerSikButonu[] sikButonlari = new MilyonerSikButonu[4];
    private final JPanel odulAgaciPaneli;

    private Timer geriSayimTimer;
    private Timer gecisTimer;
    private int kalanSureSn;
    private int toplamSoruSuresiSn;
    private boolean cevapKilitli;

    private String sonOyuncuAdi;
    private transient OyunModu sonOyunModu;

    public OyunEkrani(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        this.motor = new OyunMotoru();

        setLayout(new BorderLayout(18, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 22, 20, 22));

        // 1. Üst Kontrol Çubuğu
        JPanel ustBar = Tema.yuvarlakKartOlustur(Tema.CERCEVE_LACIVERT, 18, 8, 14);
        ustBar.setLayout(new BorderLayout(12, 0));

        oyuncuModEtiketi = new JLabel("Yarışmacı | Mod");
        oyuncuModEtiketi.setFont(Tema.FONT_ALT_BASLIK);
        oyuncuModEtiketi.setForeground(Tema.METIN_BEYAZ);

        daireselSayac = new DaireselSayac();

        JPanel sagKontroller = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sagKontroller.setOpaque(false);

        jokerButonlari[0] = Tema.lacivertButonOlustur("50:50");
        jokerButonlari[1] = Tema.lacivertButonOlustur("Seyirci");
        jokerButonlari[2] = Tema.lacivertButonOlustur("Telefon");
        for (int i = 0; i < 3; i++) {
            final int indeks = i;
            jokerButonlari[i].addActionListener(e -> jokerKullan(indeks));
            sagKontroller.add(jokerButonlari[i]);
        }

        cekilButonu = Tema.ikincilButonOlustur("Çekil");
        cekilButonu.renkleriAyarla(new Color(0x5B, 0x43, 0x10), Tema.TURUNCU, Tema.ALTIN, Tema.METIN_BEYAZ);
        cekilButonu.addActionListener(e -> cekilIslemi());
        sagKontroller.add(cekilButonu);

        sesButonu = Tema.ikincilButonOlustur("Ses: Açık");
        sesButonu.addActionListener(e -> {
            SesMotoru.setSessiz(!SesMotoru.isSessiz());
            SesMotoru.butonCal();
            anaPencere.sesButonlariniSenkronizeEt();
        });
        sagKontroller.add(sesButonu);

        menuButonu = Tema.tehlikeButonOlustur("Menüye Dön");
        menuButonu.addActionListener(e -> menuyeDonOnayli());
        sagKontroller.add(menuButonu);

        JPanel solUst = new JPanel(new GridBagLayout());
        solUst.setOpaque(false);
        solUst.add(oyuncuModEtiketi);

        JPanel ortaUst = new JPanel(new GridBagLayout());
        ortaUst.setOpaque(false);
        ortaUst.add(daireselSayac);

        JPanel sagUst = new JPanel(new GridBagLayout());
        sagUst.setOpaque(false);
        sagUst.add(sagKontroller);

        ustBar.add(solUst, BorderLayout.WEST);
        ustBar.add(ortaUst, BorderLayout.CENTER);
        ustBar.add(sagUst, BorderLayout.EAST);
        add(ustBar, BorderLayout.NORTH);

        // 2. Orta Alan (Soru Bilgisi + Altıgen Soru Kutusu + 2x2 Altıgen Şıklar)
        JPanel ortaPanel = new JPanel(new BorderLayout(0, 12));
        ortaPanel.setOpaque(false);

        JPanel soruBilgiBar = new JPanel(new BorderLayout());
        soruBilgiBar.setOpaque(false);
        soruBilgiBar.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        soruSayacEtiketi = new JLabel("Soru 1 / 12");
        soruSayacEtiketi.setFont(Tema.FONT_ALT_BASLIK);
        soruSayacEtiketi.setForeground(Tema.ALTIN);

        kategoriZorlukEtiketi = new JLabel("Kategori | Zorluk", SwingConstants.RIGHT);
        kategoriZorlukEtiketi.setFont(Tema.FONT_BUTON);
        kategoriZorlukEtiketi.setForeground(Tema.METIN_GRI);

        soruBilgiBar.add(soruSayacEtiketi, BorderLayout.WEST);
        soruBilgiBar.add(kategoriZorlukEtiketi, BorderLayout.EAST);
        ortaPanel.add(soruBilgiBar, BorderLayout.NORTH);

        soruAltiGenPaneli = new SoruAltiGenPaneli();
        ortaPanel.add(soruAltiGenPaneli, BorderLayout.CENTER);

        JPanel siklarPaneli = new JPanel(new GridLayout(2, 2, 12, 12));
        siklarPaneli.setOpaque(false);
        siklarPaneli.setPreferredSize(new Dimension(0, 194));

        for (int i = 0; i < 4; i++) {
            final char sik = SIK_HARFLERI[i];
            MilyonerSikButonu btn = new MilyonerSikButonu(sik);
            btn.addActionListener(e -> sikSecildi(sik));
            sikButonlari[i] = btn;
            siklarPaneli.add(btn);
        }
        ortaPanel.add(siklarPaneli, BorderLayout.SOUTH);
        add(ortaPanel, BorderLayout.CENTER);

        // 3. Sağ Panel (Ödül Ağacı)
        JPanel sagKapsayici = Tema.yuvarlakKartOlustur(Tema.CERCEVE_LACIVERT, 18, 12, 12);
        sagKapsayici.setLayout(new BorderLayout(0, 10));
        sagKapsayici.setPreferredSize(new Dimension(262, 0));

        JLabel odulBaslik = new JLabel("ÖDÜL AĞACI", SwingConstants.CENTER);
        odulBaslik.setFont(Tema.FONT_ALT_BASLIK);
        odulBaslik.setForeground(Tema.ALTIN);
        odulBaslik.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xC9, 0x97, 0x10, 130)),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)
        ));
        sagKapsayici.add(odulBaslik, BorderLayout.NORTH);

        odulAgaciPaneli = new JPanel();
        odulAgaciPaneli.setOpaque(false);
        sagKapsayici.add(odulAgaciPaneli, BorderLayout.CENTER);

        add(sagKapsayici, BorderLayout.EAST);
    }

    /**
     * OyunMotoru üzerinden yeni bir yarışma başlatır ve ilk soruyu ekrana yükler.
     */
    public boolean oyunuBaslat(String oyuncuAdi, OyunModu mod) {
        zamanlayicilariDurdur();
        try {
            motor.baslat(oyuncuAdi, mod);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Yarışma başlatılamadı:\n" + e.getMessage(),
                    "Yarışma Başlatılamadı", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        this.sonOyuncuAdi = motor.getOyuncuAdi();
        this.sonOyunModu = mod;
        this.toplamSoruSuresiSn = mod.getSoruSuresiSn();

        oyuncuModEtiketi.setText("Yarışmacı: " + motor.getOyuncuAdi()
                + "   |   Mod: " + mod.getModAdi());
        sesButonunuGuncelle();
        soruyuEkranaYukle();
        return true;
    }

    public void sesButonunuGuncelle() {
        sesButonu.setText(SesMotoru.isSessiz() ? "Ses: Kapalı" : "Ses: Açık");
    }

    public void zamanlayicilariDurdur() {
        if (geriSayimTimer != null) {
            geriSayimTimer.stop();
            geriSayimTimer = null;
        }
        if (gecisTimer != null) {
            gecisTimer.stop();
            gecisTimer = null;
        }
    }

    private void soruyuEkranaYukle() {
        zamanlayicilariDurdur();
        cevapKilitli = false;

        Soru soru = motor.getMevcutSoru();
        if (soru == null) {
            return;
        }

        int mevcutNo = motor.getMevcutSoruIndeksi() + 1;
        int toplamSoru = motor.getToplamSoruSayisi();
        soruSayacEtiketi.setText("Soru " + mevcutNo + " / " + toplamSoru);

        String kategori = soru.getKategoriAdi() != null
                ? soru.getKategoriAdi()
                : "Kategori #" + soru.getKategoriId();
        kategoriZorlukEtiketi.setText(kategori + "  •  " + Tema.seviyeMetni(soru.getSeviye()));

        soruAltiGenPaneli.setSoruMetni(soru.getSoruMetni());

        Set<Character> elenenler = motor.getMevcutElenenSiklar();
        for (int i = 0; i < 4; i++) {
            char sik = SIK_HARFLERI[i];
            MilyonerSikButonu btn = sikButonlari[i];
            if (elenenler.contains(sik)) {
                btn.setElenmis();
            } else {
                btn.setCevap(soru.getSikMetni(sik));
            }
        }

        jokerButonlariniGuncelle(true);
        cekilButonu.setEnabled(true);
        odulAgaciniGuncelle();
        geriSayimiBaslat();
    }

    private void jokerButonlariniGuncelle(boolean aktifMi) {
        List<Joker> jokerler = motor.getJokerler();
        for (int i = 0; i < jokerButonlari.length && i < jokerler.size(); i++) {
            boolean musait = aktifMi && !jokerler.get(i).isKullanildiMi();
            jokerButonlari[i].setEnabled(musait);
        }
    }

    private void odulAgaciniGuncelle() {
        odulAgaciPaneli.removeAll();
        int toplam = motor.getToplamSoruSayisi();
        int aktifIndeks = motor.getMevcutSoruIndeksi();
        int[] oduller = motor.getOdulAgaci();

        odulAgaciPaneli.setLayout(new GridLayout(toplam, 1, 0, 5));

        for (int i = toplam - 1; i >= 0; i--) {
            int basamakNo = i + 1;
            int tutar = i < oduller.length ? oduller[i] : oduller[oduller.length - 1];
            boolean barajMi = (basamakNo == 2 || basamakNo == 7);
            boolean aktifMi = (i == aktifIndeks);
            boolean gecildiMi = (i < aktifIndeks);

            odulAgaciPaneli.add(new OdulBasamakSatiri(
                    basamakNo, Tema.tlFormatla(tutar), aktifMi, gecildiMi, barajMi));
        }

        odulAgaciPaneli.revalidate();
        odulAgaciPaneli.repaint();
    }

    private void geriSayimiBaslat() {
        kalanSureSn = toplamSoruSuresiSn;
        sureEtiketiniGuncelle();

        geriSayimTimer = new Timer(1000, e -> {
            kalanSureSn--;
            sureEtiketiniGuncelle();
            if (kalanSureSn > 0 && kalanSureSn <= 5) {
                SesMotoru.tikTakCal();
            }
            if (kalanSureSn <= 0) {
                sureDolduIslemi();
            }
        });
        geriSayimTimer.start();
    }

    private void sureEtiketiniGuncelle() {
        int gosterilen = Math.max(0, kalanSureSn);
        int toplam = Math.max(1, toplamSoruSuresiSn);
        daireselSayac.guncelle(gosterilen, toplam);
    }

    private int gecenSureHesapla() {
        return Math.max(1, toplamSoruSuresiSn - Math.max(0, kalanSureSn));
    }

    private void sikSecildi(char secilenSik) {
        if (cevapKilitli || motor.getDurum() != OyunDurumu.DEVAM_EDIYOR) {
            return;
        }
        cevapKilitli = true;
        zamanlayicilariDurdur();
        tumEtkilesimleriKilitle();
        SesMotoru.butonCal();

        CevapSonucu sonuc;
        try {
            sonuc = motor.cevapVer(secilenSik, gecenSureHesapla());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Cevap işlenirken hata oluştu:\n" + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            anaPencere.anaMenuyeDon();
            return;
        }

        int secilenIdx = secilenSik - 'A';
        int dogruIdx = sonuc.getDogruSik() - 'A';

        if (sonuc.isDogruMu()) {
            sikButonlari[secilenIdx].setDurum(MilyonerSikButonu.Durum.DOGRU);
            if (sonuc.getYeniDurum() == OyunDurumu.KAZANDI) {
                SesMotoru.zaferCal();
            } else {
                SesMotoru.dogruCal();
            }
        } else {
            sikButonlari[secilenIdx].setDurum(MilyonerSikButonu.Durum.YANLIS);
            if (dogruIdx >= 0 && dogruIdx < 4) {
                sikButonlari[dogruIdx].setDurum(MilyonerSikButonu.Durum.DOGRU);
            }
            SesMotoru.yanlisCal();
        }

        gecisTimer = new Timer(1200, e -> {
            if (sonuc.getYeniDurum() == OyunDurumu.DEVAM_EDIYOR) {
                if (motor.sonrakiSoruyaGec()) {
                    soruyuEkranaYukle();
                }
            } else {
                oyunSonuPenceresiniGoster(sonuc);
            }
        });
        gecisTimer.setRepeats(false);
        gecisTimer.start();
    }

    private void sureDolduIslemi() {
        if (cevapKilitli || motor.getDurum() != OyunDurumu.DEVAM_EDIYOR) {
            return;
        }
        cevapKilitli = true;
        zamanlayicilariDurdur();
        tumEtkilesimleriKilitle();
        SesMotoru.yanlisCal();

        try {
            CevapSonucu sonuc = motor.sureBitti(toplamSoruSuresiSn);
            int dogruIdx = sonuc.getDogruSik() - 'A';
            if (dogruIdx >= 0 && dogruIdx < 4) {
                sikButonlari[dogruIdx].setDurum(MilyonerSikButonu.Durum.DOGRU);
            }
            gecisTimer = new Timer(1200, e -> oyunSonuPenceresiniGoster(sonuc));
            gecisTimer.setRepeats(false);
            gecisTimer.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Süre bitimi kaydedilirken hata oluştu:\n" + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            anaPencere.anaMenuyeDon();
        }
    }

    private void cekilIslemi() {
        if (cevapKilitli || motor.getDurum() != OyunDurumu.DEVAM_EDIYOR) {
            return;
        }
        if (geriSayimTimer != null) {
            geriSayimTimer.stop();
        }

        String garantiOdul = Tema.tlFormatla(motor.getGuncelOdul());
        int secim = JOptionPane.showConfirmDialog(this,
                "Yarışmadan çekilmek istediğinize emin misiniz?\nAlacağınız ödül: " + garantiOdul,
                "Çekilme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (secim == JOptionPane.YES_OPTION) {
            cevapKilitli = true;
            zamanlayicilariDurdur();
            tumEtkilesimleriKilitle();
            SesMotoru.butonCal();
            try {
                CevapSonucu sonuc = motor.cekil(gecenSureHesapla());
                oyunSonuPenceresiniGoster(sonuc);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Çekilme işlemi kaydedilirken hata oluştu:\n" + e.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
                anaPencere.anaMenuyeDon();
            }
        } else if (geriSayimTimer != null && kalanSureSn > 0) {
            geriSayimTimer.start();
        }
    }

    private void jokerKullan(int jokerIndex) {
        if (cevapKilitli || motor.getDurum() != OyunDurumu.DEVAM_EDIYOR) {
            return;
        }

        boolean diyalogAcilacak = (jokerIndex == 1 || jokerIndex == 2);
        if (diyalogAcilacak && geriSayimTimer != null) {
            geriSayimTimer.stop();
        }

        try {
            JokerSonucu sonuc = motor.jokerKullan(jokerIndex);
            SesMotoru.jokerCal();
            jokerButonlariniGuncelle(true);

            if (jokerIndex == 0) {
                for (char elenen : sonuc.getElenenSiklar()) {
                    int idx = elenen - 'A';
                    if (idx >= 0 && idx < 4) {
                        sikButonlari[idx].setElenmis();
                    }
                }
            } else if (jokerIndex == 1) {
                seyirciDiyalogGoster(sonuc);
            } else {
                telefonDiyalogGoster(sonuc);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Joker Kullanılamadı", JOptionPane.WARNING_MESSAGE);
        } finally {
            if (diyalogAcilacak && !cevapKilitli && geriSayimTimer != null
                    && motor.getDurum() == OyunDurumu.DEVAM_EDIYOR && kalanSureSn > 0) {
                geriSayimTimer.start();
            }
        }
    }

    private void seyirciDiyalogGoster(JokerSonucu sonuc) {
        JDialog diyalog = new JDialog(anaPencere, "Seyirciye Sor", true);
        diyalog.setSize(450, 320);
        diyalog.setLocationRelativeTo(this);
        diyalog.setResizable(false);

        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setBackground(Tema.KART_ARKA_PLAN);
        icerik.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.ALTIN, 2),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));

        JLabel baslik = new JLabel("SEYİRCİ OYLAMA SONUÇLARI", SwingConstants.CENTER);
        baslik.setFont(Tema.FONT_ALT_BASLIK);
        baslik.setForeground(Tema.ALTIN);
        icerik.add(baslik, BorderLayout.NORTH);

        JPanel cubuklarPaneli = new JPanel(new GridLayout(4, 1, 0, 10));
        cubuklarPaneli.setOpaque(false);

        Map<Character, Integer> dagilim = sonuc.getYuzdeDagilimi();
        for (char sik : SIK_HARFLERI) {
            int yuzde = dagilim.getOrDefault(sik, 0);

            JPanel satir = new JPanel(new BorderLayout(10, 0));
            satir.setOpaque(false);

            JLabel sikLbl = new JLabel(sik + " Şıkkı");
            sikLbl.setFont(Tema.FONT_BUTON);
            sikLbl.setForeground(Tema.METIN_BEYAZ);
            sikLbl.setPreferredSize(new Dimension(65, 24));

            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(yuzde);
            bar.setStringPainted(true);
            bar.setString("%" + yuzde);
            bar.setFont(Tema.FONT_BUTON);
            bar.setForeground(Tema.ALTIN);
            bar.setBackground(Tema.ARKA_PLAN);
            bar.setBorder(BorderFactory.createLineBorder(Tema.CERCEVE_LACIVERT, 1));

            satir.add(sikLbl, BorderLayout.WEST);
            satir.add(bar, BorderLayout.CENTER);
            cubuklarPaneli.add(satir);
        }
        icerik.add(cubuklarPaneli, BorderLayout.CENTER);

        Tema.YuvarlakButon kapatBtn = Tema.altinButonOlustur("Devam Et");
        kapatBtn.addActionListener(e -> diyalog.dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.CENTER));
        alt.setOpaque(false);
        alt.add(kapatBtn);
        icerik.add(alt, BorderLayout.SOUTH);

        diyalog.setContentPane(icerik);
        diyalog.setVisible(true);
    }

    private void telefonDiyalogGoster(JokerSonucu sonuc) {
        JDialog diyalog = new JDialog(anaPencere, "Telefon Jokeri", true);
        diyalog.setSize(470, 240);
        diyalog.setLocationRelativeTo(this);
        diyalog.setResizable(false);

        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setBackground(Tema.KART_ARKA_PLAN);
        icerik.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.ALTIN, 2),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)));

        JLabel baslik = new JLabel("ARKADAŞINIZ HATTA", SwingConstants.CENTER);
        baslik.setFont(Tema.FONT_ALT_BASLIK);
        baslik.setForeground(Tema.ALTIN);
        icerik.add(baslik, BorderLayout.NORTH);

        JLabel mesaj = new JLabel("<html><div style='text-align:center;'>"
                + Tema.htmlKacis(sonuc.getMesaj()) + "</div></html>", SwingConstants.CENTER);
        mesaj.setFont(Tema.FONT_SIK);
        mesaj.setForeground(Tema.METIN_BEYAZ);
        icerik.add(mesaj, BorderLayout.CENTER);

        Tema.YuvarlakButon kapatBtn = Tema.altinButonOlustur("Teşekkürler, Devam Et");
        kapatBtn.addActionListener(e -> diyalog.dispose());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.CENTER));
        alt.setOpaque(false);
        alt.add(kapatBtn);
        icerik.add(alt, BorderLayout.SOUTH);

        diyalog.setContentPane(icerik);
        diyalog.setVisible(true);
    }

    private void oyunSonuPenceresiniGoster(CevapSonucu sonuc) {
        JDialog diyalog = new JDialog(anaPencere, "Yarışma Sona Erdi", true);
        diyalog.setSize(520, 320);
        diyalog.setLocationRelativeTo(this);
        diyalog.setResizable(false);
        diyalog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel icerik = new JPanel(new BorderLayout(0, 16));
        icerik.setBackground(Tema.KART_ARKA_PLAN);
        icerik.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.ALTIN, 2),
                BorderFactory.createEmptyBorder(22, 24, 20, 24)));

        String baslikMetni = switch (sonuc.getYeniDurum()) {
            case KAZANDI -> "TEBRİKLER! BÜYÜK ZAFER!";
            case CEKILDI -> "YARIŞMADAN ÇEKİLDİNİZ";
            case SURE_BITTI -> "SÜRE DOLDU";
            default -> "YARIŞMA SONA ERDİ";
        };
        Color baslikRengi = (sonuc.getYeniDurum() == OyunDurumu.KAZANDI)
                ? Tema.DOGRU_YESIL
                : (sonuc.getYeniDurum() == OyunDurumu.CEKILDI ? Tema.ALTIN : Tema.YANLIS_KIRMIZI);

        JLabel baslik = new JLabel(baslikMetni, SwingConstants.CENTER);
        baslik.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        baslik.setForeground(baslikRengi);
        icerik.add(baslik, BorderLayout.NORTH);

        JPanel orta = new JPanel();
        orta.setOpaque(false);
        orta.setLayout(new BoxLayout(orta, BoxLayout.Y_AXIS));

        JLabel odulLbl = new JLabel("Kazanılan Ödül: " + Tema.tlFormatla(sonuc.getKazanilanGuncelOdul()));
        odulLbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        odulLbl.setForeground(Tema.ALTIN);
        odulLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel soruLbl = new JLabel("Ulaşılan Soru: "
                + (motor.getMevcutSoruIndeksi() + 1) + " / " + motor.getToplamSoruSayisi());
        soruLbl.setFont(Tema.FONT_BUTON);
        soruLbl.setForeground(Tema.METIN_GRI);
        soruLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel ozetLbl = new JLabel("<html><div style='text-align:center; width:420px;'>"
                + Tema.htmlKacis(sonuc.getOzetMesaj()) + "</div></html>", SwingConstants.CENTER);
        ozetLbl.setFont(Tema.FONT_NORMAL);
        ozetLbl.setForeground(Tema.METIN_BEYAZ);
        ozetLbl.setAlignmentX(CENTER_ALIGNMENT);

        orta.add(Box.createVerticalStrut(6));
        orta.add(odulLbl);
        orta.add(Box.createVerticalStrut(8));
        orta.add(soruLbl);
        orta.add(Box.createVerticalStrut(14));
        orta.add(ozetLbl);
        icerik.add(orta, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        butonlar.setOpaque(false);

        Tema.YuvarlakButon tekrarBtn = Tema.altinButonOlustur("Tekrar Oyna");
        tekrarBtn.addActionListener(e -> {
            diyalog.dispose();
            anaPencere.oyunuBaslat(sonOyuncuAdi, sonOyunModu);
        });

        Tema.YuvarlakButon liderlikBtn = Tema.lacivertButonOlustur("Liderlik Tablosu");
        liderlikBtn.addActionListener(e -> {
            diyalog.dispose();
            anaPencere.liderligiAc();
        });

        Tema.YuvarlakButon menuBtn = Tema.ikincilButonOlustur("Ana Menü");
        menuBtn.addActionListener(e -> {
            diyalog.dispose();
            anaPencere.anaMenuyeDon();
        });

        butonlar.add(tekrarBtn);
        butonlar.add(liderlikBtn);
        butonlar.add(menuBtn);
        icerik.add(butonlar, BorderLayout.SOUTH);

        diyalog.setContentPane(icerik);
        diyalog.setVisible(true);
    }

    private void tumEtkilesimleriKilitle() {
        for (MilyonerSikButonu btn : sikButonlari) {
            btn.setEnabled(false);
        }
        jokerButonlariniGuncelle(false);
        cekilButonu.setEnabled(false);
    }

    private void menuyeDonOnayli() {
        if (motor.getDurum() == OyunDurumu.DEVAM_EDIYOR && !cevapKilitli) {
            if (geriSayimTimer != null) {
                geriSayimTimer.stop();
            }
            int secim = JOptionPane.showConfirmDialog(this,
                    "Aktif yarışma kaydedilmeden ana menüye dönülecek. Emin misiniz?",
                    "Ana Menüye Dön",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (secim != JOptionPane.YES_OPTION) {
                if (geriSayimTimer != null && kalanSureSn > 0) {
                    geriSayimTimer.start();
                }
                return;
            }
        }
        SesMotoru.butonCal();
        anaPencere.anaMenuyeDon();
    }

    private static List<String> metniSatirlaraBol(String metin, FontMetrics fm, int maxGenislik) {
        List<String> satirlar = new ArrayList<>();
        if (metin == null || metin.isBlank()) {
            return satirlar;
        }
        String[] paragraflar = metin.split("\\R");
        for (String paragraf : paragraflar) {
            String[] kelimeler = paragraf.trim().split("\\s+");
            StringBuilder satir = new StringBuilder();
            for (String kelime : kelimeler) {
                if (kelime.isEmpty()) {
                    continue;
                }
                if (satir.length() == 0) {
                    satir.append(kelime);
                } else if (fm.stringWidth(satir + " " + kelime) <= maxGenislik) {
                    satir.append(' ').append(kelime);
                } else {
                    satirlar.add(satir.toString());
                    satir = new StringBuilder(kelime);
                }
            }
            if (satir.length() > 0) {
                satirlar.add(satir.toString());
            }
        }
        return satirlar;
    }

    /**
     * Graphics2D.drawArc ile çizilen, son 5 saniyede kırmızıya dönen dairesel geri sayım halkası.
     */
    private static class DaireselSayac extends JComponent {

        private static final long serialVersionUID = 1L;

        private int kalanSure = 30;
        private int toplamSure = 30;

        DaireselSayac() {
            Dimension d = new Dimension(64, 64);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setOpaque(false);
        }

        void guncelle(int kalan, int toplam) {
            this.kalanSure = Math.max(0, kalan);
            this.toplamSure = Math.max(1, toplam);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.kaliteAyarla(g2);

            int pad = 7;
            int cap = Math.min(w, h) - pad * 2;
            int x = (w - cap) / 2;
            int y = (h - cap) / 2;

            // İç koyu daire
            g2.setColor(new Color(0x08, 0x10, 0x24));
            g2.fill(new Ellipse2D.Double(x, y, cap, cap));

            // Arka plan iz halkası
            g2.setColor(new Color(0x22, 0x33, 0x60));
            g2.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(x, y, cap, cap);

            boolean kritik = kalanSure <= 5;
            Color halkaRengi = kritik ? Tema.YANLIS_KIRMIZI : Tema.ALTIN;
            Color rakamRengi = kritik ? Tema.YANLIS_KIRMIZI : Tema.ACIK_ALTIN;

            float oran = Math.max(0f, Math.min(1f, kalanSure / (float) toplamSure));
            int aci = Math.round(360f * oran);
            if (aci > 0) {
                // Yumuşak parlama halkası
                g2.setColor(new Color(halkaRengi.getRed(), halkaRengi.getGreen(), halkaRengi.getBlue(), 60));
                g2.setStroke(new BasicStroke(8.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(x, y, cap, cap, 90, -aci);

                // Ana ilerleme yayı
                g2.setColor(halkaRengi);
                g2.setStroke(new BasicStroke(4.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(x, y, cap, cap, 90, -aci);
            }

            String sureYazi = String.valueOf(kalanSure);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
            g2.setColor(rakamRengi);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(sureYazi)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(sureYazi, tx, ty);

            g2.dispose();
        }
    }

    /**
     * Kim Milyoner Olmak İster stili altıgen çerçeveli, metni yatay ve dikey tam ortalayan soru kutusu.
     */
    private static class SoruAltiGenPaneli extends JPanel {

        private static final long serialVersionUID = 1L;
        private String soruMetni = "";

        SoruAltiGenPaneli() {
            setOpaque(false);
        }

        void setSoruMetni(String metin) {
            this.soruMetni = metin != null ? metin : "";
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.kaliteAyarla(g2);

            double insetX = 26.0;
            double topY = 10.0;
            double botY = h - 10.0;
            double cy = h / 2.0;
            double bevel = Math.min(46.0, Math.max(22.0, (botY - topY) * 0.34));

            // Yan yatay uzantı çizgileri
            g2.setStroke(new BasicStroke(2.2f));
            g2.setPaint(new GradientPaint(0f, (float) cy, new Color(0xF5, 0xB7, 0x00, 40),
                    (float) insetX, (float) cy, Tema.ALTIN));
            g2.drawLine(0, (int) Math.round(cy), (int) Math.round(insetX), (int) Math.round(cy));

            g2.setPaint(new GradientPaint((float) (w - insetX), (float) cy, Tema.ALTIN,
                    (float) w, (float) cy, new Color(0xF5, 0xB7, 0x00, 40)));
            g2.drawLine((int) Math.round(w - insetX), (int) Math.round(cy), w, (int) Math.round(cy));

            // Altıgen şekil
            Path2D.Double altigen = altigenYolu(insetX, topY, w - insetX, botY, bevel);

            g2.setPaint(new GradientPaint(0f, (float) topY, new Color(0x16, 0x28, 0x5A),
                    0f, (float) botY, new Color(0x0B, 0x15, 0x33)));
            g2.fill(altigen);

            // İç ince vurgu çizgisi
            Path2D.Double icAltigen = altigenYolu(
                    insetX + 4.0, topY + 3.5, w - insetX - 4.0, botY - 3.5, Math.max(16.0, bevel - 3.0));
            g2.setColor(new Color(0x6D, 0x90, 0xE0, 70));
            g2.setStroke(new BasicStroke(1.1f));
            g2.draw(icAltigen);

            // Dış altın çerçeve
            g2.setColor(Tema.ALTIN);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(altigen);

            // Soru metnini yatay ve dikey tam ortaya yerleştir
            if (!soruMetni.isEmpty()) {
                int maxGenislik = Math.max(140, w - (int) Math.round(2 * (insetX + bevel + 18)));
                int maxYukseklik = Math.max(50, h - 40);

                int fontBoyutu = 23;
                Font secilenFont = new Font(Font.SANS_SERIF, Font.BOLD, fontBoyutu);
                g2.setFont(secilenFont);
                FontMetrics fm = g2.getFontMetrics();
                List<String> satirlar = metniSatirlaraBol(soruMetni, fm, maxGenislik);
                int satirAraligi = Math.round(fm.getHeight() * 1.18f);

                while (satirlar.size() * satirAraligi > maxYukseklik && fontBoyutu > 16) {
                    fontBoyutu--;
                    secilenFont = new Font(Font.SANS_SERIF, Font.BOLD, fontBoyutu);
                    g2.setFont(secilenFont);
                    fm = g2.getFontMetrics();
                    satirlar = metniSatirlaraBol(soruMetni, fm, maxGenislik);
                    satirAraligi = Math.round(fm.getHeight() * 1.16f);
                }

                if (!satirlar.isEmpty()) {
                    int toplamMetinH = (satirlar.size() - 1) * satirAraligi + fm.getHeight();
                    int baslangicY = (h - toplamMetinH) / 2 + fm.getAscent();

                    for (int i = 0; i < satirlar.size(); i++) {
                        String satir = satirlar.get(i);
                        int tx = (w - fm.stringWidth(satir)) / 2;
                        int ty = baslangicY + i * satirAraligi;

                        g2.setColor(new Color(0, 0, 0, 120));
                        g2.drawString(satir, tx + 1, ty + 1);

                        g2.setColor(Tema.METIN_BEYAZ);
                        g2.drawString(satir, tx, ty);
                    }
                }
            }

            g2.dispose();
        }

        private static Path2D.Double altigenYolu(double x1, double y1, double x2, double y2, double bevel) {
            double cy = (y1 + y2) / 2.0;
            Path2D.Double p = new Path2D.Double();
            p.moveTo(x1 + bevel, y1);
            p.lineTo(x2 - bevel, y1);
            p.lineTo(x2, cy);
            p.lineTo(x2 - bevel, y2);
            p.lineTo(x1 + bevel, y2);
            p.lineTo(x1, cy);
            p.closePath();
            return p;
        }
    }

    /**
     * Yanları sivri altıgen formlu, elmas simgeli, hover/doğru/yanlış/50:50 durumlu şık butonu.
     */
    private static class MilyonerSikButonu extends JButton {

        private static final long serialVersionUID = 1L;

        enum Durum {
            NORMAL, DOGRU, YANLIS, ELENMIS
        }

        private final char sikHarfi;
        private String cevapMetni = "";
        private Durum durum = Durum.NORMAL;
        private boolean fareUzerinde = false;

        MilyonerSikButonu(char sikHarfi) {
            this.sikHarfi = sikHarfi;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled() && durum == Durum.NORMAL) {
                        fareUzerinde = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    fareUzerinde = false;
                    repaint();
                }
            });
        }

        void setCevap(String metin) {
            this.cevapMetni = metin != null ? metin : "";
            this.durum = Durum.NORMAL;
            setEnabled(true);
            repaint();
        }

        void setElenmis() {
            this.cevapMetni = "";
            this.durum = Durum.ELENMIS;
            this.fareUzerinde = false;
            setEnabled(false);
            repaint();
        }

        void setDurum(Durum durum) {
            this.durum = durum;
            this.fareUzerinde = false;
            repaint();
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            if (!b) {
                fareUzerinde = false;
            }
            setCursor(b ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.kaliteAyarla(g2);

            double stub = 10.0;
            double topY = 4.0;
            double botY = h - 4.0;
            double cy = h / 2.0;
            double bevel = Math.min(24.0, (botY - topY) * 0.32);

            Color ustDolgu;
            Color altDolgu;
            Color cerceveRengi;
            Color elmasRengi;
            Color harfRengi;
            Color yaziRengi;
            float cerceveKalinlik = 2.0f;

            switch (durum) {
                case DOGRU -> {
                    ustDolgu = new Color(0x2E, 0xCC, 0x71);
                    altDolgu = new Color(0x1C, 0x8F, 0x4D);
                    cerceveRengi = Tema.METIN_BEYAZ;
                    elmasRengi = Tema.ARKA_PLAN;
                    harfRengi = Tema.ARKA_PLAN;
                    yaziRengi = Tema.ARKA_PLAN;
                    cerceveKalinlik = 2.4f;
                }
                case YANLIS -> {
                    ustDolgu = new Color(0xE7, 0x4C, 0x3C);
                    altDolgu = new Color(0xA3, 0x22, 0x17);
                    cerceveRengi = Tema.METIN_BEYAZ;
                    elmasRengi = Tema.METIN_BEYAZ;
                    harfRengi = Tema.METIN_BEYAZ;
                    yaziRengi = Tema.METIN_BEYAZ;
                    cerceveKalinlik = 2.4f;
                }
                case ELENMIS -> {
                    ustDolgu = new Color(0x0A, 0x11, 0x24, 150);
                    altDolgu = new Color(0x07, 0x0C, 0x1B, 150);
                    cerceveRengi = new Color(0x22, 0x31, 0x58, 130);
                    elmasRengi = new Color(0x42, 0x51, 0x78, 90);
                    harfRengi = Tema.PASIF_METIN;
                    yaziRengi = Tema.PASIF_METIN;
                    cerceveKalinlik = 1.2f;
                }
                default -> {
                    if (isEnabled() && getModel().isPressed()) {
                        ustDolgu = new Color(0x2F, 0x4C, 0x99);
                        altDolgu = new Color(0x1B, 0x30, 0x68);
                        cerceveRengi = Tema.ACIK_ALTIN;
                        elmasRengi = Tema.ACIK_ALTIN;
                        harfRengi = Tema.ACIK_ALTIN;
                        yaziRengi = Tema.METIN_BEYAZ;
                        cerceveKalinlik = 2.4f;
                    } else if (isEnabled() && fareUzerinde) {
                        ustDolgu = new Color(0x26, 0x45, 0x92);
                        altDolgu = new Color(0x16, 0x2B, 0x61);
                        cerceveRengi = Tema.ACIK_ALTIN;
                        elmasRengi = Tema.ACIK_ALTIN;
                        harfRengi = Tema.ACIK_ALTIN;
                        yaziRengi = Tema.METIN_BEYAZ;
                        cerceveKalinlik = 2.4f;
                    } else {
                        ustDolgu = new Color(0x16, 0x28, 0x59);
                        altDolgu = new Color(0x0D, 0x19, 0x3B);
                        cerceveRengi = isEnabled() ? Tema.ALTIN : new Color(0x8B, 0x75, 0x34);
                        elmasRengi = Tema.ALTIN;
                        harfRengi = Tema.ALTIN;
                        yaziRengi = Tema.METIN_BEYAZ;
                        cerceveKalinlik = 1.8f;
                    }
                }
            }

            // Yan bağlantı çizgileri
            g2.setColor(cerceveRengi);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(0, (int) Math.round(cy), (int) Math.round(stub), (int) Math.round(cy));
            g2.drawLine((int) Math.round(w - stub), (int) Math.round(cy), w, (int) Math.round(cy));

            // Altıgen gövde
            Path2D.Double altigen = new Path2D.Double();
            altigen.moveTo(stub + bevel, topY);
            altigen.lineTo(w - stub - bevel, topY);
            altigen.lineTo(w - stub, cy);
            altigen.lineTo(w - stub - bevel, botY);
            altigen.lineTo(stub + bevel, botY);
            altigen.lineTo(stub, cy);
            altigen.closePath();

            g2.setPaint(new GradientPaint(0f, (float) topY, ustDolgu, 0f, (float) botY, altDolgu));
            g2.fill(altigen);

            if (durum == Durum.NORMAL && isEnabled() && fareUzerinde) {
                g2.setColor(new Color(0xF5, 0xB7, 0x00, 75));
                g2.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(altigen);
            }

            g2.setColor(cerceveRengi);
            g2.setStroke(new BasicStroke(cerceveKalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(altigen);

            // Sol elmas simgesi
            double ex = stub + bevel + 11.0;
            Path2D.Double elmas = new Path2D.Double();
            elmas.moveTo(ex, cy - 4.5);
            elmas.lineTo(ex + 4.5, cy);
            elmas.lineTo(ex, cy + 4.5);
            elmas.lineTo(ex - 4.5, cy);
            elmas.closePath();
            g2.setColor(elmasRengi);
            g2.fill(elmas);

            if (durum != Durum.ELENMIS) {
                // Şık harfi (A:, B:, C:, D:)
                Font harfFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
                g2.setFont(harfFont);
                g2.setColor(harfRengi);
                FontMetrics fmHarf = g2.getFontMetrics();
                String harfMetni = sikHarfi + ":";
                int hx = (int) Math.round(ex + 10);
                int hy = (h - fmHarf.getHeight()) / 2 + fmHarf.getAscent();
                g2.drawString(harfMetni, hx, hy);

                // Cevap metni (gerekirse satıra sarılı ve dikey ortalı)
                int metinX = hx + fmHarf.stringWidth(harfMetni) + 9;
                int maxMetinW = Math.max(60, (int) Math.round(w - stub - bevel - 10) - metinX);

                int fontBoyut = 15;
                Font metinFont = new Font(Font.SANS_SERIF, Font.BOLD, fontBoyut);
                g2.setFont(metinFont);
                FontMetrics fmMetin = g2.getFontMetrics();
                List<String> satirlar = metniSatirlaraBol(cevapMetni, fmMetin, maxMetinW);
                int satirAraligi = Math.round(fmMetin.getHeight() * 1.12f);

                while (satirlar.size() * satirAraligi > h - 18 && fontBoyut > 12) {
                    fontBoyut--;
                    metinFont = new Font(Font.SANS_SERIF, Font.BOLD, fontBoyut);
                    g2.setFont(metinFont);
                    fmMetin = g2.getFontMetrics();
                    satirlar = metniSatirlaraBol(cevapMetni, fmMetin, maxMetinW);
                    satirAraligi = Math.round(fmMetin.getHeight() * 1.1f);
                }

                if (!satirlar.isEmpty()) {
                    g2.setColor(yaziRengi);
                    int toplamH = (satirlar.size() - 1) * satirAraligi + fmMetin.getHeight();
                    int baslangicY = (h - toplamH) / 2 + fmMetin.getAscent();
                    for (int i = 0; i < satirlar.size(); i++) {
                        g2.drawString(satirlar.get(i), metinX, baslangicY + i * satirAraligi);
                    }
                }
            }

            g2.dispose();
        }
    }

    /**
     * Ödül ağacındaki her bir basamağı yuvarlatılmış kart, yıldız/tik ve sağa hizalı TL tutarıyla çizer.
     */
    private static class OdulBasamakSatiri extends JPanel {

        private static final long serialVersionUID = 1L;

        private final int basamakNo;
        private final String tutarMetni;
        private final boolean aktif;
        private final boolean gecildi;
        private final boolean baraj;

        OdulBasamakSatiri(int basamakNo, String tutarMetni,
                          boolean aktif, boolean gecildi, boolean baraj) {
            this.basamakNo = basamakNo;
            this.tutarMetni = tutarMetni;
            this.aktif = aktif;
            this.gecildi = gecildi;
            this.baraj = baraj;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.kaliteAyarla(g2);

            RoundRectangle2D.Float sekil = new RoundRectangle2D.Float(
                    1f, 0.5f, w - 2f, h - 1.5f, 10f, 10f);

            Color solMetin;
            Color sagMetin;
            Color ikonRengi;
            Font satirFont = new Font(Font.SANS_SERIF,
                    (aktif || baraj) ? Font.BOLD : Font.PLAIN, 13);

            if (aktif) {
                g2.setPaint(new GradientPaint(0, 0, Tema.ACIK_ALTIN, w, 0, new Color(0xE6, 0xA4, 0x00)));
                g2.fill(sekil);
                g2.setColor(new Color(0xFF, 0xEA, 0xA7));
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(sekil);
                solMetin = new Color(0x08, 0x10, 0x24);
                sagMetin = new Color(0x08, 0x10, 0x24);
                ikonRengi = new Color(0x08, 0x10, 0x24);
            } else if (gecildi) {
                g2.setColor(new Color(0x11, 0x2F, 0x2B));
                g2.fill(sekil);
                g2.setColor(baraj ? new Color(0xD8, 0xE6, 0xFF) : new Color(0x23, 0x5E, 0x49));
                g2.setStroke(new BasicStroke(baraj ? 1.5f : 1.0f));
                g2.draw(sekil);
                solMetin = new Color(0x6C, 0xE0, 0xA0);
                sagMetin = new Color(0x6C, 0xE0, 0xA0);
                ikonRengi = new Color(0x5B, 0xD8, 0x92);
            } else if (baraj) {
                g2.setColor(new Color(0x17, 0x29, 0x59));
                g2.fill(sekil);
                g2.setColor(Tema.ALTIN);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(sekil);
                solMetin = Tema.ACIK_ALTIN;
                sagMetin = Tema.METIN_BEYAZ;
                ikonRengi = Tema.ALTIN;
            } else {
                g2.setColor(new Color(0x0B, 0x15, 0x33, 210));
                g2.fill(sekil);
                g2.setColor(new Color(0x1F, 0x31, 0x63));
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(sekil);
                solMetin = new Color(0x7F, 0x8F, 0xB8);
                sagMetin = new Color(0xCB, 0xD4, 0xEC);
                ikonRengi = Tema.METIN_GRI;
            }

            g2.setFont(satirFont);
            FontMetrics fm = g2.getFontMetrics();
            int yText = (h - fm.getHeight()) / 2 + fm.getAscent();

            // Sol: basamak numarası
            String noStr = String.format("%2d.", basamakNo);
            g2.setColor(solMetin);
            g2.drawString(noStr, 10, yText);

            // Basamak numarası yanında ikon (baraj yıldızı veya geçilen tik)
            float ikonX = 38f;
            float ikonY = h / 2f;
            if (gecildi) {
                g2.setColor(ikonRengi);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Float tik = new Path2D.Float();
                tik.moveTo(ikonX - 4f, ikonY);
                tik.lineTo(ikonX - 1f, ikonY + 3.5f);
                tik.lineTo(ikonX + 5f, ikonY - 3.5f);
                g2.draw(tik);
                if (baraj) {
                    yildizCiz(g2, ikonX + 13f, ikonY, 4.5f, ikonRengi);
                }
            } else if (baraj) {
                yildizCiz(g2, ikonX, ikonY, 5.2f, ikonRengi);
            }

            // Sağ: sağa hizalı TL tutarı
            g2.setColor(sagMetin);
            int sagX = w - fm.stringWidth(tutarMetni) - 12;
            g2.drawString(tutarMetni, sagX, yText);

            g2.dispose();
        }

        private static void yildizCiz(Graphics2D g2, float cx, float cy, float rDis, Color renk) {
            float rIc = rDis * 0.44f;
            Path2D.Float yildiz = new Path2D.Float();
            for (int i = 0; i < 10; i++) {
                double aci = -Math.PI / 2.0 + i * Math.PI / 5.0;
                float r = (i % 2 == 0) ? rDis : rIc;
                double px = cx + Math.cos(aci) * r;
                double py = cy + Math.sin(aci) * r;
                if (i == 0) {
                    yildiz.moveTo(px, py);
                } else {
                    yildiz.lineTo(px, py);
                }
            }
            yildiz.closePath();
            g2.setColor(renk);
            g2.fill(yildiz);
        }
    }
}
