# [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · Asansör Arşiv Yönetimi Unit Testleri

[PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) ile gelen arşiv, geri yükleme, salt okunur erişim ve kontrollü silme kurallarının backend regresyonlarını yakalamak amaçlandı.

## Kapsam

İncelenen sınıflar AsansorServisi, AsansorDosyaServisi, AsansorRepository, AsansorSorgulari, Asansor, AsansorIslemi, AsansorFotografi, AsansorBelgesi, AsansorDosyasi, Arsiv DTO’ları, AsansorListeSorgusu, AsansorListeSatiri ve AsansorIstatistikYaniti. Üretim kodu ve önceki test sınıfları değiştirilmedi. Mevcut sınıflardan hiçbiri genişletilmedi.

Aşağıdaki beş test sınıfı ve ortak ArsivTestVerisi yardımcısı eklendi. JUnit 5, Mockito, bağımsız Validator, gerçek entity nesneleri ve sabit İstanbul saati kullanıldı. ArgumentCaptor ile başarılı geçişlerde tek geçmiş yazımı, kullanıcı, asansör, işlem türü ve açıklama doğrulandı.

| Gereksinim | Test sınıfları | Doğrulanan davranış |
|---|---|---|
| FR-11 | AsansorArsivServisiTest, AsansorArsivIstegiTest, AsansorArsivSorguTest | Kimlik, gerekçe, kod kontrolü, şirket koşulu, operasyon filtresi ve sayaç aktarımı |
| FR-12 | AsansorArsivDosyaTest, AsansorArsivSorguTest, AsansorArsivServisiTest, AsansorArsivIstegiTest | Salt okunur detay ve ekler, geçmiş, filtreler, sayfa ve sıralama |
| FR-13 | AsansorArsivServisiTest, AsansorArsivIstegiTest | Sürüm, aktif veya pasif duruma dönüş, teknik alan ve geçmiş koruması |
| FR-14 | AsansorArsivPolitikasiTest, AsansorArsivServisiTest, AsansorArsivIstegiTest, AsansorArsivSorguTest | Süre sınırları, onay, şirket, ilişkili kayıt ve silme engeli |

## [Test envanteri](../testing/02-unit-test-envanteri.md) ve sonuçlar

18 Aralık 2026 · Backend dizininde `mvn.cmd test` · BUILD SUCCESS

`Tests run: 199, Failures: 0, Errors: 0, Skipped: 0`

Önceki 7 sınıfta 113/113, yeni 5 sınıfta 86/86 başarılı. Yeni 31 metodun 22 tanesi parametreli, 9 tanesi tekil. Parametreli metotlar 77 kez çalıştı. Toplam 117 test metodu ve 199 başarılı çalıştırma var. Kod kapsamı ölçülmedi.

| Sınıf | Metot | Parametreli metot | Önceki çalıştırma | Yeni çalıştırma | Toplam |
|---|---:|---:|---:|---:|---:|
| AsansorArsivDosyaTest | 2 | 2 | 0 | 7 | 7 |
| AsansorArsivIstegiTest | 4 | 2 | 0 | 21 | 21 |
| AsansorArsivPolitikasiTest | 7 | 6 | 0 | 16 | 16 |
| AsansorArsivServisiTest | 12 | 9 | 0 | 33 | 33 |
| AsansorArsivSorguTest | 6 | 3 | 0 | 9 | 9 |
| AsansorDosyaServisiTest | 23 | 9 | 35 | 0 | 35 |
| AsansorGuncellemeIstegiTest | 5 | 3 | 14 | 0 | 14 |
| AsansorServisiTest | 28 | 1 | 30 | 0 | 30 |
| DosyaBicimiTest | 4 | 1 | 8 | 0 | 8 |
| GuvenlikYapilandirmasiTest | 7 | 0 | 7 | 0 | 7 |
| KimlikDogrulamaServisiTest | 8 | 0 | 8 | 0 | 8 |
| KullaniciServisiTest | 11 | 0 | 11 | 0 | 11 |

İlk tam koşularda iki filtre senaryosunda beklenen kullanıcı değeri ve Criteria mock alanları eksikti. Beklenti ve altı arama alanı tamamlandı. Test devre dışı bırakılmadı.

## Bulgular ve sınırlar

- Zorunlu neden ve sürüm Bean Validation ile korunuyor. Doğrudan servis çağrısında null neden, entity değiştirildikten sonra neden metnine erişimde hata oluşturabilir. Null sürüm ve null silme nedeni de servis içinde güvenli iş hatasına dönüşmeyebilir. Servis başka giriş noktalarından çağrılacaksa doğrulama değişiklikten önce uygulanmalı. Bu bulgu kaynak incelemesine dayanır.
- Arşivleme geçmişi gerekçe ve açıklama içerir. Önceki durum entity üzerinde saklanır, dönüşte geçmişe yazılır. Her geçiş için ayrı eski ve yeni durum alanları yoktur. Tam geçiş denetimi istenirse iki durum da geçmişe eklenmeli.
- Yasal ve sözleşmesel yükümlülükler doğrulanamadığı için fiziksel silme engelli kaldı. Başarılı silme senaryosu oluşturulmadı. Testlerde eksik bir arşiv yazma engeli saptanmadı.
- Mockito ile kapsamlı repository çağrıları, Criteria koşulları, sayaç aktarımı ve depo hatasının iletilmesi incelendi. Gerçek SQL, güvenlik zinciri veya rollback doğrulanmadı. Spring Boot context, sunucu, PostgreSQL, Flyway ve HTTP kullanılmadı.

## Entegrasyon aşaması

PostgreSQL üzerinde V5, FK, CHECK ve şirket bazlı UNIQUE kuralları, arşivli kodun tekrar kullanımı, gerçek sayfalama ve şirket izolasyonu sınanmalı. Arşivleme ve geri yükleme sonrası aktif, pasif, gecikmiş ve yaklaşan bakım sayaçları SQL sonuçlarıyla karşılaştırılmalı. Dosya baytlarının kalıcılığı, geçmişin veritabanında üretilen zamanı, transaction geri alma, gerçek sürüm çakışmaları ve satır kilitleri ayrıca doğrulanmalı. HTTP, DTO bağlama, yapılandırma dönüşümü ve Spring Security filtre zinciri entegrasyon testi gerektirir.
