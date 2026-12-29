package com.liftsafe.repository;

import com.liftsafe.dto.KullaniciYonetimi.*;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class KullaniciYonetimiRepository {
    private final NamedParameterJdbcTemplate db;

    public KullaniciYonetimiRepository(NamedParameterJdbcTemplate db) { this.db = db; }

    public List<String> roller(java.util.Set<String> izinli) {
        return db.queryForList("SELECT ad FROM roller WHERE ad IN (:roller) ORDER BY id",
                new MapSqlParameterSource("roller", izinli), String.class);
    }

    public java.util.Optional<String> yoneticiSirketi(long sirket, long yapan, boolean kilitle) {
        return db.queryForList("""
                SELECT s.ad FROM sirketler s JOIN kullanicilar k ON k.sirket_id=s.id
                JOIN kullanici_rolleri kr ON kr.kullanici_id=k.id JOIN roller r ON r.id=kr.rol_id
                WHERE s.id=:sirket AND k.id=:yapan AND s.aktif AND k.aktif AND r.ad='SIRKET_ADMIN'
                """ + (kilitle ? " FOR SHARE OF s,k,kr,r" : ""),
                new MapSqlParameterSource("sirket",sirket).addValue("yapan",yapan), String.class)
                .stream().findFirst();
    }

    public boolean dolu(String eposta) {
        return Boolean.TRUE.equals(db.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM kullanicilar WHERE lower(eposta)=lower(:adres))",
                new MapSqlParameterSource("adres",eposta), Boolean.class));
    }

    public java.util.Optional<Olusturulan> onceki(long sirket, long yapan, java.util.UUID istek) {
        return db.query("""
                SELECT id,eposta FROM kullanicilar
                WHERE sirket_id=:sirket AND kaydeden_id=:yapan AND kayit_istegi=:istek
                """, new MapSqlParameterSource("sirket",sirket).addValue("yapan",yapan).addValue("istek",istek),
                (rs,i) -> new Olusturulan(rs.getLong(1),rs.getString(2))).stream().findFirst();
    }

    public java.util.Optional<Long> ekle(long sirket, long yapan, Yeni istek, String adres, String ozet,
                                       byte[] foto, String mime) {
        return hesapEkle(sirket,yapan,istek,adres,ozet,foto,mime);
    }

    public java.util.Optional<Long> hesapEkle(Long sirket, long yapan, Yeni istek, String adres, String ozet,
                                             byte[] foto, String mime) {
        var b = istek.bilgiler();
        var n = istek.bildirim()==null ? new Bildirim(true,true,true,true,true,false) : istek.bildirim();
        var p = new MapSqlParameterSource("sirket",sirket).addValue("ad",b.ad().strip())
                .addValue("istek",sirket==null ? null : istek.istekId()).addValue("yapan",yapan)
                .addValue("foto",foto,java.sql.Types.BINARY).addValue("mime",mime)
                .addValue("yaklasan",n.yaklasanBakim()).addValue("geciken",n.gecikenBakim())
                .addValue("ariza",n.yeniAriza()).addValue("denetim",n.denetim())
                .addValue("uygunluk",n.uygunluk()).addValue("sistem",n.sistem())
                .addValue("soyad",b.soyad().strip()).addValue("adres",adres).addValue("ozet",ozet)
                .addValue("aktif",!Boolean.FALSE.equals(istek.aktif()))
                .addValue("degisim",!Boolean.FALSE.equals(istek.parolaDegistirilmeli()))
                .addValue("telefon",b.telefon()).addValue("departman",b.departman()).addValue("unvan",b.unvan())
                .addValue("dogum",b.dogum()).addValue("bolge",b.bolge()).addValue("baslangic",b.baslangic())
                .addValue("aciklama",b.aciklama());
        return db.queryForList("""
                INSERT INTO kullanicilar(sirket_id,ad,soyad,eposta,parola,aktif,parola_degistirilmeli,
                    telefon,departman,unvan,dogum_tarihi,calisma_bolgesi,ise_baslama_tarihi,aciklama,
                    kayit_istegi,kaydeden_id,profil_fotografi,profil_mime,
                    yaklasan_bakim,geciken_bakim,yeni_ariza,denetim,uygunluk,sistem)
                VALUES (:sirket,:ad,:soyad,:adres,:ozet,:aktif,:degisim,
                    :telefon,btrim(:departman),btrim(:unvan),:dogum,:bolge,:baslangic,:aciklama,
                    :istek,:yapan,:foto,:mime,:yaklasan,:geciken,:ariza,:denetim,:uygunluk,:sistem)
                ON CONFLICT DO NOTHING RETURNING id
                """,p,Long.class).stream().findFirst();
    }

    public void belgeEkle(long sirket, long id, Belge b, String ad, String mime, byte[] veri) {
        db.getJdbcTemplate().update("""
                INSERT INTO teknik_yeterlilik_belgeleri(sirket_id,kullanici_id,tur,gecerlilik,ad,mime,icerik)
                VALUES (?,?,?,?,?,?,?)
                """,sirket,id,b.tur(),b.gecerlilik(),ad,mime,veri);
    }

    public int rolAta(long id, java.util.Set<String> roller) {
        return db.update("""
                INSERT INTO kullanici_rolleri(kullanici_id,rol_id)
                SELECT :id,id FROM roller WHERE ad IN (:roller) AND ad <> 'SUPER_ADMIN'
                """, new MapSqlParameterSource("id",id).addValue("roller",roller));
    }

    public void teknikEkle(long sirket, long id, Teknik t) {
        db.update("""
                INSERT INTO teknik_personel_bilgileri(sirket_id,kullanici_id,uzmanliklar,deneyim_yil,
                    yeterlilik,sertifika_no,sertifika_gecerlilik)
                VALUES (:sirket,:id,string_to_array(:uzmanlik,','),:deneyim,:yeterlilik,:no,:son)
                """, new MapSqlParameterSource("sirket",sirket).addValue("id",id)
                .addValue("uzmanlik",String.join(",",t.uzmanliklar())).addValue("deneyim",t.deneyim())
                .addValue("yeterlilik",t.yeterlilik()).addValue("no",t.sertifikaNo()).addValue("son",t.gecerlilik()));
    }


    // Rol sayısı kullanıcı sayısını çoğaltmaz. Platform hesapları şirket listesine girmez.
    private static final String HESAPLAR = """
            WITH hesaplar AS (
                SELECT k.id, k.ad, k.soyad, k.eposta, k.telefon, k.departman, k.unvan, k.aktif,
                       k.parola_degistirilmeli AS degisim, k.son_basarili_giris AS giris,
                       ARRAY(SELECT r.ad FROM kullanici_rolleri kr JOIN roller r ON r.id=kr.rol_id
                             WHERE kr.kullanici_id=k.id ORDER BY r.ad) AS roller
                FROM kullanicilar k WHERE k.sirket_id=:sirket
            ), uyeler AS (
                SELECT * FROM hesaplar WHERE NOT ('SUPER_ADMIN'=ANY(roller))
            )
            """;

    // Açık iş yükü planları da içerir. Fiilen devam eden işler ayrıca sayılır.
    private static final String GOREVLER = """
            , isler AS (
                SELECT sorumlu_personel_id AS kisi, 'BAKIM' AS tur, bakim_durumu='DEVAM_EDIYOR' AS devam
                FROM bakimlar WHERE sirket_id=:sirket AND bakim_durumu IN ('PLANLANDI','DEVAM_EDIYOR')
                UNION ALL
                SELECT sorumlu_personel_id, 'ARIZA', durum='MUDAHALE_EDILIYOR'
                FROM arizalar WHERE sirket_id=:sirket AND durum IN ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')
                UNION ALL
                SELECT personel_id, 'DENETIM', durum='DEVAM_EDIYOR'
                FROM guvenlik_denetimleri WHERE sirket_id=:sirket AND durum IN ('PLANLANDI','DEVAM_EDIYOR')
            ), yuk AS (
                SELECT kisi, count(*) AS acik,
                       count(*) FILTER (WHERE devam AND tur='BAKIM') AS bakim,
                       count(*) FILTER (WHERE devam AND tur='ARIZA') AS ariza,
                       count(*) FILTER (WHERE devam AND tur='DENETIM') AS denetim
                FROM isler WHERE kisi IS NOT NULL GROUP BY kisi
            ), personel AS (
                SELECT u.*, coalesce(y.acik,0) AS acik, coalesce(y.bakim,0) AS bakim,
                       coalesce(y.ariza,0) AS ariza, coalesce(y.denetim,0) AS denetim,
                       CASE WHEN y.kisi IS NULL THEN 'GOREVSIZ'
                            WHEN y.bakim+y.ariza+y.denetim=0 THEN 'PLANLI'
                            WHEN y.bakim+y.ariza+y.denetim>1 THEN 'BIRDEN_FAZLA'
                            WHEN y.bakim>0 THEN 'BAKIM'
                            WHEN y.ariza>0 THEN 'ARIZA'
                            ELSE 'DENETIM' END AS gorev
                FROM uyeler u LEFT JOIN yuk y ON y.kisi=u.id
            )
            """;

    public boolean acikGorev(long sirket,long id) {
        return db.queryForObject(HESAPLAR + GOREVLER + "select acik>0 from personel where id=:id",
                hedef(sirket,id),Boolean.class);
    }

    public Istatistik istatistikler(long sirket, OffsetDateTime esik) {
        return db.queryForObject(HESAPLAR + """
                SELECT count(*) AS toplam, count(*) FILTER (WHERE aktif) AS aktif,
                       count(*) FILTER (WHERE NOT aktif) AS pasif,
                       count(*) FILTER (WHERE 'TEKNISYEN'=ANY(roller)) AS teknisyen,
                       count(*) FILTER (WHERE 'SIRKET_ADMIN'=ANY(roller)) AS yonetici,
                       count(*) FILTER (WHERE aktif AND 'SIRKET_ADMIN'=ANY(roller)) AS aktif_yonetici,
                       count(*) FILTER (WHERE 'DENETCI'=ANY(roller)) AS denetci,
                       count(*) FILTER (WHERE giris IS NULL) AS giris_kaydi_yok,
                       count(*) FILTER (WHERE degisim) AS degisim_gerekli,
                       count(*) FILTER (WHERE giris <= :esik) AS otuz_gundur_girmeyen
                FROM uyeler
                """, new MapSqlParameterSource("sirket",sirket).addValue("esik",esik),
                new DataClassRowMapper<>(Istatistik.class));
    }

    public GorevOzeti gorevDurumu(long sirket) {
        return db.queryForObject(HESAPLAR + GOREVLER + """
                SELECT count(*) AS aktif_teknisyen,
                       count(*) FILTER (WHERE acik=0) AS gorevsiz,
                       count(*) FILTER (WHERE gorev='PLANLI') AS yalniz_planli,
                       count(*) FILTER (WHERE bakim+ariza+denetim>0) AS aktif_gorevde,
                       count(*) FILTER (WHERE bakim>0) AS bakimda,
                       count(*) FILTER (WHERE ariza>0) AS arizada,
                       count(*) FILTER (WHERE denetim>0) AS denetimde
                FROM personel WHERE aktif AND 'TEKNISYEN'=ANY(roller)
                """, new MapSqlParameterSource("sirket",sirket), new DataClassRowMapper<>(GorevOzeti.class));
    }

    public Secenekler secenekler(long sirket) {
        var p = new MapSqlParameterSource("sirket", sirket);
        return new Secenekler(
                db.queryForList(HESAPLAR + "SELECT DISTINCT departman FROM uyeler WHERE btrim(departman)<>'' ORDER BY departman", p, String.class),
                db.queryForList(HESAPLAR + "SELECT DISTINCT unvan FROM uyeler WHERE btrim(unvan)<>'' ORDER BY unvan", p, String.class));
    }

    public Liste liste(long sirket, Sorgu q, int sayfa, int boyut, OffsetDateTime esik, boolean tumu) {
        var p = new MapSqlParameterSource("sirket",sirket);
        var filtre = new StringBuilder(" WHERE true");
        if (q.arama()!=null && !q.arama().isBlank()) {
            filtre.append(" AND strpos(lower(concat_ws(' ',ad,soyad,eposta,id)),lower(:arama))>0");
            p.addValue("arama",q.arama().strip());
        }
        if (q.rol()!=null) {
            filtre.append(" AND :rol=ANY(roller)");
            p.addValue("rol",q.rol());
        }
        if (q.departman()!=null && !q.departman().isBlank()) {
            filtre.append(" AND lower(departman)=lower(:departman)");
            p.addValue("departman",q.departman().strip());
        }
        if (q.unvan()!=null && !q.unvan().isBlank()) {
            filtre.append(" AND lower(unvan)=lower(:unvan)");
            p.addValue("unvan",q.unvan().strip());
        }
        if (q.hesap()!=null) {
            filtre.append(" AND aktif=:aktif");
            p.addValue("aktif",q.hesap()==Hesap.AKTIF);
        }
        if (q.degisimGerekli()!=null) {
            filtre.append(" AND degisim=:degisim");
            p.addValue("degisim",q.degisimGerekli());
        }
        if (q.girisKaydiYok()!=null)
            filtre.append(q.girisKaydiYok() ? " AND giris IS NULL" : " AND giris IS NOT NULL");
        if (q.sonGirisBaslangic()!=null) {
            filtre.append(" AND CAST(giris AT TIME ZONE 'Europe/Istanbul' AS date)>=:ilk");
            p.addValue("ilk",q.sonGirisBaslangic());
        }
        if (q.sonGirisBitis()!=null) {
            filtre.append(" AND CAST(giris AT TIME ZONE 'Europe/Istanbul' AS date)<=:son");
            p.addValue("son",q.sonGirisBitis());
        }
        if (q.gorev()!=null) {
            filtre.append(" AND gorev=:gorev");
            p.addValue("gorev",q.gorev().name());
        }
        if (Boolean.TRUE.equals(q.otuzGundurGirmeyen())) {
            filtre.append(" AND giris <= :esik");
            p.addValue("esik", esik);
        }
        if (q.devamEden()!=null) {
            filtre.append(switch (q.devamEden()) {
                case HERHANGI -> " AND bakim+ariza+denetim>0";
                case BAKIM -> " AND bakim>0";
                case ARIZA -> " AND ariza>0";
                case DENETIM -> " AND denetim>0";
            });
        }
        String sayim = q.gorev()==null && q.devamEden()==null ? HESAPLAR + "SELECT count(*) FROM uyeler"
                : HESAPLAR + GOREVLER + "SELECT count(*) FROM personel";
        long toplam = db.queryForObject(sayim + filtre, p, Long.class);
        p.addValue("boyut",boyut).addValue("atla",(sayfa-1L)*boyut);
        var satirlar = db.query(HESAPLAR + GOREVLER + "SELECT * FROM personel" + filtre
                + " ORDER BY lower(ad),lower(soyad),id" + (tumu ? "" : " LIMIT :boyut OFFSET :atla"), p, (rs,i) ->
                new Satir(rs.getLong("id"),rs.getString("ad"),rs.getString("soyad"),rs.getString("eposta"),
                        rs.getString("telefon"),rs.getString("departman"),rs.getString("unvan"),
                        List.of((String[])rs.getArray("roller").getArray()),
                        rs.getBoolean("aktif") ? Hesap.AKTIF : Hesap.PASIF,
                        new Guvenlik(rs.getBoolean("degisim"),rs.getObject("giris",OffsetDateTime.class)),
                        new GorevBilgisi(Gorev.valueOf(rs.getString("gorev")),rs.getLong("acik"),
                                rs.getLong("bakim"),rs.getLong("ariza"),rs.getLong("denetim"))));
        return new Liste(satirlar,toplam,sayfa,boyut,(toplam+boyut-1)/boyut);
    }

    public record Yetki(boolean aktif, boolean yonetici, boolean rolVar, long acik, long aktifYonetici) {}

    public java.util.Optional<Yetki> kilitle(long sirket, long yapan, long hedef) {
        var p = new MapSqlParameterSource("sirket",sirket).addValue("yapan",yapan).addValue("hedef",hedef);
        // Karşılıklı hesap işlemlerini ve personel atamalarını aynı satırlarda sırala.
        var kilitler = db.queryForList("""
                SELECT id FROM kullanicilar WHERE sirket_id=:sirket AND id IN (:yapan,:hedef)
                ORDER BY id FOR UPDATE
                """, p, Long.class);
        if (kilitler.size()!=2) return java.util.Optional.empty();
        db.queryForList("""
                SELECT rol_id FROM kullanici_rolleri WHERE kullanici_id IN (:yapan,:hedef)
                ORDER BY kullanici_id,rol_id FOR SHARE
                """, p, Long.class);
        return db.query(HESAPLAR + GOREVLER + """
                SELECT aktif, 'SIRKET_ADMIN'=ANY(roller) AS yonetici,
                       cardinality(roller)>0 AS rol_var, acik,
                       (SELECT count(*) FROM uyeler WHERE aktif AND 'SIRKET_ADMIN'=ANY(roller)) AS aktif_yonetici
                FROM personel WHERE id=:hedef AND EXISTS (
                    SELECT 1 FROM uyeler WHERE id=:yapan AND aktif AND 'SIRKET_ADMIN'=ANY(roller))
                """, p, new DataClassRowMapper<>(Yetki.class)).stream().findFirst();
    }

    /** Platform işlemi şirket satırını kilitledikten sonra yöneticileri sabit sırada kilitler. */
    public java.util.Optional<Yetki> platformYoneticisi(long sirket, long hedef) {
        var p = hedef(sirket,hedef);
        db.queryForList("""
            select k.id from kullanicilar k join kullanici_rolleri kr on kr.kullanici_id=k.id
            join roller r on r.id=kr.rol_id
            where k.sirket_id=:sirket and r.ad='SIRKET_ADMIN' order by k.id for update of k,kr
            """,p,Long.class);
        return db.query(HESAPLAR + GOREVLER + """
            select aktif,true yonetici,true rol_var,acik,
              (select count(*) from uyeler where aktif and 'SIRKET_ADMIN'=any(roller)) aktif_yonetici
            from personel where id=:id and 'SIRKET_ADMIN'=any(roller)
            """,p,new DataClassRowMapper<>(Yetki.class)).stream().findFirst();
    }

    public boolean durumYaz(long sirket, long hedef, boolean aktif) {
        return db.update("UPDATE kullanicilar SET aktif=:aktif,oturum_surumu=oturum_surumu+1 WHERE sirket_id=:sirket AND id=:hedef AND aktif<>:aktif",
                new MapSqlParameterSource("sirket",sirket).addValue("hedef",hedef).addValue("aktif",aktif)) == 1;
    }

    public void hareket(long sirket, long kullanici, String islem) {
        db.update("INSERT INTO hesap_hareketleri(sirket_id,kullanici_id,islem) VALUES (:sirket,:kisi,:islem)",
                new MapSqlParameterSource("sirket",sirket).addValue("kisi",kullanici).addValue("islem",islem));
    }

    private MapSqlParameterSource hedef(long sirket, long id) {
        return new MapSqlParameterSource("sirket",sirket).addValue("id",id);
    }

    public java.util.Optional<Profil> profil(long sirket, long id) {
        return db.query(HESAPLAR + """
            SELECT u.id,u.ad,u.soyad,u.eposta,u.telefon,u.departman,u.unvan,u.aktif,u.giris,
                array_to_string(u.roller,',') roller,k.dogum_tarihi dogum,k.calisma_bolgesi bolge,
                k.ise_baslama_tarihi baslangic,k.aciklama,
                CASE WHEN k.profil_mime IN ('image/png','image/jpeg') THEN
                    'data:' || k.profil_mime || ';base64,' || translate(encode(k.profil_fotografi,'base64'),chr(10),'')
                END fotograf,array_to_string(t.uzmanliklar,', ') uzmanliklar,t.deneyim_yil deneyim,
                t.yeterlilik,t.sertifika_no sertifika,t.sertifika_gecerlilik gecerlilik
            FROM uyeler u JOIN kullanicilar k ON k.id=u.id AND k.sirket_id=:sirket
            LEFT JOIN teknik_personel_bilgileri t ON t.sirket_id=:sirket AND t.kullanici_id=u.id
            WHERE u.id=:id
            """,hedef(sirket,id),new DataClassRowMapper<>(Profil.class)).stream().findFirst();
    }

    public List<BelgeOzeti> belgeler(long sirket, long id) {
        return db.query("""
            SELECT id,ad,tur,gecerlilik,dogrulama_zamani FROM teknik_yeterlilik_belgeleri
            WHERE sirket_id=:sirket AND kullanici_id=:id ORDER BY gecerlilik,ad
            """,hedef(sirket,id),new DataClassRowMapper<>(BelgeOzeti.class));
    }

    // Bir satır bir (tür, id) çiftidir. Gecikme devam bilgisini silmez.
    public List<Is> isler(long sirket, long id, OffsetDateTime an) {
        return db.query("""
            WITH isler(id,tur,numara,baslik,asansor_id,plan,bitis,devam,tamam,gec,zamaninda) AS (
                SELECT id,'Bakım',bakim_numarasi,bakim_basligi,asansor_id,planlanan_tarih,tamamlanma_tarihi,
                    bakim_durumu='DEVAM_EDIYOR',bakim_durumu='TAMAMLANDI',planlanan_tarih<:bugun,
                    tamamlanma_tarihi<=planlanan_tarih
                FROM bakimlar WHERE sirket_id=:sirket AND sorumlu_personel_id=:id AND bakim_durumu<>'IPTAL_EDILDI'
                UNION ALL
                SELECT id,'Arıza',ariza_numarasi,baslik,asansor_id,
                    cast(planlanan_mudahale_zamani AT TIME ZONE 'Europe/Istanbul' as date),
                    cast(cozum_zamani AT TIME ZONE 'Europe/Istanbul' as date),
                    durum='MUDAHALE_EDILIYOR',durum='COZUMLENDI',
                    CASE WHEN durum='MUDAHALE_BEKLIYOR' THEN planlanan_mudahale_zamani<:an
                         ELSE planlanan_mudahale_zamani+tahmini_sure_dakika*interval '1 minute'<:an END,
                    cozum_zamani<=planlanan_mudahale_zamani+tahmini_sure_dakika*interval '1 minute'
                FROM arizalar WHERE sirket_id=:sirket AND sorumlu_personel_id=:id AND durum<>'IPTAL_EDILDI'
                UNION ALL
                SELECT id,'Denetim',numara,baslik,asansor_id,planlanan,gerceklesen,
                    durum='DEVAM_EDIYOR',durum='TAMAMLANDI',planlanan<:bugun,gerceklesen<=planlanan
                FROM guvenlik_denetimleri WHERE sirket_id=:sirket AND personel_id=:id AND durum<>'IPTAL_EDILDI'
            )
            SELECT i.id,i.tur,i.numara,i.baslik,a.kod,a.bina,i.plan,i.bitis,i.devam,
                CASE WHEN i.tamam THEN 'Tamamlanan' WHEN gec THEN 'Geciken'
                     WHEN devam THEN 'Aktif' ELSE 'Bekleyen' END durum,
                CASE WHEN i.tamam THEN i.zamaninda END zamaninda,i.asansor_id,d.tur denetim_turu,d.teknik_sonuc
            FROM isler i JOIN asansorler a ON a.id=i.asansor_id AND a.sirket_id=:sirket
            LEFT JOIN guvenlik_denetimleri d ON i.tur='Denetim' AND d.sirket_id=:sirket AND d.id=i.id AND d.personel_id=:id
            ORDER BY coalesce(i.bitis,i.plan) DESC NULLS LAST,i.tur,i.id DESC
            """,hedef(sirket,id).addValue("bugun",an.toLocalDate()).addValue("an",an),
                new DataClassRowMapper<>(Is.class));
    }

    public boolean uye(long sirket, long id) {
        return Boolean.TRUE.equals(db.queryForObject(HESAPLAR +
                "SELECT EXISTS(SELECT 1 FROM uyeler WHERE id=:id)", hedef(sirket,id),Boolean.class));
    }

    public HesapBilgisi guvenlik(long sirket, long id) {
        return db.queryForObject("""
            SELECT ilk_basarili_giris ilk_giris,son_parola_degisimi degisim,parola_degistirilmeli degisim_gerekli,
                (SELECT max(zaman) FROM hesap_hareketleri WHERE sirket_id=:sirket AND kullanici_id=:id
                    AND islem='Başarısız giriş') son_hata
            FROM kullanicilar WHERE sirket_id=:sirket AND id=:id
            """,hedef(sirket,id),new DataClassRowMapper<>(HesapBilgisi.class));
    }

    public List<Hareket> gecmis(long sirket, long id) {
        return db.query("""
            SELECT tur,islem,zaman FROM (
                SELECT id,CASE WHEN islem LIKE '%Roller atandı%' OR islem LIKE 'Rol %' THEN 'Rol'
                    WHEN islem LIKE 'Denetim planlandı%' THEN 'Denetim'
                    WHEN islem LIKE 'Hesap %' OR islem LIKE 'Kullanıcı %' THEN 'Hesap'
                    WHEN islem LIKE 'Parola %' OR islem LIKE 'Geçici parola %' OR islem IN ('Başarılı giriş','Başarısız giriş','Parola değiştirildi') THEN 'Güvenlik'
                    ELSE 'Profil' END tur,islem,zaman
                FROM hesap_hareketleri WHERE sirket_id=:sirket AND kullanici_id=:id
                UNION ALL
                SELECT h.id,'Bakım',b.bakim_numarasi || ' · ' || h.islem_turu,h.islem_tarihi
                FROM bakim_islem_gecmisi h JOIN bakimlar b ON b.sirket_id=h.sirket_id AND b.id=h.bakim_id
                WHERE h.sirket_id=:sirket AND h.kullanici_id=:id
                UNION ALL
                SELECT h.id,'Arıza',a.ariza_numarasi || ' · ' || h.islem_turu,h.islem_tarihi
                FROM ariza_islem_gecmisi h JOIN arizalar a ON a.sirket_id=h.sirket_id AND a.id=h.ariza_id
                WHERE h.sirket_id=:sirket AND h.kullanici_id=:id
            ) olay ORDER BY zaman DESC,tur,id DESC
            """,hedef(sirket,id),new DataClassRowMapper<>(Hareket.class));
    }

    public List<YoneticiNotu> notlar(long sirket, long id) {
        return db.query("""
            SELECT n.id,k.ad || ' ' || k.soyad yazar,n.metin,n.zaman
            FROM kullanici_yonetici_notlari n JOIN kullanicilar k ON k.sirket_id=n.sirket_id AND k.id=n.yonetici_id
            WHERE n.sirket_id=:sirket AND n.kullanici_id=:id ORDER BY n.zaman DESC,n.id DESC
            """,hedef(sirket,id),new DataClassRowMapper<>(YoneticiNotu.class));
    }

    public void notEkle(long sirket, long id, long yapan, String metin) {
        db.update("""
            INSERT INTO kullanici_yonetici_notlari(sirket_id,kullanici_id,yonetici_id,metin)
            VALUES (:sirket,:id,:yapan,:metin)
            """,hedef(sirket,id).addValue("yapan",yapan).addValue("metin",metin));
    }

    public record Dosya(String ad, String mime, byte[] icerik) {}
    public java.util.Optional<Dosya> belge(long sirket, long id, long belge) {
        return db.query("""
            SELECT ad,mime,icerik FROM teknik_yeterlilik_belgeleri
            WHERE sirket_id=:sirket AND kullanici_id=:id AND id=:belge
            """,hedef(sirket,id).addValue("belge",belge),new DataClassRowMapper<>(Dosya.class))
            .stream().findFirst();
    }

    public void parolaIslemi(long sirket,long id,String ozet) {
        db.update("""
            UPDATE kullanicilar SET parola=coalesce(:ozet,parola),parola_degistirilmeli=true,
                oturum_surumu=oturum_surumu+1 WHERE sirket_id=:sirket AND id=:id
            """,hedef(sirket,id).addValue("ozet",ozet,java.sql.Types.VARCHAR));
    }
}
