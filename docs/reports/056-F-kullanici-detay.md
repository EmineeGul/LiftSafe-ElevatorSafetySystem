# [PDD-056-F](../prompts/056-F-kullanici-detay.md) · Kullanıcı işlemleri

Şirket yöneticisi mevcut hesap durumu API’sini, salt okunur yetki matrisini ve işlem geçmişini kullanır. Aktif teknisyen için mevcut bakım planlama formu personel seçili açılır. Atama form kaydedildiğinde yapılır. Başka kullanıcıyı düzenleme ve rol yönetimi altyapısı bulunmadığı için bu seçenekler pasiftir.

Mevcut kullanıcı yönetimi servisine iki POST işlemi eklendi. Geçici parola yalnızca istekte alınır ve BCrypt ile saklanır. Her iki işlem sonraki girişte değişiklik gerektirir. Hesap durumu değişimi ve parola işlemleri V25 oturum sürümünü artırır. Yönetici kendi hesabına müdahale edemez. Açık görev, son aktif yönetici ve şirket kontrolleri korunur.

[Doğrulama](056-G-kullanici-detay.md)
