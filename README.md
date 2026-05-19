# Kişisel Gider Takip Uygulaması

Java ile geliştirilmiş, komut satırında çalışan basit bir kişisel gider takip uygulaması. CSV dosyasında otomatik kaydetme/yükleme desteği vardır.

## Özellikler

- Gider ekleme (tutar, kategori, açıklama, tarih)
- Tüm giderleri listeleme
- Kategoriye göre filtreleme
- Genel ve kategori bazlı toplam hesaplama
- ID ile gider silme
- CSV dosyasında otomatik kalıcılık

## Kullanılan Java Konuları

- **OOP**: Sınıflar, encapsulation, immutability (`final` alanlar)
- **Enum**: Kategoriler için type-safe sabitler
- **Collections Framework**: `List`, `ArrayList`
- **Stream API & Lambda**: Filtreleme, toplama, method reference
- **File I/O**: `BufferedReader`, `PrintWriter`, try-with-resources
- **Exception Handling**: `NumberFormatException`, `DateTimeParseException`, `IOException`
- **Modern tarih API'si**: `LocalDate`, `DateTimeFormatter`
- **Switch expressions** (Java 14+)
- **Scanner** ile kullanıcı girdisi alma

## Proje Yapısı

```
kisisel-gider-takip/
├── README.md
├── .gitignore
└── src/
    ├── Main.java            # Giriş noktası ve menü
    ├── Category.java        # Kategori enum'u
    ├── Expense.java         # Gider modeli
    ├── ExpenseManager.java  # İş mantığı
    └── FileHandler.java     # Dosya I/O
```

## Çalıştırma

### Gereksinimler
- Java 14 veya üzeri (switch expressions için)

### Derleme ve Çalıştırma

```bash
cd src
javac *.java
java Main
```

## Örnek Kullanım

```
========================================
   Kişisel Gider Takip Uygulaması
========================================

--- ANA MENÜ ---
1. Gider Ekle
2. Tüm Giderleri Listele
3. Kategoriye Göre Filtrele
4. Özet Göster
5. Gider Sil
0. Çıkış
Seçiminiz: 1

Tutar (TL): 250
Kategori seçin:
  1. Yiyecek
  2. Ulaşım
  3. Kira
  4. Eğlence
  5. Fatura
  6. Sağlık
  7. Diğer
Seçim: 1
Açıklama: Haftalık market
Tarih (gg.aa.yyyy, boş = bugün): 
Gider eklendi: #1   | 19.05.2026 |    250.00 TL | Yiyecek  | Haftalık market
```

## Geliştirme Fikirleri

Projeyi daha da geliştirmek isteyenler için:
- Aylık/yıllık raporlama
- Bütçe limiti uyarısı
- JSON formatına geçiş
- GUI (JavaFX veya Swing)
- Birim testler (JUnit)
