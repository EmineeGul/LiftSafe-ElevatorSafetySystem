# PDD-037-B/C – Bakım Bilgileri ve Güncelleme API'si

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-037-A tamamlandı. Mevcut bakım planlama ve bakım detay altyapısını tekrar kullan.

## B – Mevcut bakım bilgilerinin getirilmesi

- Düzenleme ekranını gerçek bakım detay API'sine bağla.
- Mevcut bakım bilgilerini form alanlarına doldur.
- Bakım kimlik kartını, asansör bilgilerini, mevcut plan özetini ve kayıt bilgilerini gerçek verilerle göster.
- Kaydedilmiş değerleri form değişikliklerinden ayrı tut.
- Yükleniyor, kayıt bulunamadı ve yetkisiz erişim durumlarını yönet.
- Sahte veri kullanma.

## C – Bakım güncelleme API'si

Mevcut servis, repository ve DTO yapısını kullanarak temel bakım güncelleme API'sini geliştir.



Bu aşamada yalnızca bakım başlığı, öncelik ve özel bakım talimatlarının güncellenmesini destekle.

- Yalnızca yetkili şirket yöneticisi güncelleme yapabilsin.
- Şirket izolasyonunu backend tarafında doğrula.
- Yalnızca başlatılmamış PLANLANDI ve türetilmiş GECIKTI durumundaki kayıtlar düzenlenebilsin.
- Başlatılmış, tamamlanmış ve iptal edilmiş bakım kayıtlarını koru.
- Bakım numarası, şirket, asansör ve bakım durumu değiştirilemesin.
- Zorunlu alanları ve talimatların 1000 karakter sınırını doğrula.
- Optimistic locking ile sürüm çakışmasını engelle.
- Gerçek değişiklikleri eski ve yeni değerleriyle işlem geçmişine kaydet.
- Güncelleyen kullanıcı ve sunucu zamanını kaydet.
- Değişiklik yoksa gereksiz güncelleme ve işlem geçmişi oluşturma.
- İşlemleri transaction içerisinde gerçekleştir.

Henüz desteklenmeyen alanların API üzerinden değiştirilmesini engelle.



Asansörün son bakım tarihini, kullanım uygunluğunu, teknik sonuçlarını ve kanıtlarını değiştirme.



Frontend kaydetme entegrasyonunu G aşamasına bırak.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Tarih, personel, bakım türü, kontrol listesi ve belge güncellemesini geliştirme.
- Yeni migration oluşturma. Gerekirse gerekçesini bildir ve dur.
- Yeni Unit Test yazma, mevcut 294 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.
- Gereksiz refactoring ve log üretme.

Prompt:



docs/prompts/037-BC-bakim-bilgileri-ve-guncelleme-api.md



Rapor:



docs/reports/037-BC-bakim-bilgileri-ve-guncelleme-api-raporu.md



İlgili indeksleri güncelle. B ve C sonuçlarını ayrı belirt.



PDD-037 açık kalsın. Kısa sonuç raporu ver ve dur. D aşamasına geçme.
