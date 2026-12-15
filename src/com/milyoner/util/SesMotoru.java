package com.milyoner.util;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Multi-threading & javax.sound.sampled Prosedürel Ses Motoru.
 * Harici ses dosyası olmadan sinüs dalgası efektleri üretir ve Swing arayüzünü
 * dondurmamak için her sesi ayrı bir arka plan (daemon) Thread üzerinde çalar.
 */
public final class SesMotoru {

    private static final float ORNEKLEME_HIZI = 44100f;
    private static volatile boolean sessiz = false;

    private SesMotoru() {
    }

    public static boolean isSessiz() {
        return sessiz;
    }

    public static void setSessiz(boolean yeniDurum) {
        sessiz = yeniDurum;
    }

    public static void butonCal() {
        sekansCal(new int[]{740}, new int[]{45}, 0.25);
    }

    public static void tikTakCal() {
        sekansCal(new int[]{980}, new int[]{35}, 0.18);
    }

    public static void jokerCal() {
        sekansCal(new int[]{523, 659, 784}, new int[]{75, 75, 120}, 0.30);
    }

    public static void dogruCal() {
        sekansCal(new int[]{523, 659, 784, 1046}, new int[]{80, 80, 90, 180}, 0.35);
    }

    public static void yanlisCal() {
        sekansCal(new int[]{330, 247, 185}, new int[]{140, 160, 260}, 0.35);
    }

    public static void zaferCal() {
        sekansCal(new int[]{523, 659, 784, 1046, 1318}, new int[]{90, 90, 90, 120, 320}, 0.40);
    }

    private static void sekansCal(int[] frekanslar, int[] surelerMs, double genlik) {
        if (sessiz) {
            return;
        }

        Thread sesThread = new Thread(() -> {
            AudioFormat format = new AudioFormat(ORNEKLEME_HIZI, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                for (int i = 0; i < frekanslar.length; i++) {
                    if (sessiz) {
                        break;
                    }
                    tonYaz(line, frekanslar[i], surelerMs[i], genlik);
                }
                line.drain();
            } catch (LineUnavailableException | IllegalArgumentException e) {
                // Ses donanımı yoksa veya kullanılamıyorsa uygulamayı kesmeden sessizce geç
            }
        }, "Milyoner-SesEfekti");
        sesThread.setDaemon(true);
        sesThread.start();
    }

    private static void tonYaz(SourceDataLine line, int frekansHz, int sureMs, double genlik) {
        int ornekSayisi = (int) ((sureMs / 1000.0) * ORNEKLEME_HIZI);
        byte[] tampon = new byte[ornekSayisi * 2];
        int yumusatmaOrnek = Math.max(1, Math.min(ornekSayisi / 6, (int) (0.012 * ORNEKLEME_HIZI)));

        for (int i = 0; i < ornekSayisi; i++) {
            double zarf = 1.0;
            if (i < yumusatmaOrnek) {
                zarf = (double) i / yumusatmaOrnek;
            } else if (i > ornekSayisi - yumusatmaOrnek) {
                zarf = (double) (ornekSayisi - i) / yumusatmaOrnek;
            }

            double aci = (2.0 * Math.PI * i * frekansHz) / ORNEKLEME_HIZI;
            short ornek = (short) (Math.sin(aci) * 32767.0 * genlik * zarf);
            tampon[2 * i] = (byte) (ornek & 0xFF);
            tampon[2 * i + 1] = (byte) ((ornek >> 8) & 0xFF);
        }

        line.write(tampon, 0, tampon.length);
    }
}
