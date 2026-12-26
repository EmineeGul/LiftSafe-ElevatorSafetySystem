# PDD-051-B · Kullanıcı Yönetimi API

[Özgün prompt](../prompts/051-B-kullanici-api.md) · 26.12.2026

GET /api/sirket-admin/kullanicilar yalnızca SIRKET_ADMIN rolüne açıktır. Servis şirketi oturumdan alır. SUPER_ADMIN kayıtları hariçtir. Yanıtlar parola, parola özeti veya token içermez.

- Liste parametreleri arama, rol, departman, unvan, hesap (AKTIF/PASIF), degisimGerekli, girisKaydiYok, sonGirisBaslangic, sonGirisBitis, gorev, sayfa (1 tabanlı), boyut (5/10/20/50, varsayılan 10). Tarihler İstanbul gününe göre iki uç dahil. Hesap, güvenlik ve görev ayrı alanlardır.
- /istatistikler kullanıcıları tekil, rolleri üyelik bazında sayar. Son giriş kaydı olmayanlar ayrı tutulur. Uzun süreli hareketsizlik eşiği 30 gün seçildi.
- /gorev-durumu aktif teknisyenleri sayar. Açık işler bakım, arıza ve denetimi içerir. PLANLI bekleyen işleri de kapsar. Devam eden işler ayrıca sayılır. Birden fazla işteki teknisyen tür bazında birden çok grupta görünebilir. Liste görev değerleri GOREVSIZ, PLANLI, BAKIM, ARIZA, DENETIM ve BIRDEN_FAZLA.

Tek backend compile başarılı. Mevcut V20 ve V21 alanları kullanıldı. Yeni migration gerekmedi. Frontend, sunucu, test ve Git işlemi yapılmadı. SQL çalışma zamanında doğrulanmadı. C aşamasına geçilmedi.
