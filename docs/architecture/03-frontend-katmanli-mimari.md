# Frontend katmanları

PDD-006, 011, 012, 014, 018, 020 · [src](../../frontend/src) içinde main.jsx, pages/GirisSayfasi bileşenini açar. Oturum React durumunda tutulur ve bileşenlere aktarılır. context klasöründe etkin bir sağlayıcı saptanmadı. layouts/SirketAdminLayout, components altındaki Header ve Sidebar ile paneli kurar. routes/sirketAdminMenusu.js menü hedeflerini tanımlar. Detay ve düzenleme için #/asansorler/{id} ve /duzenle eki işlenir.

hooks altında useAsansorVerisi listeyi, useAsansorFormu formu, useAsansorKaydet kaydı yönetir. services HTTP çağrılarını, utils alan doğrulama ve tarih işlemlerini, styles CSS dosyalarını, assets görselleri toplar.
