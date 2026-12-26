# PDD-051-E · Hesap durumu ve denetim geçmişi

[Özgün ortak prompt](../prompts/051-E-hesap-durumu.md) · 26.12.2026

Satır menüsünde onaylı etkinleştirme ve pasifleştirme eklendi. PATCH /api/sirket-admin/kullanicilar/{id}/hesap yalnızca hesap alanını kabul eder. İşlemi yapan ve hedef aynı şirkette kilitlenir. Kendi hesabı, platform hesapları ve son aktif yönetici korunur. Bekleyen veya süren bakım, arıza ve denetim işi varsa pasifleştirme engellenir. Başarılı değişiklik iki hesabın geçmişine aynı işlemde yazılır. Silme ve rol değişikliği yok. Desteklenmeyen işlemler pasif.

D/E toplamında tek Maven compile başarılı. Maven sınıfları güncel buldu, yeni yöntemler javap ile doğrulandı. Tek Vite build başarılı, paket boyutu uyarısı var. Sunucu, test ve Git işlemi yapılmadı. Çalışma zamanı doğrulanmadı. F aşamasına geçilmedi.
