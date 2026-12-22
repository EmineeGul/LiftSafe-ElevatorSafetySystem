# PDD-037-F/G/H – Bakım Düzenleme Entegrasyonu ve Modül Kapanışı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037-A/B/C/D/E1/E2 tamamlandı. Mevcut altyapıyı tekrar kullanarak kalan F, G ve H aşamalarını tamamla.

## F – Değişiklik karşılaştırması ve gerekçe

- Sağ panelde kaydedilmiş değerlerle yeni form değerlerini karşılaştır.
- Değişen alanları eski ve yeni değerleriyle göster.
- Gerçek değişiklik sayısını hesapla.
- Değişiklik yoksa kaydetme işlemini pasif tut.
- Tarih, saat, personel ve şablon değişikliklerinde zorunlu gerekçe kontrolünü uygula.
- Gerekçeyi maksimum 500 karakterle sınırla.
- Doğrulama panelini gerçek form ve API sonuçlarına bağla.
- Değişiklikleri geri alma ve formu sıfırlama işlemlerini tamamla.

## G – Onay penceresi ve kayıt entegrasyonu

- Kaydetme işlemini mevcut güncelleme API'sine bağla.
- Onay penceresinde bakım numarası, eski ve yeni değerler, belge değişiklikleri ve gerekçeyi göster.
- Açık kullanıcı onayı olmadan kayıt yapma.
- Form, şablon ve referans belge değişikliklerini atomik olarak kaydet.
- Mevcut 10 MB dosya ve 51 MB multipart istek sınırlarını koru. Toplam istek sınırının aşılmasını yönet.
- Backend tarafındaki yetki, şirket izolasyonu, bakım durumu, sürüm, kilitleme ve çakışma kontrollerini koru.
- Çift kayıt isteğini engelle.
- Başarısız kayıtta form bilgilerini ve bekleyen belgeleri koru.
- Kaydedilmemiş değişikliklerle ekrandan ayrılırken uyarı göster.
- Yalnızca gerçek API başarısından sonra başarı bildirimi göster ve bakım detayına yönlendir.
- Bakım listesi, detay, yönetim paneli ve ilgili asansör ekranlarının güncel plan bilgilerini göstermesini sağla.
- Son gerçekleşen bakım tarihini, teknik değerlendirmeleri, kanıtları ve kullanım uygunluğunu değiştirme.

## H – Nihai doğrulama ve modül kapanışı

İzole PostgreSQL ortamında Flyway V1–V9 migration doğrulaması yap.



Mevcut geliştirmeleri gerçek API ve tarayıcı üzerinden hedefli olarak doğrula:

- Başarılı bakım düzenleme.
- Tarih, saat ve personel değişikliği.
- Asansör ve personel zaman çakışmasının reddedilmesi.
- Düzenlenen kaydın kendi kendisiyle çakışmaması.
- Şablon değişikliği ve teknik kayıtların korunması.
- Referans belge ekleme, indirme ve kaldırma.
- Başarısız belge işleminde atomik geri alma.
- Yetkisiz ve farklı şirketten erişimin reddedilmesi.
- Başlatılmış, tamamlanmış ve iptal edilmiş bakımın korunması.
- Sürüm çakışması ve eşzamanlı başlatma/güncelleme koruması.
- Zorunlu gerekçe ve işlem geçmişi.
- Başarısız kayıt sonrasında form bilgilerinin korunması.
- Değişiklik yokken kayıt yapılmaması.

Mevcut 294 Unit Testi bir kez çalıştır. Surefire sonuçlarından gerçek test sayılarını doğrula.



Backend derleme ve frontend build gerçekleştir.



Başarısız doğrulamaları gizleme. Doğrulanamayan işlemleri açıkça belirt. Zorunlu kabul kriterleri karşılanmadıysa PDD-037'yi kapatma.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Gereksiz repo taraması ve refactoring yapma.
- Yeni Unit Test yazma.
- Mevcut testleri silme veya zayıflatma.
- Mevcut migration dosyalarını değiştirme.
- Yeni migration gerekirse dur ve gerekçesini bildir.
- Gerçek veritabanına dokunma.
- Doğrulama için yalnızca izole ortam kullan.
- 8085 ve 5175 portlarını değiştirme.
- İş sonunda yalnızca kendi başlattığın süreçleri kapat.
- Git, GitHub ve Jenkins işlemleri yapma.
- Yeni modül geliştirme.

## PDD dokümantasyonu

Prompt:



docs/prompts/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis.md



Aşama raporu:



docs/reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md



Genel modül raporu:



docs/reports/037-bakim-duzenleme-modulu-raporu.md



İlgili indeksleri, gereksinimleri, izlenebilirlik matrisini, modül ve test dokümantasyonunu güncelle.



F, G ve H sonuçlarını ayrı ayrı raporla.



Tüm zorunlu doğrulamalar başarılıysa PDD-037'yi tamamlandı olarak işaretle.



Kısa sonuç raporu ver ve dur. PDD-038'e geçme.
