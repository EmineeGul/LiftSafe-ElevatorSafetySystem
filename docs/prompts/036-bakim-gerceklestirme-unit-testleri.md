# PDD-036 – Bakım Gerçekleştirme Unit Testleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-035 geliştirme kapsamında tamamlandı. Mevcut 256 Unit Test başarılı.



Yalnızca bakım gerçekleştirme modülünün ilgili servislerini, doğrulama sınıflarını ve doğrudan bağımlılıklarını incele.



JUnit 5 ve Mockito kullan. Tekrarlanan senaryolarda parametrik testleri tercih et.

## 1. Bakım başlatma ve yetkilendirme

- Yetkili ve atanmış teknisyenin bakım başlatabilmesi.
- Yetkisiz kullanıcı ve farklı şirket erişiminin reddedilmesi.
- Geçersiz bakım durumunda işlemin reddedilmesi.
- Tekrar başlatmada başlangıç zamanının korunması.

## 2. Kontrol listesi değerlendirmesi

- Geçerli kontrol sonucunun kaydedilmesi.
- Sorun tespit edildiğinde açıklama zorunluluğu.
- Uygulanamaz sonucunun teknik kurallara uygunluğu.
- Açıklama uzunluğu doğrulaması.
- Sürüm çakışmasının reddedilmesi.
- Tamamlanmış bakımın değiştirilememesi.

## 3. Teknik bulgu yönetimi

- Geçerli teknik bulgu oluşturulması.
- Sorun bulunmayan kontrol maddesine bulgu eklenememesi.
- Zorunlu alanların doğrulanması.
- Mükerrer kayıtların servis seviyesinde engellenmesi.
- Başlangıç durumunun ACIK olması.
- Asansör kullanım uygunluğunun değiştirilmemesi.

## 4. Fotoğraf ve belge kanıtları

- Geçerli dosya biçimlerinin kabul edilmesi.
- Geçersiz içerik ve dosya boyutunun reddedilmesi.
- Farklı şirkete ait kanıtlara erişimin engellenmesi.
- Tamamlanmış bakımda kanıt değişikliğinin reddedilmesi.

Mevcut dosya doğrulama testlerini gereksiz yere tekrarlama.

## 5. Taslak ve bakım sonucu

- Eksik taslağın kaydedilebilmesi.
- Taslak kaydetmenin bakım durumunu değiştirmemesi.
- Sürüm çakışmasının yönetilmesi.
- Kritik bulguda kritik sonuç önerilmesi.
- Sorun veya açık bulguda düzeltici işlem önerilmesi.
- Sorunsuz ve eksiksiz bakımda doğru sonuç önerilmesi.
- Eksik kontrollerin başarılı kabul edilmemesi.

## 6. Bakım tamamlama

- Tüm koşullar sağlandığında bakımın tamamlanması.
- Eksik zorunlu kontrol nedeniyle tamamlamanın reddedilmesi.
- Eksik açıklama, bulgu veya zorunlu kanıt nedeniyle reddedilmesi.
- Kullanıcı onayı ve sürüm doğrulaması.
- Gerçek bitiş zamanı ve bakım süresinin hesaplanması.
- İlgili bakım tarihi bilgilerinin güncellenmesi.
- Açık bulguların ve arızaların otomatik kapatılmaması.
- Asansör kullanım uygunluğunun otomatik değiştirilmemesi.
- Tekrarlanan tamamlama isteğinde mükerrer işlem oluşmaması.

## Test kuralları

- Gerçek iş kurallarını test et.
- Anlamsız getter/setter ve mock doğrulama testleri yazma.
- Mevcut testleri silme veya zayıflatma.
- Üretim kodunu değiştirme. Gerçek hata bulunursa raporla.
- Test sayısını yapay olarak artırma.
- Gerçek SQL, transaction rollback, eşzamanlılık ve HTTP güvenliği doğrulamalarını entegrasyon testlerine bırak.
- Testler tamamlandığında mvn.cmd test komutunu bir kez çalıştır.
- Surefire sonuçlarından gerçek test sayılarını doğrula.

## Dokümantasyon

Prompt:



docs/prompts/036-bakim-gerceklestirme-unit-testleri.md



Rapor:



docs/reports/036-bakim-gerceklestirme-unit-testleri-raporu.md



İlgili indeksleri, Unit Test envanterini, test sonuçlarını ve gereksinim-test izlenebilirliğini güncelle.



Önceki test sayısını, yeni test metodu sayısını, yeni test yürütme sayısını ve toplam sonucu ayrı belirt.

## Sınırlar

- Tüm projeyi tarama.
- Yalnızca ilgili dosyaları incele.
- Frontend kodunu değiştirme.
- Migration oluşturma veya değiştirme.
- Gerçek PostgreSQL veritabanına bağlanma.
- Windows Smart App Control sorununa müdahale etme.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.
- Gereksiz log üretme.

Tüm testler başarılıysa PDD-036'yı kapat. Kısa sonuç raporu ver ve dur. PDD-037'ye geçme.
