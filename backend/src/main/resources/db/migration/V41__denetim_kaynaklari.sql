-- V40 kaynakları yerinde kalır. Sadece bağımsız geçmişi olmayan değişiklikler yazılır.
CREATE TABLE denetim_olayi (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
 kaynak text NOT NULL CHECK (kaynak IN ('GDN','UYG','KNT','KRR','ROL','GUV')),
 sirket bigint, kullanici bigint, hedef bigint,
 alan text CHECK (alan IN ('Oturumlar','Finans','Abonelik','Şirketler','Sistem','Kullanıcılar','Teknik operasyon')),
 olay text NOT NULL CHECK (olay IN ('Denetim planlandı','Denetim kararı','Uygunluk değişti',
 'Kontrol değerlendirmesi','Teknik karar','Rol atandı','Rol kaldırıldı','Rol değişti',
 'Başarısız giriş','Erişim reddedildi','Oturum doğrulanamadı','İşlem başarısız','İşlem engellendi')),
 eski text, yeni text,
 sonuc text NOT NULL DEFAULT 'Başarılı' CHECK (sonuc IN ('Başarılı','Başarısız','Engellendi','İptal edildi'))
);
CREATE INDEX denetim_olayi_zaman ON denetim_olayi(zaman DESC);
ALTER TABLE hesap_hareketleri ADD COLUMN cikis_baslangici timestamptz;
CREATE UNIQUE INDEX hesap_tek_cikis ON hesap_hareketleri(kullanici_id,cikis_baslangici);
CREATE INDEX denetim_olayi_sirket ON denetim_olayi(sirket,zaman DESC);
CREATE INDEX denetim_mudahale_zaman ON ariza_mudahaleleri(kayit_zamani DESC) WHERE sonuc<>'TASLAK';
CREATE INDEX denetim_asansor_silme_zaman ON asansor_silme_denetimi(silindi DESC);
CREATE TRIGGER denetim_olayi_koru BEFORE UPDATE OR DELETE OR TRUNCATE ON denetim_olayi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

CREATE FUNCTION denetim_karari() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
 kod text; ad text; kim bigint; onceki text; sonraki text;
BEGIN
 CASE TG_TABLE_NAME
 WHEN 'guvenlik_denetimleri' THEN
   kod:='GDN';
   ad:='Denetim kararı';
   onceki:=OLD.durum || CASE WHEN OLD.teknik_sonuc IN ('UYGUN','UYGUNSUZ','KOSULLU','UYGUN_DEGIL','KRITIK','YENIDEN_DENETIM') THEN ' · '||OLD.teknik_sonuc WHEN OLD.teknik_sonuc IS NULL THEN '' ELSE ' · Sonuç gizli' END;
   sonraki:=NEW.durum || CASE WHEN NEW.teknik_sonuc IN ('UYGUN','UYGUNSUZ','KOSULLU','UYGUN_DEGIL','KRITIK','YENIDEN_DENETIM') THEN ' · '||NEW.teknik_sonuc WHEN NEW.teknik_sonuc IS NULL THEN '' ELSE ' · Sonuç gizli' END;
 WHEN 'asansorler' THEN
   kod:='UYG'; ad:='Uygunluk değişti';
   IF NEW.guncelleyen_id IS DISTINCT FROM OLD.guncelleyen_id OR NEW.guncelleme_tarihi IS DISTINCT FROM OLD.guncelleme_tarihi
   THEN kim:=NEW.guncelleyen_id; END IF;
   onceki:=OLD.uygunluk; sonraki:=NEW.uygunluk;
 WHEN 'bakim_degerlendirmeleri' THEN
   kod:='KNT'; ad:='Kontrol değerlendirmesi'; kim:=NEW.kullanici_id;
   IF TG_OP='UPDATE' THEN onceki:=OLD.sonuc; END IF;
   sonraki:=NEW.sonuc;
 WHEN 'ariza_mudahaleleri' THEN
   kod:='KRR'; ad:='Teknik karar'; kim:=NEW.kullanici_id;
   onceki:=OLD.teknik_sonuc; sonraki:=NEW.teknik_sonuc;
 END CASE;
 IF onceki IS NOT DISTINCT FROM sonraki THEN
   IF kod<>'GDN' THEN RETURN NEW; END IF;
   IF OLD.teknik_sonuc IS NOT DISTINCT FROM NEW.teknik_sonuc THEN RETURN NEW; END IF;
 END IF;
 IF kim IS NOT NULL AND NOT EXISTS (SELECT 1 FROM kullanicilar WHERE id=kim AND sirket_id=NEW.sirket_id)
 THEN kim:=NULL; END IF;
 INSERT INTO denetim_olayi(kaynak,sirket,kullanici,hedef,olay,eski,yeni,sonuc)
 VALUES(kod,NEW.sirket_id,kim,NEW.id,ad,onceki,sonraki,
 CASE WHEN sonraki='IPTAL_EDILDI' THEN 'İptal edildi' ELSE 'Başarılı' END);
 RETURN NEW;
END $$;
-- Planlama V25'te zaten kayıtlıdır.
CREATE TRIGGER denetim_karar AFTER UPDATE OF durum,teknik_sonuc ON guvenlik_denetimleri
 FOR EACH ROW EXECUTE FUNCTION denetim_karari();
CREATE TRIGGER asansor_karar AFTER UPDATE OF uygunluk ON asansorler
 FOR EACH ROW EXECUTE FUNCTION denetim_karari();
CREATE TRIGGER kontrol_karar AFTER UPDATE OF sonuc ON bakim_degerlendirmeleri
 FOR EACH ROW EXECUTE FUNCTION denetim_karari();
CREATE TRIGGER kontrol_ilk AFTER INSERT ON bakim_degerlendirmeleri
 FOR EACH ROW WHEN (NEW.sonuc<>'DEGERLENDIRILMEDI') EXECUTE FUNCTION denetim_karari();
CREATE TRIGGER mudahale_karar AFTER UPDATE OF teknik_sonuc ON ariza_mudahaleleri
 FOR EACH ROW EXECUTE FUNCTION denetim_karari();

CREATE FUNCTION denetim_rol() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
 hedef_id bigint; firma bigint; eski_rol text; yeni_rol text; yapan bigint;
BEGIN
 IF TG_OP<>'INSERT' THEN
    hedef_id:=OLD.kullanici_id;
    SELECT ad INTO eski_rol FROM roller WHERE id=OLD.rol_id;
 END IF;
 IF TG_OP<>'DELETE' THEN
    hedef_id:=NEW.kullanici_id;
    SELECT ad INTO yeni_rol FROM roller WHERE id=NEW.rol_id;
 END IF;
 -- Şirket yöneticisinin ataması aynı işlemde hesap hareketine yazılmışsa tekrar üretme.
 IF TG_OP='INSERT' THEN
    IF EXISTS (SELECT 1 FROM hesap_hareketleri WHERE kullanici_id=hedef_id
        AND islem LIKE 'Roller atandı:%' AND xmin=pg_current_xact_id()::xid) THEN RETURN NULL; END IF;
    SELECT kaydeden_id INTO yapan FROM kullanicilar WHERE id=hedef_id
      AND olusturma_tarihi>=transaction_timestamp() AND xmin=pg_current_xact_id()::xid;
 END IF;
 IF eski_rol NOT IN ('SIRKET_ADMIN','SUPER_ADMIN','TEKNISYEN','DENETCI') THEN eski_rol:='Diğer'; END IF;
 IF yeni_rol NOT IN ('SIRKET_ADMIN','SUPER_ADMIN','TEKNISYEN','DENETCI') THEN yeni_rol:='Diğer'; END IF;
 IF eski_rol IS NOT DISTINCT FROM yeni_rol THEN RETURN NULL; END IF;
 SELECT sirket_id INTO firma FROM kullanicilar WHERE id=hedef_id;
 IF NOT FOUND THEN RETURN NULL; END IF;
 INSERT INTO denetim_olayi(kaynak,sirket,kullanici,hedef,olay,eski,yeni)
 VALUES('ROL',firma,yapan,hedef_id,CASE TG_OP WHEN 'DELETE' THEN 'Rol kaldırıldı' WHEN 'INSERT' THEN 'Rol atandı'
 ELSE 'Rol değişti' END,eski_rol,yeni_rol);
 RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER denetim_rol_izle AFTER INSERT OR UPDATE OR DELETE ON kullanici_rolleri
 DEFERRABLE INITIALLY DEFERRED
 FOR EACH ROW EXECUTE FUNCTION denetim_rol();

CREATE FUNCTION denetim_kilit() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 INSERT INTO hesap_hareketleri(kullanici_id,sirket_id,islem)
 SELECT id,sirket_id,CASE NEW.kapsam WHEN 'GIRIS' THEN 'Hesap kilitlendi' ELSE 'Ayar doğrulaması kilitlendi' END
 FROM kullanicilar WHERE id=NEW.kullanici_id;
 RETURN NEW;
END $$;
CREATE TRIGGER denetim_kilit_izle AFTER UPDATE OF bitis ON platform_giris_sayaci
 FOR EACH ROW WHEN (NEW.bitis IS NOT NULL AND NEW.bitis IS DISTINCT FROM OLD.bitis)
 EXECUTE FUNCTION denetim_kilit();

CREATE FUNCTION denetim_ayar_degeri(v jsonb) RETURNS jsonb LANGUAGE sql IMMUTABLE STRICT AS $$
 SELECT coalesce(jsonb_object_agg(key,value),'{}'::jsonb)
 FROM jsonb_each(CASE WHEN jsonb_typeof(v)='object' THEN v ELSE '{}'::jsonb END)
 WHERE key IN ('ilkGiris','tekRol','denemeGun','yenileme','otomatikTercih','ekGun','paketDegisimi',
 'fiyatDegisimi','ozelKota','vade','kismiOdeme','dekontZorunlu','iade','kismiIade','seriZorunlu','yaklasanBakim',
 'gecikenBakim','yeniAriza','denetim','uygunluk','sistem','dosyaMb','kotaGb','teknisyenIndirme','paket','gb','ozel')
 AND jsonb_typeof(value) IN ('number','boolean')
$$;

ALTER VIEW merkezi_denetim RENAME TO merkezi_denetim_v40;
CREATE VIEW merkezi_denetim AS
SELECT d.no,d.id,d.kaynak,d.zaman,d.sirket,d.kullanici,d.kategori,d.modul,
 CASE WHEN y.islem LIKE 'Talep uygulandı · %' THEN 'Abonelik talebi uygulandı'
      WHEN y.islem LIKE 'Yönetici etkinleştirildi #%' THEN 'Yönetici etkinleştirildi'
      WHEN y.islem LIKE 'Yönetici pasifleştirildi #%' THEN 'Yönetici pasifleştirildi'
      WHEN y.islem LIKE 'Yönetici parolası sıfırlandı #%' THEN 'Yönetici parolası sıfırlandı'
      ELSE d.islem END islem,
 coalesce(substring(y.islem from '(#[0-9]+)$'),d.referans) referans,d.korelasyon,d.sonuc,d.tur,
 CASE WHEN d.kaynak='AYR' OR d.kaynak IN ('BKM','ARZ') AND d.sonuc='İptal edildi'
 OR d.kaynak='YNT' AND (d.kategori='Kullanıcılar' OR d.sonuc='İptal edildi'
 OR d.islem IN ('İade tamamlandı','Manuel ödeme doğrulandı','Kotalar güncellendi','Özel kota tanımlandı'))
 THEN 'Kritik' ELSE d.onem END onem,d.gerekce,
 CASE WHEN d.kaynak IN ('AYR','YNT') THEN coalesce(d.eski,'{}') || coalesce(denetim_ayar_degeri(coalesce(p.eski,y.onceki)),'{}') ELSE d.eski END eski,
 CASE WHEN d.kaynak IN ('AYR','YNT') THEN coalesce(d.yeni,'{}') || coalesce(denetim_ayar_degeri(coalesce(p.yeni,y.sonraki)),'{}') ELSE d.yeni END yeni
FROM merkezi_denetim_v40 d
LEFT JOIN platform_ayar_audit p ON d.kaynak='AYR' AND d.id=p.surum
LEFT JOIN sirket_yonetim_audit y ON d.kaynak='YNT' AND d.id=y.id AND d.sirket=y.sirket_id
LEFT JOIN abonelik_gecmisi a ON d.kaynak='ABN' AND d.id=a.id AND d.sirket=a.sirket_id
WHERE d.kaynak<>'HSP' AND (d.kaynak<>'ABN' OR (
 NOT EXISTS (SELECT 1 FROM sirket_yonetim_audit m WHERE m.sirket_id=a.sirket_id AND m.xmin=a.xmin)
 AND NOT EXISTS (SELECT 1 FROM sirket_olusturma_audit c WHERE c.sirket_id=a.sirket_id AND c.xmin=a.xmin)
 AND NOT EXISTS (SELECT 1 FROM sirket_durum_audit s WHERE s.sirket_id=a.sirket_id AND s.xmin=a.xmin)))
UNION ALL
-- Yönetici ve hedef profilinde görünen aynı işlemi yalnızca hedef satırından al.
SELECT 'HSP-'||h.id,h.id,'HSP',h.zaman,h.sirket_id,
 CASE WHEN h.islem LIKE '% · Yönetici #%' THEN yon.id
 WHEN h.islem IN ('Hesap kilitlendi','Ayar doğrulaması kilitlendi','Başarısız giriş','Engellenen giriş') THEN NULL
 WHEN h.islem LIKE 'İlk şirket yöneticisi%' THEN k.kaydeden_id ELSE h.kullanici_id END,
 CASE WHEN h.islem LIKE 'Rol%' THEN 'Rol ve yetki'
 WHEN h.islem IN ('Başarılı giriş','Başarısız giriş','Engellenen giriş','Oturum kapatıldı','Hesap kilitlendi',
 'Ayar doğrulaması kilitlendi','Parola değiştirildi') THEN 'Oturumlar' ELSE 'Kullanıcılar' END,
 'Hesap',
 CASE WHEN h.islem IN ('Başarılı giriş','Başarısız giriş','Engellenen giriş','Oturum kapatıldı','Hesap kilitlendi',
 'Ayar doğrulaması kilitlendi','Parola değiştirildi','Fotoğraf kaldırıldı','Fotoğraf güncellendi','Profil güncellendi',
 'Kullanıcı tercihleri güncellendi','Bildirim tercihleri güncellendi') THEN h.islem
 WHEN h.islem LIKE 'Roller atandı%' THEN 'Rol ataması' WHEN h.islem LIKE 'Rol %' THEN 'Rol değişikliği'
 WHEN h.islem LIKE 'Kullanıcı oluşturuldu%' THEN 'Kullanıcı oluşturuldu'
 WHEN h.islem LIKE 'İlk şirket yöneticisi%' THEN 'İlk şirket yöneticisi oluşturuldu'
 WHEN h.islem LIKE 'Hesap etkinleştirildi%' THEN 'Kullanıcı etkinleştirildi'
 WHEN h.islem LIKE 'Hesap pasifleştirildi%' THEN 'Kullanıcı pasifleştirildi'
 WHEN h.islem LIKE 'Kullanıcı listesi dışa%' THEN 'Kullanıcı listesi dışa aktarıldı'
 WHEN h.islem LIKE 'Geçici parola %' OR h.islem LIKE 'Parola değişikliği %' THEN 'Kimlik bilgisi yönetimi'
 ELSE 'Hesap işlemi' END,
 'Hesap '||h.kullanici_id,NULL,
 CASE WHEN h.islem='Başarısız giriş' THEN 'Başarısız' WHEN h.islem='Engellenen giriş' THEN 'Engellendi' ELSE 'Başarılı' END,
 CASE WHEN h.islem IN ('Hesap kilitlendi','Ayar doğrulaması kilitlendi') THEN 'Sistem' ELSE 'Kullanıcı' END,
 CASE WHEN h.islem LIKE 'Rol%' OR h.islem LIKE 'Hesap %' OR h.islem IN ('Engellenen giriş','Ayar doğrulaması kilitlendi') THEN 'Kritik'
 WHEN h.islem IN ('Başarısız giriş','Parola değiştirildi') THEN 'Yüksek' ELSE 'Normal' END,NULL,
 CASE WHEN h.islem LIKE 'Hesap etkinleştirildi%' THEN '{"aktif":false}'::jsonb
 WHEN h.islem LIKE 'Hesap pasifleştirildi%' THEN '{"aktif":true}'::jsonb END,
 CASE WHEN h.islem LIKE 'Hesap etkinleştirildi%' THEN '{"aktif":true}'::jsonb
 WHEN h.islem LIKE 'Hesap pasifleştirildi%' THEN '{"aktif":false}'::jsonb
 WHEN h.islem ~ '^Roller atandı: (SIRKET_ADMIN|TEKNISYEN|DENETCI)(, (SIRKET_ADMIN|TEKNISYEN|DENETCI))* · Yönetici #[0-9]+$'
 THEN jsonb_build_object('rol',split_part(split_part(h.islem,': ',2),' · ',1)) END
FROM hesap_hareketleri h JOIN kullanicilar k ON k.id=h.kullanici_id AND k.sirket_id IS NOT DISTINCT FROM h.sirket_id
LEFT JOIN kullanicilar yon ON yon.id::text=substring(h.islem from ' · Yönetici #([0-9]+)$') AND yon.sirket_id=h.sirket_id
WHERE h.islem NOT LIKE 'Kullanıcı #%' AND h.islem NOT LIKE '% · Super Admin' AND h.islem NOT LIKE 'Denetim planlandı · %'
 AND h.islem<>'Şirket yöneticisi hesabı oluşturuldu'
 AND (h.islem<>'Parola değiştirildi' OR NOT EXISTS (
    SELECT 1 FROM hesap_hareketleri b WHERE b.kullanici_id=h.kullanici_id AND b.xmin=h.xmin
    AND (b.islem LIKE 'Geçici parola tanımlandı · Yönetici #%' OR b.islem='Yönetici parolası sıfırlandı · Super Admin')))
UNION ALL
SELECT 'PLN-'||h.id,h.id,'PLN',h.zaman,h.sirket_id,h.kullanici_id,'Teknik operasyon','Güvenlik denetimi',
 'Denetim planlandı',coalesce(substring(h.islem from '(DNT-[0-9]+)$'),'Hareket '||h.id),
 NULL,'Başarılı','Kullanıcı','Normal',NULL,NULL,NULL
FROM hesap_hareketleri h WHERE h.islem LIKE 'Denetim planlandı · %'
UNION ALL
SELECT 'SLM-'||asansor_id,asansor_id,'SLM',silindi,sirket_id,kullanici_id,'Teknik operasyon','Asansör',
 'Asansör silindi','Asansör '||asansor_id,NULL,'Başarılı','Kullanıcı','Kritik',NULL,NULL,NULL
FROM asansor_silme_denetimi
UNION ALL
SELECT 'MDH-'||id,id,'MDH',kayit_zamani,sirket_id,kullanici_id,'Teknik operasyon','Müdahale',
 CASE WHEN sonuc='BASARISIZ' THEN 'Müdahale başarısız' ELSE 'Müdahale tamamlandı' END,
 'Arıza '||ariza_id||' · Müdahale '||id,NULL,
 CASE WHEN sonuc='BASARISIZ' THEN 'Başarısız' ELSE 'Başarılı' END,'Kullanıcı',
 CASE WHEN sonuc='BASARISIZ' THEN 'Kritik' ELSE 'Yüksek' END,NULL,NULL,jsonb_build_object('durum',sonuc)
FROM ariza_mudahaleleri WHERE sonuc<>'TASLAK'
UNION ALL
SELECT kaynak||'-'||id,id,kaynak,zaman,sirket,kullanici,
 CASE kaynak WHEN 'GUV' THEN coalesce(alan,'Oturumlar') WHEN 'ROL' THEN 'Rol ve yetki' ELSE 'Teknik operasyon' END,
 CASE kaynak WHEN 'GDN' THEN 'Güvenlik denetimi' WHEN 'UYG' THEN 'Asansör uygunluğu'
 WHEN 'KNT' THEN 'Bakım kontrolü' WHEN 'KRR' THEN 'Müdahale' WHEN 'ROL' THEN 'Yetki' ELSE coalesce(alan,'Erişim') END,
 olay,CASE kaynak WHEN 'GDN' THEN 'Denetim ' WHEN 'UYG' THEN 'Asansör ' WHEN 'KNT' THEN 'Kontrol '
 WHEN 'KRR' THEN 'Müdahale ' WHEN 'ROL' THEN 'Hesap ' ELSE 'İstek ' END||coalesce(hedef,id),
 NULL,sonuc,CASE WHEN kullanici IS NULL AND kaynak<>'GUV' THEN 'Sistem' ELSE 'Kullanıcı' END,
 CASE WHEN olay IN ('Denetim planlandı','Başarısız giriş','Oturum doğrulanamadı') OR kaynak='KNT' AND yeni<>'UYGUN_DEGIL'
 THEN 'Yüksek' ELSE 'Kritik' END,NULL,
 CASE WHEN eski IS NOT NULL THEN jsonb_build_object(CASE WHEN kaynak='ROL' THEN 'rol' ELSE 'durum' END,eski) END,
 CASE WHEN yeni IS NOT NULL THEN jsonb_build_object(CASE WHEN kaynak='ROL' THEN 'rol' ELSE 'durum' END,yeni) END
FROM denetim_olayi;
