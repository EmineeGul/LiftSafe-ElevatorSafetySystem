# PDD-033-F/G/H – Teknik Bulgular, Belgeler ve Bakım Raporu

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token tüketimiyle çalış.



PDD-033-A/B/C/D/E tamamlandı. Mevcut çalışan bileşenleri koru. Kullanıcının verdiği Stitch görsellerini referans al.

## Adım F – Teknik Bulgular sekmesi

Dört özet kartı oluştur:

- Toplam Bulgu.
- Açık Bulgu.
- Kritik Bulgu.
- Çözümlenen Bulgu.

Teknik bulgular tablosunun tasarımını hazırla:

- Bulgu numarası ve başlığı.
- İlişkili kontrol maddesi.
- Teknik kategori.
- Önem seviyesi.
- Tespit tarihi.
- Sorumlu personel.
- Düzeltici işlem durumu.
- İşlemler.

Teknik bulgu altyapısı henüz geliştirilmediğinden açıklayıcı boş durum göster.



"Bu bakım kapsamında henüz teknik bulgu kaydedilmemiştir."



Henüz değerlendirme yapılmamış olmasını sorun bulunmadığı şeklinde gösterme.



Yeni teknik bulgu tablosu, oluşturma API'si veya bulgu yönetimi ekranı geliştirme.

## Adım G – Fotoğraflar ve Belgeler sekmesi

Üç ayrı bölüm oluştur:

1. Bakım Öncesi Referans Belgeleri.
2. Bakım Sırasında Eklenen Fotoğraflar.
3. Bakım Belgeleri.

PDD-031 kapsamında kaydedilen gerçek referans belgelerini listele.



Belge adı, kategori, format, boyut, yükleyen kullanıcı ve yüklenme tarihini mevcut verilerden göster.



Ön izleme ve indirme işlemlerini çalışır hale getir.



Mevcut dosya erişim altyapısını tekrar kullan. Gerekirse yalnızca gerekli salt okunur API endpointlerini ekle.



Backend tarafında bakım, belge ve şirket ilişkisini doğrula. Başka şirkete veya başka bakım kaydına ait belgelerin erişimini engelle.



Dosya içeriklerini detay JSON yanıtına gömme. Yetkilendirilmiş dosya erişimi kullan. Geçici Object URL kaynaklarını temizle.



Bakım sırasında eklenen fotoğraf ve belge altyapısı henüz mevcut değilse ilgili bölümlerde boş durum göster.



Referans belgelerini bakımın tamamlanma kanıtı olarak gösterme.



Yeni dosya yükleme, düzenleme veya silme işlemi geliştirme.

## Adım H – Bakım Raporu sekmesi

Stitch tasarımına uygun bakım raporu sekmesini hazırla.



Raporun gelecekte içereceği bölümler:

- Rapor üst bilgileri.
- Asansör bilgileri.
- Bakım bilgileri.
- Kontrol sonuçları.
- Teknik bulgular ve gerçekleştirilen işlemler.
- Bakım sonucu.
- Ön izleme, PDF indirme ve yazdırma.

Nihai bakım raporu henüz oluşturulmadığından uygun boş durum göster:



"Bakım işlemi henüz tamamlanmadığı için nihai bakım raporu oluşturulmamıştır."



Tamamlanmış ancak raporu bulunmayan eski kayıtlar için doğru ve ayrı bir boş durum kullan.



Sahte bakım raporu, rapor numarası veya teknik sonuç oluşturma.



Rapor üretimi, PDF oluşturma ve yazdırma altyapısını bu aşamada geliştirme. Çalışmayan işlem butonlarını aktif gösterme.



Bakım raporunu resmi güvenlik sertifikası olarak sunma.

## PDD arşivleme

Özgün prompt:



docs/prompts/033-FGH-teknik-bulgular-belgeler-ve-bakim-raporu.md



Kısa sonuç raporu:



docs/reports/033-FGH-teknik-bulgular-belgeler-ve-bakim-raporu-raporu.md



F, G ve H sonuçlarını ayrı belirt. İlgili indeksleri güncelle. PDD-033 ana modülünü açık bırak.

## Token tasarrufu ve sınırlar

- Tüm projeyi tarama.
- Yalnızca ilgili üç sekmeyi ve gerekli belge erişim sınıflarını incele.
- Mevcut bileşenleri tekrar kullan.
- Gereksiz refactoring yapma.
- Yeni migration oluşturma.
- Diğer sekmeleri değiştirme.
- Unit Test yazma veya mevcut 241 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Stitch belgelerini değiştirme.
- Git, GitHub ve Jenkins işlemleri yapma.
- 8085 ve 5175 portlarını değiştirme.
- Sonuç raporunu kısa tut.

F, G ve H tamamlandığında dur. PDD-033-I aşamasına geçme.
