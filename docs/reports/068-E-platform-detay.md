# PDD-068-E · Kullanıcı detayı

[Özgün prompt](../prompts/068-E-platform-detay.md) · 2026-12-29 · Derleme PASS

GET /api/super-admin/kullanicilar/{id} ve /{id}/belgeler/{belge} mevcut SUPER_ADMIN kontrolünü ve merkezi kullanıcı kapsamını kullanır. Şirket kimliği hedef kayıttan belirlenir. E-posta, telefon, doğum tarihi, sertifika ve belge adı sınırlı gösterilir. Gizli kimlik doğrulama verileri ve ham denetim içeriği döndürülmez.

PlatformKullanicilari profil, altı gösterge, yedi sekme, son 30 oturum olayı ve son 50 denetim olayını gösterir. Görev bağlantıları aynı kullanıcının görev sekmesinde açılır. PDF ön izlemesi ilk sayfanın PNG görüntüsüdür. Şirket, kullanıcı ve belge eşleşmesi aranır. F/G işlemleri kapalıdır.

Backend compile ve frontend build geçti. Vite 166 modül işledi ve ana paketin 500 kB sınırını aştığını bildirdi. Yeni test, sunucu veya canlı API doğrulaması yapılmadı.
