package com.milyoner.ui;

import com.milyoner.database.KategoriDAO;
import com.milyoner.database.SoruDAO;
import com.milyoner.model.Kategori;
import com.milyoner.model.Soru;
import com.milyoner.util.CsvServisi;
import com.milyoner.util.SesMotoru;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Sorular için tam CRUD (ekle, listele, güncelle, sil), arama ve CSV toplu içe aktarma ekranı.
 */
public class AdminSoruEkrani extends Tema.StudyoPanel {

    private static final long serialVersionUID = 1L;

    private final AnaPencere anaPencere;
    private final transient SoruDAO soruDAO;
    private final transient KategoriDAO kategoriDAO;
    private final transient CsvServisi csvServisi;

    private final JTextField aramaAlani;
    private final DefaultTableModel tabloModeli;
    private final JTable tablo;

    private final JComboBox<Kategori> kategoriKutusu;
    private final JComboBox<String> seviyeKutusu;
    private final JTextArea soruMetniAlani;
    private final JTextField sikAAlani;
    private final JTextField sikBAlani;
    private final JTextField sikCAlani;
    private final JTextField sikDAlani;
    private final JComboBox<String> dogruSikKutusu;

    private transient List<Soru> tumSorular = new ArrayList<>();
    private transient List<Soru> filtrelenmisSorular = new ArrayList<>();
    private int seciliSoruId = -1;

    public AdminSoruEkrani(AnaPencere anaPencere) {
        this.anaPencere = anaPencere;
        this.soruDAO = new SoruDAO();
        this.kategoriDAO = new KategoriDAO();
        this.csvServisi = new CsvServisi();

        setLayout(new BorderLayout(16, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Üst bar
        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        JLabel baslik = new JLabel("SORU YÖNETİM PANELİ (ADMİN)");
        baslik.setFont(Tema.FONT_BASLIK);
        baslik.setForeground(Tema.ALTIN);
        ustBar.add(baslik, BorderLayout.WEST);

        JPanel sagUstButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagUstButonlar.setOpaque(false);

        Tema.YuvarlakButon csvImportBtn = Tema.altinButonOlustur("CSV'den Toplu İçe Aktar");
        csvImportBtn.setPreferredSize(new Dimension(225, 42));
        csvImportBtn.addActionListener(e -> csvIceAktar());

        Tema.YuvarlakButon menuBtn = Tema.ikincilButonOlustur("Ana Menüye Dön");
        menuBtn.setPreferredSize(new Dimension(170, 42));
        menuBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            anaPencere.anaMenuyeDon();
        });

        sagUstButonlar.add(csvImportBtn);
        sagUstButonlar.add(menuBtn);
        ustBar.add(sagUstButonlar, BorderLayout.EAST);
        add(ustBar, BorderLayout.NORTH);

        // Sol panel: Arama + Soru Tablosu
        JPanel solPanel = Tema.kartPaneliOlustur(Tema.CERCEVE_LACIVERT, 12);
        solPanel.setLayout(new BorderLayout(0, 10));

        JPanel aramaBar = new JPanel(new BorderLayout(10, 0));
        aramaBar.setOpaque(false);
        JLabel aramaLbl = new JLabel("Ara (Soru / Kategori):");
        aramaLbl.setFont(Tema.FONT_BUTON);
        aramaLbl.setForeground(Tema.METIN_BEYAZ);
        aramaAlani = new Tema.ModernMetinAlani("Soru metni veya kategori ara...");
        aramaAlani.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                tabloyuFiltrele();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                tabloyuFiltrele();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                tabloyuFiltrele();
            }
        });
        aramaBar.add(aramaLbl, BorderLayout.WEST);
        aramaBar.add(aramaAlani, BorderLayout.CENTER);
        solPanel.add(aramaBar, BorderLayout.NORTH);

        String[] kolonlar = {"ID", "Kategori", "Zorluk", "Soru Metni", "Doğru"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        Tema.tabloStilUygula(tablo);
        tablo.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(130);
        tablo.getColumnModel().getColumn(2).setPreferredWidth(70);
        tablo.getColumnModel().getColumn(3).setPreferredWidth(270);
        tablo.getColumnModel().getColumn(4).setPreferredWidth(55);
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliSatiriFormaYukle();
            }
        });

        JScrollPane tabloScroll = new JScrollPane(tablo);
        Tema.scrollStilUygula(tabloScroll);
        solPanel.add(tabloScroll, BorderLayout.CENTER);

        // Sağ panel: CRUD Formu
        JPanel sagPanel = Tema.kartPaneliOlustur(Tema.ALTIN, 16);
        sagPanel.setPreferredSize(new Dimension(430, 0));
        sagPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        kategoriKutusu = new JComboBox<>();
        Tema.comboStilUygula(kategoriKutusu);

        seviyeKutusu = new JComboBox<>(new String[]{"1 - Kolay", "2 - Orta", "3 - Zor"});
        Tema.comboStilUygula(seviyeKutusu);

        soruMetniAlani = new JTextArea(4, 24);
        Tema.metinKutusuStilUygula(soruMetniAlani);
        JScrollPane soruScroll = new JScrollPane(soruMetniAlani);
        Tema.scrollStilUygula(soruScroll);
        soruScroll.setPreferredSize(new Dimension(0, 92));

        sikAAlani = new JTextField();
        sikBAlani = new JTextField();
        sikCAlani = new JTextField();
        sikDAlani = new JTextField();
        Tema.metinAlaniStilUygula(sikAAlani);
        Tema.metinAlaniStilUygula(sikBAlani);
        Tema.metinAlaniStilUygula(sikCAlani);
        Tema.metinAlaniStilUygula(sikDAlani);

        dogruSikKutusu = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        Tema.comboStilUygula(dogruSikKutusu);

        int satir = 0;
        satir = formSatiriEkle(sagPanel, gbc, satir, "Kategori:", kategoriKutusu);
        satir = formSatiriEkle(sagPanel, gbc, satir, "Zorluk Seviyesi:", seviyeKutusu);
        satir = formSatiriEkle(sagPanel, gbc, satir, "Soru Metni:", soruScroll);
        satir = formSatiriEkle(sagPanel, gbc, satir, "A Şıkkı:", sikAAlani);
        satir = formSatiriEkle(sagPanel, gbc, satir, "B Şıkkı:", sikBAlani);
        satir = formSatiriEkle(sagPanel, gbc, satir, "C Şıkkı:", sikCAlani);
        satir = formSatiriEkle(sagPanel, gbc, satir, "D Şıkkı:", sikDAlani);
        satir = formSatiriEkle(sagPanel, gbc, satir, "Doğru Şık:", dogruSikKutusu);

        JPanel crudButonlar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        crudButonlar.setOpaque(false);

        Tema.YuvarlakButon yeniBtn = Tema.ikincilButonOlustur("Temizle (Yeni)");
        Tema.YuvarlakButon ekleBtn = Tema.altinButonOlustur("Ekle");
        Tema.YuvarlakButon guncelleBtn = Tema.lacivertButonOlustur("Güncelle");
        Tema.YuvarlakButon silBtn = Tema.tehlikeButonOlustur("Sil");

        yeniBtn.addActionListener(e -> {
            SesMotoru.butonCal();
            formuTemizle();
        });
        ekleBtn.addActionListener(e -> soruEkle());
        guncelleBtn.addActionListener(e -> soruGuncelle());
        silBtn.addActionListener(e -> soruSil());

        crudButonlar.add(yeniBtn);
        crudButonlar.add(ekleBtn);
        crudButonlar.add(guncelleBtn);
        crudButonlar.add(silBtn);

        gbc.gridx = 0;
        gbc.gridy = satir;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 2, 2, 2);
        sagPanel.add(crudButonlar, gbc);

        add(solPanel, BorderLayout.CENTER);
        add(sagPanel, BorderLayout.EAST);
    }

    public void verileriYenile() {
        kategorileriYukle();
        sorulariYukle();
        formuTemizle();
    }

    private int formSatiriEkle(JPanel panel, GridBagConstraints gbc, int satir,
                               String etiketMetni, java.awt.Component bilesen) {
        gbc.gridy = satir;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(etiketMetni);
        lbl.setFont(Tema.FONT_BUTON);
        lbl.setForeground(Tema.METIN_BEYAZ);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(bilesen, gbc);
        return satir + 1;
    }

    private void kategorileriYukle() {
        kategoriKutusu.removeAllItems();
        try {
            List<Kategori> kategoriler = kategoriDAO.tumKategorileriGetir();
            for (Kategori k : kategoriler) {
                kategoriKutusu.addItem(k);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Kategoriler yüklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sorulariYukle() {
        try {
            tumSorular = soruDAO.tumSorulariGetir();
            tabloyuFiltrele();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Sorular yüklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tabloyuFiltrele() {
        String aranan = aramaAlani.getText().trim().toLowerCase(Locale.ROOT);
        filtrelenmisSorular = new ArrayList<>();
        tabloModeli.setRowCount(0);

        for (Soru s : tumSorular) {
            String kat = s.getKategoriAdi() != null ? s.getKategoriAdi() : "";
            boolean eslesiyor = aranan.isEmpty()
                    || s.getSoruMetni().toLowerCase(Locale.ROOT).contains(aranan)
                    || kat.toLowerCase(Locale.ROOT).contains(aranan);
            if (eslesiyor) {
                filtrelenmisSorular.add(s);
                tabloModeli.addRow(new Object[]{
                        s.getId(),
                        kat,
                        Tema.seviyeMetni(s.getSeviye()),
                        s.getSoruMetni(),
                        String.valueOf(s.getDogruSik())
                });
            }
        }
    }

    private void seciliSatiriFormaYukle() {
        int satir = tablo.getSelectedRow();
        if (satir < 0 || satir >= filtrelenmisSorular.size()) {
            return;
        }
        Soru secili = filtrelenmisSorular.get(satir);
        seciliSoruId = secili.getId();

        for (int i = 0; i < kategoriKutusu.getItemCount(); i++) {
            Kategori k = kategoriKutusu.getItemAt(i);
            if (k.getId() == secili.getKategoriId()) {
                kategoriKutusu.setSelectedIndex(i);
                break;
            }
        }
        int seviyeIdx = Math.max(0, Math.min(2, secili.getSeviye() - 1));
        seviyeKutusu.setSelectedIndex(seviyeIdx);

        soruMetniAlani.setText(secili.getSoruMetni());
        sikAAlani.setText(secili.getSikA());
        sikBAlani.setText(secili.getSikB());
        sikCAlani.setText(secili.getSikC());
        sikDAlani.setText(secili.getSikD());
        dogruSikKutusu.setSelectedItem(String.valueOf(secili.getDogruSik()));
    }

    private void formuTemizle() {
        seciliSoruId = -1;
        tablo.clearSelection();
        if (kategoriKutusu.getItemCount() > 0) {
            kategoriKutusu.setSelectedIndex(0);
        }
        seviyeKutusu.setSelectedIndex(0);
        soruMetniAlani.setText("");
        sikAAlani.setText("");
        sikBAlani.setText("");
        sikCAlani.setText("");
        sikDAlani.setText("");
        dogruSikKutusu.setSelectedIndex(0);
    }

    private Soru formdanSoruOlustur() {
        Kategori kategori = (Kategori) kategoriKutusu.getSelectedItem();
        if (kategori == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir kategori seçin.",
                    "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String metin = soruMetniAlani.getText().trim();
        String a = sikAAlani.getText().trim();
        String b = sikBAlani.getText().trim();
        String c = sikCAlani.getText().trim();
        String d = sikDAlani.getText().trim();

        if (metin.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Soru metni ve tüm şıklar (A, B, C, D) doldurulmalıdır.",
                    "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int seviye = seviyeKutusu.getSelectedIndex() + 1;
        char dogruSik = ((String) dogruSikKutusu.getSelectedItem()).charAt(0);
        return new Soru(kategori.getId(), metin, a, b, c, d, dogruSik, seviye);
    }

    private void soruEkle() {
        SesMotoru.butonCal();
        Soru yeniSoru = formdanSoruOlustur();
        if (yeniSoru == null) {
            return;
        }

        try {
            int yeniId = soruDAO.ekle(yeniSoru);
            JOptionPane.showMessageDialog(this,
                    "Soru başarıyla eklendi (ID: " + yeniId + ").",
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            sorulariYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Soru eklenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void soruGuncelle() {
        SesMotoru.butonCal();
        if (seciliSoruId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen önce tablodan güncellenecek soruyu seçin.",
                    "Seçim Gerekli", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Soru guncelSoru = formdanSoruOlustur();
        if (guncelSoru == null) {
            return;
        }
        guncelSoru.setId(seciliSoruId);

        try {
            boolean basarili = soruDAO.guncelle(guncelSoru);
            if (basarili) {
                JOptionPane.showMessageDialog(this,
                        "Soru başarıyla güncellendi.",
                        "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                sorulariYukle();
                formuTemizle();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Soru güncellenemedi, kayıt bulunamadı.",
                        "Uyarı", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Soru güncellenirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void soruSil() {
        SesMotoru.butonCal();
        if (seciliSoruId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen önce tablodan silinecek soruyu seçin.",
                    "Seçim Gerekli", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int onay = JOptionPane.showConfirmDialog(this,
                "ID #" + seciliSoruId + " numaralı soruyu silmek istediğinize emin misiniz?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (onay != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean silindi = soruDAO.sil(seciliSoruId);
            if (silindi) {
                JOptionPane.showMessageDialog(this,
                        "Soru silindi.",
                        "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                sorulariYukle();
                formuTemizle();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Soru silinirken hata oluştu:\n" + e.getMessage(),
                    "Veritabanı Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void csvIceAktar() {
        SesMotoru.butonCal();
        JFileChooser secici = new JFileChooser();
        File sqlKlasoru = new File("sql");
        if (sqlKlasoru.isDirectory()) {
            secici.setCurrentDirectory(sqlKlasoru);
        }
        secici.setDialogTitle("Soruları İçeren UTF-8 CSV Dosyasını Seçin");
        secici.setFileFilter(new FileNameExtensionFilter("CSV Dosyaları (*.csv)", "csv"));

        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File secilen = secici.getSelectedFile();
            try {
                int eklenen = csvServisi.sorulariIceAktar(secilen, kategoriDAO, soruDAO);
                JOptionPane.showMessageDialog(this,
                        eklenen + " yeni soru veritabanına başarıyla eklendi.",
                        "İçe Aktarma Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
                verileriYenile();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "CSV içe aktarma sırasında hata oluştu:\n" + e.getMessage(),
                        "İçe Aktarma Hatası", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
