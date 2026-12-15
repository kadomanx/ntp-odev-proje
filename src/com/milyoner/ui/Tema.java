package com.milyoner.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Uygulamanın koyu lacivert ve altın temalı renk paleti, yazı tipleri ve özel Swing bileşenleri.
 */
public final class Tema {

    public static final Color ARKA_PLAN = new Color(0x0A, 0x11, 0x28);
    public static final Color KART_ARKA_PLAN = new Color(0x12, 0x1E, 0x42);
    public static final Color VURGU_LACIVERT = new Color(0x1B, 0x2D, 0x5E);
    public static final Color ALTIN = new Color(0xF5, 0xB7, 0x00);
    public static final Color ACIK_ALTIN = new Color(0xFF, 0xD1, 0x66);
    public static final Color METIN_BEYAZ = new Color(0xF4, 0xF6, 0xFB);
    public static final Color METIN_GRI = new Color(0xA8, 0xB2, 0xD1);
    public static final Color DOGRU_YESIL = new Color(0x2E, 0xCC, 0x71);
    public static final Color YANLIS_KIRMIZI = new Color(0xE7, 0x4C, 0x3C);
    public static final Color TURUNCU = new Color(0xF3, 0x9C, 0x12);
    public static final Color SATIR_ALTERNATIF = new Color(0x16, 0x24, 0x4C);
    public static final Color PASIF_ARKA = new Color(0x1A, 0x22, 0x3B);
    public static final Color PASIF_METIN = new Color(0x64, 0x70, 0x94);
    public static final Color CERCEVE_LACIVERT = new Color(0x2D, 0x43, 0x7E);

    public static final Color STUDYO_MERKEZ = new Color(0x16, 0x29, 0x59);
    public static final Color STUDYO_ORTA = new Color(0x0C, 0x17, 0x36);
    public static final Color STUDYO_KENAR = new Color(0x06, 0x0B, 0x1A);
    public static final Color KART_UST = new Color(0x16, 0x25, 0x4E);
    public static final Color KART_ALT = new Color(0x0D, 0x17, 0x34);
    public static final Color GUMUS = new Color(0xCF, 0xD8, 0xDC);
    public static final Color BRONZ = new Color(0xE0, 0x9F, 0x67);

    public static final Font FONT_BASLIK = new Font(Font.SANS_SERIF, Font.BOLD, 30);
    public static final Font FONT_ALT_BASLIK = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font FONT_SORU = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font FONT_SIK = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font FONT_BUTON = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font FONT_KUCUK = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    private Tema() {
    }

    /**
     * Tüm özel Graphics2D çizimlerinde anti-aliasing ve yüksek kalite ayarlarını etkinleştirir.
     */
    public static void kaliteAyarla(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Ortası hafif aydınlık gece mavisi, kenarları derin lacivert olan stüdyo spot ışığı arka planı.
     */
    public static class StudyoPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        public StudyoPanel() {
            super();
            setOpaque(true);
            setBackground(STUDYO_KENAR);
        }

        public StudyoPanel(LayoutManager layout) {
            super(layout);
            setOpaque(true);
            setBackground(STUDYO_KENAR);
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            kaliteAyarla(g2);

            float yaricap = Math.max(1f, Math.max(w, h) * 0.72f);
            RadialGradientPaint spot = new RadialGradientPaint(
                    new Point2D.Float(w / 2f, h * 0.42f),
                    yaricap,
                    new float[]{0.0f, 0.55f, 1.0f},
                    new Color[]{STUDYO_MERKEZ, STUDYO_ORTA, STUDYO_KENAR}
            );
            g2.setPaint(spot);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    /**
     * Yuvarlatılmış köşeli, dikey degradeli ve opsiyonel üst altın vurgulu modern kart paneli.
     */
    public static class YuvarlakKartPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final Color ustRenk;
        private final Color altRenk;
        private final Color cerceveRenk;
        private final Color ustVurguRenk;
        private final int yaricap;
        private final float cerceveKalinlik;

        public YuvarlakKartPanel(Color ustRenk, Color altRenk, Color cerceveRenk,
                                 Color ustVurguRenk, int yaricap, float cerceveKalinlik) {
            this.ustRenk = ustRenk;
            this.altRenk = altRenk;
            this.cerceveRenk = cerceveRenk;
            this.ustVurguRenk = ustVurguRenk;
            this.yaricap = yaricap;
            this.cerceveKalinlik = cerceveKalinlik;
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
            kaliteAyarla(g2);

            RoundRectangle2D.Float sekil = new RoundRectangle2D.Float(
                    1f, 1f, w - 2.5f, h - 2.5f, yaricap, yaricap);
            g2.setPaint(new GradientPaint(0, 0, ustRenk, 0, h, altRenk));
            g2.fill(sekil);

            if (ustVurguRenk != null) {
                java.awt.Shape eskiClip = g2.getClip();
                g2.clip(sekil);
                g2.setPaint(new GradientPaint(0, 0, ustVurguRenk, w, 0, ACIK_ALTIN));
                g2.fillRect(0, 0, w, 4);
                g2.setClip(eskiClip);
            }

            g2.setColor(new Color(0x6E, 0x8F, 0xD9, 40));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new RoundRectangle2D.Float(
                    2.5f, 2.5f, Math.max(1f, w - 5.5f), Math.max(1f, h - 5.5f),
                    Math.max(2, yaricap - 3), Math.max(2, yaricap - 3)));

            g2.setColor(cerceveRenk);
            g2.setStroke(new BasicStroke(cerceveKalinlik));
            g2.draw(sekil);

            g2.dispose();
        }
    }

    /**
     * Odaklanınca altın parlayan, yuvarlatılmış kenarlı ve placeholder destekli modern metin alanı.
     */
    public static class ModernMetinAlani extends JTextField {

        private static final long serialVersionUID = 1L;
        private static final Color ALAN_ARKA = new Color(0x09, 0x11, 0x26);
        private static final Color PLACEHOLDER_RENK = new Color(0x88, 0x97, 0xBC);

        private final String placeholder;

        public ModernMetinAlani() {
            this("");
        }

        public ModernMetinAlani(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(METIN_BEYAZ);
            setCaretColor(ALTIN);
            setFont(FONT_NORMAL);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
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
            kaliteAyarla(g2);

            RoundRectangle2D.Float dis = new RoundRectangle2D.Float(
                    2f, 2f, w - 4f, h - 4f, 14f, 14f);
            g2.setColor(ALAN_ARKA);
            g2.fill(dis);

            if (isFocusOwner()) {
                g2.setColor(new Color(0xF5, 0xB7, 0x00, 65));
                g2.setStroke(new BasicStroke(3.5f));
                g2.draw(dis);

                g2.setColor(ALTIN);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(dis);
            } else {
                g2.setColor(CERCEVE_LACIVERT);
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(dis);
            }

            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gp = (Graphics2D) g.create();
                kaliteAyarla(gp);
                gp.setFont(getFont());
                gp.setColor(PLACEHOLDER_RENK);
                FontMetrics fm = gp.getFontMetrics();
                int x = getInsets().left;
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, x, y);
                gp.dispose();
            }
        }
    }

    /**
     * Anti-aliased yuvarlatılmış köşeli, hover ve pasif durumları net gösteren özel JButton.
     */
    public static class YuvarlakButon extends JButton {

        private static final long serialVersionUID = 1L;

        private Color normalRenk;
        private Color hoverRenk;
        private Color cerceveRenk;
        private Color metinRenk;
        private int yaricap = 16;
        private boolean fareUzerinde = false;

        public YuvarlakButon(String metin, Color normalRenk, Color hoverRenk,
                             Color cerceveRenk, Color metinRenk) {
            super(metin);
            this.normalRenk = normalRenk;
            this.hoverRenk = hoverRenk;
            this.cerceveRenk = cerceveRenk;
            this.metinRenk = metinRenk;

            setFont(FONT_BUTON);
            setForeground(metinRenk);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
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

        public void renkleriAyarla(Color normal, Color hover, Color cerceve, Color yazi) {
            this.normalRenk = normal;
            this.hoverRenk = hover;
            this.cerceveRenk = cerceve;
            this.metinRenk = yazi;
            setForeground(yazi);
            repaint();
        }

        public void setYaricap(int yaricap) {
            this.yaricap = yaricap;
            repaint();
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            if (!b) {
                fareUzerinde = false;
            }
            setCursor(b ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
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
            kaliteAyarla(g2);

            Color dolgu;
            Color cerceve;
            if (!isEnabled()) {
                dolgu = PASIF_ARKA;
                cerceve = new Color(0x2A, 0x35, 0x56);
                setForeground(PASIF_METIN);
            } else if (getModel().isPressed()) {
                dolgu = hoverRenk.darker();
                cerceve = cerceveRenk;
                setForeground(metinRenk);
            } else if (fareUzerinde) {
                dolgu = hoverRenk;
                cerceve = ACIK_ALTIN;
                setForeground(metinRenk);
            } else {
                dolgu = normalRenk;
                cerceve = cerceveRenk;
                setForeground(metinRenk);
            }

            Color ust = isEnabled() ? renkParlat(dolgu, 14) : dolgu;
            Color alt = isEnabled() ? renkKoyulastir(dolgu, 16) : dolgu;
            g2.setPaint(new GradientPaint(0, 0, ust, 0, h, alt));
            g2.fillRoundRect(1, 1, w - 3, h - 3, yaricap, yaricap);

            g2.setColor(cerceve);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, yaricap, yaricap);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static Color renkParlat(Color c, int artis) {
        return new Color(
                Math.min(255, c.getRed() + artis),
                Math.min(255, c.getGreen() + artis),
                Math.min(255, c.getBlue() + artis),
                c.getAlpha());
    }

    private static Color renkKoyulastir(Color c, int azalis) {
        return new Color(
                Math.max(0, c.getRed() - azalis),
                Math.max(0, c.getGreen() - azalis),
                Math.max(0, c.getBlue() - azalis),
                c.getAlpha());
    }

    public static YuvarlakButon altinButonOlustur(String metin) {
        YuvarlakButon btn = new YuvarlakButon(metin, ALTIN, ACIK_ALTIN, ACIK_ALTIN, ARKA_PLAN);
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        return btn;
    }

    public static YuvarlakButon lacivertButonOlustur(String metin) {
        return new YuvarlakButon(metin, VURGU_LACIVERT, new Color(0x26, 0x3E, 0x7E), ALTIN, METIN_BEYAZ);
    }

    public static YuvarlakButon ikincilButonOlustur(String metin) {
        return new YuvarlakButon(metin, KART_ARKA_PLAN, VURGU_LACIVERT, CERCEVE_LACIVERT, METIN_BEYAZ);
    }

    public static YuvarlakButon tehlikeButonOlustur(String metin) {
        return new YuvarlakButon(metin, new Color(0x7A, 0x22, 0x22), YANLIS_KIRMIZI,
                new Color(0xE7, 0x6F, 0x61), METIN_BEYAZ);
    }

    public static JPanel kartPaneliOlustur(Color cerceveRengi, int icBosluk) {
        return yuvarlakKartOlustur(cerceveRengi, 16, icBosluk, icBosluk);
    }

    public static YuvarlakKartPanel yuvarlakKartOlustur(
            Color cerceveRengi, int yaricap, int ustAltBosluk, int solSagBosluk) {
        YuvarlakKartPanel panel = new YuvarlakKartPanel(
                KART_UST, KART_ALT, cerceveRengi, null, yaricap, 1.4f);
        panel.setBorder(BorderFactory.createEmptyBorder(
                ustAltBosluk, solSagBosluk, ustAltBosluk, solSagBosluk));
        return panel;
    }

    public static YuvarlakKartPanel kpiKartiOlusturPanel(int icBosluk) {
        YuvarlakKartPanel panel = new YuvarlakKartPanel(
                KART_UST, KART_ALT, CERCEVE_LACIVERT, ALTIN, 18, 1.3f);
        panel.setBorder(BorderFactory.createEmptyBorder(
                icBosluk + 2, icBosluk, icBosluk, icBosluk));
        return panel;
    }

    public static void metinAlaniStilUygula(JTextField alan) {
        alan.setBackground(ARKA_PLAN);
        alan.setForeground(METIN_BEYAZ);
        alan.setCaretColor(ALTIN);
        alan.setFont(FONT_NORMAL);
        alan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CERCEVE_LACIVERT, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void metinKutusuStilUygula(JTextArea alan) {
        alan.setBackground(ARKA_PLAN);
        alan.setForeground(METIN_BEYAZ);
        alan.setCaretColor(ALTIN);
        alan.setFont(FONT_NORMAL);
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static <T> void comboStilUygula(JComboBox<T> combo) {
        combo.setBackground(ARKA_PLAN);
        combo.setForeground(METIN_BEYAZ);
        combo.setFont(FONT_NORMAL);
        combo.setBorder(BorderFactory.createLineBorder(CERCEVE_LACIVERT, 1));
    }

    public static void tabloStilUygula(JTable tablo) {
        tablo.setBackground(KART_ARKA_PLAN);
        tablo.setForeground(METIN_BEYAZ);
        tablo.setFont(FONT_NORMAL);
        tablo.setRowHeight(34);
        tablo.setIntercellSpacing(new Dimension(0, 0));
        tablo.setGridColor(new Color(0x1E, 0x30, 0x5E));
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setSelectionBackground(VURGU_LACIVERT);
        tablo.setSelectionForeground(ALTIN);
        tablo.setFillsViewportHeight(true);
        tablo.setShowHorizontalLines(true);
        tablo.setShowVerticalLines(false);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setOpaque(false);
        baslik.setBackground(new Color(0x0B, 0x14, 0x2F));
        baslik.setForeground(ALTIN);
        baslik.setFont(FONT_BUTON);
        baslik.setPreferredSize(new Dimension(0, 38));
        baslik.setReorderingAllowed(false);

        DefaultTableCellRenderer baslikRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(new Color(0x0B, 0x14, 0x2F));
                lbl.setForeground(ALTIN);
                lbl.setFont(FONT_BUTON);
                lbl.setHorizontalAlignment(JLabel.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0xC9, 0x97, 0x10)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        };
        baslik.setDefaultRenderer(baslikRenderer);

        DefaultTableCellRenderer hucreRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    lbl.setBackground(VURGU_LACIVERT);
                    lbl.setForeground(ALTIN);
                } else {
                    lbl.setBackground(row % 2 == 0 ? KART_ARKA_PLAN : SATIR_ALTERNATIF);
                    lbl.setForeground(METIN_BEYAZ);
                }
                return lbl;
            }
        };
        tablo.setDefaultRenderer(Object.class, hucreRenderer);
    }

    public static void scrollStilUygula(JScrollPane scroll) {
        scroll.setBackground(KART_ARKA_PLAN);
        scroll.getViewport().setBackground(KART_ARKA_PLAN);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x6E, 0x5B, 0x29), 1));

        JPanel kosePanel = new JPanel();
        kosePanel.setOpaque(true);
        kosePanel.setBackground(new Color(0x0B, 0x14, 0x2F));
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, kosePanel);
    }

    public static void sekmelerStilUygula(JTabbedPane sekmeler) {
        sekmeler.setFont(FONT_BUTON);
        sekmeler.setBackground(KART_ARKA_PLAN);
        sekmeler.setForeground(ALTIN);
        sekmeler.setOpaque(false);
        sekmeler.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                contentBorderInsets = new java.awt.Insets(2, 0, 0, 0);
                tabAreaInsets = new java.awt.Insets(2, 2, 0, 2);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                kaliteAyarla(g2);
                g2.setColor(isSelected ? VURGU_LACIVERT : new Color(0x0B, 0x14, 0x2F));
                g2.fillRoundRect(x + 2, y + 2, w - 4, h - 2, 10, 10);
                if (isSelected) {
                    g2.setColor(ALTIN);
                    g2.fillRect(x + 8, y + h - 3, Math.max(0, w - 16), 3);
                }
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                kaliteAyarla(g2);
                g2.setColor(isSelected ? new Color(0xC9, 0x97, 0x10) : CERCEVE_LACIVERT);
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(x + 2, y + 2, w - 4, h - 2, 10, 10);
                g2.dispose();
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                Graphics2D g2 = (Graphics2D) g.create();
                int topY = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
                g2.setColor(new Color(0x6E, 0x5B, 0x29));
                g2.drawLine(0, topY, tabPane.getWidth(), topY);
                g2.dispose();
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect,
                                               boolean isSelected) {
                // Odak çerçevesi yerine seçili sekme vurgusu kullanılır.
            }
        });
    }

    public static String tlFormatla(int tutar) {
        NumberFormat nf = NumberFormat.getNumberInstance(TR_LOCALE);
        return nf.format(tutar) + " TL";
    }

    public static String htmlKacis(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static String seviyeMetni(int seviye) {
        return switch (seviye) {
            case 1 -> "Kolay";
            case 2 -> "Orta";
            case 3 -> "Zor";
            default -> "Bilinmiyor";
        };
    }
}
