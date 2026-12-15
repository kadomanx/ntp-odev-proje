-- ============================================================================
-- Kim Milyoner Olmak İster? - PostgreSQL Veritabanı Kurulum ve Seed Scripti
-- Tekrar çalıştırılabilir yapı: mevcut tabloları bağımlılık sırasıyla temizler.
-- ============================================================================

DROP TABLE IF EXISTS oyun_detaylari CASCADE;
DROP TABLE IF EXISTS skorlar CASCADE;
DROP TABLE IF EXISTS sorular CASCADE;
DROP TABLE IF EXISTS kategoriler CASCADE;

-- 1. Kategoriler Tablosu
CREATE TABLE kategoriler (
    id SERIAL PRIMARY KEY,
    ad VARCHAR(60) UNIQUE NOT NULL
);

-- 2. Sorular Tablosu (Seviye: 1 = Kolay, 2 = Orta, 3 = Zor)
CREATE TABLE sorular (
    id SERIAL PRIMARY KEY,
    kategori_id INT NOT NULL REFERENCES kategoriler(id),
    soru_metni TEXT NOT NULL,
    sik_a VARCHAR(200) NOT NULL,
    sik_b VARCHAR(200) NOT NULL,
    sik_c VARCHAR(200) NOT NULL,
    sik_d VARCHAR(200) NOT NULL,
    dogru_sik CHAR(1) NOT NULL CHECK (dogru_sik IN ('A', 'B', 'C', 'D')),
    seviye INT NOT NULL CHECK (seviye IN (1, 2, 3))
);

-- 3. Skorlar Tablosu
CREATE TABLE skorlar (
    id SERIAL PRIMARY KEY,
    oyuncu_adi VARCHAR(50) NOT NULL,
    oyun_modu VARCHAR(30) NOT NULL,
    kazanilan_odul INT NOT NULL DEFAULT 0,
    ulasilan_soru INT NOT NULL DEFAULT 0,
    tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. Oyun Detayları Tablosu ('T': Süre bitti, 'W': Çekildi)
CREATE TABLE oyun_detaylari (
    id SERIAL PRIMARY KEY,
    skor_id INT NOT NULL REFERENCES skorlar(id) ON DELETE CASCADE,
    soru_id INT NOT NULL REFERENCES sorular(id) ON DELETE CASCADE,
    verilen_cevap CHAR(1) NOT NULL CHECK (verilen_cevap IN ('A', 'B', 'C', 'D', 'T', 'W')),
    dogru_mu BOOLEAN NOT NULL,
    cevap_suresi_sn INT NOT NULL DEFAULT 0,
    kullanilan_joker VARCHAR(30)
);

-- ============================================================================
-- Seed Verileri: 6 Kategori
-- ============================================================================
INSERT INTO kategoriler (ad) VALUES
    ('Bilim ve Teknoloji'),
    ('Tarih'),
    ('Coğrafya'),
    ('Sanat ve Edebiyat'),
    ('Genel Kültür'),
    ('Spor');

-- ============================================================================
-- Seed Verileri: 24 Soru (8 Kolay [1], 8 Orta [2], 8 Zor [3]; kategori başı 4)
-- ============================================================================
INSERT INTO sorular (kategori_id, soru_metni, sik_a, sik_b, sik_c, sik_d, dogru_sik, seviye) VALUES
    -- Bilim ve Teknoloji (kategori_id = 1)
    (1, 'Suyun kimyasal formülü aşağıdakilerden hangisidir?', 'CO2', 'H2O', 'O2', 'NaCl', 'B', 1),
    (1, 'Güneş sisteminde Güneş''e en yakın gezegen hangisidir?', 'Merkür', 'Venüs', 'Mars', 'Jüpiter', 'A', 1),
    (1, 'Periyodik tabloda "Au" sembolü hangi elementi temsil eder?', 'Gümüş', 'Bakır', 'Altın', 'Demir', 'C', 2),
    (1, '1928 yılında penisilini keşfeden İskoç bilim insanı kimdir?', 'Louis Pasteur', 'Robert Koch', 'Joseph Lister', 'Alexander Fleming', 'D', 3),

    -- Tarih (kategori_id = 2)
    (2, 'Türkiye Cumhuriyeti hangi tarihte ilan edilmiştir?', '23 Nisan 1920', '19 Mayıs 1919', '29 Ekim 1923', '30 Ağustos 1922', 'C', 1),
    (2, 'İstanbul, Fatih Sultan Mehmet tarafından hangi yılda fethedilmiştir?', '1453', '1071', '1299', '1517', 'A', 2),
    (2, 'Türkiye Büyük Millet Meclisi''nin açıldığı tarih aşağıdakilerden hangisidir?', '29 Ekim 1923', '23 Nisan 1920', '24 Temmuz 1923', '19 Mayıs 1919', 'B', 2),
    (2, 'Tarihte bilinen ilk yazılı barış antlaşması olarak kabul edilen Kadeş Antlaşması hangi iki devlet arasında imzalanmıştır?', 'Sümerler ve Babiller', 'Roma ve Kartaca', 'Persler ve Yunanlılar', 'Hititler ve Mısırlılar', 'D', 3),

    -- Coğrafya (kategori_id = 3)
    (3, 'Türkiye''nin en yüksek dağı hangisidir?', 'Erciyes Dağı', 'Uludağ', 'Ağrı Dağı', 'Kaçkar Dağı', 'C', 1),
    (3, 'Türkiye sınırları içinde doğup yine Türkiye sınırları içinde denize dökülen en uzun akarsu hangisidir?', 'Kızılırmak', 'Sakarya', 'Yeşilırmak', 'Gediz', 'A', 2),
    (3, 'Hem Asya hem Avrupa kıtasında toprağı bulunan ve başkenti Astana olan ülke hangisidir?', 'Özbekistan', 'Türkmenistan', 'Kazakistan', 'Kırgızistan', 'C', 3),
    (3, 'Dünya''nın en derin noktası olan Mariana Çukuru hangi okyanusta yer alır?', 'Atlas Okyanusu', 'Hint Okyanusu', 'Arktik Okyanusu', 'Büyük Okyanus', 'D', 3),

    -- Sanat ve Edebiyat (kategori_id = 4)
    (4, '"Mona Lisa" tablosu hangi ünlü ressama aittir?', 'Leonardo da Vinci', 'Vincent van Gogh', 'Pablo Picasso', 'Michelangelo', 'A', 1),
    (4, 'İstiklal Marşı''nın şairi kimdir?', 'Namık Kemal', 'Mehmet Akif Ersoy', 'Yahya Kemal Beyatlı', 'Ziya Gökalp', 'B', 1),
    (4, '"Suç ve Ceza" romanının yazarı kimdir?', 'Lev Tolstoy', 'Anton Çehov', 'Fyodor Dostoyevski', 'Maksim Gorki', 'C', 2),
    (4, 'Türk edebiyatında "Tutunamayanlar" romanının yazarı aşağıdakilerden hangisidir?', 'Yaşar Kemal', 'Orhan Pamuk', 'Sabahattin Ali', 'Oğuz Atay', 'D', 3),

    -- Genel Kültür (kategori_id = 5)
    (5, 'Artık yıllar hariç bir yılda toplam kaç gün vardır?', '360', '365', '364', '366', 'B', 1),
    (5, 'Bir satranç tahtasında toplam kaç kare bulunur?', '64', '56', '72', '48', 'A', 2),
    (5, 'Japonya''nın para birimi aşağıdakilerden hangisidir?', 'Won', 'Yuan', 'Yen', 'Baht', 'C', 2),
    (5, 'Nobel Ödülleri''ni vasiyetiyle başlatan Alfred Nobel hangi buluşuyla tanınır?', 'Telgraf', 'Buhar makinesi', 'Ampul', 'Dinamit', 'D', 3),

    -- Spor (kategori_id = 6)
    (6, 'Bir futbol maçında her iki takım sahaya kaçar oyuncu ile çıkar?', '9', '10', '11', '12', 'C', 1),
    (6, 'Modern Olimpiyat Oyunları geleneksel olarak kaç yılda bir düzenlenir?', '4', '2', '3', '5', 'A', 2),
    (6, 'Teniste sezon içinde düzenlenen dört büyük turnuvadan (Grand Slam) çim kortta oynananı hangisidir?', 'Roland Garros', 'Wimbledon', 'Avustralya Açık', 'ABD Açık', 'B', 3),
    (6, 'Olimpiyat bayrağında yer alan iç içe geçmiş beş halka aşağıdakilerden hangisini simgeler?', 'Beş ana spor dalını', 'İlk beş ev sahibi ülkeyi', 'Beş antik kenti', 'Beş kıtayı', 'D', 3);

-- ============================================================================
-- Seed Verileri: 3 Örnek Skor Kaydı
-- ============================================================================
INSERT INTO skorlar (oyuncu_adi, oyun_modu, kazanilan_odul, ulasilan_soru, tarih) VALUES
    ('Zeynep', 'Klasik Mod', 30000, 7, CURRENT_TIMESTAMP - INTERVAL '2 days'),
    ('Ahmet', 'Zamana Karşı', 5000, 4, CURRENT_TIMESTAMP - INTERVAL '1 day'),
    ('Elif', 'Kategori Modu', 15000, 6, CURRENT_TIMESTAMP - INTERVAL '3 hours');

-- ============================================================================
-- Seed Verileri: 12 Örnek Oyun Detayı (İstatistik Ekranı Testi İçin)
-- ============================================================================
INSERT INTO oyun_detaylari (skor_id, soru_id, verilen_cevap, dogru_mu, cevap_suresi_sn, kullanilan_joker) VALUES
    -- Zeynep (skor_id = 1)
    (1, 1, 'B', TRUE, 8, NULL),
    (1, 5, 'C', TRUE, 11, NULL),
    (1, 10, 'A', TRUE, 15, 'Yarı Yarıya'),
    (1, 4, 'W', FALSE, 22, 'Telefon'),

    -- Ahmet (skor_id = 2)
    (2, 17, 'B', TRUE, 5, NULL),
    (2, 21, 'C', TRUE, 7, NULL),
    (2, 8, 'A', FALSE, 12, 'Yarı Yarıya'),
    (2, 12, 'T', FALSE, 15, NULL),

    -- Elif (skor_id = 3)
    (3, 15, 'C', TRUE, 14, 'Seyirci'),
    (3, 16, 'A', FALSE, 19, NULL),
    (3, 20, 'C', FALSE, 21, 'Telefon'),
    (3, 23, 'B', TRUE, 10, NULL);
