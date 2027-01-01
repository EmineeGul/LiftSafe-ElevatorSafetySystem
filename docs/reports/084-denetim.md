# PDD-084-A/B · Açık gereksinim denetimi

2027-01-01 · **PARTIAL** · [İstek](../prompts/084-denetim.md) · [96 satırın kararları](../../prompts/084-inceleme.md) · [Modül matrisi](../../prompts/traceability.md)

## A · Kanıt denetimi

[Özgün dökümdeki](081-B-matris.md) 50 kısmi ve 46 eksik satır kimlik ve kaynak satırıyla eşleştirildi. Önceki 280 doğrulanmış kayıt yeniden kabul edilmedi, durumları devralındı. C1/11–20 yöntemlerinin XML karşılıkları ayrıca kontrol edildi.

Jenkins LiftSafe-CI-CD #75–#78 için her koşunun archive/backend/target altındaki 42 TEST XML dosyasında 666 testcase bulundu. Hata, başarısızlık ve atlama yok. [#77](http://127.0.0.1:8080/job/LiftSafe-CI-CD/77/) SUCCESS, son arşiv [#78](http://127.0.0.1:8080/job/LiftSafe-CI-CD/78/) **FAILURE**. Test geçişleri genel koşunun başarılı olduğunu göstermez. Kaynak ve XML sınıf/yöntem adları karşılaştırıldı. Parametreli testlerde yöntem adı esas alındı. Yeni koşu yapılmadı.

[Selenium C2–C4](../../prompts/testing/selenium.md) için her sınıfta 10 yöntem, dört arşivde de eşleşti. 21–50 arası 30 senaryo doğrulandı. L481, L498 ve L515 sütun başlığıdır. C2/C4 özgün yerel XML dosyaları MISSING kaldı. Sonraki arşiv çıktıları özgün koşuya atfedilmedi. [İki ekranın](../../prompts/screens/README.md#pdd-084) ayrı geliştirme promptu bulunamadı.

## B · Durum değişimi

| Kaynak | Doğrulanmış | Kısmi | Eksik | Başlık |
|---|---:|---:|---:|---:|
| #75 | 280 | 50 | 46 | 0 |
| Önceki 50 kısmi | 11 | 39 | 0 | 0 |
| Önceki 46 eksik | 33 | 4 | 6 | 3 |
| Güncel | 324 | 43 | 6 | 3 |

376 satır korundu. 373 gereksinimin 49’u açık. Yeni 44 doğrulama içinde 30 Selenium, 11 birim/entegrasyon ve ilişkili ekran testi eşlemesi, iki tarayıcı kaydı ve bir CI kanıtı var. [060-G](060-G-yeni-sirket.md) ve [061-H](061-H-sirket-detayi-dogrulama.md) sonuçları backend/target altındaki browser060.log ve browser061.log ile karşılaştırıldı. Dört diğer arayüz kaydında raporlar kısmi kanıt sağladı.

## Öncelikler

- **P0** · İncelenen bulgularda acil durdurma gerektiren doğrulanmış kusur saptanmadı.
- **P1 · 40 kayıt** · NFR-04 paketleme sırası gereksinime aykırı. FR-10 karar süreci ve FR-14 silme politikası açıklığa kavuşmalı. NFR-05 için gerçek geri alma testi, DR-05 için doğrudan veri bütünlüğü kanıtı gerekli.
- **P2 · 9 kayıt** · FR-02 panelinde denetim verisi kapalı. Görsel kabul, sayaç, takvim ve çıktı kapsamı izlenmeli.

Öncelikler inceleme önerisidir. 49 açık kayıt 49 ürün kusuru anlamına gelmez. [Karar dökümü](../../prompts/084-inceleme.md) işlev, test kapsamı, kanıt ve eşleme ayrımını satır bazında verir. Ajan çıktıları ve geçmiş PDD kayıtları değiştirilmedi.
