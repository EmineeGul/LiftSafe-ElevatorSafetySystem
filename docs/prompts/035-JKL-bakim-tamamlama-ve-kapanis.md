# PDD-035-J/K/L – Bakım Tamamlama ve Modül Kapanışı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-035-A–I tamamlandı. Mevcut V8 altyapısını ve çalışan bileşenleri koru.

## J – Tamamlama koşulları

Backend tarafında gerçek kayıtlar üzerinden bakım tamamlama koşullarını doğrula:

- Bakım başlatılmış ve DEVAM_EDIYOR durumunda olmalı.
- Kullanıcı yetkili ve atanmış teknisyen olmalı.
- Tüm zorunlu kontrol maddeleri değerlendirilmiş olmalı.
- Sorun bulunan maddelerde açıklama ve gerekli teknik bulgu bulunmalı.
- Zorunlu kanıtlar yüklenmiş olmalı.
- Uygulanamaz sonuçları geçerli kurallara ve gerekçelere uygun olmalı.
- Gerçekleştirilen bakım işlemleri ve genel bakım açıklaması girilmiş olmalı.
- Bakım sonucu gerçek kayıtlarla tutarlı olmalı.

Eksik koşulları sağ panelde göster. İlgili kontrol veya form alanına yönlendirme sağla.



Eksikler veya kaydedilmemiş değişiklikler varsa Bakımı Tamamla butonu pasif olsun.



Stitch tasarımına uygun tamamlama onay penceresini oluştur. Gerçek bakım özetini, sonucu, süreyi, açık ve kritik bulguları göster. Kullanıcı onayını zorunlu tut.

## K – Bakımı tamamlama

Bakım tamamlama API'sini geliştir ve frontend ile bağla.

- Şirket, atama, yetki, durum ve sürüm kontrollerini uygula.
- Tamamlama koşullarını transaction içinde yeniden doğrula.
- Eşzamanlı güncellemelere ve tekrarlanan isteklere karşı koruma sağla.
- Nihai bakım sonucunu backend hesaplasın.
- Gerçek bitiş zamanını ve bakım süresini sunucu belirlesin.
- Bakım durumunu TAMAMLANDI olarak güncelle.
- İlgili asansörün son bakım tarihini ve mevcut kurallara göre sonraki bakım bilgisini güncelle. Diğer planlanmış bakım kayıtlarını koru.
- İşlem geçmişini kaydet.
- Tamamlanan bakımın teknik kayıtlarını ve kanıtlarını değişikliklere karşı koru.

Tüm işlemler atomik gerçekleşsin. Hata durumunda kısmi tamamlama oluşmasın.



Açık teknik bulguları ve arızaları otomatik kapatma. Asansör kullanım uygunluğunu otomatik değiştirme.



Başarılı API yanıtından sonra bakım tamamlama başarı ekranını göster.



Bakım Detay ekranındaki kontrol listesi, süreç göstergesi, teknik bulgular, kanıtlar ve işlem geçmişini gerçek kayıtlarla güncel tut.



Bakım listesi, dashboard ve asansör detayındaki ilgili bakım bilgilerinin güncellenmesini sağla.



Rapor üretme ve PDF altyapısını bu aşamada geliştirme. Rapor mevcut değilse ilgili buton pasif kalsın.

## L – Nihai doğrulama

Yalnızca PDD-035 kapsamında değiştirilen dosyaları kontrol et.

- A–K arasındaki bağlantıları ve iş kurallarını doğrula.
- Mevcut 256 Unit Testi mvn.cmd test ile bir kez çalıştır.
- Backend derleme ve frontend build gerçekleştir.
- Kritik hata bulunursa minimum değişiklikle düzelt.
- Yeni Unit Test yazma. PDD-036 aşamasına bırak.
- Tarayıcı ve kapsamlı canlı API testleri yapma. Kullanıcı manuel kontrol gerçekleştirecek.
- Doğrulanmamış davranışları başarılı olarak raporlama.

## PDD arşivleme

Prompt:



docs/prompts/035-JKL-bakim-tamamlama-ve-kapanis.md



Alt adım raporu:



docs/reports/035-JKL-bakim-tamamlama-ve-kapanis-raporu.md



Genel modül raporu:



docs/reports/035-bakim-gerceklestirme-modulu-raporu.md



Önceki raporları yeniden üretme, bağlantılarını kullan.



İlgili indeksleri, modül dokümantasyonunu ve gereksinim izlenebilirliğini güncelle.



Geliştirme tamamlanmışsa PDD-035'i kapat. Manuel ve canlı entegrasyon doğrulamalarının beklediğini açıkça belirt. Kritik eksiklik varsa modülü açık bırak.

## Token tasarrufu

- Tüm projeyi tarama.
- Yalnızca ilgili dosyaları incele.
- Önceki geliştirmeleri tekrar yapma.
- Gereksiz refactoring yapma.
- Yeni migration gerekirse gerekçesini bildir ve dur.
- Gerçek veritabanına müdahale etme.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.
- Stitch belgelerini değiştirme.
- Gereksiz log üretme.
- Kısa sonuç raporu ver.

Görev tamamlandığında dur. PDD-036 aşamasına geçme.
