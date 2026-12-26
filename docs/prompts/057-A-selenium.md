AGENTS.md ve mevcut test altyapısını incele. PDD-057-A kapsamında Java, Selenium WebDriver, JUnit 5 ve Chrome ile E2E test altyapısını kur.

- Mevcut Maven yapısını kullan. Selenium testlerini birim ve entegrasyon testlerinden ayır.
- Headless Chrome, explicit wait, Page Object Model ve izole test verisi kullan. Gereksiz Thread.sleep kullanma.
- Başarılı/başarısız giriş, oturum kapatma, yetkisiz sayfa erişimi ve zorunlu parola değişikliği senaryolarını yaz.
- Ana DB'ye dokunma. Test bilgilerini kaynak koda gömme.
- Mevcut 447 birim ve 46 entegrasyon testini koru.
- JaCoCo HTML/XML rapor altyapısını incele; mevcut yapılandırmayı bozma. Eksikleri raporla.
- Yalnızca yeni Selenium testlerini çalıştır. Başlattığın geçici süreçleri kapat.
- PDD, README ve izlenebilirliği güncelle.

Jenkins değişikliği, AI Agent, Excel, deploy ve Git işlemi yapma. Minimum token kullan, kısa PASS/FAIL raporu ver.
