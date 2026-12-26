PDD-056-D/E: Kullanıcı Detay Sayfasının kalan dört sekmesini ve sağ panelini gerçek API verileriyle tamamla.

- Rol ve Erişim Yetkileri: Mevcut rol, şirket kapsamı ve salt okunur gerçek yetki matrisi.
- Belgeler ve Yeterlilikler: Uzmanlıklar, deneyim, çalışma bölgesi, belge türü, geçerlilik tarihi, doğrulama durumu, güvenli ön izleme ve indirme.
- Hesap ve Güvenlik: Son başarılı/başarısız giriş, parola değişiklik tarihi, ilk giriş, hesap ve kilit durumu.
- İşlem Geçmişi: Kullanıcı hareketleri, görev işlemleri, hesap ve rol değişiklikleri; tarih sıralaması ve filtreleme.
- Sağ panelde teknik yeterlilik özeti, son hareketler ve yönetici notlarını gerçek verilere bağla. Yetkili yöneticinin not eklemesini sağla.
- Belge yüklenmesini otomatik doğrulama olarak kabul etme. Eksik kayıtları uydurma.
- Şirket izolasyonu ve SIRKET_ADMIN yetkisini backend'de uygula. Parola, hash ve token gösterme.
- Mevcut altyapıyı tekrar kullan. Gerekirse V25 migration hazırla, uygulama.
- Kullanıcı düzenleme ve ayrı rol yönetimi ekranı oluşturma. Ek işlem menüsünü F aşamasına bırak.

Backend compile ve frontend build birer kez çalıştır. PDD-D/E kayıtlarını ayrı güncelle. Test, migration uygulama, sunucu ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
