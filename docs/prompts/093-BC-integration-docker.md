```text
PDD-093-B/C: Entegrasyon testlerini genişlet ve Docker
bağlantısını doğrula.

B — Integration:
- Mevcut 60 testi koru, toplam 100–120 test hedefle.
- Salt okunur Git geçmişinden değerli testleri geri kazan.
- @Test, @BeforeEach, @SpringBootTest, @Autowired,
  assertEquals, assertTrue, assertFalse, assertNull,
  assertNotNull ve assertThrows kullan.
- Ders seviyesine uygun, sade ve anlaşılır testler yaz.
- Mükerrer test üretme.
- İzole PostgreSQL üzerinde testleri çalıştır.

C — Jenkins:
- Önceki build sırasında Docker Desktop kapalıydı.
- Docker'ı kullanıcı manuel olarak başlatacak.
- Docker Engine, Jenkins SYSTEM ve Compose erişimini doğrula.
- Bağlantı başarılıysa gereksiz altyapı değişikliği yapma.
- Mevcut dağıtımı, volume ve rollback mekanizmasını koru.
- Güncel test eşiklerini, JaCoCo ve Quality Dashboard'u güncelle.

310 Unit, 34 Selenium, 82 Python ve AI Agent'ı koru.
README, PDD raporları ve izlenebilirliği güncelle.
Git, push, yeni Jenkins build ve deploy yapma.
Docker'ı kapatma. Minimum token kullan.
```
