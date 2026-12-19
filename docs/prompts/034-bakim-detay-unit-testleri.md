# PDD-034 – Bakım Detay Unit Testleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku.



PDD-033 tamamlandı. Mevcut 241 test başarılı.

## Görev

Yalnızca PDD-033 kapsamında eklenen backend davranışları için gerekli JUnit 5 ve Mockito Unit Testlerini yaz.



Öncelikli test senaryoları:

- Bakım detayının doğru DTO ile döndürülmesi.
- Bulunamayan bakım kaydı.
- Şirket izolasyonu ve yetkisiz erişim.
- Gerçek bakım durumuna göre süreç göstergesinin hesaplanması.
- Değerlendirilmemiş kontrol maddelerinin başarılı sayılmaması.
- Kayıtlı kontrol listesi şablonunun korunması.
- Belge erişiminde şirket ve bakım izolasyonu.
- İşlem geçmişinin filtrelenmesi ve yetki kontrolü.

Yalnızca mevcut kodda karşılığı bulunan ve daha önce test edilmemiş anlamlı senaryoları test et.

## Sınırlar

- Tüm repoyu tarama.
- Yalnızca PDD-033 ile eklenen veya değiştirilen ilgili backend sınıflarını ve mevcut ilgili testleri incele.
- Önceden yazılmış testleri tekrarlama.
- Getter, setter, basit DTO ve anlamsız mock testleri yazma.
- Test sayısı hedefleme.
- Gereksiz test sınıfları oluşturma.
- Production kodunu değiştirme. Tespit edilen hataları raporla.
- Frontend, integration ve Selenium testleri yazma.
- mvn.cmd test komutunu bir kez çalıştır.
- Mevcut 241 testin korunduğunu doğrula.
- Sunucu başlatma.
- Git, GitHub ve Jenkins işlemleri yapma.

## PDD arşivleme

Prompt:



docs/prompts/034-bakim-detay-unit-testleri.md



Rapor:



docs/reports/034-bakim-detay-unit-testleri-raporu.md



Yalnızca ilgili PDD indekslerini, test envanterini ve test izlenebilirliğini güncelle.



Raporda yeni test sayısını, toplam başarılı test sayısını, varsa hataları ve doğrulama sınırlarını belirt.



Minimum token kullan. Gereksiz log ve uzun açıklama üretme.



Görev tamamlandığında dur.
