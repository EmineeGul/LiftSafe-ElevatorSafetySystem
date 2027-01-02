```text
PDD-093-A: LiftSafe birim testlerini geri kazan ve ders seviyesine uygun biçimde genişlet.

- Mevcut 130 birim testini ve AI Agent tarafından eklenen testleri koru.
- PDD-090 öncesindeki 488 birim testini Git geçmişinden incele.
- Değerli testleri güncel kodla uyumlu şekilde geri kazan.
- Yaklaşık 300–350 birim testi hedefle. Gereksiz ve mükerrer test üretme.

Hocanın derste kullandığı tekniklere öncelik ver:
- @Test, @BeforeEach, @AfterEach
- @ParameterizedTest, @CsvSource, @MethodSource
- assertEquals, assertTrue, assertFalse
- assertNull, assertNotNull, assertThrows
- @Mock, @InjectMocks, @ExtendWith
- when, thenReturn, thenThrow
- verify, times, never, anyString, anyInt

Test senaryoları:
- Boş ve geçersiz alanlar
- Doğru ve yanlış giriş bilgileri
- Zorunlu alan kontrolleri
- Kayıt oluşturma, güncelleme ve silme
- Sınır değerler
- Rol ve yetki kontrolleri
- Tarih ve durum doğrulamaları
- Bakım, arıza, denetim, kullanıcı ve şirket iş kuralları
- Finans, abonelik ve kota hesaplamaları

Testleri Arrange–Act–Assert düzeninde, anlaşılır Türkçe
metot isimleriyle yaz. Farklı assertion tekniklerini doğal
olarak kullan. Gereksiz karmaşıklık ve ileri seviye
test framework'leri ekleme.

Unit testleri çalıştır. JaCoCo önceki ve sonraki kapsamı
karşılaştır. Gerçek sonuçları raporla.

Integration, Selenium, Python, AI Agent, uygulama kodu,
Jenkins ve deploy altyapısını değiştirme.

PDD prompt, rapor, README ve izlenebilirlik kayıtlarını
güncelle. Git işlemi yapma. Minimum token kullan.
```
