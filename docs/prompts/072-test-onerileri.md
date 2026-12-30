PDD-072: AGENTS.md ve mevcut AI Agent altyapısını incele.

- Eksik gereksinimlerden, testsiz kodlardan ve kapsam açıklarından risk bazlı test adayları seç.
- Groq ile JUnit 5, Mockito, entegrasyon ve Selenium test kodu üretimini destekle.
- Mevcut testleri analiz ederek mükerrer ve anlamsız test üretimini engelle.
- Üretilen kodu güvenlik, sözdizimi, derleme ve assertion açısından doğrula.
- Testleri yetkileri sınırlandırılmış izole ortamda çalıştır. Gerçek DB, sırlar ve ağ erişimini engelle.
- Kontrollü mutasyonla testin gerçek hatayı yakalayabildiğini doğrula.
- Başarısız üretimleri gerekçeleriyle reddet. Başarılı testleri inceleme için ayrı dizinde sakla.
- İnsan onayı olmadan mevcut testleri veya uygulama kodunu değiştirme.
- Jenkins, SQLite, Quality Gate ve Dashboard entegrasyonunu hazırla.
- Üretilen, kabul edilen, reddedilen testleri ve gerekçelerini raporla.
- Mevcut 665 uygulama testini, 10 senaryo şablonunu ve token sınırlarını koru.
- Hedefli doğrulama yap. PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Git, Jenkins build ve deploy çalıştırma. Minimum token kullan. Kısa sonuç raporu ver.
