# Taslak kayıt ve müdahale tamamlama

[PDD-044-G/H](../prompts/044-GH-taslak-ve-tamamlama.md) · 25.12.2026 · PDD-044 açık

Değişen teknik bölümler birlikte kaydedilebilir. Belgeler ayrı yüklenir. Form hatada korunur ve ayrılmadan önce uyarı gösterilir. Özet API kayıtlarını, süreler ilk işlem ve sunucu zamanını kullanır.

POST `/api/arizalar/{id}/mudahale/tamamla` şirket kapsamındaki arızayı kilitler, sürümü ve taslak kimliğini denetler. İnceleme, işlem, en az bir kontrol ve açıklamalı teknik sonuç gerekir. Açık kritik bulgu veya başarısız kontrol çözümü engeller. Başarısız müdahalede arıza açık kalır. Mevcut taslak kesinleştirilir, bağlı kayıtlar ve geçmiş korunur. Bulgular ve asansörün kullanım uygunluğu değişmez. Çözüm raporu yalnızca çözümlenen arızalarda gösterilir.

İlk Maven çağrısı ağ kısıtı nedeniyle derlemeye ulaşmadı. Kullanıcı ortamında compile başarılı oldu, Maven sınıfları güncel buldu. Ardından Türkçe metinler düzeltildi. Frontend build bir kez başarılı oldu. Stitch görseli bulunamadığı için mevcut panel stilleri kullanıldı. Sunucu, tarayıcı, veritabanı ve unit test doğrulaması yapılmadı. Migration uygulanmadı. I aşamasına geçilmedi.
