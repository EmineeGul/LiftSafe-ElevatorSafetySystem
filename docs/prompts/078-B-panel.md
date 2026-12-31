PDD-078-B token sınırı nedeniyle yarıda kesildi.



Önce git status, git diff, değişen dosyalar ve PDD kayıtlarından mevcut durumu belirle. Tamamlanan işleri tekrarlama veya geri alma.



Önceki PDD-078-B hedefleri:

- Tıklanabilir gereksinim detayları, Türkçe açıklamalar, mevcut testler ve eksiklik gerekçeleri.
- Gerçek test eksikliği ile kanıt eksikliğinin ayrılması.
- Gereksinim bazlı AI test üretimi, ön izleme, izole çalıştırma, mutasyon ve kullanıcı onaylı kaynak koduna ekleme.
- Arama, filtreler ve Türkçe etiketler.
- Jenkins #71 container_execution kök neden analizi.

Her maddeyi PASS/PARTIAL/MISSING olarak belirle ve yalnız eksik kalanları tamamla.



Mevcut ajanı, güvenliği, Quality Gate'i ve Groq bütçesini koru. Paneli 8501 portunda Chrome ile doğrula ve açık bırak. PDD raporu, README ve izlenebilirlik kayıtlarını güncelle.



Groq çağrısı, tam Jenkins build, deploy, commit ve push yapma. Ana uygulamaya ve veritabanına dokunma. Minimum token kullan.
