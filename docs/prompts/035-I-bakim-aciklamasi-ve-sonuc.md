# PDD-035-I – Genel Bakım Açıklaması ve Sonuç Hesaplama

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-035-A–H tamamlandı. Mevcut V8 ve taslak kaydetme altyapısını kullan.

## Görev

Genel Bakım Açıklaması bölümünü backend ve frontend tarafında tamamla.



Form alanları:

- Gerçekleştirilen bakım işlemleri.
- Genel teknik gözlemler ve bakım açıklaması.
- Tespit edilen sorunların özeti.
- Yapılan düzeltici işlemler.
- Sonraki bakım için öneriler.
- Ek teknik notlar.

Karakter sayaçlarını ekle. Gerçekleştirilen işlemler ve genel bakım açıklaması nihai tamamlamada zorunlu olsun. Eksik taslakların kaydedilmesine izin ver.



Mevcut taslak kaydetme altyapısına bağla. Sayfa yeniden açıldığında kayıtlı bilgileri getir.

## Bakım sonucu

Önerilen bakım sonucunu backend tarafında gerçek kontrol sonuçları ve teknik bulgulardan hesapla:

- Kritik bulgu varsa: KRITIK_BULGU_TESPIT_EDILDI.
- Kritik bulgu yok ancak sorun veya açık teknik bulgu varsa: DUZELTICI_ISLEM_GEREKLI.
- Zorunlu kontroller tamamlanmış, geçerli değerlendirmeler mevcut ve sorun bulunmuyorsa: SORUN_TESPIT_EDILMEDI.

Eksik değerlendirmeleri başarılı kabul etme. Zorunlu kontroller eksikse sonucu kesinleşmiş gösterme.



Önerilen sonucu ve gerekçesini frontend üzerinde göster.



Şirket, teknisyen, atama, bakım durumu ve sürüm kontrollerini koru.



Bakım durumunu, asansör kullanım uygunluğunu ve açık bulguların durumunu değiştirme.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Yeni migration oluşturma. Gerekirse gerekçesini bildir ve dur.
- Bakım tamamlama işlemini geliştirme.
- Yeni Unit Test yazma, 256 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt ve kısa raporu kaydet:



docs/prompts/035-I-bakim-aciklamasi-ve-sonuc.md



docs/reports/035-I-bakim-aciklamasi-ve-sonuc-raporu.md



İlgili indeksleri güncelle. PDD-035 açık kalsın.



Görev tamamlandığında dur. J aşamasına geçme.
