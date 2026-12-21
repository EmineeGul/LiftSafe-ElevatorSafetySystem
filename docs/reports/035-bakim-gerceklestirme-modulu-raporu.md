# PDD-035 – Bakım Gerçekleştirme

21 Aralık 2026 · Geliştirme kapalı. Manuel ve canlı entegrasyon doğrulamaları bekliyor.

## Alt adım raporları

- [Bakım Gerçekleştirme Ekranı İskeleti](035-A-bakim-gerceklestirme-ekran-iskeleti-raporu.md)
- [Veritabanı Altyapısı ve Bakım Başlatma](035-BC-veritabani-ve-bakim-baslatma-raporu.md)
- [Kontrol Maddesi Değerlendirme API](035-D-kontrol-degerlendirme-api-raporu.md)
- [Hata Kontrolü ve Kontrol Listesi Entegrasyonu](035-E-kontrol-listesi-entegrasyonu-raporu.md)
- [Teknik Bulgu Oluşturma](035-F-teknik-bulgu-olusturma-raporu.md)
- [Teknik Kanıtlar ve Taslak Kaydetme](035-GH-teknik-kanitlar-ve-taslak-kaydetme-raporu.md)
- [Genel Bakım Açıklaması ve Sonuç Hesaplama](035-I-bakim-aciklamasi-ve-sonuc-raporu.md)
- [Bakım Tamamlama ve Modül Kapanışı](035-JKL-bakim-tamamlama-ve-kapanis-raporu.md)

## Kapsam ve kararlar

Atanmış teknisyen işlemi başlatır, kontrolleri, bulguları, kanıtları ve açıklamaları kaydeder. Tamamlama güncel sunucu verileri ve açık onay gerektirir. Tamamlanan görev atanmış teknisyene ve şirket yöneticisine salt okunur sunulur. Bulgular, arızalar, uygunluk ve diğer planlar değiştirilmez.

V8 kullanıldı. Metin maddeleri zorunludur ve özel kanıt koşulu içermez. Nesne maddelerinde `zorunlu: false` isteğe bağlı kontrolü, `kanitZorunlu`, `fotografZorunlu` ve `belgeZorunlu` doğru değerleri ilgili kanıt gereksinimini belirtir. Sorunlu her maddeye teknik bulgu gerekir. V8 bulguları mevcut servisle uyumlu olarak açık sayılır. Periyot varsa bitiş gününe 1, 2, 3, 6 veya 12 ay eklenir. Yoksa mevcut ileri tarih korunur, geçmiş veya tüketilmiş tarih temizlenir.

## Doğrulama sınırı

Derleme ve build başarılı. Mevcut 256 test geçti. Yeni akışın uçtan uca doğrulaması bekliyor. Manuel kontrolde eksik koşul yönlendirmeleri, taslak geri yükleme, eşzamanlı kayıt ve tekrar onayı, hata halinde geri alma, tamamlanan kaydın korunması ve tüm ekranlardaki tarih ve sayaçlar kontrol edilmeli. PDF ve rapor üretimi kapsam dışında.
