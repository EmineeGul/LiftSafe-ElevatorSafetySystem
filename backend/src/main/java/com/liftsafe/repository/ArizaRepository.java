package com.liftsafe.repository;

import com.liftsafe.dto.ArizaYaniti.*;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;

@Repository
public class ArizaRepository {
    private final JdbcTemplate db;

    public ArizaRepository(JdbcTemplate db) { this.db = db; }

    public static final Map<String,String> SIRALAR = Map.of(
            "numara", "r.ariza_numarasi", "kod", "a.kod", "baslik", "r.baslik",
            "tur", "r.ariza_turu", "tarih", "r.bildirim_zamani", "durum", "r.durum",
            "oncelik", "case r.oncelik when 'KRITIK' then 4 when 'YUKSEK' then 3 when 'NORMAL' then 2 else 1 end",
            "personel", "personel", "sure", "ilk_mudahale_saniye");

    public Optional<Detay> detay(long sirket, long id) {
        // İptalden sonraki düzenlemeler kapanış zamanını değiştirmemeli.
        return db.query("""
                select r.id, r.ariza_numarasi numara, r.baslik, r.aciklama, r.ariza_turu tur,
                       r.oncelik, r.durum, a.kod, a.bina, k.ad || ' ' || k.soyad personel,
                       r.bildirim_zamani, r.tespit_zamani, r.mudahale_baslangici, r.cozum_zamani,
                       (select max(g.islem_tarihi) from ariza_islem_gecmisi g
                        where g.sirket_id=r.sirket_id and g.ariza_id=r.id and g.yeni_durum='IPTAL_EDILDI'
                          and g.onceki_durum is distinct from g.yeni_durum) iptal_zamani,
                       current_timestamp sorgu_zamani, r.oncelik_gerekcesi, r.teknik_gozlemler, r.belirtiler,
                       r.hata_kodu, r.bildirilen_calisma_durumu, r.bildirilen_guvenlik_riski,
                       r.kabinde_mahsur_kalan_var, r.yaralanma_bildirildi, r.asansor_devre_disi_birakildi,
                       r.guvenlik_onlemleri_alindi, r.ek_guvenlik_bildirimi, r.bildirim_kaynagi,
                       r.bildiren_ad_soyad, r.bildiren_telefon, r.bildiren_eposta, r.bildirim_kanali,
                       r.planlanan_mudahale_zamani, r.tahmini_sure_dakika, r.ek_teknik_talimatlar,
                       b.bakim_numarasi, r.iptal_gerekcesi, r.cozum_aciklamasi,
                       r.asansor_id, r.sorumlu_personel_id, r.bakim_id, r.version surum,
                       exists(select 1 from ariza_mudahaleleri m join ariza_teknik_islemleri i
                          on i.sirket_id=m.sirket_id and i.mudahale_id=m.id
                          where m.sirket_id=r.sirket_id and m.ariza_id=r.id) islem_var,
                       r.olusturma_tarihi, r.guncelleme_tarihi
                from arizalar r
                join asansorler a on a.sirket_id=r.sirket_id and a.id=r.asansor_id
                left join kullanicilar k on k.sirket_id=r.sirket_id and k.id=r.sorumlu_personel_id
                left join bakimlar b on b.sirket_id=r.sirket_id and b.asansor_id=r.asansor_id and b.id=r.bakim_id
                where r.sirket_id=? and r.id=?
                """, new DataClassRowMapper<>(Detay.class), sirket, id).stream().findFirst();
    }

    public List<Islem> islemGecmisi(long sirket, long id) {
        // Personel atanmamış olsa da geçmiş satırını koru.
        return db.query("""
                select g.id, g.islem_tarihi tarih, k.ad || ' ' || k.soyad kullanici,
                       g.islem_turu tur, g.onceki_durum, g.yeni_durum,
                       g.onceki_personel_id, g.yeni_personel_id, p.ad || ' ' || p.soyad onceki_personel,
                       y.ad || ' ' || y.soyad yeni_personel, g.aciklama
                from ariza_islem_gecmisi g
                join kullanicilar k on k.sirket_id=g.sirket_id and k.id=g.kullanici_id
                left join kullanicilar p on p.sirket_id=g.sirket_id and p.id=g.onceki_personel_id
                left join kullanicilar y on y.sirket_id=g.sirket_id and y.id=g.yeni_personel_id
                where g.sirket_id=? and g.ariza_id=?
                order by g.islem_tarihi desc, g.id desc
                """, new DataClassRowMapper<>(Islem.class), sirket, id);
    }

    public Filtreler filtreler(long sirket) {
        var mapper = new DataClassRowMapper<>(Secenek.class);
        var asansorler = db.query("""
                select distinct a.id, a.kod || ' · ' || a.bina ad from arizalar r
                join asansorler a on a.sirket_id=r.sirket_id and a.id=r.asansor_id
                where r.sirket_id=? order by ad, a.id
                """, mapper, sirket);
        var personeller = db.query("""
                select distinct k.id, k.ad || ' ' || k.soyad ad from arizalar r
                join kullanicilar k on k.sirket_id=r.sirket_id and k.id=r.sorumlu_personel_id
                where r.sirket_id=? order by ad, k.id
                """, mapper, sirket);
        record Bildirim(String kaynak, String kanal) {}
        var bildirimler = db.query("""
                select distinct bildirim_kaynagi, bildirim_kanali from arizalar where sirket_id=?
                """, (rs, i) -> new Bildirim(rs.getString(1), rs.getString(2)), sirket);
        var kaynaklar = bildirimler.stream().map(Bildirim::kaynak).distinct().sorted().toList();
        var kanallar = bildirimler.stream().map(Bildirim::kanal).filter(java.util.Objects::nonNull)
                .distinct().sorted().toList();
        return new Filtreler(asansorler, personeller, kaynaklar, kanallar);
    }

    public Liste liste(long sirket, Sorgu q, int sayfa, int boyut, ZoneId bolge, boolean tumu) {
        var kosul = new StringBuilder("""
                from arizalar r
                join asansorler a on a.sirket_id=r.sirket_id and a.id=r.asansor_id
                left join kullanicilar k on k.sirket_id=r.sirket_id and k.id=r.sorumlu_personel_id
                where r.sirket_id=?
                """);
        var p = new ArrayList<Object>();
        p.add(sirket);
        if (q.arama() != null && !q.arama().isBlank()) {
            kosul.append("""
                    and (strpos(lower(r.ariza_numarasi),lower(?))>0 or strpos(lower(a.kod),lower(?))>0
                      or strpos(lower(a.bina),lower(?))>0 or strpos(lower(r.baslik),lower(?))>0
                      or strpos(lower(r.aciklama),lower(?))>0)
                    """);
            p.addAll(java.util.Collections.nCopies(5, q.arama().strip()));
        }
        if (q.asansor()!=null) { kosul.append(" and r.asansor_id=?"); p.add(q.asansor()); }
        if (q.tur()!=null) { kosul.append(" and r.ariza_turu=?"); p.add(q.tur().name()); }
        if (q.oncelik()!=null) { kosul.append(" and r.oncelik=?"); p.add(q.oncelik().name()); }
        if (q.durum()!=null) { kosul.append(" and r.durum=?"); p.add(q.durum().name()); }
        if (q.personel()!=null) { kosul.append(" and r.sorumlu_personel_id=?"); p.add(q.personel()); }
        if (q.kaynak()!=null) { kosul.append(" and r.bildirim_kaynagi=?"); p.add(q.kaynak()); }
        if (Boolean.TRUE.equals(q.acik())) kosul.append(" and r.durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')");
        if (Boolean.TRUE.equals(q.kritik())) kosul.append(" and r.oncelik='KRITIK'");
        if (Boolean.TRUE.equals(q.atanmamis())) kosul.append(" and r.sorumlu_personel_id is null");
        if (q.baslangic()!=null) {
            kosul.append(" and r.bildirim_zamani>=?");
            p.add(q.baslangic().atStartOfDay(bolge).toOffsetDateTime());
        }
        if (q.bitis()!=null) {
            kosul.append(" and r.bildirim_zamani<?");
            p.add(q.bitis().plusDays(1).atStartOfDay(bolge).toOffsetDateTime());
        }
        long toplam = db.queryForObject("select count(*) " + kosul, Long.class, p.toArray());
        String sira = SIRALAR.get(q.sira() == null ? "tarih" : q.sira());
        String yon = "ASC".equals(q.yon()) ? " asc" : " desc";
        if (!tumu) {
            p.add(boyut);
            p.add((sayfa-1L)*boyut);
        }
        var satirlar = db.query("""
                select r.id, r.ariza_numarasi numara, r.asansor_id, a.kod, a.bina, r.baslik,
                       r.ariza_turu tur, r.bildirim_kaynagi, r.oncelik, r.durum, r.sorumlu_personel_id,
                       k.ad || ' ' || k.soyad personel, r.bildirim_zamani, r.mudahale_baslangici,
                       r.cozum_zamani, extract(epoch from r.mudahale_baslangici-r.bildirim_zamani) ilk_mudahale_saniye
                """ + kosul + " order by " + sira + yon + " nulls last, r.id" + yon + (tumu ? "" : " limit ? offset ?"),
                new DataClassRowMapper<>(Satir.class), p.toArray());
        return new Liste(satirlar, toplam, (toplam+boyut-1)/boyut, sayfa, boyut);
    }

    public Istatistikler istatistikler(long sirket) {
        return db.queryForObject("""
                select count(*) toplam,
                       count(*) filter (where durum='MUDAHALE_BEKLIYOR') bekleyen,
                       count(*) filter (where durum='MUDAHALE_EDILIYOR') mudahalede,
                       count(*) filter (where durum='COZUMLENDI') cozulen,
                       count(*) filter (where oncelik='KRITIK'
                           and durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')) kritik,
                       avg(extract(epoch from mudahale_baslangici-bildirim_zamani)) ilk,
                       avg(extract(epoch from cozum_zamani-bildirim_zamani)) cozum
                from arizalar where sirket_id=?
                """, (rs, i) -> {
            long bekleyen = rs.getLong("bekleyen");
            long mudahalede = rs.getLong("mudahalede");
            var sayilar = new Sayilar(rs.getLong("toplam"), bekleyen + mudahalede, bekleyen,
                    mudahalede, rs.getLong("cozulen"), rs.getLong("kritik"));
            var performans = new Performans(rs.getBigDecimal("ilk"), rs.getBigDecimal("cozum"),
                    null, null, List.of("MUDAHALE_HEDEFI", "TEKRARLAYAN_ARIZA"));
            return new Istatistikler(sayilar, performans);
        }, sirket);
    }

    public List<Ay> aylik(long sirket, LocalDate ilkAy, int aySayisi, ZoneId bolge) {
        return db.query("""
                with aylar as (
                    select cast(? as date) + n * interval '1 month' ay
                    from generate_series(0, ? - 1) as seri(n)
                ), sinirlar as (
                    select ay, ay at time zone ? bas, (ay + interval '1 month') at time zone ? son
                    from aylar
                )
                select cast(ay as date) ay,
                       (select count(*) from arizalar where sirket_id=?
                           and bildirim_zamani >= bas and bildirim_zamani < son) bildirilen,
                       (select count(*) from arizalar where sirket_id=?
                           and cozum_zamani >= bas and cozum_zamani < son) cozumlenen
                from sinirlar order by ay
                """, new DataClassRowMapper<>(Ay.class), ilkAy, aySayisi, bolge.getId(), bolge.getId(), sirket, sirket);
    }

    public List<Dagilim> dagilim(long sirket) {
        return db.query("""
                select ariza_turu tur, count(*) sayi from arizalar
                where sirket_id=? group by ariza_turu order by sayi desc, ariza_turu
                """, new DataClassRowMapper<>(Dagilim.class), sirket);
    }
}
