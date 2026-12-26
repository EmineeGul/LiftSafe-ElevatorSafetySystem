# PDD-049-E-2 · Ayarlar menüsü

[Özgün prompt](../prompts/049-E-2-ayar-menusu.md) · 26.12.2026

Şirket yöneticisinin profil yanıtına kendi şirketinin iletişim ve kayıt bilgileri eklendi. Mevcut bakım ve denetim API’leri üzerinden asansör ve türe göre şablon, kategori ve madde inceleme eklendi. Sistem kartı arayüz sürümünü, tarayıcı saat dilimini ve varsa arşiv saklama süresini gösterir. Üç bölüm salt okunur ve mevcut kaydırma menüsüne bağlıdır.

Oturum Yönetimi, Bakım Ayarları, Arıza Ayarları, Güvenlik Denetimi Ayarları, Rapor ve Belge Ayarları, Veri Yönetimi, Erişim ve Güvenlik Ayarları ve işlevsiz Yardım ve Destek kartı kaldırıldı.

Tek Maven compile başarılı. Maven sınıfları güncel buldu, yeni alanlar javap ile doğrulandı. Tek Vite build başarılı, paket boyutu uyarısı var. Çalışma zamanı doğrulanmadı. Yeni ekran, migration, sunucu ve Git işlemi yok.
