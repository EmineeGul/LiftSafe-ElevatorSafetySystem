PDD-090-C/D: Integration ve Selenium testlerini YDG lisans dersi seviyesine göre azalt ve sadeleştir.



**C — Integration: 128 → 60 test**

- Temel @Test, @BeforeEach, @SpringBootTest, @Autowired ve basit assertion metotlarını kullan.
- Gerçek servis, repository ve veritabani etkileşimini doğrula.
- Kayıt ekleme, güncelleme, listeleme, silme, yanlış veri ve bulunamayan kayıt senaryolarına odaklan.
- Tekrarlı senaryoları ve düşük riskli uç durumları azalt.
- Kritik şirket izolasyonu, yetkilendirme ve veri bütünlüğü testlerini koru.
- Karmaşık yardımcı metotları mümkün olduğunca sadeleştir.

**D — Selenium: 50 → 30 test**

- Hocanın öğrettiği temel WebDriver, ChromeDriver, By, findElement, click, sendKeys, clear, getText, isDisplayed, isEnabled ve WebDriverWait yöntemlerini kullan.
- Doğru giriş, yanlış giriş, boş alan uyarısı, zorunlu alan, buton, kayıt ekleme, düzenleme, arama, filtreleme ve sayfa yönlendirme senaryolarına odaklan.
- Ana modüllerin temel kullanıcı işlemlerini temsil et.
- Gereksiz tekrarları ve aşırı karmaşık senaryoları azalt.
- Kritik rol ve yetki kontrollerini koru.
- Mevcut paralel Selenium ve FAST/FULL altyapısını bozma.

Her iki aşamada:

- Basit Türkçe ASCII test isimleri, kısa Türkçe yorumlar ve Arrange–Act–Assert kullan.
- Testleri öğrencinin anlayabileceği ve açıklayabileceği seviyede yaz.
- Belirli ölçüde kapsam azalması kabul edilebilir; kayıpları açıkça raporla.
- Test sayılarını yapay biçimde düşük gösterme.
- Hedef sayılara kritik doğrulamaları kaybetmeden ulaşmaya çalış.
- Integration ve Selenium testlerini izole ortamda çalıştır.
- Önceki ve sonraki test sayılarını, başarı durumlarını, JaCoCo kapsamını ve kaldırılan senaryoları raporla.

125 unit ve 80 Python testine dokunma.



AI Agent, otomatik PR, Jenkins, Quality Gate, JaCoCo, SQLite, Docker ve deployment mantığını koru. CI eşiklerini henüz değiştirme.



docs/reports/090-C-integration.md ve docs/reports/090-D-selenium.md raporlarını ayrı oluştur. README ve prompt izlenebilirliğini güncelle.



Groq, Jenkins, ana veritabani migration, deploy, commit ve push yapma. Geçici süreçleri kapat. Minimum token kullan.
