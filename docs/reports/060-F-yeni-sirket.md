# PDD-060-F · CLOSED · 2026-12-27

[Ortak kurtarma promptu](../prompts/060-F-yeni-sirket.md) · [Test eşlemesi](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-060-efg)

Yerel Flyway geçmişinde V28/V29 başarılıydı. Yeniden uygulanmadı. İki şirketin de yöneticisi var. Sahipsiz kullanıcı, bilinen test hesapları veya yeni kayıt akışına ait audit, yapılandırma ve dosya satırı bulunmadı. Gerçek kayıtlar korundu. Yerel katalogda etkin paket yok. Gerçek kayıt için etkin paket gerekiyor.

Mevcut POST /api/super-admin/sirketler/yeni ve YeniSirketServisi.olustur korundu. Şirket, profil, ilk yönetici, rol, abonelik, kotalar, belge ve denetim kaydı aynı işlemde doğrulandı. Tekrar isteği, vergi numarası çakışması ve geçersiz belgeyle geri alma testleri geçti. Geçerli belge içeriğini aynı şirketin kota ve aboneliğiyle eşleştiren entegrasyon testi eklendi.
