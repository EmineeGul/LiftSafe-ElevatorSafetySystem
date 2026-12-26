# LiftSafe – Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi

LiftSafe, asansörlerin bakım kayıtları, arıza geçmişleri ve güvenlik kontrol listeleri üzerinden kullanım uygunluğunun değerlendirilmesini amaçlayan web tabanlı bir uygulamadır. Proje, yazılım test otomasyonu ve CI/CD süreçleri odaklı geliştirilecektir.

Jenkins CI/CD entegrasyonu ve otomatik tetikleme için GitHub webhook’u yapılandırıldı.

Şirket yönetiminin Güvenlik ve Operasyon menüsünde Asansörler, Bakım Yönetimi, Arıza Yönetimi ve Güvenlik Denetimleri bulunur. Dashboard takvimleri ve asansör detayındaki uygunluk değerlendirmesi korunur. [PDD-048](docs/reports/048-menu-temizligi-raporu.md)

Yönetim menüsünde Kullanıcı Yönetimi ve Ayarlar bulunur. Raporlar menüsü ve ona yönlendiren Dashboard kısayolu kaldırıldı. Diğer ekranların rapor, PDF, Excel ve belge işlevleri korundu. [PDD-052](docs/reports/052-raporlar-menusu-raporu.md)

## PDD-054 entegrasyon testleri

Windows üzerinde JDK 17, Maven ve PostgreSQL 17 araçları gerekir. PostgreSQL farklı konumdaysa `PG_BIN` değişkenine bin dizinini verin. Proje kökünde çalıştırın.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File backend/integration.ps1
```

Betik geçici bir dizinde rastgele port ve parola ile yalnızca localhost üzerinde PostgreSQL başlatır. Flyway ve MockMvc testlerinden sonra kümeyi kapatır ve dizini temizler. Jenkins aynı komutu birim testlerinden sonra, paketlemeden önce çalıştırır. Hata, atlanan test veya 30 altı senaryo sonraki aşamaları engeller. [Sonuçlar](docs/reports/054-entegrasyon.md)

## PDD-055 · Yeni Kullanıcı Ekle

V23 ve V24 ile şirket yöneticisi Kullanıcı Yönetimi → Yeni Kullanıcı Ekle yolundan kendi şirketine kullanıcı ekleyebilir. Ön izleme e-posta adresini ayırmaz. Kayıt sırasında çakışan adresler 2, 3… eki alır. Başarı mesajı kesin adresi ve kullanıcı numarasını gösterir. Aynı formun yeniden gönderimi aynı kullanıcıya döner.

Fotoğraf için JPEG/PNG, teknisyen belgeleri için ayrıca PDF kabul edilir. Dosya başına 5 MB ve en fazla beş belge yüklenebilir. İlk girişte değişim etkinse yeni parola belirlenene kadar oturum açılmaz. [Doğrulama raporu](docs/reports/055-F-dogrulama.md)
