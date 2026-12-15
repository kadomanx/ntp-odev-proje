# KİM MİLYONER OLMAK İSTER? — PROJE RAPORU

| Proje Kimlik Bilgisi     | Detay                                                                                        |
| :----------------------- | :------------------------------------------------------------------------------------------- |
| **Üniversite**           | Bolu Abant İzzet Baysal Üniversitesi                                                         |
| **Bölüm**                | Bilgisayar Mühendisliği                                                                      |
| **Ders**                 | Nesne Tabanlı Programlama                                                                    |
| **Proje Adı**            | Kim Milyoner Olmak İster? — Katmanlı Java OOP, Swing & PostgreSQL Bilgi Yarışması Uygulaması |
| **Hazırlayan**           | Kadir Kerem Yıldırım (`253405098`)                                                           |
| **Dersin Öğretim Üyesi** | Ümit Şentürk                                                                                 |
| **Tarih**                | Aralık 2026                                                                                  |

---

## İçindekiler

- [1. Proje Özeti ve Amacı](#1-proje-özeti-ve-amacı)
- [2. Proje Planlama ve Geliştirme Süreci](#2-proje-planlama-ve-geliştirme-süreci)
- [3. Sistem Mimarisi ve Paket Yapısı](#3-sistem-mimarisi-ve-paket-yapısı)
  - [3.1. Katmanlı Mimari Diyagramı ve Sorumluluk Ayrımı](#31-katmanlı-mimari-diyagramı-ve-sorumluluk-ayrımı)
  - [3.2. Paketler ve Sınıf Envanteri](#32-paketler-ve-sınıf-envanteri)
- [4. Nesne Tabanlı Programlama (OOP) Prensipleri ve Tasarım Desenleri](#4-nesne-tabanlı-programlama-oop-prensipleri-ve-tasarım-desenleri)
- [5. Veritabanı Tasarımı ve SQL Özellikleri](#5-veritabanı-tasarımı-ve-sql-özellikleri)
  - [5.1. İlişkisel Tablo Yapıları ve Kısıtlar](#51-i̇lişkisel-tablo-yapıları-ve-kısıtlar)
  - [5.2. Tablolar Arası İlişki Diyagramı](#52-tablolar-arası-i̇lişki-diyagramı)
  - [5.3. İleri SQL ve JDBC Teknikleri](#53-i̇leri-sql-ve-jdbc-teknikleri)
- [6. Uygulama Ekranları ve Temel Özellikler](#6-uygulama-ekranları-ve-temel-özellikler)
  - [6.1. Ana Menü Ekranı (`AnaMenuEkrani`)](#61-ana-menü-ekranı-anamenuekrani)
  - [6.2. Oyun Ekranı (`OyunEkrani`)](#62-oyun-ekranı-oyunekrani)
  - [6.3. Liderlik Tablosu Ekranı (`LiderlikEkrani`)](#63-liderlik-tablosu-ekranı-liderlikekrani)
  - [6.4. İstatistik ve Analiz Ekranı (`IstatistikEkrani`)](#64-i̇statistik-ve-analiz-ekranı-istatistikekrani)
  - [6.5. Soru Yönetim Paneli (`AdminSoruEkrani`)](#65-soru-yönetim-paneli-adminsoruekrani)
- [7. Test ve Doğrulama Senaryoları](#7-test-ve-doğrulama-senaryoları)
- [8. Kurulum ve Çalıştırma](#8-kurulum-ve-çalıştırma)
  - [8.1. Sistem Gereksinimleri](#81-sistem-gereksinimleri)
  - [8.2. Veritabanının Oluşturulması ve Başlangıç Verilerinin Yüklenmesi](#82-veritabanının-oluşturulması-ve-başlangıç-verilerinin-yüklenmesi)
  - [8.3. Bağlantı Yapılandırması](#83-bağlantı-yapılandırması)
  - [8.4. Derleme ve Çalıştırma](#84-derleme-ve-çalıştırma)
- [9. Sonuç ve Kazanımlar](#9-sonuç-ve-kazanımlar)
- [10. Yararlanılan Kaynaklar](#10-yararlanılan-kaynaklar)

---

## 1. Proje Özeti ve Amacı

Bu proje, klasik **"Kim Milyoner Olmak İster?"** yarışma deneyimini masaüstü ortamına taşıyan, tamamen Türkçe arayüzlü bir bilgi yarışması uygulamasıdır. Kullanıcıların hesap oluşturma veya parola yönetimi gibi karmaşık adımlarla uğraşmadan yalnızca bir takma ad girerek yarışmaya katılabilmesini; **Klasik Mod**, **Zamana Karşı** ve **Kategori Modu** olmak üzere üç farklı modda yarışabilmesini sağlar. Yarışma sonuçları ve her soruda gerçekleşen yanıt süresi, doğruluk ve joker kullanımı gibi ayrıntılı veriler PostgreSQL üzerinde kalıcı olarak saklanır; bu veriler liderlik tablosu, kategori/soru bazlı performans analitiği ve toplu CSV içe/dışa aktarma destekli yönetim paneli ile desteklenir.

Proje konusu olarak kuralları herkesçe bilinen bir bilgi yarışması alanının seçilmesindeki temel amaç, iş alanı belirsizliğiyle zaman kaybetmek yerine mühendislik odağını doğrudan yazılım mimarisine yöneltmektir. Böylece 34 Java sınıfından oluşan projede katmanlı mimari, Nesne Tabanlı Programlama (OOP) ilkeleri, klasik tasarım desenleri (Singleton, Strategy, Template Method, DAO), ACID uyumlu JDBC Transaction yönetimi, harici ses/tema kütüphanesi gerektirmeyen `Graphics2D` arayüz tasarımı ve prosedürel ses sentezi temiz, test edilebilir ve sürdürülebilir bir bütün olarak hayata geçirilmiştir.

---

## 2. Proje Planlama ve Geliştirme Süreci

Uygulama, tek seferde plansız bir kodlama yaklaşımı yerine kök dizindeki `PLAN.md` mimari şartnamesine bağlı kalınarak **5 geliştirme fazı ve görsel modernizasyon (UI Polish)** aşaması hâlinde adım adım geliştirilmiştir. Her faz tamamlanmadan bir sonraki faza geçilmemiş, katman sınırları ve veritabanı tutarlılığı aşamalı olarak doğrulanmıştır.

| Faz | Kapsam ve Gerçekleştirilen Çalışmalar | Temel Çıktılar |
| :--- | :--- | :--- |
| **Faz 1 — Mimari ve Veritabanı Tasarımı** | Proje dizin yapısının kurulması, teknik kuralların belirlenmesi, PostgreSQL şemasının ve başlangıç (seed) verilerinin hazırlanması, JDBC sürücüsünün yapılandırılması. | `PLAN.md`, `sql/init.sql`, `config/db.properties.example`, `lib/postgresql-42.7.15.jar` |
| **Faz 2 — Model ve Veri Erişim Katmanı** | Kapsüllenmiş veri modellerinin ve analiz DTO'larının yazılması; Singleton `DBConnection` ve `PreparedStatement` tabanlı DAO sınıflarının oluşturulup bağlantı testinin yapılması. | `com.milyoner.model` (7 sınıf), `com.milyoner.database` (5 sınıf) |
| **Faz 3 — İş Mantığı ve Yardımcı Servisler** | Soyut `Joker` hiyerarşisi, `OyunModu` strateji sınıfları, 12 basamaklı ödül ağacı ve baraj kurallarını yöneten `OyunMotoru`, RFC 4180 uyumlu `CsvServisi` ve `SesMotoru` geliştirilmesi. | `com.milyoner.joker` (5 sınıf), `com.milyoner.mode` (4 sınıf), `com.milyoner.game` (3 sınıf), `com.milyoner.util` (2 sınıf) |
| **Faz 4 — Java Swing Kullanıcı Arayüzü** | `CardLayout` tabanlı `AnaPencere` çerçevesi ile Ana Menü, Oyun, Liderlik, İstatistik ve Admin Soru Yönetimi ekranlarının iş mantığından bağımsız biçimde geliştirilmesi. | `com.milyoner.ui` (7 sınıf), `Main.java` |
| **Faz 5 & Görsel Modernizasyon** | Çift tıklama kilidi, modal joker diyaloglarında sayaç duraklatma ve boş kategori kontrolü gibi uç durumların (edge-case) giderilmesi; `Graphics2D` stüdyo teması (altıgen soru/şık bileşenleri, dairesel sayaç, spot ışığı arka planı), başlatma betikleri ve dokümantasyon. | `Tema`, `StudyoPanel`, `DaireselSayac`, `SoruAltiGenPaneli`, `MilyonerSikButonu`, `calistir.sh`, `calistir.bat`, `README.md` |

---

## 3. Sistem Mimarisi ve Paket Yapısı

### 3.1. Katmanlı Mimari Diyagramı ve Sorumluluk Ayrımı

Uygulama, sorumlulukların ayrılması (*Separation of Concerns*) ilkesi doğrultusunda katmanlı bir mimariyle tasarlanmıştır. Katmanlar arasındaki bağımlılık yönü tek yönlüdür ve veri aktarımı ortak `com.milyoner.model` sınıfları üzerinden gerçekleştirilir:

```text
+------------------------------------------------------------------------------+
|               Main.java (Başlatıcı: Look&Feel, DB Kontrolü, EDT)             |
+--------------------------------------+---------------------------------------+
                                       |
                                       v
+------------------------------------------------------------------------------+
|                     Sunum Katmanı (com.milyoner.ui)                          |
|  AnaPencere (CardLayout) -> AnaMenuEkrani | OyunEkrani | LiderlikEkrani      |
|                             IstatistikEkrani | AdminSoruEkrani               |
|  Tema (Renk Paleti, Fontlar, Graphics2D Stüdyo Bileşenleri)                  |
+----------------+------------------------------+------------------------------+
                 |                              |
                 v                              v
+-----------------------------------+   +--------------------------------------+
|  İş Mantığı Katmanı               |   | Yardımcı Servisler (com.milyoner.util)|
|  - com.milyoner.game              |   | - CsvServisi (UTF-8 BOM / RFC 4180)  |
|    (OyunMotoru, OyunDurumu,       |   | - SesMotoru  (PCM + Daemon Thread)   |
|     CevapSonucu)                  |   +--------------------------------------+
|  - com.milyoner.joker             |
|    (Joker, 3 Alt Sınıf,           |
|     JokerSonucu)                  |
|  - com.milyoner.mode              |
|    (OyunModu, 3 Strateji)         |
+----------------+------------------+
                 |
                 v
+------------------------------------------------------------------------------+
|                  Veri Erişim Katmanı (com.milyoner.database)                 |
|  DBConnection (Singleton) | KategoriDAO | SoruDAO | SkorDAO | IstatistikDAO  |
+--------------------------------------+---------------------------------------+
                                       | JDBC (PreparedStatement / Transaction)
                                       v
+------------------------------------------------------------------------------+
|            PostgreSQL (milyoner_db)  <--  config/db.properties               |
+------------------------------------------------------------------------------+

         [ Tüm Katmanların Kullandığı Ortak Modeller: com.milyoner.model ]
  Kategori | Soru | Skor | OyunDetayi | GenelIstatistik | KategoriIstatistik |
                              ZorSoruIstatistik
```

Mimari disiplinin en somut göstergesi olarak **`com.milyoner.ui` paketindeki hiçbir sınıfta `java.sql.*` importu bulunmaz.** Arayüz sınıfları veritabanı bağlantısı kurmaz, SQL sorgusu yazmaz ve `ResultSet` işlemez; yalnızca `OyunMotoru`, `CsvServisi` veya ilgili DAO sınıflarının sunduğu yüksek seviyeli metotları çağırır. Benzer biçimde `game`, `joker`, `mode` ve `database` paketlerinde de `javax.swing` veya `java.awt` bağımlılığı yer almaz. Bu kesin ayrım sayesinde veritabanı motoru değiştirildiğinde arayüz sınıfları etkilenmez; iş kuralları ise kullanıcı arayüzünden bağımsız olarak doğrudan test edilebilir.

### 3.2. Paketler ve Sınıf Envanteri

Proje, `src/` dizini altında 8 paket ve toplam **34 `.java` dosyası** içermektedir:

| Paket | Dosya Sayısı | Sınıflar ve Görevleri |
| :--- | :---: | :--- |
| `com.milyoner` | 1 | `Main`: Cross-platform Look & Feel ayarını yapar, açılışta `conn.isValid(5)` ile PostgreSQL bağlantısını doğrular, `ShutdownHook` (`Milyoner-DBKapat`) kaydeder ve Swing EDT üzerinde `AnaPencere` başlatır. |
| `com.milyoner.model` | 7 | `Kategori`, `Soru`, `Skor`, `OyunDetayi`: Veritabanı tablolarına karşılık gelen kapsüllenmiş alan modelleri.<br>`GenelIstatistik`, `KategoriIstatistik`, `ZorSoruIstatistik`: Analitik SQL sorgularının sonuçlarını sunum katmanına taşıyan DTO sınıfları. |
| `com.milyoner.database` | 5 | `DBConnection`: `config/db.properties` dosyasını okuyarak tek merkezden bağlantı sunan Singleton sınıf.<br>`KategoriDAO`, `SoruDAO`, `SkorDAO`, `IstatistikDAO`: `PreparedStatement`, Transaction ve analitik SQL işlemlerini yürüten veri erişim sınıfları. |
| `com.milyoner.joker` | 5 | `Joker`: Ortak joker sözleşmesini ve tek seferlik kullanım kuralını belirleyen soyut sınıf.<br>`YariYariyaJoker`, `SeyirciJoker`, `TelefonJoker`: Polimorfik joker uygulamaları.<br>`JokerSonucu`: Elenen şıkları ve yüzde dağılımını taşıyan değişmez (immutable) sonuç nesnesi. |
| `com.milyoner.mode` | 4 | `OyunModu`: Oyun modu strateji arayüzü ve `seviyeliSorulariGetir(SoruDAO)` yardımcı metodu.<br>`KlasikMod` (30 sn), `ZamanaKarsiMod` (15 sn), `KategoriModu` (25 sn): Somut oyun modu stratejileri. |
| `com.milyoner.game` | 3 | `OyunMotoru`: 12 basamaklı ödül ağacı (`ODUL_AGACI`), 2. ve 7. soru barajları, joker yönetimi, süre/çekilme kuralları ve oyun sonu kayıt akışını yöneten merkez sınıf.<br>`OyunDurumu`: Yarışma yaşam döngüsü durumlarını tutan `enum` (`DEVAM_EDIYOR`, `KAZANDI`, `ELENDI`, `SURE_BITTI`, `CEKILDI`).<br>`CevapSonucu`: Yanıt değerlendirme sonucunu arayüze taşıyan değişmez sonuç nesnesi. |
| `com.milyoner.util` | 2 | `CsvServisi`: UTF-8 BOM destekli liderlik dışa aktarma ve RFC 4180 tırnak uyumlu toplu soru içe aktarma servisi.<br>`SesMotoru`: `javax.sound.sampled` ile harici dosya gerektirmeyen, daemon thread üzerinde çalışan sinüs dalgası ses sentezleyicisi. |
| `com.milyoner.ui` | 7 | `AnaPencere`: 5 ekranı `CardLayout` ile yöneten ana `JFrame`.<br>`Tema`: Koyu lacivert/altın renk paleti ve `StudyoPanel`, `YuvarlakKartPanel`, `ModernMetinAlani`, `YuvarlakButon` bileşenleri.<br>`AnaMenuEkrani`, `OyunEkrani`, `LiderlikEkrani`, `IstatistikEkrani`, `AdminSoruEkrani`: Uygulamanın beş temel ekranı. |

---

## 4. Nesne Tabanlı Programlama (OOP) Prensipleri ve Tasarım Desenleri

Aşağıdaki tablo, projede uygulanan temel OOP ilkelerini, tasarım desenlerini ve sistem programlama yaklaşımlarını gerçek sınıf ve metot karşılıklarıyla özetlemektedir:

| Kavram / Desen | Projede Kullanıldığı Sınıflar | Nasıl ve Neden Uygulandı? |
| :--- | :--- | :--- |
| **Kapsülleme (Encapsulation)** | `Kategori`, `Soru`, `Skor`, `OyunDetayi`, `GenelIstatistik`, `KategoriIstatistik`, `ZorSoruIstatistik`, `CevapSonucu`, `JokerSonucu`, `OyunMotoru` | Tüm alanlar `private` tanımlanmış, dış erişim kontrollü `getter`/`setter` metotlarıyla sınırlandırılmıştır. `Soru.setDogruSik()` şık harfini otomatik büyük harfe çevirir; `OyunMotoru.getOdulAgaci()` dizi kopyası (`clone()`), `getJokerler()` ve `JokerSonucu` ise `Collections.unmodifiable*` koleksiyonları döndürerek iç durumun dışarıdan bozulmasını engeller. |
| **Soyutlama (Abstraction)** | `Joker` (`abstract class`), `OyunModu` (`interface`) | Jokerlerin ve oyun modlarının ne yapması gerektiği ortak sözleşmelerle tanımlanmış, nasıl yapılacağı alt sınıflara bırakılmıştır. `OyunMotoru` yalnızca bu soyut tiplere bağımlıdır. |
| **Kalıtım (Inheritance) ve Çok Biçimlilik (Polymorphism)** | `YariYariyaJoker`, `SeyirciJoker`, `TelefonJoker` (`extends Joker`); `Tema.StudyoPanel` altındaki 5 ekran sınıfı | Üç joker sınıfı `Joker` üst sınıfından türetilerek `kullanildiMi` durumunu ve `aktifSiklariGetir()` yardımcısını devralır. `OyunMotoru.jokerKullan(int)` tek bir `List<Joker>` üzerinden çalışır ve çalışma zamanında ilgili alt sınıfın `uygula()` davranışını polimorfik olarak yürütür. |
| **Template Method Deseni** | `Joker` (`final calistir()` ve `protected abstract uygula()`) | `Joker.calistir()` metodu `final` tanımlanarak tüm jokerlerde ortak olan boş soru denetimi ve tek seferlik kullanım kilidi (`kullanildiMi = true`) garanti altına alınır; ardından alt sınıflara özgü `uygula()` adımı çağrılır. Böylece yeni bir joker eklendiğinde kural tekrar yazılmaz. |
| **Strategy Deseni** | `OyunModu`, `KlasikMod`, `ZamanaKarsiMod`, `KategoriModu` | Yarışmanın soru hazırlama kuralı (`sorulariHazirla(SoruDAO)`) ve soru başı süresi (`getSoruSuresiSn()`) bağımsız strateji sınıflarına ayrılmıştır. `OyunMotoru.baslat()` içine hangi `OyunModu` verilirse oyun motorunda `if-else` bloğu yazılmadan ilgili mod çalışır. |
| **Singleton Deseni** | `DBConnection` | `private` kurucu metot ve `synchronized getInstance()` ile tüm uygulama boyunca tek bir bağlantı yöneticisi örneği oluşturulur. `config/db.properties` dosyası yalnızca bir kez okunur; `getConnection()` kapalı bağlantıları otomatik yeniler. |
| **DAO (Data Access Object) Deseni** | `KategoriDAO`, `SoruDAO`, `SkorDAO`, `IstatistikDAO` | Her veritabanı tablosu veya analitik küme için ayrı DAO sınıfı oluşturulmuştur. Tüm JDBC/`PreparedStatement` ayrıntıları bu katmanda izole edilerek iş mantığı ve arayüz katmanı SQL'den arındırılmıştır. |
| **Dosya İşlemleri (UTF-8 BOM) ve Çoklu İş Parçacığı** | `CsvServisi`, `SesMotoru`, `OyunEkrani` (`javax.swing.Timer`), `Main` (`SwingUtilities.invokeLater`) | `CsvServisi`, Excel'de Türkçe karakterlerin bozulmaması için dışa aktarmada UTF-8 BOM (`\uFEFF`) yazar, içe aktarmada ise RFC 4180 tırnak kaçışlarını ayrıştırır. `SesMotoru`, her ses efektini `SourceDataLine` üzerinde ayrı bir daemon `Thread` (`Milyoner-SesEfekti`) ile çalarak Swing Olay İş Parçacığı'nın (EDT) donmasını önler; geri sayım ve soru geçişleri ise EDT güvenli `javax.swing.Timer` ile yönetilir. |

---

## 5. Veritabanı Tasarımı ve SQL Özellikleri

### 5.1. İlişkisel Tablo Yapıları ve Kısıtlar

Veritabanı şeması `sql/init.sql` dosyasında tanımlı **4 ilişkisel tablodan** oluşmaktadır. Betik tekrar çalıştırılabilir yapıdadır ve başlangıç verisi (seed) olarak **6 kategori**, **24 soru** (8 kolay, 8 orta, 8 zor; kategori başına 4 soru), **3 örnek skor** ve **12 örnek oyun detayı** yükler.

| Tablo Adı | Sütunlar ve Veri Tipleri | Anahtarlar ve Bütünlük Kısıtları (`PK`, `FK`, `CHECK`, `ON DELETE`) |
| :--- | :--- | :--- |
| **`kategoriler`** | `id SERIAL`, `ad VARCHAR(60)` | `id`: `PRIMARY KEY`<br>`ad`: `UNIQUE NOT NULL` (Aynı isimde mükerrer kategori eklenmesini engeller.) |
| **`sorular`** | `id SERIAL`, `kategori_id INT`, `soru_metni TEXT`, `sik_a VARCHAR(200)`, `sik_b VARCHAR(200)`, `sik_c VARCHAR(200)`, `sik_d VARCHAR(200)`, `dogru_sik CHAR(1)`, `seviye INT` | `id`: `PRIMARY KEY`<br>`kategori_id`: `NOT NULL REFERENCES kategoriler(id)` (Varsayılan `NO ACTION` ile içinde soru bulunan kategorinin yanlışlıkla silinmesini önler.)<br>`dogru_sik`: `CHECK (dogru_sik IN ('A', 'B', 'C', 'D'))`<br>`seviye`: `CHECK (seviye IN (1, 2, 3))` *(1: Kolay, 2: Orta, 3: Zor)* |
| **`skorlar`** | `id SERIAL`, `oyuncu_adi VARCHAR(50)`, `oyun_modu VARCHAR(30)`, `kazanilan_odul INT`, `ulasilan_soru INT`, `tarih TIMESTAMP` | `id`: `PRIMARY KEY`<br>`kazanilan_odul`, `ulasilan_soru`: `NOT NULL DEFAULT 0`<br>`tarih`: `NOT NULL DEFAULT CURRENT_TIMESTAMP` |
| **`oyun_detaylari`** | `id SERIAL`, `skor_id INT`, `soru_id INT`, `verilen_cevap CHAR(1)`, `dogru_mu BOOLEAN`, `cevap_suresi_sn INT`, `kullanilan_joker VARCHAR(30)` | `id`: `PRIMARY KEY`<br>`skor_id`: `NOT NULL REFERENCES skorlar(id) ON DELETE CASCADE`<br>`soru_id`: `NOT NULL REFERENCES sorular(id) ON DELETE CASCADE` (Admin panelinden soru silindiğinde ilişkili detayların yetim kalmasını önler.)<br>`verilen_cevap`: `CHECK (verilen_cevap IN ('A', 'B', 'C', 'D', 'T', 'W'))` *(`'T'`: Süre bitti, `'W'`: Çekildi)*<br>`cevap_suresi_sn`: `NOT NULL DEFAULT 0`, `kullanilan_joker`: Boş bırakılabilir (`NULL`) |

### 5.2. Tablolar Arası İlişki Diyagramı

```text
+------------------+       1         N +-------------------------------------+
|   kategoriler    |------------------>|               sorular               |
|------------------|                   |-------------------------------------|
| PK  id           |                   | PK  id                              |
| UQ  ad           |                   | FK  kategori_id -> kategoriler(id)  |
+------------------+                   |     soru_metni, sik_a..sik_d        |
                                       | CHK dogru_sik IN ('A','B','C','D')  |
                                       | CHK seviye    IN (1, 2, 3)          |
                                       +------------------+------------------+
                                                          | 1
                                                          | (ON DELETE CASCADE)
                                                          | N
+------------------+       1         N +------------------v------------------+
|     skorlar      |------------------>|           oyun_detaylari            |
|------------------| (ON DELETE CASCADE)|------------------------------------|
| PK  id           |                   | PK  id                              |
|     oyuncu_adi   |                   | FK  skor_id -> skorlar(id)          |
|     oyun_modu    |                   | FK  soru_id -> sorular(id)          |
|     kazanilan_odul                   | CHK verilen_cevap IN (A,B,C,D,T,W)  |
|     ulasilan_soru|                   |     dogru_mu, cevap_suresi_sn       |
|     tarih        |                   |     kullanilan_joker                |
+------------------+                   +-------------------------------------+
```

### 5.3. İleri SQL ve JDBC Teknikleri

1. **`PreparedStatement` ile SQL Injection Koruması:** Projede hiçbir DAO sınıfında kullanıcı girdisi SQL metnine string birleştirme (`+`) ile eklenmez. Örneğin `KategoriDAO.adIleGetir()` ve `SoruDAO.ekle()` metotlarında tüm parametreler `?` yer tutucularıyla bağlanır (`ps.setString(...)`, `ps.setInt(...)`). Böylece metin kutusundan veya CSV dosyasından gelebilecek zararlı ifadeler SQL komutu olarak değil yalnızca ham veri olarak işlenir.
2. **ACID Transaction ve Toplu İşlem (Batch) Bütünlüğü:** Oyun bitiminde `SkorDAO.skorVeDetaylariKaydet()` metodu `conn.setAutoCommit(false)` ile işlem bloğu başlatır. Önce `skorlar` tablosuna `INSERT ... RETURNING id, tarih` ile ana skor kaydını ekler, ardından aynı oturumdaki tüm soru cevaplarını `addBatch()` ve `executeBatch()` ile `oyun_detaylari` tablosuna yazar. Tüm adımlar hatasız tamamlanırsa `conn.commit()`, herhangi bir `SQLException` durumunda ise `conn.rollback()` çağrılarak yarım kalmış kayıt oluşması engellenir; `finally` bloğunda `conn.setAutoCommit(true)` ile bağlantı normal durumuna döndürülür. Aynı atomik işlem yaklaşımı CSV'den toplu soru aktaran `SoruDAO.topluEkle()` metodunda da uygulanmıştır.
3. **Çok Tablolu Analitik SQL Sorguları:** `IstatistikDAO` sınıfı ham verileri belleğe çekip Java'da hesaplamak yerine doğrudan PostgreSQL üzerinde analitik sorgular çalıştırır:
   - `kategoriBazliIstatistikleriGetir()`: `oyun_detaylari`, `sorular` ve `kategoriler` tablolarını `JOIN` ile birleştirip `GROUP BY k.id, k.ad` üzerinden `COUNT(od.id)`, `SUM(CASE WHEN od.dogru_mu THEN 1 ELSE 0 END)` ve `ROUND(AVG(od.cevap_suresi_sn), 2)` hesaplar.
   - `enCokElenilenSorulariGetir(int limit)`: Aynı üç tabloyu soru bazında gruplayıp `HAVING COUNT(od.id) > 0` koşuluyla hiç sorulmamış soruları eler ve yanlış/elenme oranı en yüksek soruları sıralar.
   - `genelIstatistikGetir()`: `skorlar` ve `oyun_detaylari` üzerinde `COUNT(*)`, `COALESCE(AVG(...), 0)` ve `GROUP BY kullanilan_joker` sorgularıyla genel özet göstergelerini üretir.

---

## 6. Uygulama Ekranları ve Temel Özellikler

Uygulama, `AnaPencere` (`1150x740` varsayılan boyut, `1000x660` minimum boyut) içinde `CardLayout` ile yönetilen 5 ekrandan oluşur. Tüm ekranlar, `Tema.StudyoPanel` sınıfından türeyerek gece mavisi merkezden derin lacivert kenarlara uzanan `RadialGradientPaint` stüdyo spot ışığı zeminini paylaşır.

### 6.1. Ana Menü Ekranı (`AnaMenuEkrani`)

- **Kullanıcı İşlemleri:** Yarışmacı takma adını (`nickAlani`) girer; **Klasik Mod (30 sn)**, **Zamana Karşı (15 sn)** veya **Kategori Modu (25 sn)** kartlarından birini seçer. Kategori Modu seçildiğinde açılan açılır listeden (`JComboBox<Kategori>`) hedef kategoriyi belirleyip **YARIŞMAYA BAŞLA** butonuna basar. Ayrıca Liderlik Tablosu, İstatistikler, Soru Yönetimi (Admin) ekranlarına geçiş yapabilir ve ses efektlerini açıp kapatabilir.
- **Arka Plan Katmanları:** Açılışta ve menüye her dönüşte `KategoriDAO.tumKategorileriGetir()` ile güncel kategorileri yükler; başlatma sırasında seçime uygun `OyunModu` strateji nesnesini üretip `AnaPencere.oyunuBaslat()` üzerinden `OyunEkrani`'na aktarır.
- **Graphics2D Tasarım Detayları:** Özel çizimli dairesel `StudyoAmblem` logosu, altın kenarlıklı `Tema.YuvarlakKartPanel` form kartı, `Tema.ModernMetinAlani` yer tutuculu giriş alanı ve seçili/hover durumlarına göre parlayan `ModSecimKarti` bileşenleri içerir.

> **[Ekran Görüntüsü Eklenecek: Ana Menü Ekranı — `docs/images/ana_menu.png`]**

### 6.2. Oyun Ekranı (`OyunEkrani`)

- **Kullanıcı İşlemleri:** Mevcut soruyu ve kategori/zorluk bilgisini görüntüler, A–D şıklarından birini işaretler, **50:50**, **Seyirci** veya **Telefon** jokerlerini kullanır, dilerse mevcut ödülünü koruyarak **Çekil** seçeneğini kullanır ya da sesi kapatabilir.
- **Arka Plan Katmanları:** Tüm yarışma kuralları `OyunMotoru` sınıfına delege edilir. `OyunMotoru` 12 basamaklı ödül ağacını (`1.000 TL` – `1.000.000 TL`), **2. soru (2.000 TL)** ve **7. soru (50.000 TL)** barajlarını, joker haklarını ve oyun bitiminde `SkorDAO.skorVeDetaylariKaydet()` çağrısını yürütür. `OyunEkrani` ise 1 saniyelik `geriSayimTimer`, 1200 ms'lik `gecisTimer`, çift tıklamayı engelleyen `cevapKilitli` bayrağı ve `SesMotoru` efektlerini koordine eder.
- **Graphics2D Tasarım Detayları:** Kalan süreye göre renk değiştiren (`ALTIN` → `TURUNCU` → `YANLIS_KIRMIZI`) dairesel yaylı `DaireselSayac`, stüdyo tarzı altıgen soru kutusu (`SoruAltiGenPaneli`), altıgen şık butonları (`MilyonerSikButonu` — normal, hover, doğru yeşil, yanlış kırmızı, elenmiş pasif durumları) ve baraj basamaklarını altın/parlak vurgularla gösteren `OdulBasamakSatiri` ödül ağacı yer alır.

> **[Ekran Görüntüsü Eklenecek: Oyun Ekranı — `docs/images/oyun_ekrani.png`]**

### 6.3. Liderlik Tablosu Ekranı (`LiderlikEkrani`)

- **Kullanıcı İşlemleri:** Veritabanında kayıtlı en yüksek ilk 50 skoru (Sıra, Oyuncu, Oyun Modu, Kazanılan Ödül, Ulaşılan Soru, Tarih) görüntüler, tabloyu yenileyebilir veya **CSV Olarak Dışa Aktar** butonuyla `JFileChooser` üzerinden bilgisayarında istediği konuma kaydedebilir.
- **Arka Plan Katmanları:** `SkorDAO.liderlikTablosunuGetir(50)` metoduyla skorları `kazanilan_odul DESC, ulasilan_soru DESC, tarih DESC` sırasıyla çeker; dışa aktarma işlemini `CsvServisi.liderlikTablosunuDisaAktar()` metoduna iletir.
- **Graphics2D Tasarım Detayları:** Özel `DefaultTableCellRenderer` uygulaması ile ilk üç sıradaki oyunculara sırasıyla **Altın**, **Gümüş** ve **Bronz** madalya tonlarında satır renklendirmesi ve sağa hizalı kalın ödül biçimlendirmesi (`Tema.tlFormatla`) uygulanır.

> **[Ekran Görüntüsü Eklenecek: Liderlik Tablosu Ekranı — `docs/images/liderlik_ekrani.png`]**

### 6.4. İstatistik ve Analiz Ekranı (`IstatistikEkrani`)

- **Kullanıcı İşlemleri:** Üst bölümdeki 4 özet KPI kartında Toplam Oyun, Ortalama Ödül, Ortalama Cevap Süresi ve En Çok Kullanılan Joker bilgilerini inceler; alt bölümdeki iki sekme arasında geçiş yaparak **Kategori Bazlı Başarı Oranları** ile **En Çok Elenilen Sorular** tablolarını görüntüler.
- **Arka Plan Katmanları:** `IstatistikDAO` üzerindeki `genelIstatistikGetir()`, `kategoriBazliIstatistikleriGetir()` ve `enCokElenilenSorulariGetir(20)` metotlarını çalıştırarak dönen DTO listelerini tabloya yansıtır.
- **Graphics2D Tasarım Detayları:** Koyu lacivert degrade dolgulu yuvarlatılmış KPI kartları (`Tema.YuvarlakKartPanel`), özelleştirilmiş `BasicTabbedPaneUI` sekme şeridi (`Tema.sekmelerStilUygula`) ve hizalanmış sayısal tablo sütunları içerir.

> **[Ekran Görüntüsü Eklenecek: İstatistik ve Analiz Ekranı — `docs/images/istatistik_ekrani.png`]**

### 6.5. Soru Yönetim Paneli (`AdminSoruEkrani`)

- **Kullanıcı İşlemleri:** Sol paneldeki arama kutusuyla soru metni veya kategoriye göre anlık filtreleme yapar, listeden bir soru seçip sağdaki formda inceleyebilir; yeni soru ekleyebilir, mevcut soruyu güncelleyebilir, onay alarak silebilir veya **CSV'den Toplu İçe Aktar** butonuyla toplu soru yükleyebilir.
- **Arka Plan Katmanları:** `KategoriDAO` ve `SoruDAO` üzerinden tam CRUD (`ekle`, `tumSorulariGetir`, `guncelle`, `sil`) yürütülür. Arama kutusundaki `DocumentListener`, veritabanına tekrar gitmeden bellekteki liste üzerinde anlık süzme yapar. Toplu içe aktarmada `CsvServisi.sorulariIceAktar()` eksik kategorileri otomatik oluşturup `SoruDAO.topluEkle()` ile tek Transaction içinde veritabanına yazar.
- **Graphics2D Tasarım Detayları:** Çift sütunlu kart düzeni (`Tema.kartPaneliOlustur`), yer tutuculu modern giriş alanları (`Tema.ModernMetinAlani`) ve işlem türüne göre renklendirilmiş `Tema.YuvarlakButon` kontrolleri (Altın, Lacivert, Tehlike/Kırmızı) kullanılır.

> **[Ekran Görüntüsü Eklenecek: Admin Soru Yönetimi Ekranı — `docs/images/admin_soru_ekrani.png`]**

---

## 7. Test ve Doğrulama Senaryoları

Uygulamanın iş kuralları, veritabanı bütünlüğü ve kullanıcı arayüzü kararlılığı aşağıdaki 9 temel senaryo üzerinden doğrulanmıştır:

| # | Senaryo | Uygulanan İşlem | Beklenen Sonuç | Durum |
| :-: | :--- | :--- | :--- | :---: |
| 1 | **Doğru Cevap ve Ödül Artışı** | Aktif soruda doğru şık seçilir. | Şık yeşile boyanır, doğru ses efekti çalar, `OyunMotoru` güncel ödülü bir üst basamağa taşır ve 1200 ms sonra sonraki soruya geçilir. | Başarılı |
| 2 | **Yanlış Cevap ve Baraj Ödülü** | 2. soru geçildikten sonra (ör. 4. soruda) veya 7. soru geçildikten sonra yanlış şık seçilir. | Seçilen şık kırmızı, doğru şık yeşil gösterilir; durum `ELENDI` olur, sırasıyla **2.000 TL** veya **50.000 TL** baraj ödülüyle skor ve detaylar DB'ye kaydedilir. | Başarılı |
| 3 | **Süre Bitimi (`Timeout`)** | Soru sayacı 0 saniyeye ulaşana kadar yanıt verilmez. | `OyunEkrani.sureDolduIslemi()` tetiklenir; `verilen_cevap = 'T'` ve `SURE_BITTI` durumuyla baraj ödülü hesaplanıp veritabanına yazılır. | Başarılı |
| 4 | **Yarışmadan Çekilme (`Withdraw`)** | Oyuncu **Çekil** butonuna tıklar ve onay penceresini kabul eder. | Sayaç durdurulur, `verilen_cevap = 'W'` ve `CEKILDI` durumuyla o ana kadar kazanılan tam ödül korunarak kaydedilir. | Başarılı |
| 5 | **50:50 + Seyirci Joker Etkileşimi** | Aynı soruda önce **50:50**, ardından **Seyirci** jokeri kullanılır. | 50:50 iki yanlış şıkkı pasifleştirir; ardından açılan Seyirci diyaloğu sayacı duraklatır, elenen şıklara `%0` verir ve toplamı `%100` olacak şekilde dağılımı yalnızca aktif şıklara dağıtır. | Başarılı |
| 6 | **Çift Tıklama ve Süre Çakışma Kilidi** | Bir şıkka art arda hızlıca tıklanır veya son saniyede tıklama ile sayaç çakıştırılır. | İlk tıklamada `cevapKilitli = true` yapılarak zamanlayıcılar ve tüm butonlar anında kilitlenir; mükerrer cevap veya çift DB kaydı engellenir. | Başarılı |
| 7 | **Admin Soru CRUD İşlemleri** | `AdminSoruEkrani` üzerinden yeni soru eklenir, aranır, güncellenir ve silinir. | `SoruDAO` işlemleri PostgreSQL'e anında yansır; daha önce yarışmada sorulmuş bir soru silindiğinde `ON DELETE CASCADE` sayesinde hata alınmadan temizlenir. | Başarılı |
| 8 | **CSV İçe ve Dışa Aktarma** | `sql/ornek_sorular.csv` (tırnaklı metinler içeren) Admin panelinden içe aktarılır; Liderlik Tablosu CSV olarak dışa aktarılır. | Tırnak içi virgüller ve çift tırnak kaçışları bozulmadan aktarılır; dışa aktarılan dosya UTF-8 BOM sayesinde Excel'de Türkçe karakter sorunu olmadan açılır. | Başarılı |
| 9 | **İstatistiklerin Canlı Güncellenmesi** | Bir yarışma tamamlandıktan hemen sonra `IstatistikEkrani` açılır. | Toplam oyun, ortalama ödül, ortalama cevap süresi, en çok kullanılan joker ve kategori/zor soru tabloları yeni oturumu içerecek biçimde canlı güncellenir. | Başarılı |

---

## 8. Kurulum ve Çalıştırma

### 8.1. Sistem Gereksinimleri

- **Java Development Kit (JDK):** JDK 17 veya üzeri (`javac` ve `java` komutları sistem `PATH` değişkeninde tanımlı olmalıdır).
- **Veritabanı Sunucusu:** PostgreSQL (yerel veya erişilebilir bir sunucu örneği).
- **JDBC Sürücüsü:** `lib/postgresql-42.7.15.jar` (proje deposunda hazırdır; harici derleme aracı olarak Maven veya Gradle gerekmez).

### 8.2. Veritabanının Oluşturulması ve Başlangıç Verilerinin Yüklenmesi

PostgreSQL üzerinde `milyoner_db` veritabanını oluşturup `sql/init.sql` kurulum ve başlangıç veri betiğini çalıştırınız:

```bash
createdb -U postgres milyoner_db
psql -U postgres -d milyoner_db -f sql/init.sql
```

*(Alternatif olarak pgAdmin veya DBeaver üzerinden `milyoner_db` veritabanı oluşturularak `sql/init.sql` dosyası doğrudan çalıştırılabilir.)*

### 8.3. Bağlantı Yapılandırması

`config/db.properties.example` şablon dosyasını `config/db.properties` adıyla kopyalayarak kendi PostgreSQL kullanıcı adı ve parolanıza göre düzenleyiniz:

```properties
db.url=jdbc:postgresql://localhost:5432/milyoner_db
db.user=postgres
db.password=sifreniz
```

### 8.4. Derleme ve Çalıştırma

Proje kök dizininde işletim sisteminize uygun başlatma betiğini çalıştırınız:

- **macOS / Linux:**
  ```bash
  ./calistir.sh
  ```
- **Windows:**
  ```bat
  calistir.bat
  ```

Betikler `out/` dizinini temizleyip tüm `.java` dosyalarını UTF-8 kodlamasıyla derler ve `com.milyoner.Main` sınıfını başlatır. İstenirse manuel olarak da aşağıdaki komutlarla çalıştırılabilir:

```bash
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" com.milyoner.Main
```

---

## 9. Sonuç ve Kazanımlar

Bu proje ile yalnızca kuralları eksiksiz çalışan bir bilgi yarışması uygulaması değil, aynı zamanda sürdürülebilir ve genişletilebilir bir yazılım mimarisi ortaya konulmuştur. Geliştirme sürecinde UI ve veritabanı katmanlarını import düzeyinde birbirinden ayırarak gerçek anlamda katmanlı mimari kurma, `PreparedStatement` ve `commit()`/`rollback()` mekanizmalarıyla güvenli ve atomik JDBC işlemleri yazma, harici tema veya ses kütüphanesi kullanmadan saf Java Swing/`Graphics2D` ve `javax.sound.sampled` API'leriyle stüdyo kalitesinde masaüstü deneyimi oluşturma konularında önemli pratik kazanımlar elde edilmiştir. Beş fazlı planlı geliştirme disiplini sayesinde kod kalitesi, hata yönetimi ve sunum hazırlığı baştan sona tutarlı bir biçimde tamamlanmıştır.

---

## 10. Yararlanılan Kaynaklar

1. Oracle Java SE Documentation — *Creating a GUI With Swing* & *2D Graphics (`Graphics2D`)*: https://docs.oracle.com/javase/tutorial/uiswing/
2. Oracle Java SE Documentation — *Java Sound API (`javax.sound.sampled`)* & *JDBC Database Access*: https://docs.oracle.com/javase/tutorial/jdbc/
3. PostgreSQL Global Development Group — *PostgreSQL Documentation*: https://www.postgresql.org/docs/
4. PostgreSQL JDBC Driver — *pgJDBC Documentation*: https://jdbc.postgresql.org/documentation/
5. Refactoring.Guru — *Design Patterns in Java (Singleton, Strategy, Template Method)*: https://refactoring.guru/design-patterns/java
6. Bolu Abant İzzet Baysal Üniversitesi, Bilgisayar Mühendisliği Bölümü — *Nesne Tabanlı Programlama Ders Notları* (2026).
7. Geliştirme Ortamı ve Yapay Zeka Destekli Kodlama Asistanı — *Google Antigravity* (mimari planlama doğrultusunda kodlama, hata ayıklama ve dokümantasyon desteği).
