CREATE TABLE denetim_raporu (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 istek uuid NOT NULL UNIQUE,
 zaman timestamptz NOT NULL DEFAULT clock_timestamp(),
 kullanici bigint NOT NULL, sirket bigint,
 bicim text NOT NULL CHECK (bicim IN ('xlsx','pdf','csv')),
 adet integer NOT NULL CHECK (adet BETWEEN 1 AND 1000)
);
ALTER VIEW merkezi_denetim RENAME TO merkezi_denetim_v41;
CREATE VIEW merkezi_denetim AS
 SELECT * FROM merkezi_denetim_v41
 UNION ALL
 SELECT 'RPR-'||id,id,'RPR',zaman,sirket,kullanici,'Sistem','Denetim',
 'Denetim raporu oluşturuldu · '||upper(bicim),'Rapor '||id,istek,'Başarılı','Kullanıcı','Yüksek',
 NULL,NULL,jsonb_build_object('adet',adet) FROM denetim_raporu;

-- V42 öncesi için güven başlangıcı geçiş anıdır. Yalnızca merkezi görünümü mühürle.
CREATE TABLE denetim_muhru(no text PRIMARY KEY, sirket bigint, iz bytea NOT NULL);
CREATE FUNCTION denetim_izi(d merkezi_denetim) RETURNS bytea
 LANGUAGE sql STABLE STRICT SET timezone='UTC' SET datestyle='ISO, YMD' AS $$
 SELECT sha256(convert_to(to_jsonb(d)::text,'UTF8'))
$$;
CREATE FUNCTION denetim_muhurle() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE anahtar bigint;
BEGIN
 anahtar:=(to_jsonb(NEW)->>TG_ARGV[0])::bigint;
 INSERT INTO denetim_muhru
 SELECT d.no,d.sirket,denetim_izi(d) FROM merkezi_denetim d
 WHERE d.id=anahtar AND d.kaynak=ANY(string_to_array(TG_ARGV[1],','))
 ON CONFLICT(no) DO NOTHING;
 RETURN NULL;
END $$;

-- V41 aynı işlemdeki yinelenen kaynakları ancak işlem sonunda ayırabilir.
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON platform_ayar_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('surum','AYR');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON platform_ayar_audit
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON sirket_olusturma_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('sirket_id','SRK');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON sirket_olusturma_audit
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON sirket_durum_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','DRM');
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON paket_yonetim_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','PKT');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON paket_yonetim_audit
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON sirket_yonetim_audit
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','YNT');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON sirket_yonetim_audit
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON abonelik_gecmisi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','ABN');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON abonelik_gecmisi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON hesap_hareketleri
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','HSP,PLN');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON hesap_hareketleri
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON asansor_islem_gecmisi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','ASN');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON asansor_islem_gecmisi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON bakim_islem_gecmisi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','BKM');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON bakim_islem_gecmisi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON ariza_islem_gecmisi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','ARZ');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON ariza_islem_gecmisi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON asansor_silme_denetimi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('asansor_id','SLM');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON asansor_silme_denetimi
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON denetim_olayi
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','GDN,UYG,KNT,KRR,ROL,GUV');
CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT ON denetim_raporu
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION denetim_muhurle('id','RPR');
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON denetim_raporu
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

CREATE CONSTRAINT TRIGGER denetim_muhur AFTER INSERT OR UPDATE ON ariza_mudahaleleri
 DEFERRABLE INITIALLY DEFERRED FOR EACH ROW WHEN (NEW.sonuc<>'TASLAK')
 EXECUTE FUNCTION denetim_muhurle('id','MDH');
CREATE TRIGGER denetim_sabit BEFORE DELETE OR UPDATE OF id,sirket_id,kullanici_id,ariza_id,kayit_zamani,sonuc
 ON ariza_mudahaleleri FOR EACH ROW WHEN (OLD.sonuc<>'TASLAK')
 EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE TRIGGER denetim_bosaltma BEFORE TRUNCATE ON ariza_mudahaleleri
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();
CREATE TRIGGER denetim_sabit BEFORE UPDATE OR DELETE OR TRUNCATE ON denetim_muhru
 FOR EACH STATEMENT EXECUTE FUNCTION sirket_durum_audit_koru();

INSERT INTO denetim_muhru SELECT no,sirket,denetim_izi(d) FROM merkezi_denetim d;
CREATE VIEW denetim_kontrol AS
 SELECT coalesce(d.no,m.no) no, CASE WHEN d.no IS NULL THEN m.sirket ELSE d.sirket END sirket,
 d.zaman, m.iz IS DISTINCT FROM denetim_izi(d) OR d.no IS NULL OR m.no IS NULL AS hata
 FROM merkezi_denetim d FULL JOIN denetim_muhru m ON m.no=d.no;
