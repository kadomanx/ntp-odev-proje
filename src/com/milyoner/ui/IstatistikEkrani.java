package com.milyoner.ui;

import com.milyoner.database.IstatistikDAO;
import com.milyoner.model.GenelIstatistik;
import com.milyoner.model.KategoriIstatistik;
import com.milyoner.model.ZorSoruIstatistik;
import com.milyoner.util.SesMotoru;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Veritabanındaki JOIN/GROUP BY/AVG analizlerini KPI kartları ve tablolarla sunan ekran.
 */
public class IstatistikEkrani extends Tema.StudyoPanel {

    private static final long serialVersionUID = 1L;

    private final AnaPencere anaPencere;
    private final transient IstatistikDAO istatistikDAO;

    private final JLabel toplamOyunDeger;
    private final JLabel ortalamaOdulDeger;
    private final JLabel ortalamaSureDeger;
    private final JLabel enCokJokerDeger;

    private final DefaultTableModel kategoriTabloModeli;
    private final DefaultTableModel zorSoruTabloModeli;

    public IstatistikEkrani(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        this.istatistikDAO = new IstatistikDAO();

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        // Üst bölüm: Başlık + 4 KPI Kartı
        JPanel ustKapsayici = new JPanel(new BorderLayout(0, 14));
        ustKapsayici.setOpaque(false);

        JLabel baslik = new JLabel("YARIŞMA İSTATİSTİKLERİ VE ANALİZLER");
        baslik.setFont(Tema.FONT_BASLIK);
        baslik.setForeground(Tema.ALTIN);
        ustKapsayici.add(baslik, BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        toplamOyunDeger = kpiDegerEtiketiOlustur("0");
        ortalamaOdulDeger = kpiDegerEtiketiOlustur("0 TL");
        ortalamaSureDeger = kpiDegerEtiketiOlustur("0.0 sn");
        enCokJokerDeger = kpiDegerEtiketiOlustur("Yok");

        kpiGrid.add(kpiKartiOlustur("Toplam Oyun", toplamOyunDeger));
        kpiGrid.add(kpiKartiOlustur("Ortalama Ödül", ortalamaOdulDeger));
        kpiGrid.add(kpiKartiOlustur("Ortalama Cevap Süresi", ortalamaSureDeger));
        kpiGrid.add(kpiKartiOlustur("En Çok Kullanılan Joker", enCokJokerDeger));

        ustKapsayici.add(kpiGrid, BorderLayout.CENTER);
        add(ustKapsayici, BorderLayout.NORTH);

        // Orta bölüm: Sekmeli tablolar
        JTabbedPane sekmeler = new JTabbedPane();
        Tema.sekmelerStilUygula(sekmeler);

        // Sekme 1: Kategori Bazlı Başarı Oranları
        String[] katKolonlar = {"Kategori", "Toplam Cevap", "Doğru Sayısı", "Başarı Oranı (%)", "Ortalama Süre (sn)"};
        kategoriTabloModeli = saltOkunurModelOlustur(katKolonlar);
        JTable katTablo = new JTable(kategoriTabloModeli);
        Tema.tabloStilUygula(katTablo);
        sayisalSutunHizala(katTablo, 1);
        JScrollPane katScroll = new JScrollPane(katTablo);
        Tema.scrollStilUygula(katScroll);
        sekmeler.addTab("Kategori Bazlı Başarı Oranları", katScroll);

        // Sekme 2: En Çok Elenilen Sorular
        String[] zorKolonlar = {"Soru Metni", "Kategori", "Zorluk", "Sorulma", "Yanlış Sayısı", "Elenme Oranı (%)"};
        zorSoruTabloModeli = saltOkunurModelOlustur(zorKolonlar);
        JTable zorTablo = new JTable(zorSoruTabloModeli);
        Tema.tabloStilUygula(zorTablo);
        sayisalSutunHizala(zorTablo, 2);
        zorTablo.getColumnModel().getColumn(0).setPreferredWidth(420);
        zorTablo.getColumnModel().getColumn(1).setPreferredWidth(150);
        zorTablo.getColumnModel().getColumn(2).setPreferredWidth(85);
        JScrollPane zorScroll = new JScrollPane(zorTablo);
        Tema.scrollStilUygula(zorScroll);
        sekmeler.addTab("En Çok Elenilen Sorular", zorScroll);

        add(sekmeler, BorderLayout.CENTER);

        // Alt butonlar
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setOpaque(false);

        Tema.YuvarlakButon yenileBtn = Tema.lacivertButonOlustur("Yenile");
        yenileBtn.setPreferredSize(new Dimension(130, 42));
        yenileBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            verileriYenile();
        });

        Tema.YuvarlakButon menuBtn = Tema.ikincilButonOlustur("Ana Menüye Dön");
        menuBtn.setPreferredSize(new Dimension(170, 42));
        menuBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.anaMenuyeDon();
        });

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sol.setOpaque(false);
        sol.add(yenileBtn);

        altPanel.add(sol, BorderLayout.WEST);
        altPanel.add(menuBtn, BorderLayout.EAST);
        add(altPanel, BorderLayout.SOUTH);
    }

    public void verileriYenile() {
        kategoriTabloModeli.setRowCount(0);
        zorSoruTabloModeli.setRowCount(0);

        try {
            GenelIstatistik genel = istatistikDAO.genelIstatistikGetir();
            toplamOyunDeger.setText(String.valueOf(genel.getToplamOyunSayisi()));
            ortalamaOdulDeger.setText(Tema.tlFormatla((int) Math.round(genel.getOrtalamaOdul())));
            ortalamaSureDeger.setText(String.format("%.1f sn", genel.getOrtalamaCevapSuresiSn()));
            enCokJokerDeger.setText(jokerAdiGuzellestir(genel.getEnCokKullanilanJoker()));

            List<KategoriIstatistik> kategoriListesi = istatistikDAO.kategoriBazliIstatistikleriGetir();
            for (KategoriIstatistik ki : kategoriListesi) {
                kategoriTabloModeli.addRow(new Object[]{
                        ki.getKategoriAdi(),
                        ki.getToplamCevap(),
                        ki.getDogruSayisi(),
                        String.format("%%%.1f", ki.getBasariYuzdesi()),
                        String.format("%.1f sn", ki.getOrtalamaSureSn())
                });
            }

            List<ZorSoruIstatistik> zorSorular = istatistikDAO.enCokElenilenSorulariGetir(20);
            for (ZorSoruIstatistik zs : zorSorular) {
                zorSoruTabloModeli.addRow(new Object[]{
                        zs.getSoruMetni(),
                        zs.getKategoriAdi(),
                        Tema.seviyeMetni(zs.getSeviye()),
                        zs.getToplamSorulma(),
                        zs.getYanlisSayisi(),
                        String.format("%%%.1f", zs.getElenmeOrani())
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "İstatistikler yüklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel kpiKartiOlustur(String baslikMetni, JLabel degerEtiketi) {
        JPanel kart = Tema.kpiKartiOlusturPanel(16);
        kart.setLayout(new BorderLayout(0, 8));

        JLabel baslik = new JLabel(baslikMetni, SwingConstants.CENTER);
        baslik.setFont(Tema.FONT_KUCUK);
        baslik.setForeground(Tema.METIN_GRI);

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(degerEtiketi, BorderLayout.CENTER);
        return kart;
    }

    private JLabel kpiDegerEtiketiOlustur(String ilkDeger) {
        JLabel lbl = new JLabel(ilkDeger, SwingConstants.CENTER);
        lbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        lbl.setForeground(Tema.ALTIN);
        return lbl;
    }

    private void sayisalSutunHizala(JTable tablo, int ilkOrtalananSutun) {
        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setHorizontalAlignment(column >= ilkOrtalananSutun
                        ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (isSelected) {
                    lbl.setBackground(Tema.VURGU_LACIVERT);
                    lbl.setForeground(Tema.ALTIN);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Tema.KART_ARKA_PLAN : Tema.SATIR_ALTERNATIF);
                    lbl.setForeground(Tema.METIN_BEYAZ);
                }
                return lbl;
            }
        });
    }

    private DefaultTableModel saltOkunurModelOlustur(String[] kolonlar) {
        return new DefaultTableModel(kolonlar, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String jokerAdiGuzellestir(String kod) {
        if (kod == null || kod.isBlank()) {
            return "Yok";
        }
        return switch (kod.trim()) {
            case "YariYariya" -> "%50 Yarı Yarıya";
            case "Seyirci" -> "Seyirciye Sor";
            case "Telefon" -> "Telefon Jokeri";
            default -> kod;
        };
    }
}
