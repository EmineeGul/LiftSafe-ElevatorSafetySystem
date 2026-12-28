-- Olayları taşımadan sorgula. Tetikleyicilerin abonelik durum görüntüleri ayrı sistem hareketleridir.
CREATE INDEX sirket_durum_audit_denetim ON sirket_durum_audit (zaman DESC);
CREATE INDEX sirket_olusturma_audit_denetim ON sirket_olusturma_audit (zaman DESC);
CREATE INDEX sirket_yonetim_audit_denetim ON sirket_yonetim_audit (zaman DESC);
CREATE INDEX paket_yonetim_audit_denetim ON paket_yonetim_audit (zaman DESC);
CREATE INDEX platform_ayar_audit_denetim ON platform_ayar_audit (zaman DESC);
CREATE INDEX hesap_hareketleri_denetim ON hesap_hareketleri (zaman DESC);
CREATE INDEX bakim_islem_gecmisi_denetim ON bakim_islem_gecmisi (islem_tarihi DESC);
CREATE INDEX ariza_islem_gecmisi_denetim ON ariza_islem_gecmisi (islem_tarihi DESC);
CREATE INDEX asansor_islem_gecmisi_denetim ON asansor_islem_gecmisi (islem_tarihi DESC);
CREATE INDEX hesap_sirket_zaman ON hesap_hareketleri(sirket_id,zaman DESC);
CREATE INDEX yonetim_sirket_zaman ON sirket_yonetim_audit(sirket_id,zaman DESC);

-- Serbest metin, kişisel alanlar ve parasal değerler görünümün dışında kalır.
CREATE FUNCTION denetim_degerleri(veri jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT coalesce(jsonb_object_agg(key,value),'{}'::jsonb)
 FROM jsonb_each(CASE WHEN jsonb_typeof(veri)='object' THEN veri ELSE '{}'::jsonb END)
 WHERE (key IN ('aktif','kullanici','asansor','depolama','yenile','paket_id','kullanici_limiti','asansor_limiti',
 'cpu','ram','disk','hataOrani','metrikSn','p95','gizle','logGun','olayGun','bakimModu','sirketAktif',
 'kullaniciSiniri','asansorSiniri','deneme','kilit','minimum','bakimGun','denetimGun','mudahaleSaat')
 AND jsonb_typeof(value) IN ('boolean','number'))
 OR (key='durum' AND value #>> '{}' IN ('Aktif','Deneme','Pasif','Askıya alındı','AKTIF','PASIF','DENEME',
 'ASKIDA','IPTAL','PLANLANDI','DEVAM_EDIYOR','TAMAMLANDI','IPTAL_EDILDI','MUDAHALE_BEKLIYOR',
 'MUDAHALE_EDILIYOR','COZUMLENDI','BEKLIYOR','ONAY','RET','TALEP','ISLEM','TAMAM','DOGRULANDI','REDDEDILDI'))
$$;

CREATE VIEW merkezi_denetim AS
WITH hareket(kaynak,id,zaman,sirket,kullanici,kategori,modul,islem,referans,korelasyon,gerekce,eski,yeni,sonuc) AS (
 SELECT 'AYR',surum,zaman,NULL::bigint,yonetici,'Sistem','Platform ayarları','Ayar değişikliği',
 'Sürüm '||surum,NULL::uuid,gerekce,eski,yeni,'Başarılı' FROM platform_ayar_audit
 UNION ALL
 SELECT 'SRK',sirket_id,zaman,sirket_id,islem_sahibi,'Şirketler','Şirket','Şirket oluşturuldu',
 'LS-'||sirket_id,NULL,NULL,NULL,NULL,'Başarılı' FROM sirket_olusturma_audit
 UNION ALL
 SELECT 'DRM',id,zaman,sirket_id,islem_sahibi,'Şirketler','Şirket','Şirket durumu değişti',
 'LS-'||sirket_id,NULL,gerekce,jsonb_build_object('durum',eski_durum),jsonb_build_object('durum',yeni_durum),'Başarılı'
 FROM sirket_durum_audit
 UNION ALL
 SELECT 'PKT',id,zaman,NULL,islem_sahibi,'Abonelik','Paket',
 CASE WHEN islem IN ('Paket fiyatı güncellendi','Paket aktifleştirildi','Paket pasifleştirildi') THEN islem ELSE 'Paket değişikliği' END,
 'Paket '||paket_id,istek,gerekce,onceki,sonraki,'Başarılı' FROM paket_yonetim_audit
 UNION ALL
 SELECT 'YNT',id,zaman,sirket_id,islem_sahibi,
 CASE WHEN islem ~ '^(Fatura|Manuel ödeme|İade|Dekont)' THEN 'Finans'
      WHEN islem ~ '^(Abonelik|Paket|Kota|Özel kota|Otomatik yenileme|Talep|Değişiklik talebi)' THEN 'Abonelik'
      WHEN islem ~ '^(Yönetici|Şirket yöneticisi)' THEN 'Kullanıcılar' ELSE 'Şirketler' END,
 'Şirket yönetimi',
 CASE WHEN split_part(islem,' · ',1) IN ('Fatura iptal edildi','Fatura oluşturuldu','Fatura düzeltildi','Manuel ödeme kaydedildi',
 'Manuel ödeme doğrulandı','Manuel ödeme reddedildi','Dekont eklendi','İade talebi oluşturuldu','İade onaylandı',
 'İade işleme alındı','İade reddedildi','İade tamamlandı','Dahili not eklendi','Yönetici etkinleştirildi',
 'Yönetici pasifleştirildi','Yönetici parolası sıfırlandı','Kotalar güncellendi','Paket ve abonelik güncellendi',
 'Talep reddedildi','Paket yükseltildi','Paket düşürüldü','Özel kota tanımlandı','Abonelik yenilendi',
 'Abonelik süresi uzatıldı','Otomatik yenileme tercihi değişti','Abonelik askıya alındı','Abonelik etkinleştirildi',
 'Abonelik iptal edildi','Değişiklik talebi oluşturuldu','Talep onaylandı') THEN split_part(islem,' · ',1)
 WHEN islem LIKE 'Şirket yöneticisi eklendi%' THEN 'Şirket yöneticisi eklendi' ELSE 'Yönetim işlemi' END,
 coalesce(substring(islem from '((?:FTR|ODM|TLP)-[0-9]+)$'),'LS-'||sirket_id),istek,gerekce,onceki,sonraki,
 CASE WHEN islem LIKE '%iptal edildi%' THEN 'İptal edildi' ELSE 'Başarılı' END FROM sirket_yonetim_audit
 UNION ALL
 SELECT 'ABN',id,zaman,sirket_id,NULL,'Abonelik','Abonelik tetikleyicisi','Durum görüntüsü',
 'ABN-'||abonelik_no,NULL,NULL,NULL,jsonb_build_object('durum',durum,'yenile',yenile),'Başarılı'
 FROM abonelik_gecmisi WHERE olay<>'BAZ'
 UNION ALL
 SELECT 'HSP',id,zaman,sirket_id,kullanici_id,
 CASE WHEN islem LIKE '%giriş' OR islem LIKE 'Parola %' THEN 'Oturumlar'
 WHEN islem LIKE '%Roller atandı%' OR islem LIKE 'Rol %' THEN 'Rol ve yetki' ELSE 'Kullanıcılar' END,
 'Hesap',CASE WHEN islem IN ('Başarılı giriş','Başarısız giriş','Engellenen giriş','Parola değiştirildi',
 'Fotoğraf kaldırıldı','Fotoğraf güncellendi','Profil güncellendi','Kullanıcı tercihleri güncellendi',
 'Bildirim tercihleri güncellendi') THEN islem
 WHEN islem LIKE '%Roller atandı%' THEN 'Rol ataması' WHEN islem LIKE 'Rol %' THEN 'Rol değişikliği'
 WHEN islem LIKE 'Kullanıcı listesi dışa%' THEN 'Kullanıcı listesi dışa aktarıldı' ELSE 'Hesap işlemi' END,
 'Hesap '||kullanici_id,NULL,NULL,NULL,NULL,
 CASE islem WHEN 'Başarısız giriş' THEN 'Başarısız' WHEN 'Engellenen giriş' THEN 'Engellendi' ELSE 'Başarılı' END
 FROM hesap_hareketleri
 UNION ALL
 SELECT 'ASN',g.id,g.islem_tarihi,a.sirket_id,g.kullanici_id,'Teknik operasyon','Asansör',
 CASE WHEN g.islem_turu IN ('Asansör arşivlendi','Asansör geri yüklendi','Asansör oluşturuldu','Asansör güncellendi')
 THEN g.islem_turu ELSE 'Asansör işlemi' END,'Asansör '||a.id,NULL,NULL,NULL,NULL,'Başarılı'
 FROM asansor_islem_gecmisi g JOIN asansorler a ON a.id=g.asansor_id
 JOIN kullanicilar k ON k.id=g.kullanici_id AND k.sirket_id=a.sirket_id
 UNION ALL
 SELECT 'BKM',id,islem_tarihi,sirket_id,kullanici_id,'Teknik operasyon','Bakım',
 CASE islem_turu WHEN 'OLUSTURMA' THEN 'Oluşturma' WHEN 'GUNCELLEME' THEN 'Güncelleme'
 WHEN 'PERSONEL_DEGISIKLIGI' THEN 'Personel değişikliği' WHEN 'KANIT_YUKLENDI' THEN 'Kanıt yüklendi'
 WHEN 'KANIT_KALDIRILDI' THEN 'Kanıt kaldırıldı' ELSE 'Bakım işlemi' END,
 'Bakım '||bakim_id,NULL,NULL,jsonb_build_object('durum',onceki_durum),jsonb_build_object('durum',yeni_durum),
 CASE WHEN yeni_durum='IPTAL_EDILDI' AND onceki_durum IS DISTINCT FROM yeni_durum THEN 'İptal edildi' ELSE 'Başarılı' END
 FROM bakim_islem_gecmisi
 UNION ALL
 SELECT 'ARZ',id,islem_tarihi,sirket_id,kullanici_id,'Teknik operasyon','Arıza',
 CASE islem_turu WHEN 'OLUSTURMA' THEN 'Oluşturma' WHEN 'GUNCELLEME' THEN 'Güncelleme'
 WHEN 'PERSONEL_DEGISIKLIGI' THEN 'Personel değişikliği' WHEN 'KANIT_YUKLENDI' THEN 'Kanıt yüklendi'
 WHEN 'KANIT_KALDIRILDI' THEN 'Kanıt kaldırıldı' ELSE 'Arıza işlemi' END,
 'Arıza '||ariza_id,NULL,NULL,jsonb_build_object('durum',onceki_durum),jsonb_build_object('durum',yeni_durum),
 CASE WHEN yeni_durum='IPTAL_EDILDI' AND onceki_durum IS DISTINCT FROM yeni_durum THEN 'İptal edildi' ELSE 'Başarılı' END
 FROM ariza_islem_gecmisi
)
SELECT kaynak||'-'||id AS no,id,kaynak,zaman,sirket,kullanici,kategori,modul,islem,referans,korelasyon,sonuc,
 CASE WHEN kaynak='ABN' THEN 'Sistem' ELSE 'Kullanıcı' END AS tur,
 CASE WHEN sonuc='Engellendi' OR kategori='Rol ve yetki' OR kaynak='DRM' THEN 'Kritik'
 WHEN sonuc<>'Başarılı' OR kategori IN ('Finans','Sistem') THEN 'Yüksek' ELSE 'Normal' END AS onem,
 CASE WHEN gerekce IN ('Platform düzenlemesi','Güvenlik iyileştirmesi','Operasyon gereksinimi','Uyumluluk')
 THEN gerekce WHEN gerekce IS NOT NULL THEN 'Serbest metin gizlendi' END AS gerekce,
 denetim_degerleri(eski) AS eski,denetim_degerleri(yeni) AS yeni FROM hareket;
