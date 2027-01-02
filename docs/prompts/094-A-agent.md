```text
PDD-094-A: AI Agent güncel kapsam ve final doğrulaması.

- 310 Unit, 103 Integration, 50 Selenium ve 82 Python
  testini koru.
- Son Jenkins build'ini ve güncel JaCoCo raporunu incele.
- Eski test referanslarını temizle, güncel test envanteri
  ve gereksinim eşlemelerini doğrula.
- Gerçek test eksikliklerini izlenebilirlik eksikliklerinden ayır.
- JaCoCo üzerinden kapsanmayan iş kurallarını belirle.
- Groq ile mükerrer olmayan 1–3 sade JUnit testi üret.
- Üretilen testleri Docker izolasyonunda çalıştır.
- Assertion, derleme ve mutasyon doğrulaması yap.
- Başarılı testleri panelde ön izlemeye sun.
- Kalıcı ekleme için kullanıcı onayı iste.
- PDD-092-E kapsamında eklenen UygunlukKarariTest'in
  sonraki Jenkins build'inde çalıştığını kanıtla.
- Otomatik GitHub PR mekanizmasının durumunu incele;
  onaysız PR açma.
- AI Agent panelindeki test sayıları, JaCoCo, token
  tüketimi ve hata hafızasının güncelliğini doğrula.

Groq maksimum 3 çağrı. Mevcut güvenlik kurallarını,
Quality Gate ve deploy altyapısını koru.
PDD, README ve izlenebilirliği güncelle.
Git push, tam Jenkins build ve deploy yapma.
Docker'ı kapatma. Minimum token kullan.
```
