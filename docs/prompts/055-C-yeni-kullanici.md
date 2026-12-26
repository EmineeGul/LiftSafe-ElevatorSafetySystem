PDD-055-B/C: Mevcut kullanıcı, şirket, rol ve teknik personel altyapısını incele. Yeni Kullanıcı Ekle ekranı için gerçek backend API ve frontend entegrasyonunu geliştir.

- Yalnızca SIRKET_ADMIN kendi şirketine kullanıcı oluşturabilsin. Şirket bilgisi oturumdan alınsın.
- E-posta backend tarafından otomatik üretilsin: ad/soyad baş harfleri + nokta + normalize şirket adı + @gmail.com. Örnek: [eg.yazilim@gmail.com](mailto:eg.yazilim@gmail.com).
- E-posta çakışmalarında 2, 3... ekleyerek benzersizlik sağla. Eşzamanlı kayıtları güvenli yönet.
- Kullanıcı numarası otomatik oluşturulsun.
- Mevcut roller, gerçek yetki matrisi, departman ve teknik personel bilgileri API'ye bağlansın. SUPER_ADMIN atanamasın.
- Parola BCrypt ile saklansın. İlk girişte zorunlu parola değişikliği varsayılan etkin olsun.
- Kullanıcı oluşturma ve rol atama işlem geçmişine kaydedilsin. Parola ve token loglanmasın.
- Gerekirse V23 migration hazırla; uygulama.
- Mevcut mimariyi koru, mükerrer altyapı oluşturma. Fotoğraf, belge ve nihai kayıt akışını sonraki aşamaya bırak.

Backend compile ve frontend build birer kez çalıştır. PDD-B/C kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
