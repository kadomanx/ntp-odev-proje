package com.milyoner.ui;

import com.milyoner.mode.OyunModu;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Uygulamanın tüm ekranlarını tek bir CardLayout içinde yöneten ana pencere çerçevesi.
 */
public class AnaPencere extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String ANA_MENU = "ANA_MENU";
    public static final String OYUN = "OYUN";
    public static final String LIDERLIK = "LIDERLIK";
    public static final String ISTATISTIK = "ISTATISTIK";
    public static final String ADMIN = "ADMIN";

    private final CardLayout kartDuzeni;
    private final JPanel icerikPaneli;

    private final AnaMenuEkrani anaMenuEkrani;
    private final OyunEkrani oyunEkrani;
    private final LiderlikEkrani liderlikEkrani;
    private final IstatistikEkrani istatistikEkrani;
    private final AdminSoruEkrani adminSoruEkrani;

    public AnaPencere() {
        super("Kim Milyoner Olmak İster?");

        this.kartDuzeni = new CardLayout();
        this.icerikPaneli = new JPanel(kartDuzeni);
        this.icerikPaneli.setBackground(Tema.ARKA_PLAN);

        this.anaMenuEkrani = new AnaMenuEkrani(this);
        this.oyunEkrani = new OyunEkrani(this);
        this.liderlikEkrani = new LiderlikEkrani(this);
        this.istatistikEkrani = new IstatistikEkrani(this);
        this.adminSoruEkrani = new AdminSoruEkrani(this);

        icerikPaneli.add(anaMenuEkrani, ANA_MENU);
        icerikPaneli.add(oyunEkrani, OYUN);
        icerikPaneli.add(liderlikEkrani, LIDERLIK);
        icerikPaneli.add(istatistikEkrani, ISTATISTIK);
        icerikPaneli.add(adminSoruEkrani, ADMIN);

        setContentPane(icerikPaneli);
        setSize(1150, 740);
        setMinimumSize(new Dimension(1000, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                oyunEkrani.zamanlayicilariDurdur();
            }
        });

        anaMenuEkrani.verileriYenile();
        kartDuzeni.show(icerikPaneli, ANA_MENU);
    }

    public void anaMenuyeDon() {
        oyunEkrani.zamanlayicilariDurdur();
        anaMenuEkrani.verileriYenile();
        kartDuzeni.show(icerikPaneli, ANA_MENU);
    }

    public void oyunuBaslat(String nick, OyunModu mod) {
        oyunEkrani.zamanlayicilariDurdur();
        if (oyunEkrani.oyunuBaslat(nick, mod)) {
            sesButonlariniSenkronizeEt();
            kartDuzeni.show(icerikPaneli, OYUN);
        }
    }

    public void liderligiAc() {
        oyunEkrani.zamanlayicilariDurdur();
        liderlikEkrani.verileriYenile();
        kartDuzeni.show(icerikPaneli, LIDERLIK);
    }

    public void istatistikleriAc() {
        oyunEkrani.zamanlayicilariDurdur();
        istatistikEkrani.verileriYenile();
        kartDuzeni.show(icerikPaneli, ISTATISTIK);
    }

    public void adminPaneliniAc() {
        oyunEkrani.zamanlayicilariDurdur();
        adminSoruEkrani.verileriYenile();
        kartDuzeni.show(icerikPaneli, ADMIN);
    }

    public void sesButonlariniSenkronizeEt() {
        anaMenuEkrani.sesButonunuGuncelle();
        oyunEkrani.sesButonunuGuncelle();
    }
}
