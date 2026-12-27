package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_SIRKETI;
import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.TEST_VERGI_NO;

@Service
@Transactional(readOnly = true)
public class PlatformSirketServisi {
    public record Kota(long kullanim, Integer limit) {}
    public record Kayit(String kod, String ad, String sehir, String yonetici, LocalDate kayit,
                        String durum, Kota kullanici, Kota asansor, long teknisyen,
                        String paket, String abonelik, LocalDate bitis, Long surum) {}
    public record Ozet(List<Kayit> sirketler, YearMonth sonAy, int[][] aylar, boolean profilDestegi,
                       boolean tercihDestegi, List<String> sutunTercihi) {}

    private final JdbcTemplate db;

    public PlatformSirketServisi(JdbcTemplate db) {
        this.db = db;
    }

    // V26 öncesinde kapasite sınırı ve abonelik bilgisi bilinmiyor.
    private static final String PROFILSIZ = """
        (select null::bigint sirket_id, false teknik_kayit, null::text il, null::text durum_detayi,
                null::text paket, null::text abonelik_durumu, null::date abonelik_bitisi,
                null::integer kullanici_limiti, null::integer asansor_limiti where false)
        """;

    private static final String KAYNAK = """
        uyeler as (
            select k.id, k.sirket_id, k.ad, k.soyad, k.aktif, k.olusturma_tarihi, %s
                   bool_or(r.ad='SIRKET_ADMIN') yonetici, bool_or(r.ad='TEKNISYEN') teknik
            from kullanicilar k
            left join kullanici_rolleri kr on kr.kullanici_id=k.id
            left join roller r on r.id=kr.rol_id
            where k.sirket_id is not null %s
            group by k.id
            having not coalesce(bool_or(r.ad='SUPER_ADMIN'),false)
        ), kisiler as (
            select sirket_id, count(*) kisi, count(*) filter (where teknik) teknisyen,
                   string_agg(ad || ' ' || soyad, ', ' order by id) filter (where aktif and yonetici) yonetim
            from uyeler group by sirket_id
        ), envanter as (
            select id,sirket_id,olusturma_tarihi,uygunluk from asansorler
            where kayit_durumu <> 'ARSIVLENMIS' %s
        ), cihazlar as (
            select sirket_id, count(*) adet from envanter group by sirket_id
        )
        """;

    private static final String SORGU = """
        select s.id, s.ad, p.il, k.yonetim, (s.olusturma_tarihi at time zone 'Europe/Istanbul')::date kayit,
               %s surum,
               case when s.aktif and p.durum_detayi='DENEME' then 'Deneme'
                    when s.aktif then 'Aktif'
                    when p.durum_detayi='ASKIDA' then 'Askıya alındı' else 'Pasif' end durum,
               coalesce(k.kisi,0) kisi, coalesce(k.teknisyen,0) teknisyen, coalesce(a.adet,0) adet,
               p.kullanici_limiti, p.asansor_limiti, p.paket, p.abonelik_bitisi,
               case p.abonelik_durumu when 'AKTIF' then 'Aktif' when 'DENEME' then 'Deneme'
                    when 'PLANLANDI' then 'Planlandı' when 'ASKIDA' then 'Askıya alındı'
                    when 'PASIF' then 'Pasif' when 'SURESI_DOLDU' then 'Süresi doldu'
                    when 'IPTAL' then 'İptal' end abonelik
        from sirketler s
        left join kisiler k on k.sirket_id=s.id
        left join cihazlar a on a.sirket_id=s.id
        left join %s p on p.sirket_id=s.id
        where not coalesce(p.teknik_kayit,false)
          and not (s.ad=? and s.vergi_no=?)
        """;

    static void yetki(OturumBilgisi oturum) {
        if (oturum == null || !oturum.roller().contains("SUPER_ADMIN")) {
            throw new AccessDeniedException("Platform yetkisi gerekli.");
        }
    }

    static boolean auditVar(JdbcTemplate db) {
        return Boolean.TRUE.equals(db.queryForObject("""
            select to_regclass('sirket_durum_audit') is not null
               and to_regclass('platform_sirket_profili') is not null
            """, Boolean.class));
    }

    boolean profilVar() {
        return Boolean.TRUE.equals(db.queryForObject(
                "select to_regclass('platform_sirket_profili') is not null", Boolean.class));
    }

    String sorgu(boolean profil) {
        String surum = profil && auditVar(db)
                ? "(select coalesce(max(h.id),0) from sirket_durum_audit h where h.sirket_id=s.id)"
                : "null::bigint";
        return "with " + KAYNAK.formatted("", "", "") + SORGU.formatted(surum, profil ? "platform_sirket_profili" : PROFILSIZ);
    }

    static String detayKaynagi() {
        return KAYNAK.formatted("array_agg(r.ad) roller,", "and k.sirket_id=(select id from parametre)",
                "and sirket_id=(select id from parametre)") + ", secilen as ("
                + SORGU.formatted("(select coalesce(max(id),0) from sirket_durum_audit where sirket_id=s.id)", "platform_sirket_profili")
                + " and s.id=(select id from parametre))";
    }

    static final org.springframework.jdbc.core.RowMapper<Kayit> SATIR = (r, i) -> new Kayit(
                "LS-" + r.getLong("id"), r.getString("ad"), r.getString("il"), r.getString("yonetim"),
                r.getObject("kayit", LocalDate.class), r.getString("durum"),
                new Kota(r.getLong("kisi"), r.getObject("kullanici_limiti", Integer.class)),
                new Kota(r.getLong("adet"), r.getObject("asansor_limiti", Integer.class)),
                r.getLong("teknisyen"), r.getString("paket"), r.getString("abonelik"),
                r.getObject("abonelik_bitisi", LocalDate.class), r.getObject("surum",Long.class));

    public String detay(OturumBilgisi oturum, long id, LocalDate baslangic, LocalDate bitis) {
        yetki(oturum);
        LocalDate bugun = LocalDate.now(ZoneId.of("Europe/Istanbul"));
        LocalDate son = bitis == null ? bugun : bitis;
        if (son.isAfter(bugun) || son.getYear() < 1)
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"Bitiş tarihi geçersiz.");
        LocalDate ilk = baslangic == null ? son.withDayOfMonth(1).minusMonths(5) : baslangic;
        if (ilk.getYear() < 1 || ilk.isAfter(son) || ilk.isBefore(son.withDayOfMonth(1).minusMonths(11)))
            throw new AsansorApiException(HttpStatus.BAD_REQUEST,"En fazla 12 takvim ayı seçin.");
        var destek = db.queryForMap("""
                select to_regclass('finans_fatura_gecmisi') is not null duzeltme, to_regclass('sirket_fatura') is not null and to_regclass('sirket_tahsilat') is not null finans,
                       to_regclass('sirket_yonetim_audit') is not null yonetim
                """);
        String sql = SirketDetaySorgusu.sql(Boolean.TRUE.equals(destek.get("finans")),Boolean.TRUE.equals(destek.get("yonetim")),
                Boolean.TRUE.equals(destek.get("duzeltme")));
        return db.queryForList(sql, String.class, id, ilk, son, bugun,
                TEST_SIRKETI, TEST_VERGI_NO).stream().findFirst()
                .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND,"Şirket bulunamadı."));
    }

    public ArizaDosyaServisi.Icerik belge(OturumBilgisi oturum, long id, int sira) {
        yetki(oturum);
        return db.query("""
            select d.ad,d.mime,d.icerik from sirket_kayit_dosyasi d
            join sirketler s on s.id=d.sirket_id
            join platform_sirket_profili p on p.sirket_id=s.id
            where d.sirket_id=? and d.sira=? and d.sira>0 and not p.teknik_kayit
              and not (s.ad=? and s.vergi_no=?)
            """, (r,i) -> {
                String ad = DosyaBicimi.temizAd(r.getString("ad"));
                byte[] veri = r.getBytes("icerik");
                String tur = DosyaBicimi.dogrula(ad,veri,false);
                if (!r.getString("mime").equals(tur))
                    throw new AsansorApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Belge biçimi doğrulanamadı.");
                return new ArizaDosyaServisi.Icerik(ad,tur,veri);
            },id,sira,TEST_SIRKETI,TEST_VERGI_NO).stream().findFirst()
            .orElseThrow(() -> new AsansorApiException(HttpStatus.NOT_FOUND,"Belge bulunamadı."));
    }

    public Ozet ozet(OturumBilgisi oturum) {
        yetki(oturum);
        boolean profil = profilVar();
        List<Kayit> sirketler = db.query(sorgu(profil) + " order by s.olusturma_tarihi desc, s.id desc",
                SATIR, TEST_SIRKETI, TEST_VERGI_NO);

        YearMonth son = YearMonth.now(ZoneId.of("Europe/Istanbul"));
        int[][] aylar = new int[6][3];
        for (Kayit s : sirketler) {
            long ay = son.minusMonths(5).until(YearMonth.from(s.kayit()), java.time.temporal.ChronoUnit.MONTHS);
            if (ay < 0 || ay >= aylar.length) continue;
            int[] grup = aylar[(int) ay];
            grup[0]++;
            if ("Aktif".equals(s.durum())) grup[1]++;
            if ("Pasif".equals(s.durum())) grup[2]++;
        }
        boolean tercih = tercihVar(db);
        List<String> sutunlar = tercih ? db.query(
                "select sutunlar from sirket_liste_tercihi where kullanici_id=?",
                (r,i) -> List.of(r.getString(1).split(",")), oturum.kullaniciId())
                .stream().findFirst().orElse(List.of()) : List.of();
        return new Ozet(sirketler, son, aylar, profil, tercih, sutunlar);
    }

    static boolean tercihVar(JdbcTemplate db) {
        return Boolean.TRUE.equals(db.queryForObject(
                "select to_regclass('sirket_liste_tercihi') is not null", Boolean.class));
    }
}
