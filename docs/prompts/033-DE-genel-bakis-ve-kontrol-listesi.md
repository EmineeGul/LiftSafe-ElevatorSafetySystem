# PDD-033-D/E – Genel Bakış ve Kontrol Listesi

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token tüketimiyle çalış.



PDD-033-A ve PDD-033-B/C tamamlandı. Mevcut bakım detay ekranını ve API altyapısını koru.

## Adım D – Genel Bakış sekmesi

Verilen Stitch tasarımına uygun olarak Genel Bakış sekmesini geliştir.



Aşağıdaki bölümleri oluştur:

- Dört özet kartı: toplam kontrol maddesi, değerlendirilen madde, teknik bulgu ve eklenen belge.
- Bakım bilgileri.
- Sorumlu teknik personel bilgileri.
- Asansör teknik bilgileri ve detay bağlantısı.
- Bakım kapsamı ve kontrol listesi kategori özeti.
- Özel bakım talimatları.
- İlişkili teknik kayıtlar.

Mevcut bakım detay API'sini yalnızca gerekli alanlarla genişlet.



Gerçek verileri kullan. Henüz geliştirilmemiş ilişkili kayıtlar ve teknik bulgular için açıklayıcı boş durum göster.



Personel uzmanlığı, iletişim bilgileri veya atama geçmişi mevcut değilse uydurma.

## Adım E – Kontrol Listesi sekmesi

PDD-031 kapsamında bakım planına kaydedilen kontrol listesi şablonunu ve planlama anındaki kayıtlı içeriğini kullan.



Aşağıdaki bileşenleri oluştur:

- Toplam, değerlendirilen ve bekleyen madde sayıları.
- Sorun tespit edilen, edilmeyen ve uygulanamaz madde sayıları.
- Gerçek değerlendirme ilerlemesi.
- Açılıp kapanabilen kontrol kategorileri.
- Kategori bazında madde sayıları ve ilerleme.
- Kontrol maddeleri tablosu.

Tablo sütunları:

- Madde numarası.
- Kontrol açıklaması.
- Zorunluluk durumu.
- Kontrol sonucu.
- Teknik açıklama.
- Eklenen kanıt.
- Değerlendiren personel.

Henüz değerlendirilmemiş maddeleri "Henüz Değerlendirilmedi" olarak göster.



Sonuçlandırılmamış maddeleri başarılı kabul etme. Mevcut olmayan sonuç ve kanıt bilgilerini uydurma.



Geçmiş bakım planının kayıtlı kontrol listesi içeriğini koru. Güncel şablon değişiklikleriyle geçmiş planı değiştirme.



Kontrol listesi tamamen salt okunur olmalıdır.



Kontrol maddesi değerlendirme, bakım başlatma ve tamamlama işlemlerini geliştirme.



Örnek kontrol listelerini resmi teknik standart olarak sunma.

## Ortak kurallar

- Mevcut layout, kimlik kartı ve süreç göstergesini koru.
- Şirket izolasyonu ve backend yetkilendirmesini koru.
- Mevcut API verilerini tekrar kullan.
- Gereksiz API çağrıları oluşturma.
- Yeni migration oluşturma.
- Sahte veri kullanma.
- Diğer dört sekmeye dokunma.

## PDD arşivleme

Özgün prompt:



docs/prompts/033-DE-genel-bakis-ve-kontrol-listesi.md



Kısa sonuç raporu:



docs/reports/033-DE-genel-bakis-ve-kontrol-listesi-raporu.md



D ve E sonuçlarını ayrı belirt. İlgili PDD indekslerini güncelle. PDD-033 ana modülünü açık bırak.

## Token tasarrufu

- Tüm projeyi tarama.
- Yalnızca ilgili bakım detay, kontrol listesi ve frontend sekme dosyalarını incele.
- Önceki PDD belgelerinin tamamını okuma.
- Gereksiz refactoring yapma.
- Unit Test yazma veya mevcut 241 testi çalıştırma.
- Backend derleme ve frontend build ile doğrula.
- Sunucu başlatma.
- Gerçek veritabanına müdahale etme.
- Stitch belgelerini değiştirme.
- Git, GitHub ve Jenkins işlemleri yapma.
- 8085 ve 5175 portlarını değiştirme.
- Sonuç raporunu kısa tut.

D ve E tamamlandığında dur. PDD-033-F aşamasına geçme.
