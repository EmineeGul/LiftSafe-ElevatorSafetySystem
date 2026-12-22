# PDD-038 – Bakım Bilgilerini Düzenleme Unit Testleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037 tamamlandı. Son doğrulanmış Unit Test sayısı 294/294.

## Görev

Yalnızca PDD-037 kapsamında geliştirilen bakım güncelleme iş kuralları için JUnit 5 ve Mockito kullanarak Unit Test yaz.



Mevcut test altyapısını ve yardımcı sınıfları tekrar kullan.

## Test kapsamı

- Başarılı bakım güncelleme.
- Yetkisiz kullanıcı ve farklı şirket erişimi.
- Düzenlenebilir ve düzenlenemez bakım durumları.
- Değiştirilemez alanların korunması.
- Tarih, saat ve süre doğrulaması.
- Teknisyen uygunluğu ve zaman çakışması.
- Düzenlenen kaydın çakışma kontrolünden hariç tutulması.
- Bakım türü ve şablon uyumluluğu.
- Teknik işlem bulunan bakımda şablon değişikliğinin reddedilmesi.
- Zorunlu gerekçe ve 500 karakter sınırı.
- Referans belge doğrulama ve yetki kontrolleri.
- Sürüm çakışması.
- Gerçek değişikliklerin işlem geçmişine kaydedilmesi.
- Değişiklik yokken gereksiz kayıt oluşturulmaması.
- Teknik sonuçların ve asansör uygunluğunun korunması.

Uygun senaryolarda parametrik test kullan. Mevcut testlerde karşılanan senaryoları tekrar yazma. Yapay test sayısı hedefleme.



Gerçek SQL, transaction rollback, eşzamanlılık ve tetikleyici davranışlarını Mockito ile doğrulanmış gibi gösterme. Bunları entegrasyon testi kapsamında değerlendir.

## Doğrulama

Tüm yeni testleri hazırladıktan sonra Maven test komutunu bir kez çalıştır.



Surefire sonuçlarından şunları doğrula:

- Önceki 294 testin korunması.
- Yeni test metodu ve yürütme sayısı.
- Toplam başarılı, başarısız, hatalı ve atlanan test sayıları.

Başarısızlık olursa nedenini incele. Gerekli düzeltmeden sonra yalnızca ilgili testleri yeniden çalıştır. Nihai sonuçları doğru raporla.

## Sınırlar

- Yalnızca ilgili servis, DTO ve test dosyalarını incele.
- Tüm projeyi tarama.
- Üretim kodunu değiştirme. Gerçek hata bulunursa bildir.
- Mevcut testleri silme veya zayıflatma.
- Frontend kodunu değiştirme.
- Migration oluşturma.
- Gereksiz build ve log üretme.
- Sunucu başlatma.
- Gerçek veritabanına dokunma.
- Git, GitHub ve Jenkins işlemleri yapma.

## PDD dokümantasyonu

Prompt:



docs/prompts/038-bakim-duzenleme-unit-testleri.md



Rapor:



docs/reports/038-bakim-duzenleme-unit-testleri-raporu.md



İlgili indeksleri, Unit Test envanterini, test sonuçlarını ve gereksinim-test izlenebilirlik matrisini güncelle.



Tüm kabul kriterleri karşılanırsa PDD-038'i kapat.



Kısa sonuç raporu ver ve dur. PDD-039'a geçme.
