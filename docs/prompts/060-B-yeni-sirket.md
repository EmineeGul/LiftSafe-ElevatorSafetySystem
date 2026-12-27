PDD-060-B/C: Yeni Şirket Oluştur ekranının backend altyapısını ve şirket/ilk yönetici form entegrasyonunu geliştir.

- Mevcut şirket, kullanıcı, SUPER_ADMIN ve Audit Log altyapısını tekrar kullan.
- Yalnızca SUPER_ADMIN erişebilsin. Backend yetkilendirmesi zorunlu olsun.
- Şirket genel bilgileri, adres, iletişim ve sektörel bilgiler için DTO, servis ve API oluştur.
- Benzersiz şirket kodunu backend'de otomatik üret. Vergi numarası, zorunlu alanlar ve mükerrer kayıt kontrollerini uygula.
- İlk yönetici rolü sabit SIRKET_ADMIN olsun. Başka rol atanamasın.
- Yönetici e-postasını ad ve soyad baş harfleri + şirket kısa adı kuralıyla üret ([eg.yazilim@gmail.com](mailto:eg.yazilim@gmail.com)). Türkçe karakter dönüşümü ve benzersizlik kontrolü yap.
- Güvenli geçici parola, BCrypt ve ilk girişte zorunlu parola değişikliği için mevcut altyapıyı kullan.
- Şirket ve ilk yönetici kaydını atomik transaction mantığıyla tasarla. Başarısız işlemde yarım kayıt kalmasın.
- Form alanlarını, dinamik ön izlemeyi ve doğrulama kontrollerini gerçek API'ye bağla.
- Gerekirse V28 migration hazırla, uygulama.
- Abonelik, kota, finans, belge yükleme ve nihai kayıt işlemini sonraki aşamalara bırak.

Mevcut Stitch tasarımını ve mimariyi koru. Backend compile ve frontend build birer kez çalıştır. PDD-B/C kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
