# PDD-057-C1 · 29.12.2026

[Özgün prompt](../prompts/057-C1-selenium.md) · [Senaryo eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md) · [Çalıştırma](../../README.md)

GirisE2E içindeki önceki 10 senaryo korundu. GirisPage ve explicit wait ile 5 güvenlik ve 5 asansör senaryosu eklendi. Her test ayrı Chrome oturumu ve benzersiz hesap kullandı. Her koşuda yeni PostgreSQL 17 kümesine 42 migration uygulandı. Chrome 159, React/Vite (5175) üzerinden Spring Boot'a (8085) gerçek HTTP istekleri gönderdi.

JWT ömrü yalnız E2E profilinde 15 saniye. Süre dolumu, liste ve detay arasında gezinirken alınan 401 ve giriş ekranıyla doğrulanır. Rol testi teknisyenin doğrudan düzenleme bağlantısını, şirket testi başka şirkete ait kaydın 404 yanıtını denetler.

Profilde “Parola değiştir” devre dışı. 15. senaryo girişte geçici parolanın yeniden kullanımını reddedip farklı bir parolayla oturum açılmasını sınar. İsteğe bağlı profil değişikliği kapsam dışı kaldı.

İlk koşuda 18/20 geçti. Liste satırında ad gösterilmediği için oluşturma sonrasında detay başlığı denetlendi. Arşiv düğmesi için önce İşlemler menüsü açıldı.

Son koşuda 20/20 geçti. JUnit XML içinde hata, başarısızlık ve atlama yok. Dashboard toplamı 625 oldu. Önceki 487 birim ve 118 entegrasyon sonucu korundu. Kapsam yeniden ölçülmedi. Kaynağı bulunmayan eski Pdd044MigrationTest XML'i toplam dışında kaldı.

Spring Boot/Vite süreçleri ilk koşuda 62032/54568, ikinci koşuda 59764/91804 idi. İki koşunun sunucuları, izlenen alt süreçleri ve geçici PostgreSQL kümeleri kapandı. 8085 ve 5175 boş. Proje önbelleğinde Vite komut kilidi kalmadı.

[JUnit XML](../../backend/target/surefire-reports/TEST-com.liftsafe.e2e.GirisE2E.xml) · [Quality Dashboard](../../backend/target/site/quality-dashboard/index.html)
