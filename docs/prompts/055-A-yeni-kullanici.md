AGENTS.md ve mevcut PDD yapısını incele. PDD-055-A kapsamında verdiğim Stitch görseline sadık kalarak Yeni Kullanıcı Ekle ekranını oluştur.

- Kullanıcı Yönetimi ekranındaki Yeni Kullanıcı butonunu bağla.
- Mevcut navigasyon, bileşenler ve %70/%30 responsive düzen korunsun.
- Profil fotoğrafı, kişisel bilgiler, şirket/görev bilgileri, rol kartları, koşullu teknik personel bilgileri, yetki matrisi, hesap güvenliği, bildirim tercihleri ve açıklamalar oluşturulsun.
- Sağ panelde dinamik kullanıcı ön izlemesi, şirket bilgileri, rol/yetki özeti, güvenlik özeti ve kayıt kontrolleri bulunsun.
- E-posta otomatik oluşturulsun: adın ilk harfi + soyadın ilk harfi + nokta + şirket adı + @gmail.com.
- Örnek: Emine Gül, Yazılım → [eg.yazilim@gmail.com](mailto:eg.yazilim@gmail.com).
- Türkçe karakterleri dönüştür, boşlukları ve özel karakterleri kaldır, küçük harf kullan. E-posta salt okunur olsun.
- Şirket bilgisi oturumdaki şirketten alınsın ve değiştirilemesin.
- Yalnızca mevcut gerçek roller ve yetkiler kullanılsın. SUPER_ADMIN gösterilmesin. Kaldırılan modüller yeniden eklenmesin.
- Geçici parola, parola tekrarı, güvenli parola üretimi ve ilk girişte zorunlu parola değişikliği alanları oluşturulsun.
- Sahte veri kullanma. Backend bağlantısı olmayan kayıt işlemini aktif etme.

Bu aşamada yalnızca frontend geliştir. Backend, migration, test, sunucu ve Git işlemi yapma. Frontend build bir kez çalıştır. PDD kayıtlarını güncelle. Minimum token kullan, kısa rapor ver.
