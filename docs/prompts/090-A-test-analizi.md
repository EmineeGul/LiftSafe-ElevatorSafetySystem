PDD-090-A: LiftSafe projesindeki tüm mevcut testleri YDG dersi ve lisans öğrencisi seviyesine göre analiz et. Şimdilik kaynak kodu veya testleri değiştirme.



Ders kapsamında izin verilen temel yöntemler:

- JUnit 5: @Test, @BeforeEach, @AfterEach, @ParameterizedTest, @CsvSource, @MethodSource, assertEquals, assertTrue, assertFalse, assertNull, assertNotNull, assertThrows.
- Mockito: @ExtendWith, @Mock, @InjectMocks, mock, when, thenReturn, thenThrow, verify, times, never, anyString, anyInt.
- Entegrasyon: gerçek nesneler, @SpringBootTest, @Autowired, gerçek servis-repository-veritabani etkileşimi ve temel assertion metotları.
- Selenium: WebDriver, ChromeDriver, By, findElement, findElements, click, sendKeys, clear, getText, isDisplayed, isEnabled, isSelected, WebDriverWait, ExpectedConditions, Actions, Keys, switchTo, executeScript.
- Excel parametreli test: Apache POI.
- Arrange–Act–Assert düzeni.

488 unit, 128 integration ve 50 Selenium testinin güncel sayılarını doğrula ve her testi incele.



Her testi şu kategorilerden birine ayır:

1. Basit ve ders seviyesine uygun.
2. Gerekli fakat sadeleştirilebilir.
3. Mükerrer veya düşük değerli.
4. Kritik ve mevcut haliyle korunması gerekli.
5. Ders kapsamı dışında karmaşık teknik kullanım.

Özellikle boş alan, yanlış giriş, doğru giriş, zorunlu alan, hata mesajı, kayıt oluşturma, güncelleme, listeleme, filtreleme, buton, yetki ve sayfa yönlendirme gibi anlaşılır senaryolara odaklan.



Test sınıfları, metot adları, kullanılan teknikler, gereksinim ID, mevcut assertion ve sadeleştirme önerilerini tablo halinde raporla.



Gereksiz karmaşık yardımcı metotları, reflection, aşırı mock zincirlerini, dolaylı assertion ve gereksiz soyutlamaları belirle.



Şirket izolasyonu, JWT, yetkilendirme, veri bütünlüğü ve kritik iş kurallarının testlerini kaybetme. Sırf test sayısını azaltmak için test silme veya kapsam düşürme.



Python AI Agent testlerini uygulama testlerinden ayrı değerlendir; ajan altyapısını değiştirme.



JaCoCo, Jenkins, Quality Gate, AI Agent, otomatik PR, SQLite, Docker izolasyonu, FAST/FULL, paralel Selenium ve deployment korunacak.



Mevcut test sayısı, önerilen sadeleştirme sonrası tahmini sayı, kapsam kaybı riskleri ve PDD-090-B/F uygulama planını çıkar.



docs/reports/090-A-test-analizi.md, README ve prompts izlenebilirlik kayıtlarını güncelle.



Test silme, kod değiştirme, build, Groq çağrısı, Jenkins, migration, deploy, commit veya push yapma. Minimum token kullan.
