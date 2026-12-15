package com.milyoner;

import com.milyoner.database.DBConnection;
import com.milyoner.ui.AnaPencere;
import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Kim Milyoner Olmak İster? masaüstü bilgi yarışmasının başlangıç noktası.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Look & Feel ayarlanamadı, varsayılan tema kullanılacak: " + e.getMessage());
        }

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            if (conn == null || !conn.isValid(5)) {
                throw new IllegalStateException("Veritabanı bağlantısı doğrulanamadı.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "PostgreSQL veritabanına bağlanılamadı!\n\n"
                            + "Lütfen PostgreSQL sunucusunun çalıştığından, milyoner_db veritabanının\n"
                            + "oluşturulduğundan ve config/db.properties ayarlarının doğru olduğundan emin olun.\n\n"
                            + "Detay: " + e.getMessage(),
                    "Veritabanı Bağlantı Hatası",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                DBConnection.getInstance().baglantiyiKapat(), "Milyoner-DBKapat"));

        SwingUtilities.invokeLater(() -> {
            AnaPencere pencere = new AnaPencere();
            pencere.setVisible(true);
        });
    }
}
