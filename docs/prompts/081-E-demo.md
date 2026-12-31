PDD-081-E:

- Docker kapanma ve Windows uyku kayıtlarını incele.
- Onayımla Docker'ı başlat, Jenkins SYSTEM erişimini doğrula.
- \#76 green sürümünü veri kaybı olmadan 8185 üzerinde tekrar erişilebilir yap.
- AI Agent panelini 8501 üzerinde başlat.
- UAC onayıyla #76 SYSTEM SQLite kayıtlarını doğrula.
- check_74.py kontrolünü sabit build numarasına bağımlı olmaktan çıkar; son başarılı dağıtımı dinamik doğrulasın.
- Docker, Jenkins, aktif dağıtım ve AI Agent için tek komutlu demonstrasyon hazırlık betiği oluştur.
- Windows uyku ve Docker otomatik başlangıç ayarlarını incele; değişiklik öncesi onay iste.
- 8185, 8501 ve 8080 erişimini doğrula.
- Final raporunu ve demonstrasyon rehberini güncelle.

Mevcut 738 testi, verileri, SHA ve güvenlik eşiklerini koru. Yeni Jenkins build, Groq, yeni sürüm deploy, commit ve push yapma. Minimum token kullan.
