# PDD-085 · Kritik eksik denetimi

2027-01-01 · [İstek](../prompts/085-p0-denetimi.md) · [Önceki rapor](084-denetim.md) · [Matris](../../prompts/traceability.md)

**PARTIAL** · PDD-084 tamamlandı. [96 karar](../../prompts/084-inceleme.md) mevcut. Açık 49 kayıtta kritik işlev kaybı, yetki veya şirket sınırı ihlali, veri kaybı ya da P0 test açığı doğrulanmadı. Kod, test ve eşikler değişmedi.

| Sürüm | Doğrulanmış | Kısmi | Eksik | Açık | P0 / P1 / P2 |
|---|---:|---:|---:|---:|---|
| 084 | 324 | 43 | 6 | 49 | 0 / 40 / 9 |
| 085 | 325 | 42 | 6 | 48 | 0 / 39 / 9 |

373 gereksinim ve üç başlık korundu.

## BR-08

[Önceki karar](../../prompts/084-inceleme.md#r21) bitişik saat ve asansör çakışması kanıtını açık bırakmıştı. [Sorgu](../../backend/src/main/java/com/liftsafe/repository/BakimPlanlamaRepository.java) açık bakım ve denetimleri şirket ve güne göre seçer. [Servis](../../backend/src/main/java/com/liftsafe/service/BakimPlanlamaServisi.java) asansör ve teknisyen çakışmasını yazmadan denetler. [Mevcut testlerde](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java) cakismayiReddeder beş örnekte 409, ilgili alan ve yazma yapılmadığını kontrol eder. bitisikGorevleriAyirir iki sınırda da müsaitliği doğrular. Altı örnek geçti. Yalnız bu eşleme değişti.

## Hedefli doğrulama

Maven test · 107 geçiş, 0 hata, 0 başarısızlık, 0 atlama. GuvenlikYapilandirmasiTest 7, KimlikDogrulamaServisiTest 11, BakimRepositoryTest 10, BakimServisiTest 22, BakimPlanlamaServisiTest 24, AbonelikTest 3, AsansorServisiTest 30.

[#78 arşivi](http://127.0.0.1:8080/job/LiftSafe-CI-CD/78/artifact/) · 666 Java/Selenium ve 72 Python testi geçti. Quality Gate PASS. deployment.json içinde BLOCKED, compose_exec ve rollback NOT_RUN kayıtlı. Genel sonuç FAILURE. 738 testin tamamı ve Gate yeniden çalıştırılmadı. Dağıtım sorununun kök nedeni doğrulanmadı.

## Sonraki geliştirmeler

[Satır listesi](../../prompts/084-inceleme.md) BR-08 hariç geçerlidir.

- P1 · 39 kayıt. NFR-04 paketleme sırasını düzeltme, FR-10 karar akışını ve FR-14 saklama politikasını netleştirme, DR-05 şirket kapsamını ve NFR-05 eşzamanlı geri almayı kanıtlama. LiftSafeIT.eszamanliKayitlar kullanıcı oluşturmayı, gecersizBelgeGercekTransactionGeriAlir şirket kaydını kapsar. Asansör güncellemesinin eşzamanlı geri alınması açık.
- P2 · 9 kayıt. FR-02 denetim grafiği, bakım sayaçları ve takvim, görsel kabul ve çıktı kapsamı.
