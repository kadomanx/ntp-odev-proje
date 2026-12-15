# Kim Milyoner Olmak İster? — Mimari Şartname ve Uygulama Planı

Bu belge, **"Kim Milyoner Olmak İster?"** masaüstü bilgi yarışması uygulamasının 5 fazlık geliştirme süreci boyunca uyulması gereken teknik standartları, paket mimarisini, veritabanı şemasını ve kesin tasarım kurallarını tanımlar.

---

## 1. Proje Özeti ve 5 Fazlı Yol Haritası

| Faz | Kapsam | Durum |
| :--- | :--- | :--- |
| **Faz 1** | Proje iskeleti, `PLAN.md` mimari şartnamesi, `sql/init.sql`, `config/db.properties` ve JDBC sürücüsü | Devam Ediyor |
| **Faz 2** | `model` sınıfları ve `database` katmanı (Singleton `DBConnection` + DAO sınıfları) | Planlandı |
| **Faz 3** | `joker` hiyerarşisi, `mode` stratejileri, `OyunMotoru`, `CsvServisi` ve `SesMotoru` | Planlandı |
| **Faz 4** | Özel lacivert/altın temalı Java Swing arayüzü (Ana Menü, Oyun, Liderlik, İstatistik, Admin CRUD) | Planlandı |
| **Faz 5** | Uçtan uca entegrasyon, doğrulama, derleme/çalıştırma betiği ve sözlü sunum hazırlığı | Planlandı |

---

## 2. Teknoloji Yığını ve Proje Yapısı

- **Dil ve Platform:** Java 17+ (ortamda JDK 27 kurulu).
- **Proje Yapısı:** Düz `src/` + `lib/` JAR yapısı kullanılır. Maven, Gradle, `pom.xml` veya `build.gradle` **kesinlikle** kullanılmaz.
- **Arayüz (UI):** Harici UI kütüphanesi (FlatLaf, Nimbus eklentisi vb.) olmadan saf Java Swing üzerinde özel koyu lacivert (`#0A1128` ana zemin, `#121E42` panel/kart yüzeyi) ve altın (`#F5B700` vurgu, çerçeve, ödül göstergesi) temalı bileşenler kullanılır.
- **Veritabanı:** PostgreSQL (`milyoner_db`) ve `lib/postgresql-42.7.15.jar` JDBC sürücüsü.
- **Derleme ve Çalıştırma Komutları:**
  ```bash
  mkdir -p out
  javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
  java -cp "out:lib/*" com.milyoner.Main
  ```

### Dizin Yapısı
```text
.
├── PLAN.md
├── config/
│   └── db.properties
├── lib/
│   └── postgresql-42.7.15.jar
├── sql/
│   └── init.sql
└── src/
    └── com/
        └── milyoner/
            ├── model/
            ├── database/
            ├── joker/
            ├── mode/
            ├── game/
            ├── util/
            └── ui/
```

---

## 3. Dil ve Kullanıcı Akışı Kuralları

- Tüm kullanıcı arayüzü metinleri, diyaloglar, hata/bilgi mesajları ve alan/sınıf/metot isimleri **Türkçe** yazılır (standart Java ve kütüphane terimleri hariç).
- Giriş (login), şifre veya kullanıcı hesabı sistemi **yoktur**; her oyun oturumu (run) başında yalnızca takma ad (`oyuncu_adi` / nick) alınır.

---

## 4. Veritabanı Şeması (`milyoner_db`)

Veritabanı 4 ilişkisel tablodan oluşur (`sql/init.sql` içinde tanımlıdır):

1. **`kategoriler`**
   - `id SERIAL PRIMARY KEY`
   - `ad VARCHAR(60) UNIQUE NOT NULL`
2. **`sorular`**
   - `id SERIAL PRIMARY KEY`
   - `kategori_id INT NOT NULL REFERENCES kategoriler(id)`
   - `soru_metni TEXT NOT NULL`
   - `sik_a`, `sik_b`, `sik_c`, `sik_d VARCHAR(200) NOT NULL`
   - `dogru_sik CHAR(1) NOT NULL CHECK (dogru_sik IN ('A', 'B', 'C', 'D'))`
   - `seviye INT NOT NULL CHECK (seviye IN (1, 2, 3))` *(1: Kolay, 2: Orta, 3: Zor)*
3. **`skorlar`**
   - `id SERIAL PRIMARY KEY`
   - `oyuncu_adi VARCHAR(50) NOT NULL`
   - `oyun_modu VARCHAR(30) NOT NULL`
   - `kazanilan_odul INT NOT NULL DEFAULT 0`
   - `ulasilan_soru INT NOT NULL DEFAULT 0`
   - `tarih TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`
4. **`oyun_detaylari`**
   - `id SERIAL PRIMARY KEY`
   - `skor_id INT NOT NULL REFERENCES skorlar(id) ON DELETE CASCADE`
   - `soru_id INT NOT NULL REFERENCES sorular(id) ON DELETE CASCADE`
   - `verilen_cevap CHAR(1) NOT NULL CHECK (verilen_cevap IN ('A', 'B', 'C', 'D', 'T', 'W'))`
     - `'A'..'D'`: Oyuncunun seçtiği şık
     - `'T'`: Süre doldu (Timeout)
     - `'W'`: Yarışmadan çekildi (Withdraw)
   - `dogru_mu BOOLEAN NOT NULL`
   - `cevap_suresi_sn INT NOT NULL DEFAULT 0`
   - `kullanilan_joker VARCHAR(30)` *(Örn: `'Yarı Yarıya'`, `'Seyirci'`, `'Telefon'`, veya `NULL`)*

---

## 5. Paket Mimarisi, OOP İlkeleri ve Tasarım Desenleri

### `com.milyoner.model` — Kapsülleme (Encapsulation)
Tüm alanlar `private` tanımlanır; kontrollü `getter`/`setter` ve kurucu metotlar sağlanır:
- `Kategori`
- `Soru`
- `Skor`
- `OyunDetayi`
- `KategoriIstatistik` *(Kategori bazlı toplam soru, doğruluk oranı ve ortalama süre analizi DTO'su)*
- `ZorSoruIstatistik` *(En düşük doğru yanıt oranına sahip sorular için analiz DTO'su)*

### `com.milyoner.database` — Singleton + DAO Deseni
- **`DBConnection` (Singleton Pattern):** Veritabanı bağlantı bilgilerini `config/db.properties` (`db.url`, `db.user`, `db.password`) dosyasından okur; tek bir merkez üzerinden bağlantı yönetimi sunar.
- **DAO Sınıfları:** `KategoriDAO`, `SoruDAO`, `SkorDAO`, `IstatistikDAO`.
  - Tüm SQL sorguları **yalnızca `PreparedStatement`** ile yazılır (SQL injection engellenir).
  - Kaynaklar `try-with-resources` ile kapatılır ve `SQLException` hataları anlamlı biçimde yönetilir.

### `com.milyoner.joker` — Soyutlama, Kalıtım ve Çok Biçimlilik (Abstraction, Inheritance & Polymorphism)
- **`abstract class Joker`:** Ortak joker adı, kullanılma durumu (`kullanildiMi`) ve soyut uygulama sözleşmesini tanımlar.
- Alt sınıflar:
  - `YariYariyaJoker` *(Yanlış iki şıkkı eler)*
  - `SeyirciJoker` *(Seviyeye duyarlı olasılık dağılımıyla seyirci yüzdeleri üretir)*
  - `TelefonJoker` *(Doğru şıkkı yüksek olasılıkla öneren arkadaş tahmini üretir)*

### `com.milyoner.mode` — Strateji Deseni (Strategy Pattern)
- **`interface OyunModu`:** Mod adını, soru sayısını, soru başına süreyi ve soru seçim kuralını belirler.
- Uygulayan sınıflar:
  - `KlasikMod` *(12 soru, soru başı 30 sn, seviyeye göre artan zorluk)*
  - `ZamanaKarsiMod` *(12 soru, soru başı 15 sn)*
  - `KategoriModu` *(Kullanıcının seçtiği kategoriden sorular, soru başı 25 sn)*

### `com.milyoner.game` — Oyun Motoru
- **`OyunMotoru`:**
  - 12 basamaklı ödül ağacını yönetir.
  - **2. ve 7. soru barajlarını** uygular (yanlış cevapta veya süre bitiminde geçilen son baraj ödülü verilir; çekilme durumunda o ana kadar kazanılan ödül korunur).
  - Joker kullanım haklarını, süre kontrolünü ve çekilme kurallarını yürütür.
  - Her soruda oluşan `OyunDetayi` kaydını bellekte toplar ve oyun sonunda `Skor` ile birlikte veritabanına kaydeder.

### `com.milyoner.util` — Yardımcı Servisler
- **`CsvServisi` (File I/O):**
  - Admin panelinden UTF-8 kodlamalı CSV dosyaları ile toplu soru içe aktarma.
  - Liderlik tablosunu UTF-8 CSV dosyası olarak dışa aktarma.
- **`SesMotoru`:**
  - `javax.sound.sampled` kullanarak harici `.wav`/`.mp3` dosyası gerektirmeyen prosedürel ses efektleri üretir.
  - Sessize alma (mute) desteği sunar ve arayüzü dondurmamak için ayrı bir thread üzerinde çalışır.

### `com.milyoner.ui` — Özel Temalı Swing Arayüzü
- **`Tema`:** Koyu lacivert (`#0A1128`, `#121E42`) ve altın (`#F5B700`) renk paleti, ortak yazı tipleri, buton ve kart stilleri.
- **`AnaMenuEkrani`:** Oyuncu adı girişi, mod/kategori seçimi ve diğer ekranlara geçiş.
- **`OyunEkrani`:** 12 basamaklı ödül ağacı, geri sayım sayacı, soru ve A-D şık butonları, joker butonları, çekilme ve ses kapatma kontrolleri.
- **`LiderlikEkrani`:** En yüksek skorların listelenmesi, mod filtresi ve CSV dışa aktarma.
- **`IstatistikEkrani`:** `JOIN`, `GROUP BY` ve `AVG` sorgularına dayalı kategori başarı oranları ve en zor sorular raporu.
- **`AdminSoruEkrani`:** Sorular için tam CRUD (ekleme, listeleme, güncelleme, silme) ve CSV toplu içe aktarma.

---

## 6. Kesin Mimari Kurallar

1. **`com.milyoner.ui` paketinde `java.sql.*` importu KESİNLİKLE yasaktır.** UI katmanı veritabanına doğrudan erişmez.
2. **UI sınıflarında iş mantığı bulunmaz:** Ödül hesabı, baraj kontrolü, doğru-yanlış değerlendirmesi veya joker algoritmaları arayüzde yazılmaz; her şey `OyunMotoru` ve DAO/servis sınıflarına delege edilir.
3. **Sadelik ve Sunum Hazırlığı:** Her sınıf tek bir sorumluluğa odaklanır; sözlü sunumda her sınıf 2 dakikada anlatılabilecek kadar temiz, kısa ve okunabilir yazılır.
