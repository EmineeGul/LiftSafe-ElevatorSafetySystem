# LiftSafe

## Vizyon ve Kapsam Belgesi

*Yazılım Doğrulama ve Güvenilirliği  |  Sürüm 1.0  |  28 Aralık 2026*

Belgenin amacı: Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi’nin iş hedeflerini, ürün sınırlarını ve yazılım doğrulama yaklaşımını tanımlamak.

## 1. Vizyon ve iş ihtiyacı

LiftSafe, asansörlerin bakım geçmişi, arıza kayıtları ve güvenlik denetimlerinin ortak bir ortamda izlenmesini sağlayan web tabanlı bir sistemdir. Vizyonu, kayıtların bütünlüğünü ve operasyonel kararların izlenebilirliğini artırırken yazılım güvenilirliğini sistematik testler ve sürekli entegrasyon ile desteklemektir.

## 2. Paydaşlar ve hedef kullanıcılar

Platform yöneticileri: şirket, abonelik ve sistem yönetimi. Şirket yöneticileri: asansör, bakım, arıza, denetim ve kullanıcı yönetimi. Teknik personel: yetkileri dahilinde operasyon kayıtları. Geliştiriciler ve ders değerlendiricileri: test sonuçları, kapsam ve CI/CD kanıtlarının incelenmesi.

## 3. Kapsam dahilindeki işlevler

- **Kimlik ve erişim:** Güvenli giriş, şirket bazlı erişim, kullanıcı oluşturma ve hesap yönetimi.
- **Asansör yönetimi:** Cihaz kayıtları, detay bilgileri ve kayıt temelli uygunluk değerlendirmesi.
- **Bakım yönetimi:** Bakım planlama, takvim, geçmiş ve işlem durumlarının izlenmesi.
- **Arıza yönetimi:** Arıza kayıtları, müdahale ve çözüm durumlarının takibi.
- **Güvenlik denetimleri:** Kontrol listeleri, denetim bulguları ve uygunluk değerlendirmeleri.
- **Platform yönetimi:** Şirketler, abonelik ve paketler, ödeme ve finans kayıtları, sistem izleme ve ayarlar.
- **Belge ve çıktı yönetimi:** İlgili ekranlarda rapor, PDF, Excel ve belge işlemleri; bağımsız raporlar menüsü kapsamda değildir.
- **Yazılım doğrulama:** Birim, entegrasyon ve Selenium uçtan uca testleri; JaCoCo kapsam ölçümü, kalite raporu ve Jenkins otomasyonu.

## 4. Kapsam dışı işlevler

Fiziksel asansör kontrolü, donanım ve IoT sensör tasarımı, uzaktan hareket komutları, resmi muayene veya sertifikasyon, kapsamlı muhasebe ve banka işlemleri. Bağımsız mobil uygulama ve yapay zekânın insan onayı olmadan güvenlik kararı vermesi kapsam dışındadır.

## 5. Ürün sınırı ve entegrasyon

React arayüzü, Spring Boot API ve PostgreSQL veri katmanı ürünün temel sınırını oluşturur. GitHub değişiklikleri Jenkins üzerinden doğrulama hattını tetikler. Yapay zekâ destekli test ajanı, test önerisi ve sonuç analizi için planlanan tamamlayıcı bileşendir; mevcut tamamlanmış işlev olarak değerlendirilmez.

## 6. Teknik yaklaşım ve kalite hedefleri

Java 17, Spring Boot, React, PostgreSQL 17 ve Flyway; katmanlı mimari, yetkilendirme ve şirket bazlı veri izolasyonu. JUnit, MockMvc, Selenium ve JaCoCo ile doğrulama; Jenkins ile otomatik test ve derleme. Satır ve dal kapsamı ayrı izlenir; yüksek kapsam tek başına hatasızlık kanıtı değildir.

## 7. Başarı ve kabul ölçütleri

Yetkili kullanıcılar temel operasyonları tamamlayabilmeli; şirketler arası yetkisiz erişim engellenmeli; uygunluk sonuçları kayıtlarla ilişkilendirilebilmelidir. GitHub değişikliği doğrulama hattını tetiklemeli, başarısız zorunlu testler sonraki aşamaları engellemeli ve kapsam raporu üretilebilmelidir. Satır kapsamı için %80 hedefi izlenir.

## 8. Varsayımlar, bağımlılıklar ve riskler

Doğru bakım ve denetim kayıtları, erişilebilir veri tabanı ve CI altyapısı gereklidir. Eksik saha verileri uygunluk değerlendirmesini etkileyebilir. Yapay zekâ hizmetinin kota, maliyet ve çıktı doğruluğu riskleri insan incelemesiyle yönetilmelidir.

## 9. Kaynak ve doğrulama durumu

PDD-065 kaydında 483 birim ve 107 entegrasyon testi başarılı; satır kapsamı %81,82, dal kapsamı %63,04 olarak raporlanmıştır. Durum PARTIAL olup manuel tarayıcı ve canlı Jenkins doğrulamaları açıktır. Bu belge bağımsız test yürütümü değildir.
