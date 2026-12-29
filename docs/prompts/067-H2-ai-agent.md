PDD-067-H2: AI Agent uçtan uca eksik test ve hata tespiti demonstrasyonunu tamamla.

- PDD-068 sonrası güncel 635 test kaydını ve gereksinim envanterini yeniden analiz et.
- Mevcut 5 AI senaryosunu ve SQLite hata hafızasını koru.
- AI Agent mevcut testlerle mükerrer olmayan, eksik bir gereksinimi otomatik tespit etsin.
- Groq ile dinamik test senaryosu üretsin ve izole uygulamada çalıştırsın.
- Geçici kaynak kopyasında ilgili iş kuralını kontrollü boz. Aynı senaryoyla gerçek FAIL elde et.
- Groq hata kayıtlarını analiz ederek kök neden ve çözüm önerisi üretsin.
- Quality Gate FAIL durumunu ve tekrarlanan hatanın SQLite'ta mükerrer kayıt oluşturmadığını doğrula.
- Geçici hatayı geri al; aynı senaryoda PASS ve RESOLVED durumunu doğrula.
- Demonstrasyon sonuçlarını normal sonuçlardan ayrı HTML/JSON raporunda göster.
- Tek komutla analiz, senaryo üretimi, yürütme ve raporlama akışını doğrula. Gerçek komutu README'ye yaz.
- Maksimum 3 Groq çağrısı, çağrı başına 2500 token kullan.
- PDD-H2 raporu, indeks ve izlenebilirlik kayıtlarını güncelle.

Ana uygulama kodunu, gerçek DB'yi ve mevcut test raporlarını değiştirme. Sahte PASS/FAIL üretme. Jenkins, deploy ve Git işlemi yapma. Geçici süreçleri temizle. Minimum token kullan, kısa sonuç raporu ver.
