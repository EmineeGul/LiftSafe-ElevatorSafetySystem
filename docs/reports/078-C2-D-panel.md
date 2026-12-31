# PDD-078-C2/D · 31.12.2026

[İstek](../prompts/078-C2-D-panel.md) · [Aday ve geçmiş bulgular](078-C-panel.md)

## C2 · PASS

Jenkins hizmeti LocalSystem. UAC ile geçici S-1-5-18 görevi Python 3.13.12 altında aynı özel dizin ve aynı JDK imajıyla iki kontrol yaptı. Eski bind 125, yeni anonim birim 0 verdi (birleşik sonuç 125000). Yeni yöntemde işaret dosyası okunabildi ve /proc/self/mountinfo üzerinde /input salt okunurdu. Bu, düzeltmenin SYSTEM hesabında çalıştığını gösterir. #71 özgün stderr kaydı mevcut değil. Görev ve geçici konteynerler kaldırıldı.

## D · DR-01

Yerel 1798717141542947500 kaydının SHA-256 özeti, kabul kaydı ve izinli Mockito şablonu eşleşti. PDD-075-D inceleme arşivinde aynı senaryo var. Ekleme öncesi backend test ve e2e kaynaklarında ReviewTest, rolMevcutMu ve existsByAd eşleşmesi yok. TEKNISYEN rolü için deponun olumlu yanıtı assertTrue ile denetleniyor. Bu yalnız rol varlığı alt davranışını kapsıyor.

Kullanıcı hesabında izole Docker temel testi geçti, dönüşü tersleyen mutasyon yakalandı. Ağ kapalı, girdi salt okunur, UID 65534. Chrome’da 14:39:01 PASS kaydı açıldı ve onaysız ekleme düğmesinin pasif olduğu görüldü. 17 çevrimdışı ajan testi geçti. Groq, tam Jenkins build, deploy ve uygulama veritabanı işlemi yapılmadı. Quality Gate kuralları korunuyor.

### PASS · Onaylı ekleme

Kullanıcının açık onayından sonra Chrome’da onay kutusu seçildi ve Test dosyasını ekle düğmesiyle [ReviewTest.java](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java) oluşturuldu. Kaynak ve aday SHA-256 değerleri aynı. İlk Maven denemesi sandbox bağımlılık erişiminde durdu. Kullanıcı ortamında backend dizininde `mvn.cmd test "-Dtest=ReviewTest#mockitoBoundary"` başarılı oldu. Surefire 1 test, 0 başarısız, 0 hata, 0 atlanan, 1,363 sn. [Envanter](../testing/02-unit-test-envanteri.md#reviewtest) güncellendi. Tam regresyon paketi ve Jenkins Gate çalıştırılmadı. Önceki arşivlerin sayıları değiştirilmedi.

Panel 8501 PID 32828 açık. Spring Boot ve Vite başlatılmadı. 8085 ve 5175 boş.
