# PDD-039-G/H – Dışa aktarma ve kapanış

23.12.2026 · [Özgün prompt](../prompts/039-GH-ariza-disa-aktarma-ve-kapanis.md) · [Genel rapor](039-ariza-yonetimi-modulu-raporu.md) · Kapalı

## G – Dışa aktarma ve kritik panel

GET /api/arizalar/disa-aktar listeyle aynı yetkiyi, şirket kimliğini, parametreli koşulları ve sıralama izin listesini kullanır. Sayfa sınırı kaldırılır. Boş sonuç HTTP 204, desteklenmeyen biçim 400 döndürür. Arayüz boş listede indirmeyi kapatır, hatayı gösterir ve sorgu değiştiğinde bekleyen aktarımı iptal eder.

Projede tanımlı bir XLSX veya PDF üreticisi olmadığı için yerel Maven önbelleğinde bulunan Apache POI 6.0.0 ve PDFBox 3.0.5 eklendi. Excel hücreleri metindir. UTF-8 BOM içeren CSV noktalı virgülle ayrılır, alanlar tırnaklanır ve formül başlangıçları tek tırnakla korunur. PDF için liftsafe.pdf.font ile Türkçe destekleyen TTF seçilebilir. Varsayılan arama Windows Arial ve Linux DejaVu Sans dosyalarını kapsar. Liste ve çıktı baytları bellekte tutulur. Büyük hacim yük testi yapılmadı.

Panel yalnızca kritik açık kayıtların son 10 tanesini, toplamı ve atanmamış personel uyarısını gösterir. Hızlı bağlantı eski filtreleri temizleyip açık ve kritik koşullarını birlikte uygular. Öncelik, kullanım uygunluğunu değiştirmez.

## H – Kabul doğrulaması

Boş PostgreSQL 17 kümelerinde Spring Boot Flyway ile V1–V10 uygulandı ve validate başarılı oldu. Gerçek veritabanına erişilmedi. Üç geçici şirketten birinde 14, diğerinde 1 kayıt vardı. Üçüncüsü boştu.

| Kontrol | Sonuç |
|---|---|
| V10 | Şirket dışı asansör FK, yinelenen numara ve çözüm bilgisi eksik durum değişikliği sırasıyla 23503, 23505 ve 23514 ile reddedildi. Geçmişte 15 satır oluştu. UPDATE, DELETE, TRUNCATE ve iptal edilmiş arızayı silme engellendi. |
| Yetki | Oturumsuz liste reddedildi. Teknisyen aktarımı 403 döndürdü. Başka şirkete ait asansör filtresi boş döndü. |
| API ve Chrome | Toplam 14, açık 12, bekleyen 11, müdahalede 1, çözülen 1, kritik açık 2. Kritik çözülen ve iptal edilen panelde görünmedi. Atanmamış uyarısı ve hızlı filtre doğrulandı. |
| Grafik ve süre | 3/6/12 ay seçenekleri, geçen ay 1 ve bu ay 13 bildirim, bu ay 1 çözüm, tür dağılımı 12 ve 2. İlk müdahale ortalama 900 sn, çözüm 7200 sn. Yalnızca atanan kayıtta ilk müdahale null kaldı. |
| Liste ve aktarım | Arama, filtre, numara sıralaması, ikinci sayfa ve izin dışı sıralama kontrol edildi. API ve Chrome üzerinden CSV, XLSX, PDF ayrı ayrı okunup 12 kaydın sırası, Türkçe metin ve diğer şirkete ait kayıtların dışlanması doğrulandı. =1+1 Excel’de metin, CSV’de korumalı alan oldu. openpyxl varsayılan stil uyarısı verdi, içerik kontrolleri geçti. |
| Hata ve boş durum | Boş şirket, sonuçsuz arama ve 204 kontrol edildi. Chrome ağ katmanında 500 ve 403 yanıtlarıyla hata görünümü, indirme hatası ve yeniden deneme doğrulandı. Her iki politika göstergesi Tanımlanmadı, filtreleri pasif. |
| Regresyon | Asansör ve bakım liste API’leri ve Chrome ekranları açıldı. Asansör kodu görüldü. Mevcut testler bir kez çalıştı. 17 Surefire XML dosyasında 326 başarılı, 0 hata, 0 başarısız, 0 atlanan. Backend compile ve frontend build başarılı. |

İlk üç denemede sırasıyla eksik geçici adres, simgeli menü için hatalı metin seçicisi ve boş şirket kontrolünde eski Chrome sayfasına bağlı seçici düzeltildi. Son tur baştan sona geçti. Yeni birim testi veya migration eklenmedi.

### Geçici süreçler

| Tur | Spring Boot | Vite | PostgreSQL | Sonuç |
|---|---:|---:|---:|---|
| 1 | 33044 | 23144 | 43860 | Kapandı |
| 2 | 41120 | 43928 | 34636 | Kapandı |
| 3 | 40096 | 9460 | 6188 | Kapandı |
| 4 | 30048 | 35868 | 42372 | Kapandı |

Java ve Node doğrudan başlatıldı. PID, başlangıç, komut, üst süreç ve alt süreçler izlendi. İlk Vite kapanışında kalan dev kilidinin proje yolu, PID ve başlangıç zamanı doğrulandı. Windows süreç tablosunda kayıtlı süreç kalmadığı doğrulandıktan sonra eski kilit kaldırıldı. Sonraki turlarda kilit kalmadı. 8085 ve 5175 başlangıçta ve sonda boştu.
