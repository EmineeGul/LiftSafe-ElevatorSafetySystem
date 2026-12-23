# PDD-039-C/D – Arıza Listeleme ve İstatistik API'leri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-039-A/B tamamlandı. V10 migration ve arıza veri modeli hazır. Mevcut bakım yönetimi backend altyapısını referans al.

## C – Listeleme API'si ve yetkilendirme

- Arıza repository, DTO, servis ve controller sınıflarını oluştur.
- Gerçek arıza kayıtlarını listeleyen API geliştir.
- Şirket izolasyonunu backend tarafında uygula.
- Mevcut JWT ve rol bazlı yetkilendirme mekanizmasını kullan.
- Şirket yöneticisinin yalnızca kendi şirketinin kayıtlarını görüntülemesini sağla.
- Asansör, bina, personel, öncelik, durum ve müdahale süresi bilgilerini döndür.
- Sayfalama altyapısını hazırla.
- Gereksiz N+1 sorgularından kaçın.
- Yeni arıza oluşturma, düzenleme ve müdahale API'lerini geliştirme.

## D – İstatistik ve grafik API'leri

Gerçek veritabanı kayıtlarından aşağıdaki bilgileri hesapla:



Altı istatistik:

- Toplam arıza.
- Açık arızalar.
- Müdahale bekleyen.
- Müdahale edilen.
- Çözümlenen.
- Kritik açık arızalar.

Grafikler:

- Son 3, 6 ve 12 aylık bildirilen ve çözümlenen arıza sayıları.
- Arıza türlerine göre dağılım.

Performans göstergeleri:

- Ortalama ilk müdahale süresi.
- Ortalama çözüm süresi.
- Müdahale hedef süresi aşılan açık arızalar.
- Bu ay tekrarlayan arızalar.

## İş kuralları

- Açık arızalar, müdahale bekleyen ve müdahale edilen kayıtların toplamıdır.
- Kritik açık arızalar ayrı durum değil, açık arızaların alt kümesidir.
- İlk müdahale süresini bildirim ve gerçek müdahale başlangıcından hesapla.
- Çözüm süresini bildirim ve gerçek çözüm zamanından hesapla.
- Personel atamasını müdahale başlangıcı sayma.
- Aylık bildirilen ve çözümlenen kayıtları kendi gerçek tarihleri üzerinden hesapla.
- Hedef süre ve tekrarlayan arıza kuralları için mevcut şirket politikalarını kullan. Tanımlı değilse rastgele değer üretme, eksikliği raporla.
- Veri yoksa sahte istatistik üretme.
- Tüm sorgularda şirket izolasyonunu koru.
- Asansör kullanım uygunluğunu değiştirme.

## Sınırlar

- Yalnızca ilgili backend dosyalarını incele.
- Tüm projeyi tarama.
- Mevcut altyapıyı gereksiz yere yeniden yazma.
- Lombok kullanma.
- Yeni migration oluşturma.
- Frontend kodunu değiştirme.
- Gelişmiş filtreleme ve dışa aktarma işlemlerini sonraki aşamalara bırak.
- Yeni Unit Test yazma, mevcut 326 testi çalıştırma.
- Yalnızca backend derlemesiyle doğrula.
- Sunucu başlatma.
- Gerçek veritabanına dokunma.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt:



docs/prompts/039-CD-ariza-listeleme-ve-istatistik-api.md



Rapor:



docs/reports/039-CD-ariza-listeleme-ve-istatistik-api-raporu.md



İlgili indeksleri güncelle. C ve D sonuçlarını ayrı raporla.



PDD-039 açık kalsın. Kısa sonuç raporu ver ve dur. E aşamasına geçme.
