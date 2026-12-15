package com.milyoner.ui;

import com.milyoner.database.KategoriDAO;
import com.milyoner.mode.KategoriModu;
import com.milyoner.mode.KlasikMod;
import com.milyoner.mode.OyunModu;
import com.milyoner.mode.ZamanaKarsiMod;
import com.milyoner.model.Kategori;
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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/**
 * Oyuncu adı girişi, oyun modu/kategori seçimi ve diğer modüllere geçişi sağlayan ana menü ekranı.
 */
public class AnaMenuEkrani extends Tema.StudyoPanel {

    private static final long serialVersionUID = 1L;

    private final AnaPencere anaPencere;
    private final transient KategoriDAO kategoriDAO;

    private final Tema.ModernMetinAlani nickAlani;
    private final ModSecimKarti kartKlasik;
    private final ModSecimKarti kartZamanaKarsi;
    private final ModSecimKarti kartKategori;
    private final JLabel kategoriEtiketi;
    private final JComboBox<Kategori> kategoriKutusu;
    private final Tema.YuvarlakButon sesButonu;
    private final Tema.YuvarlakKartPanel ortaKart;

    public AnaMenuEkrani(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        this.kategoriDAO = new KategoriDAO();

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 22, 40));

        // Üst stüdyo başlığı, dairesel amblem ve ses kontrolü
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setOpaque(false);

        JPanel baslikKutusu = new JPanel(new GridBagLayout());
        baslikKutusu.setOpaque(false);
        GridBagConstraints bgbc = new GridBagConstraints();
        bgbc.gridx = 0;
        bgbc.gridy = 0;

        StudyoAmblem amblem = new StudyoAmblem();
        baslikKutusu.add(amblem, bgbc);

        bgbc.gridy = 1;
        bgbc.insets = new Insets(4, 0, 0, 0);
        JLabel anaBaslik = new JLabel("KİM MİLYONER OLMAK İSTER?", SwingConstants.CENTER);
        anaBaslik.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
        anaBaslik.setForeground(Tema.ALTIN);
        baslikKutusu.add(anaBaslik, bgbc);

        bgbc.gridy = 2;
        bgbc.insets = new Insets(4, 0, 0, 0);
        JLabel altBaslik = new JLabel("12 Soruluk Büyük Ödül Yolculuğu", SwingConstants.CENTER);
        altBaslik.setFont(Tema.FONT_ALT_BASLIK);
        altBaslik.setForeground(Tema.METIN_GRI);
        baslikKutusu.add(altBaslik, bgbc);

        sesButonu = Tema.ikincilButonOlustur("Ses: Açık");
        sesButonu.setPreferredSize(new Dimension(136, 38));
        sesButonu.addActionListener(e -> {
            SesMotoru.setSessiz(!SesMotoru.isSessiz());
            SesMotoru.butonCal();
            anaPencere.sesButonlariniSenkronizeEt();
        });

        JPanel sagUst = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sagUst.setOpaque(false);
        sagUst.setPreferredSize(new Dimension(140, 40));
        sagUst.setMinimumSize(new Dimension(140, 40));
        sagUst.add(sesButonu);

        JPanel solDenge = new JPanel();
        solDenge.setOpaque(false);
        solDenge.setPreferredSize(new Dimension(140, 40));
        solDenge.setMinimumSize(new Dimension(140, 40));

        ustPanel.add(solDenge, BorderLayout.WEST);
        ustPanel.add(baslikKutusu, BorderLayout.CENTER);
        ustPanel.add(sagUst, BorderLayout.EAST);
        add(ustPanel, BorderLayout.NORTH);

        // Orta modern yuvarlatılmış kart paneli
        JPanel ortaKapsayici = new JPanel(new GridBagLayout());
        ortaKapsayici.setOpaque(false);

        ortaKart = new Tema.YuvarlakKartPanel(
                Tema.KART_UST,
                Tema.KART_ALT,
                new Color(0xD4, 0xA2, 0x24, 175),
                null,
                22,
                1.6f
        );
        ortaKart.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        ortaKart.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Oyuncu Adı
        gbc.gridy = 0;
        JLabel nickEtiket = new JLabel("Yarışmacı Adı");
        nickEtiket.setFont(Tema.FONT_ALT_BASLIK);
        nickEtiket.setForeground(Tema.ACIK_ALTIN);
        ortaKart.add(nickEtiket, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 4, 12, 4);
        nickAlani = new Tema.ModernMetinAlani("Yarışmacı adınızı girin...");
        nickAlani.setPreferredSize(new Dimension(590, 44));
        nickAlani.addActionListener(e -> yarismayiBaslat());
        ortaKart.add(nickAlani, gbc);

        // Oyun Modu Seçim Kartları
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 4, 6, 4);
        JLabel modEtiket = new JLabel("Oyun Modu Seçiniz");
        modEtiket.setFont(Tema.FONT_ALT_BASLIK);
        modEtiket.setForeground(Tema.ACIK_ALTIN);
        ortaKart.add(modEtiket, gbc);

        kartKlasik = new ModSecimKarti("Klasik Mod", "30 sn", true);
        kartZamanaKarsi = new ModSecimKarti("Zamana Karşı", "15 sn", false);
        kartKategori = new ModSecimKarti("Kategori Modu", "25 sn", false);

        ButtonGroup modGrubu = new ButtonGroup();
        modGrubu.add(kartKlasik);
        modGrubu.add(kartZamanaKarsi);
        modGrubu.add(kartKategori);

        JPanel modPaneli = new JPanel(new GridLayout(1, 3, 12, 0));
        modPaneli.setOpaque(false);
        modPaneli.add(kartKlasik);
        modPaneli.add(kartZamanaKarsi);
        modPaneli.add(kartKategori);

        gbc.gridy = 3;
        gbc.insets = new Insets(2, 4, 8, 4);
        ortaKart.add(modPaneli, gbc);

        // Kategori Seçimi (yalnızca Kategori Modunda görünür/aktif)
        kategoriEtiketi = new JLabel("Kategori Seçimi:");
        kategoriEtiketi.setFont(Tema.FONT_BUTON);
        kategoriEtiketi.setForeground(Tema.METIN_BEYAZ);
        kategoriEtiketi.setVisible(false);

        kategoriKutusu = new JComboBox<>();
        kategoriKutusu.setPreferredSize(new Dimension(0, 38));
        Tema.comboStilUygula(kategoriKutusu);
        kategoriKutusu.setVisible(false);

        gbc.gridy = 4;
        gbc.insets = new Insets(6, 4, 2, 4);
        ortaKart.add(kategoriEtiketi, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(2, 4, 10, 4);
        ortaKart.add(kategoriKutusu, gbc);

        kartKlasik.addActionListener(e -> {
            SesMotoru.butonCal();
            kategoriGorunurlugunuGuncelle();
        });
        kartZamanaKarsi.addActionListener(e -> {
            SesMotoru.butonCal();
            kategoriGorunurlugunuGuncelle();
        });
        kartKategori.addActionListener(e -> {
            SesMotoru.butonCal();
            kategoriGorunurlugunuGuncelle();
        });

        // Yarışmaya Başla Butonu
        Tema.YuvarlakButon baslaButonu = Tema.altinButonOlustur("YARIŞMAYA BAŞLA");
        baslaButonu.setPreferredSize(new Dimension(0, 50));
        baslaButonu.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        baslaButonu.addActionListener(e -> yarismayiBaslat());

        gbc.gridy = 6;
        gbc.insets = new Insets(10, 4, 2, 4);
        ortaKart.add(baslaButonu, gbc);

        ortaKapsayici.add(ortaKart);
        add(ortaKapsayici, BorderLayout.CENTER);

        // Alt navigasyon butonları
        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        altPanel.setOpaque(false);

        Tema.YuvarlakButon liderlikBtn = Tema.lacivertButonOlustur("Liderlik Tablosu");
        liderlikBtn.setPreferredSize(new Dimension(190, 44));
        liderlikBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.liderligiAc();
        });

        Tema.YuvarlakButon istatistikBtn = Tema.lacivertButonOlustur("İstatistikler");
        istatistikBtn.setPreferredSize(new Dimension(190, 44));
        istatistikBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.istatistikleriAc();
        });

        Tema.YuvarlakButon adminBtn = Tema.lacivertButonOlustur("Soru Yönetimi (Admin)");
        adminBtn.setPreferredSize(new Dimension(210, 44));
        adminBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.adminPaneliniAc();
        });

        altPanel.add(liderlikBtn);
        altPanel.add(istatistikBtn);
        altPanel.add(adminBtn);
        add(altPanel, BorderLayout.SOUTH);
    }

    public void verileriYenile() {
        sesButonunuGuncelle();
        kategorileriYukle();
        kategoriGorunurlugunuGuncelle();
    }

    public void sesButonunuGuncelle() {
        sesButonu.setText(SesMotoru.isSessiz() ? "Ses: Kapalı" : "Ses: Açık");
    }

    private void kategorileriYukle() {
        Kategori seciliOnceki = (Kategori) kategoriKutusu.getSelectedItem();
        kategoriKutusu.removeAllItems();
        try {
            List<Kategori> kategoriler = kategoriDAO.tumKategorileriGetir();
            for (Kategori kategori : kategoriler) {
                kategoriKutusu.addItem(kategori);
            }
            if (seciliOnceki != null) {
                kategoriKutusu.setSelectedItem(seciliOnceki);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Kategoriler yüklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kategoriGorunurlugunuGuncelle() {
        boolean kategoriSecili = kartKategori.isSelected();
        kategoriEtiketi.setVisible(kategoriSecili);
        kategoriKutusu.setVisible(kategoriSecili);
        kategoriKutusu.setEnabled(kategoriSecili);
        ortaKart.revalidate();
        ortaKart.repaint();
        revalidate();
        repaint();
    }

    private void yarismayiBaslat() {
        SesMotoru.butonCal();
        String nick = nickAlani.getText().trim();
        if (nick.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen yarışmaya başlamadan önce bir oyuncu adı (nick) girin.",
                    "Oyuncu Adı Gerekli", JOptionPane.WARNING_MESSAGE);
            nickAlani.requestFocusInWindow();
            return;
        }

        OyunModu secilenMod;
        if (kartZamanaKarsi.isSelected()) {
            secilenMod = new ZamanaKarsiMod();
        } else if (kartKategori.isSelected()) {
            Kategori seciliKategori = (Kategori) kategoriKutusu.getSelectedItem();
            if (seciliKategori == null) {
                JOptionPane.showMessageDialog(this,
                        "Kategori modu için geçerli bir kategori bulunamadı.",
                        "Kategori Eksik", JOptionPane.WARNING_MESSAGE);
                return;
            }
            secilenMod = new KategoriModu(seciliKategori);
        } else {
            secilenMod = new KlasikMod();
        }

        anaPencere.oyunuBaslat(nick, secilenMod);
    }

    /**
     * Ana başlığın üstünde ince altın dairesel amblem ve simetrik stüdyo çizgileri çizer.
     */
    private static class StudyoAmblem extends JPanel {

        private static final long serialVersionUID = 1L;

        StudyoAmblem() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 42));
            setMinimumSize(new Dimension(320, 42));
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

            float cx = w / 2f;
            float cy = h / 2f;

            // Merkezde yumuşak altın ışık halesi
            RadialGradientPaint hale = new RadialGradientPaint(
                    new Point2D.Float(cx, cy),
                    24f,
                    new float[]{0.0f, 1.0f},
                    new Color[]{new Color(0xF5, 0xB7, 0x00, 75), new Color(0xF5, 0xB7, 0x00, 0)}
            );
            g2.setPaint(hale);
            g2.fill(new Ellipse2D.Float(cx - 24f, cy - 24f, 48f, 48f));

            // Sağ ve sol sönümlenen altın çizgiler
            float cizgiBaslangic = 18f;
            float icBosluk = 24f;
            if (cx - icBosluk > cizgiBaslangic) {
                g2.setStroke(new BasicStroke(1.5f));
                g2.setPaint(new GradientPaint(
                        cizgiBaslangic, cy, new Color(0xF5, 0xB7, 0x00, 0),
                        cx - icBosluk, cy, Tema.ALTIN));
                g2.drawLine((int) cizgiBaslangic, (int) cy, (int) (cx - icBosluk), (int) cy);

                g2.setPaint(new GradientPaint(
                        cx + icBosluk, cy, Tema.ALTIN,
                        w - cizgiBaslangic, cy, new Color(0xF5, 0xB7, 0x00, 0)));
                g2.drawLine((int) (cx + icBosluk), (int) cy, (int) (w - cizgiBaslangic), (int) cy);
            }

            // İki eş merkezli ince altın daire
            g2.setColor(Tema.ALTIN);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new Ellipse2D.Float(cx - 16f, cy - 16f, 32f, 32f));

            g2.setColor(new Color(0xFF, 0xD1, 0x66, 170));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new Ellipse2D.Float(cx - 11f, cy - 11f, 22f, 22f));

            // Merkezde 4 köşeli altın elmas
            Path2D.Float elmas = new Path2D.Float();
            elmas.moveTo(cx, cy - 6f);
            elmas.lineTo(cx + 6f, cy);
            elmas.lineTo(cx, cy + 6f);
            elmas.lineTo(cx - 6f, cy);
            elmas.closePath();
            g2.setColor(Tema.ACIK_ALTIN);
            g2.fill(elmas);

            g2.dispose();
        }
    }

    /**
     * JRadioButton yerine geçen yuvarlatılmış, modern mod seçim kartı.
     */
    private static class ModSecimKarti extends JToggleButton {

        private static final long serialVersionUID = 1L;

        private final String baslik;
        private final String sureEtiketi;
        private boolean fareUzerinde = false;

        ModSecimKarti(String baslik, String sureEtiketi, boolean secili) {
            super("", secili);
            this.baslik = baslik;
            this.sureEtiketi = sureEtiketi;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(188, 76));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    fareUzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    fareUzerinde = false;
                    repaint();
                }
            });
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

            boolean secili = isSelected();
            Color ustDolgu;
            Color altDolgu;
            Color cerceve;
            float kalinlik;

            if (secili) {
                ustDolgu = new Color(0x1E, 0x3A, 0x7A);
                altDolgu = new Color(0x13, 0x25, 0x54);
                cerceve = Tema.ALTIN;
                kalinlik = 2.2f;
            } else if (fareUzerinde) {
                ustDolgu = new Color(0x18, 0x2B, 0x5E);
                altDolgu = new Color(0x10, 0x1E, 0x44);
                cerceve = new Color(0x4D, 0x6B, 0xB5);
                kalinlik = 1.5f;
            } else {
                ustDolgu = new Color(0x0E, 0x18, 0x36);
                altDolgu = new Color(0x0A, 0x12, 0x29);
                cerceve = Tema.CERCEVE_LACIVERT;
                kalinlik = 1.2f;
            }

            RoundRectangle2D.Float kartSekil = new RoundRectangle2D.Float(
                    1.5f, 1.5f, w - 3f, h - 3f, 16f, 16f);
            g2.setPaint(new GradientPaint(0, 0, ustDolgu, 0, h, altDolgu));
            g2.fill(kartSekil);

            if (secili) {
                g2.setColor(new Color(0xF5, 0xB7, 0x00, 45));
                g2.setStroke(new BasicStroke(4.0f));
                g2.draw(kartSekil);
            }

            g2.setColor(cerceve);
            g2.setStroke(new BasicStroke(kalinlik));
            g2.draw(kartSekil);

            // Seçili durum için küçük elmas göstergesi
            if (secili) {
                float dx = w - 16f;
                float dy = 15f;
                Path2D.Float elmas = new Path2D.Float();
                elmas.moveTo(dx, dy - 4.5f);
                elmas.lineTo(dx + 4.5f, dy);
                elmas.lineTo(dx, dy + 4.5f);
                elmas.lineTo(dx - 4.5f, dy);
                elmas.closePath();
                g2.setColor(Tema.ALTIN);
                g2.fill(elmas);
            }

            // Mod başlığı
            Font baslikFont = new Font(Font.SANS_SERIF, Font.BOLD, 15);
            g2.setFont(baslikFont);
            g2.setColor(secili ? Tema.ACIK_ALTIN : Tema.METIN_BEYAZ);
            FontMetrics fmBaslik = g2.getFontMetrics();
            int bx = (w - fmBaslik.stringWidth(baslik)) / 2;
            int by = h / 2 - 4;
            g2.drawString(baslik, bx, by);

            // Süre rozeti
            Font sureFont = new Font(Font.SANS_SERIF, Font.BOLD, 12);
            g2.setFont(sureFont);
            FontMetrics fmSure = g2.getFontMetrics();
            int rozetW = fmSure.stringWidth(sureEtiketi) + 20;
            int rozetH = 22;
            int rx = (w - rozetW) / 2;
            int ry = h / 2 + 6;

            g2.setColor(secili ? new Color(0xF5, 0xB7, 0x00, 38) : new Color(0x2D, 0x43, 0x7E, 75));
            g2.fillRoundRect(rx, ry, rozetW, rozetH, 12, 12);

            g2.setColor(secili ? Tema.ALTIN : Tema.METIN_GRI);
            int sx = rx + (rozetW - fmSure.stringWidth(sureEtiketi)) / 2;
            int sy = ry + (rozetH - fmSure.getHeight()) / 2 + fmSure.getAscent();
            g2.drawString(sureEtiketi, sx, sy);

            g2.dispose();
        }
    }
}
