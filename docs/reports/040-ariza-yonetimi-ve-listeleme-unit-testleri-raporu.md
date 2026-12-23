# PDD-040 – Arıza Yönetimi ve Listeleme Unit Testleri

[Özgün prompt](../prompts/040-ariza-yonetimi-ve-listeleme-unit-testleri.md) · 23.12.2026 · Kapalı

İlk doğrulamada backend dizininde bir kez `mvn.cmd test` çalıştırıldı. BUILD FAILURE. Surefire XML dosyaları 17’den 19’a çıktı. Önceki 326 testin sınıf ve test adları eşleşti, tamamı geçti. 326 önceki + 43 yeni = 369 yürütme. 366 başarılı, 0 başarısız, 3 hatalı, 0 atlanan.

Büyük sayfa ofseti, atanmamış personel ve filtreli aktarım testlerinde JDBC mock’u kayıt sayısı için null döndürdü. Bu üç teste 0L dönüşü eklendi. Son doğrulamada backend dizininde mvn.cmd test bir kez çalıştırıldı. BUILD SUCCESS. 19 Surefire XML dosyasında önceki 326 ve yeni 43 testin tamamı geçti. 369/369 başarılı, 0 hata, 0 başarısız, 0 atlanan. Üç Mockito düzeltmesi doğrulandı.

JUnit 5 ve Mockito ile servis, denetleyici ve repository birlikte sınandı. Açık sayısı gerçek Java satır eşleyicisinde hesaplandı. SQL koşulları ve parametreleri incelendi. PostgreSQL üzerinde şirket izolasyonu, kritik açık sayımı, süreler, aylık ve tür bazlı toplamlar doğrulanmadı. CSV ve XLSX çıktıları bellekte okundu.

[Envanter](../testing/02-unit-test-envanteri.md) · [Sonuçlar](../testing/03-test-sonuclari.md) · [Matris](../testing/04-gereksinim-test-izlenebilirligi.md)
