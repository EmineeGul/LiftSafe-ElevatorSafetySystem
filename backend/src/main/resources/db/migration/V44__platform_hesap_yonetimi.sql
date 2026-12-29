ALTER TABLE kullanicilar ADD COLUMN yonetim_surumu bigint NOT NULL DEFAULT 0;
CREATE FUNCTION hesap_surumu_artir() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 NEW.yonetim_surumu := OLD.yonetim_surumu + 1;
 RETURN NEW;
END $$;
CREATE TRIGGER hesap_surumu BEFORE UPDATE ON kullanicilar
 FOR EACH ROW EXECUTE FUNCTION hesap_surumu_artir();

CREATE TABLE platform_hesap_audit (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
 sirket bigint, kullanici bigint NOT NULL, hedef bigint NOT NULL,
 islem text NOT NULL, gerekce text NOT NULL, sonuc text NOT NULL,
 eski jsonb NOT NULL, yeni jsonb NOT NULL
);

-- Görünümün kimliği ve V42 mühür bağımlılıkları korunur.
CREATE OR REPLACE VIEW merkezi_denetim AS
 SELECT * FROM merkezi_denetim_v41
 UNION ALL
 SELECT 'RPR-'||id,id,'RPR',zaman,sirket,kullanici,'Sistem','Denetim',
 'Denetim raporu oluşturuldu · '||upper(bicim),'Rapor '||id,istek,'Başarılı','Kullanıcı','Yüksek',
 NULL,NULL,jsonb_build_object('adet',adet) FROM denetim_raporu
 UNION ALL
 SELECT 'KUL-'||id,id,'KUL',zaman,sirket,kullanici,'Kullanıcılar','Hesap',
 islem,'Hesap '||hedef,NULL,sonuc,'Kullanıcı','Kritik',gerekce,eski,yeni FROM platform_hesap_audit;
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON platform_hesap_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','KUL');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON platform_hesap_audit
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
