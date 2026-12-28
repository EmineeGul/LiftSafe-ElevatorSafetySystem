# PDD-066-D — Denetim kaynakları

[Özgün ortak prompt](../prompts/066-D-denetim-kaynaklari.md) · 2026-12-28

V41, V40 kaynaklarını, V25 denetim planlarını, asansör silme ve tamamlanmış müdahale kayıtlarını kullanır. Yeni karar, uygunluk ve rol değişikliklerini tetikleyiciler izler. Yönetici ve hedef hesap hareketleri tekilleştirilir. Abonelik görüntüleri aynı şirket ve PostgreSQL işlemindeki yönetim kaydıyla eşleştirilir. Önceden tutulmayan kararlar eklenmez.

Kilitler mevcut hesap geçmişine yazılır. Giriş hataları, erişim retleri ve başarısız yazma istekleri ayrı işlemde kaydedilir. Manuel çıkış bildirimi hesap ve oturum başlangıcına göre tekilleştirilir. İstemci bildirimi ulaşmazsa çıkış kaydı oluşmaz. Kimliği belirlenemeyen aktörler boş kalır. Ham istek, IP, parola ve finansal tutarlar merkezi görünüme alınmaz.

B/C ad çakışması giderildi. Şirketin DenetimServisi ve DenetimController kaynakları yerel JaCoCo kaynağından geri alındı. Merkezi API ayrı sınıflara taşındı. Maven compile başarılı. V41 uygulanmadı. SQL, yetkilendirme ve geri alma davranışı çalıştırılarak doğrulanmadı.
