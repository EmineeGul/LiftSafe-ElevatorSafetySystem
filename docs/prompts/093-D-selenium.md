```text
PDD-093-D: Selenium testlerini 34'ten 50 seviyesine çıkar.

- Mevcut 34 testi koru.
- Önceki Selenium testlerini Git geçmişinden salt okunur incele.
- Tüm uygulama sayfalarının Selenium kapsamını kontrol et.
- Eksik ekranlara ve temel kullanıcı işlemlerine öncelik ver.
- Boş alan, hatalı giriş, filtreleme, kayıt oluşturma,
  düzenleme, detay görüntüleme ve rol kontrollerini test et.

Hocanın kullandığı tekniklere öncelik ver:
- WebDriver, ChromeDriver, By.id, By.name, By.xpath
- findElement, findElements, click, sendKeys, clear
- getText, isDisplayed, isEnabled, isSelected, size
- WebDriverWait, ExpectedConditions
- assertEquals, assertTrue, assertFalse, assertNotNull

Testleri sade, anlaşılır ve Türkçe metot isimleriyle yaz.
Gereksiz tekrar ve sabit bekleme ekleme.
İzole PostgreSQL ve gerçek Chrome kullan.
FAST/FULL paralel Selenium mimarisini koru.
Birleşik JaCoCo, Quality Dashboard ve CI eşiklerini güncelle.
PDD, README ve izlenebilirlik kayıtlarını güncelle.

310 Unit, 103 Integration, 82 Python testini koru.
AI Agent ve deploy altyapısını değiştirme.
Docker'ı kapatma. Git ve Jenkins build işlemi yapma.
Minimum token kullan.
```
