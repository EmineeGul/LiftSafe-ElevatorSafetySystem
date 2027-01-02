# PDD-094-B · Onaylı dosya adı testi

2 Ocak 2027 · [Kullanıcı onayı](../prompts/094-B-agent.md) · [Üretim ve Docker mutasyonu](094-A-agent.md) · [Kalıcı kaynak](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java)

NFR-03 kapsamında `uzunDosyaAdindaAltiHarfliUzantiKorunmaz` mevcut sınıfa eklendi. 256 x ve .abcdef içeren dosya adında ilk 255 karakter kalır. Groq assertion’ı aynen korundu.

## Surefire ve JaCoCo

Ayrı kaynak kopyalarında `mvn.cmd -o -q test-compile jacoco:prepare-agent surefire:test jacoco:report -Dtest=DosyaBicimiTest` çalıştı. Yalnız sınıf seçildi. Surefire yeni metodu kendisi buldu. Asıl backend dizininde de `mvn.cmd test -o -q -Dtest=DosyaBicimiTest` geçti. [XML](../../backend/target/surefire-reports/TEST-com.liftsafe.service.DosyaBicimiTest.xml) içinde iki metot, sıfır hata, başarısızlık ve atlama var.

| Ölçüm | [Önce](../../backend/target/094-before-work/target/site/jacoco/index.html) | [Sonra](../../backend/target/094-after-work/target/site/jacoco/index.html) |
|---|---:|---:|
| Surefire | 1/1 | 2/2 |
| DosyaBicimi satır | 14/36 | 15/36 |
| Dal | 11/77 | 12/77 |
| Komut | 91/368 | 96/368 |

25. satırdaki beş komut kapsandı. [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html) yerel XML’leri birleştirerek 311 birim, 103 entegrasyon ve 50 Selenium gösteriyor. Java tarafında yalnız DosyaBicimiTest yeniden çalıştı. Birleşik JaCoCo yenilenmedi. Python 82/82 geçti. #92 arşivindeki 463 sonuç değişmedi.

## Panel ve hafıza

#92 altında yerel `1798878748598787000` kaydını seçin. Özet ve Docker sonucunda önceki Groq üretimi, mutasyon, kullanıcı onayı ve güncel metot görünür. Panel adayın SHA-256 değerini, SQLite kabul kaydını, izinli şablonu ve kaynakta aynı assertion’ı kontrol eder. Streamlit AppTest ile iki görünüm doğrulandı. Yeni Groq veya mutasyon koşusu yapılmadı.

Jenkins hizmeti LocalSystem olarak çalışıyor. Windows SYSTEM profilindeki SQLite dosyasına salt okunur erişimi engelledi. İzinler değiştirilmedi. [#92 sonuçları](http://localhost:8080/job/LiftSafe-CI-CD/92/artifact/ai-agent/reports/results.json) ve [rapor sorguları](../../ai-agent/reporting.py) üzerinden karşılaştırılabilen bölüm aşağıda.

| Kaynak | Gözlem |
|---|---|
| Jenkins #92 | 5 senaryo çalıştı. SQLite’tan raporlanan kusur ve olay geçmişi boş. |
| Yerel ajan | 1 çalışma, 5 senaryo, 0 kusur. test_incidents ve proposals tabloları yok. |
| Yerel panel | 0 senaryo çalışması, 2 öneri, son build değeri 92 olan 1 çözülmüş test olayı. |

#92 çalışma kimliği iki yerel runs tablosunda da yok. SYSTEM veritabanının toplam satır sayıları ve test_incidents içeriği doğrulanamadı.

## Kalan 169 kayıt

[Satır bazında sınıflandırma](../testing/094-B-siniflandirma.csv) · [304 metot](../testing/094-A.csv). Yerel katalogda 507 kaydın 338’i doğrulandı. Metot kayıtları bu sayıya dahil.

| Durum | Kanıt | Adet | İnceleme |
|---|---|---:|---|
| Eksik | Eşleme kanıtı yok | 104 | Güncel davranışı eski PDD ile karşılaştır |
| Eksik | Adet uyuşmazlığı | 2 | PDD-061-H ve 066-H için dörder çalıştırma bekleniyor, eşleşme yok |
| Kısmi | Yalnız dolaylı kanıt | 46 | Sınıf veya modül bağlantısını metot düzeyinde doğrula |
| Kısmi | Kısmi doğrudan kanıt | 17 | Eşleşen testlerin kapsamadığı koşulları incele |

79 kayıtta tarihsel bağlantı eksikliği de var. Bu işaret gruplarla kesişir. Eşleşen başarısız test yok. Bu sınıflandırma tek başına yeni test gereksinimi kanıtlamaz. Toplu üretim yapılmadı.
