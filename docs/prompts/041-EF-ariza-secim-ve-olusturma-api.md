# PDD-041-E/F – Seçim API'leri ve Arıza Oluşturma API'si

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-041-A/B/C/D tamamlandı. V11 veri modelini ve mevcut bakım planlama altyapısını kullan.

## E – Asansör ve personel API'leri

- Şirkete ait aktif asansörleri aranabilir şekilde listele.
- Seçilen asansörün özetini, mevcut güvenlik durumunu ve son üç arızasını döndür.
- Aktif ve yetkili teknik personelleri listele.
- Personelin aktif görevlerini ve planlanan müdahale zamanı için müsaitliğini kontrol et.
- Mevcut bakım ve arıza görevlerindeki zaman çakışmalarını dikkate al.
- Mevcut API'ler yeterliyse yeniden oluşturma.
- Şirket izolasyonunu koru.

## F – Arıza oluşturma API'si

DTO, repository, servis ve controller katmanlarını mevcut mimariye uygun geliştir.

- V11 ile eklenen form alanlarını destekle.
- Zorunlu alanları backend tarafında doğrula.
- Benzersiz arıza numarasını sunucuda güvenli şekilde üret.
- Başlangıç durumunu MUDAHALE_BEKLIYOR olarak belirle.
- Sistem kayıt zamanını sunucuda oluştur.
- Gelecekteki tespit zamanını reddet.
- Yüksek ve kritik öncelikte gerekçe zorunlu olsun.
- Arıza açıklaması maksimum 2000, ek teknik notlar maksimum 1000 karakter olsun.
- Personel atamasını isteğe bağlı tut.
- Asansör, personel ve ilişkili bakım kaydının şirket ilişkilerini doğrula.
- Arşivlenmiş asansöre kayıt oluşturulmasını engelle.
- Planlanan müdahale zamanı ve personel çakışmalarını doğrula.
- Yetkisiz işlemleri reddet.
- İşlem geçmişine kullanıcı ve işlem zamanını kaydet.
- Transaction ve eş zamanlı kayıt güvenliğini sağla.
- Tekrarlanan kayıt isteklerinin mükerrer arıza oluşturmasını engelle.

## İş kuralları

Personel ataması fiili müdahale başlangıcı değildir. Arıza kaydı oluşturulması bakım durumunu veya resmi kullanım uygunluğunu değiştirmemelidir.



Tanımlanmamış müdahale hedefleri ve tekrarlayan arıza politikaları için rastgele değer üretme.

## Sınırlar

- Yalnızca ilgili backend dosyalarını incele.
- Mevcut kodu gereksiz yere yeniden yazma.
- Lombok kullanma.
- Yeni migration gerekirse dur ve gerekçesini raporla.
- Fotoğraf ve belge yükleme işlemlerini G aşamasına bırak.
- Frontend kodunu değiştirme.
- Yeni Unit Test yazma, mevcut 369 testi çalıştırma.
- Backend derlemesiyle doğrula.
- Sunucu başlatma.
- Gerçek veritabanına dokunma.
- Git, GitHub, Jenkins, JaCoCo ve AI Agent işlemleri yapma.

Prompt:\
docs/prompts/041-EF-ariza-secim-ve-olusturma-api.md



Rapor:\
docs/reports/041-EF-ariza-secim-ve-olusturma-api-raporu.md



İlgili PDD indekslerini güncelle. E ve F sonuçlarını ayrı raporla.



PDD-041 açık kalsın. Kısa rapor ver ve dur. G aşamasına geçme.
