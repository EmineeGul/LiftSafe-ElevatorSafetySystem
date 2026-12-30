# PDD-075-C · 30.12.2026 · Canlı doğrulama BLOCKED

[Özgün istek](../prompts/075-C-docker.md) · [Çalıştırma koşulları](../../ai-agent/README.md)

Docker CLI 29.4.2 kurulu. Desktop servisi durmuş, Linux Engine kanalı bulunamadı. WSLService çalışıyor. Ubuntu ve docker-desktop WSL2 üzerinde durmuş. Jenkins LocalSystem ile çalışıyor. docker-users grubunda yalnız emine listelendi. Bu bilgi LocalSystem kanal izinlerini kanıtlamaz. Engine kapalıyken hizmet hesabı erişimi doğrulanamadı. Başlatma ve imaj indirme onayı bekleniyor. Sistem ayarları değişmedi.

PDD-072 önerileri ve PDD-073 onarımları ortak review_box.py üzerinden çalışır. Ana proje bağlanmaz. Yalnız seçilmiş dosyalar salt okunur sunulur. Container UID/GID 65534, ağ ve IPC kapalı, yetenekler düşürülmüş, ortam temizlenmiş, kök dosya sistemi salt okunurdur. JDK 17 ve cgroup sınırları derleme öncesinde denetlenir. ReviewLauncher test keşfinden önce JVM izinlerini sınar. Her çalıştırmada benzersiz adla finally içinde temizlik istenir. Yerel Java yedeği kaldırıldı.

12 çevrimdışı test geçti. SQLite, öneri reddi, Gate, onarım, mutasyon kararı, Docker parametreleri ve zaman aşımı temizliği kapsandı. Docker ve JVM sonuçları birim testlerinde benzetildi. Yerel Maven kopyalama başarılı. Dört öneri ve bir onarım canlı denemesi BLOCKED:docker_or_image ile derlemeden önce durdu. Gerçek mutasyon, erişim engelleri, kaynak sınırları ve Jenkins altında çalışma henüz kanıtlanmadı.

Jenkinsfile, Dashboard, SQLite şeması, 665 uygulama testi ve 10 senaryo şablonu değişmedi. Uygulama testleri, Git, Groq, Jenkins build ve deploy çalıştırılmadı. Container veya sunucu başlatılmadı. 8085 ve 5175 boş.
