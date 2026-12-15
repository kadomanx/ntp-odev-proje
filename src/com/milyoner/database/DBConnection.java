package com.milyoner.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Tasarım Deseni: Singleton Pattern.
 * PostgreSQL veritabanı bağlantısını uygulama boyunca tek merkezden yönetir;
 * bağlantı ayarlarını config/db.properties dosyasından okuyup kapalı bağlantıları yeniler.
 */
public class DBConnection {

    private static final String AYAR_DOSYASI = "config/db.properties";
    private static DBConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DBConnection() {
        Properties props = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(AYAR_DOSYASI), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Veritabanı ayar dosyası okunamadı: " + AYAR_DOSYASI, e);
        }

        this.url = props.getProperty("db.url", "").trim();
        this.user = props.getProperty("db.user", "").trim();
        this.password = props.getProperty("db.password", "");

        if (this.url.isEmpty() || this.user.isEmpty()) {
            throw new IllegalStateException(
                    "config/db.properties içinde db.url ve db.user tanımlı olmalıdır.");
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "PostgreSQL JDBC sürücüsü (lib/postgresql-*.jar) bulunamadı.", e);
        }
    }

    /**
     * Singleton örnek döndürür.
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Aktif veritabanı bağlantısını döndürür; bağlantı yoksa veya kapalıysa yeniden açar.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    /**
     * Açık olan veritabanı bağlantısını güvenli şekilde kapatır.
     */
    public synchronized void baglantiyiKapat() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Bağlantı kapatılırken hata oluştu: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}
