# PDD-068-B · Merkezi kullanıcı API’leri

[Özgün prompt](../prompts/068-B-merkezi-kullanicilar.md) · 2026-12-29 · Backend compile PASS

PlatformKullaniciController ve PlatformKullaniciServisi mevcut SUPER_ADMIN yol kuralını ve PlatformSirketServisi.yetki kontrolünü kullanır. Şirket Admini kapsamı değişmedi. Mevcut V42 şeması yeterli. Migration hazırlanmadı, veritabanına bağlanılmadı.

| /api/super-admin/kullanicilar | Kapsam |
|---|---|
| POST /liste | Gövdede arama ve filtreler, izinli sıralama, toplam ve sayfalama |
| GET /istatistik | Sekiz KPI, İstanbul saatine göre altı ay, rol atamaları, filtre seçenekleri, merkezi denetim olayları |
| GET /{id}/fotograf | Yetkili JPEG veya PNG, önbelleğe alma kapalı |
| POST /aktar/{bicim} | Aynı filtre ve sıra ile tüm eşleşmeler, CSV, XLSX veya PDF, hesap hareketi |

E-posta maskeli. Parola, JWT, oturum anahtarı ve ham denetim içeriği yanıt alanlarında yok. Aktiflik ve geçici kilit ayrı ölçülür. Bir hesap birden fazla rol taşıyabilir. Maven çevrimdışı derlemesi geçti. SQL, HTTP, yetki ve dosya çıktıları çalışma zamanında sınanmadı.
