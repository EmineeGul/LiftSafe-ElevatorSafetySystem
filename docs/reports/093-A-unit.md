# PDD-093-A · Birim testleri

2027-01-02 · [Özgün istek](../prompts/093-A-unit.md) · [İzlenebilirlik](../../prompts/traceability.md)

Git yasağı nedeniyle 488 testin geçmiş kaynak kodu incelenmedi. [090-B](090-B-unit.md) ve [090-B2](090-B2-unit.md) raporlarındaki kayıp senaryolar güncel kod üzerinden yeniden yazıldı. İlk 130 çalıştırma ve [onaylı Agent testi](092-E-agent.md) korundu.

| Ölçüm | Önce | Sonra |
|---|---:|---:|
| Surefire | 130/130 | 310/310 |
| Başarısız / hata / atlanan | 0 / 0 / 0 | 0 / 0 / 0 |
| JaCoCo satır | 1587/6385 (%24,86) | 1675/6385 (%26,23) |
| Dal | 744/4712 (%15,79) | 869/4712 (%18,44) |
| Komut | 11851/51608 (%22,96) | 12416/51608 (%24,06) |

38 sınıfta 150 test metodu var. Surefire her parametre girdisini ayrı sayar. Alan doğrulamaları ağırlıkla Jakarta Validation kurallarını sınadığı için uygulama satır kapsamına katkısı sınırlı.

| Gereksinim | Test sınıfı | Ek çalıştırma |
|---|---|---:|
| Asansör, arıza, bakım, denetim ve kullanıcı alanları | KayitAlanlariTest | 99 |
| Eksik giriş ve UTF-8 sınırı | KimlikDogrulamaServisiTest | 7 |
| Denetim sonucu ve kritik bulgu önceliği | UygunlukKarariTest | 12 |
| Geçersiz saat ve bitişik görev | BakimPlanlamaServisiTest | 7 |
| Deneme süresi, KDV, vade, planlama, bildirim ve kota | PlatformPolitikaTest | 27 |
| Kullanıcı ve asansör sayımı | SirketKotasiTest | 8 |
| Kuruş, vade, tahsilat ve dönem | FinansTest | 12 |
| Abonelik paneli tarih sınırları | AbonelikTest | 4 |
| Silme kodu, gerekçe ve onay | AsansorArsivServisiTest | 3 |
| Hesap etkinleştirme ve işlem geçmişi | KullaniciYonetimiServisiTest | 1 |

İlk genişletilmiş koşuda altı kota testinde kilit sorgusu için Mockito yanıtı eksikti. Test hazırlığı düzeltildi. Eski JaCoCo verisi karşılaştırmaya alınmadı. Başlangıç ölçümünde yalnız yeni sınıf ve metotlar Surefire filtresiyle dışlandı. Son ölçüm filtresiz çalıştı. İki koşuda da 367 sınıf analiz edildi.

Backend dizininde son ölçümü tekrarlamak için

```powershell
mvn.cmd test-compile jacoco:prepare-agent surefire:test jacoco:report '-Djacoco.destFile=target/093-after.exec' '-Djacoco.dataFile=target/093-after.exec' '-Djacoco.append=false'
```

Entegrasyon ve Selenium çalıştırılmadı. Uygulama, Python, AI Agent, Jenkins ve dağıtım altyapısı değiştirilmedi.
