package com.milyoner.ui;

import com.milyoner.database.SkorDAO;
import com.milyoner.model.Skor;
import com.milyoner.util.CsvServisi;
import com.milyoner.util.SesMotoru;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * En yüksek yarışma skorlarını listeleyen ve CSV olarak dışa aktaran liderlik ekranı.
 */
public class LiderlikEkrani extends Tema.StudyoPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final AnaPencere anaPencere;
    private final transient SkorDAO skorDAO;
    private final transient CsvServisi csvServisi;
    private final DefaultTableModel tabloModeli;
    private final JTable tablo;

    private transient List<Skor> sonYuklenenSkorlar = Collections.emptyList();

    public LiderlikEkrani(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        this.skorDAO = new SkorDAO();
        this.csvServisi = new CsvServisi();

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        // Üst başlık
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setOpaque(false);

        JLabel baslik = new JLabel("LİDERLİK TABLOSU (İLK 50)");
        baslik.setFont(Tema.FONT_BASLIK);
        baslik.setForeground(Tema.ALTIN);
        ustPanel.add(baslik, BorderLayout.WEST);

        JLabel altBilgi = new JLabel("Kazanılan ödül ve ulaşılan soru basamağına göre sıralanır");
        altBilgi.setFont(Tema.FONT_NORMAL);
        altBilgi.setForeground(Tema.METIN_GRI);
        ustPanel.add(altBilgi, BorderLayout.SOUTH);

        add(ustPanel, BorderLayout.NORTH);

        // Orta tablo
        String[] kolonlar = {"Sıra", "Oyuncu", "Oyun Modu", "Kazanılan Ödül", "Ulaşılan Soru", "Tarih"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        Tema.tabloStilUygula(tablo);
        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            private final Font kalinFont = Tema.FONT_NORMAL.deriveFont(Font.BOLD);

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                int hizalama = switch (column) {
                    case 0, 4, 5 -> SwingConstants.CENTER;
                    case 3 -> SwingConstants.RIGHT;
                    default -> SwingConstants.LEFT;
                };
                lbl.setHorizontalAlignment(hizalama);
                lbl.setFont((row <= 2 || column == 3) ? kalinFont : Tema.FONT_NORMAL);

                Color madalyaRengi = switch (row) {
                    case 0 -> Tema.ALTIN;
                    case 1 -> Tema.GUMUS;
                    case 2 -> Tema.BRONZ;
                    default -> null;
                };

                if (isSelected) {
                    lbl.setBackground(Tema.VURGU_LACIVERT);
                    lbl.setForeground(madalyaRengi != null ? madalyaRengi : Tema.ALTIN);
                } else if (row == 0) {
                    lbl.setBackground(new Color(0x2B, 0x26, 0x16));
                    lbl.setForeground(Tema.ALTIN);
                } else if (row == 1) {
                    lbl.setBackground(new Color(0x1D, 0x2A, 0x45));
                    lbl.setForeground(Tema.GUMUS);
                } else if (row == 2) {
                    lbl.setBackground(new Color(0x26, 0x1E, 0x24));
                    lbl.setForeground(Tema.BRONZ);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Tema.KART_ARKA_PLAN : Tema.SATIR_ALTERNATIF);
                    lbl.setForeground(column == 3 ? Tema.ACIK_ALTIN : Tema.METIN_BEYAZ);
                }
                return lbl;
            }
        });
        tablo.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablo.getColumnModel().getColumn(2).setPreferredWidth(180);
        tablo.getColumnModel().getColumn(3).setPreferredWidth(150);
        tablo.getColumnModel().getColumn(4).setPreferredWidth(120);
        tablo.getColumnModel().getColumn(5).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tablo);
        Tema.scrollStilUygula(scroll);
        add(scroll, BorderLayout.CENTER);

        // Alt butonlar
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setOpaque(false);

        JPanel solButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        solButonlar.setOpaque(false);

        Tema.YuvarlakButon yenileBtn = Tema.lacivertButonOlustur("Yenile");
        yenileBtn.setPreferredSize(new Dimension(130, 42));
        yenileBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            verileriYenile();
        });

        Tema.YuvarlakButon csvBtn = Tema.altinButonOlustur("CSV Olarak Dışa Aktar");
        csvBtn.setPreferredSize(new Dimension(220, 42));
        csvBtn.addActionListener(e -> csvDisaAktar());

        solButonlar.add(yenileBtn);
        solButonlar.add(csvBtn);

        Tema.YuvarlakButon menuBtn = Tema.ikincilButonOlustur("Ana Menüye Dön");
        menuBtn.setPreferredSize(new Dimension(170, 42));
        menuBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.anaMenuyeDon();
        });

        altPanel.add(solButonlar, BorderLayout.WEST);
        altPanel.add(menuBtn, BorderLayout.EAST);
        add(altPanel, BorderLayout.SOUTH);
    }

    public void verileriYenile() {
        tabloModeli.setRowCount(0);
        try {
            sonYuklenenSkorlar = skorDAO.liderlikTablosunuGetir(50);
            int sira = 1;
            for (Skor skor : sonYuklenenSkorlar) {
                String tarihStr = skor.getTarih() != null ? skor.getTarih().format(TARIH_FORMATI) : "-";
                tabloModeli.addRow(new Object[]{
                        sira++,
                        skor.getOyuncuAdi(),
                        skor.getOyunModu(),
                        Tema.tlFormatla(skor.getKazanilanOdul()),
                        skor.getUlasilanSoru() + ". Soru",
                        tarihStr
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Liderlik tablosu yüklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void csvDisaAktar() {
        SesMotoru.butonCal();
        if (sonYuklenenSkorlar == null || sonYuklenenSkorlar.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Dışa aktarılacak skor kaydı bulunmuyor.",
                    "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Liderlik Tablosunu CSV Olarak Kaydet");
        secici.setFileFilter(new FileNameExtensionFilter("CSV Dosyaları (*.csv)", "csv"));
        secici.setSelectedFile(new File("liderlik_tablosu.csv"));

        if (secici.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File secilen = secici.getSelectedFile();
            if (!secilen.getName().toLowerCase().endsWith(".csv")) {
                secilen = new File(secilen.getAbsolutePath() + ".csv");
            }
            try {
                csvServisi.liderlikTablosunuDisaAktar(sonYuklenenSkorlar, secilen);
                JOptionPane.showMessageDialog(this,
                        "Liderlik tablosu başarıyla kaydedildi:\n" + secilen.getAbsolutePath(),
                        "Dışa Aktarma Başarılı", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "CSV dosyası yazılırken hata oluştu:\n" + e.getMessage(),
                        "Dosya Hatası", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
