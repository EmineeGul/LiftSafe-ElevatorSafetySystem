# PDD-068-A · Super Admin Kullanıcı Yönetimi

[Prompt ve açıklama](../prompts/068-A-super-admin-kullanicilar.md) · 2026-12-29 · Frontend derlemesi PASS

Dört Stitch görseli ve yazılı kapsam esas alındı. Mevcut SuperAdminLayout içindeki Kullanıcı Yönetimi bağlantısı etkinleştirildi. GirisSayfasi rol kontrolüne ek olarak sayfa da SUPER_ADMIN rolünü denetliyor.

| Rota | Bileşen ve kapsam |
|---|---|
| `#/super-admin/kullanicilar` | PlatformKullanicilari · 8 gösterge, şirket analizi, filtreler, sayfalama ve satır bağlantıları |
| `#/super-admin/kullanicilar/yeni` | PlatformKullaniciFormu · rol kartları, koşullu teknik alanlar ve canlı özet |
| `#/super-admin/kullanicilar/:no` | Detay · profil, 6 gösterge, 7 sekme ve hesap yönetimi |
| `#/super-admin/kullanicilar/:no/duzenle` | PlatformKullaniciFormu · salt okunur şirket ve kullanıcı numarası, gerekçe, farklar ve etki |

Şirket bağlamı isteğe bağlı `?sirket=LS-<no>` ile korunur. Platform görünümünde oturum hesabı, şirket seçildiğinde şirket detay servisindeki yöneticiler listelenir. Tüm kullanıcıları kapsayan bir servis varsayılmadı. Kota, etiket ve dağılım bileşenleri yeniden kullanıldı. Yetki matrisi rol kapsamını ön izler. Veri bulunmayan alanlar boş durum gösterir. Formlar yalnız yerel taslaktır. Kayıt, kritik işlemler ve Super Admin ataması kapalıdır.

Frontend dizininde npm.cmd run build başarılı, 165 modül. Vite ana JS paketi için 500 kB uyarısı verdi. Sunucu açılmadı, tarayıcı ve canlı API doğrulaması yapılmadı. Şirket Admini ekranları değişmedi.
