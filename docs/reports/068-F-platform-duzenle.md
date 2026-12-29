# PDD-068-F · Kullanıcı bilgilerini düzenleme

[Özgün prompt](../prompts/068-F-platform-duzenle.md) · 2026-12-29

PlatformKullaniciFormu → PlatformKullaniciController → PlatformHesapYonetimi. GET /{id}/duzenle ve POST /{id}/guncelle ile profil, roller, tercihler, fotoğraf ve ek belgeler aynı hesapta güncellenir. Eski teknik belgeler korunur. Düzenleme özeti, ayrılma uyarısı, onay ve detaya dönüş bağlandı.

Şirket ve numara güncelleme isteğinde yer almaz. Sunucu e-posta, açık görev, rol politikası ve V44 satır sürümünü denetler. Tüm kayıtlar için gerekçe ve yeniden doğrulama gerekir.

V43 korunarak V44 hazırlandı. LiftSafeIT içindeki mevcut sürüm beklentisi 44 oldu. Maven compile ve Vite build geçti. Vite paket boyutu uyarısı verdi. Migration uygulanmadı, çalışma zamanı ve test doğrulaması yapılmadı.
