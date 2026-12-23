package com.liftsafe.unit.service;

import com.liftsafe.controller.ArizaController;
import com.liftsafe.dto.ArizaYaniti.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.*;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.ArizaRepository;
import com.liftsafe.service.ArizaAktarimi;
import com.liftsafe.service.ArizaServisi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.*;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Pdd040ArizaTest {
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate GUN = LocalDate.of(2024, 2, 29);
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final ArizaServisi servis = new ArizaServisi(new ArizaRepository(db),
            Clock.fixed(Instant.parse("2025-12-31T21:00:00Z"), BOLGE));
    private final ArizaController api = new ArizaController(servis, new ArizaAktarimi(""));
    private final OturumBilgisi admin = oturum(73L, "SIRKET_ADMIN");

    private static OturumBilgisi oturum(Long id, String rol) {
        return new OturumBilgisi(9L, "Ali", "Can", null, List.of(rol),
                new OturumBilgisi.SirketBilgisi(id, "Firma"));
    }

    private static Sorgu sorgu(Integer sayfa, Integer boyut, String sira, String yon) {
        return new Sorgu("  ", null, null, null, null, null, null, null, null, null,
                null, null, sira, yon, sayfa, boyut);
    }

    private static void reddedilir(HttpStatus durum, Executable islem) {
        assertEquals(durum, assertThrows(AsansorApiException.class, islem).getDurum());
    }

    static Stream<OturumBilgisi> yetkisizler() {
        return Stream.of(null, oturum(null, "SIRKET_ADMIN"), oturum(73L, "PERSONEL"),
                new OturumBilgisi(9L, "Ali", "Can", null, List.of("SIRKET_ADMIN"), null));
    }

    @ParameterizedTest
    @MethodSource("yetkisizler")
    void yetkisizIstekVeriyeErisemez(OturumBilgisi o) {
        var q = sorgu(1, 10, null, null);
        reddedilir(HttpStatus.FORBIDDEN, () -> api.liste(o, q));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.aktar(o, q, "csv"));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.filtreler(o));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.istatistikler(o));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.aylik(o, 3));
        reddedilir(HttpStatus.FORBIDDEN, () -> api.dagilim(o));
        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"0,10,,", "1,11,,", "1,25,tarih DESC,ASC", "1,50,kod,DESC NULLS FIRST"})
    void gecersizSayfaVeyaSiralamaAktarimdaDaReddedilir(int s, int b, String alan, String yon) {
        var q = sorgu(s, b, alan, yon);
        reddedilir(HttpStatus.BAD_REQUEST, () -> servis.liste(admin, q));
        reddedilir(HttpStatus.BAD_REQUEST, () -> servis.aktarilacaklar(admin, q));
        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"201,80,1,1,0", "200,81,1,1,0", "1,1,0,1,0", "1,1,1,-1,0", "1,1,1,1,-1"})
    void filtreSinirlari(int a, int k, long asansor, long personel, int fark) {
        var q = new Sorgu("a".repeat(a), asansor, null, null, null, null, personel,
                "k".repeat(k), GUN, GUN.plusDays(fark), null, null, null, null, null, null);
        reddedilir(HttpStatus.BAD_REQUEST, () -> servis.liste(admin, q));
        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"0,0", "10,1", "11,2"})
    void varsayilanSayfalama(long toplam, long sayfaSayisi) {
        when(db.queryForObject(anyString(), eq(Long.class), eq(73L))).thenReturn(toplam);
        var liste = servis.liste(admin, sorgu(null, null, null, null));
        assertEquals(sayfaSayisi, liste.sayfaSayisi());
        assertEquals(toplam, liste.toplam());
        assertEquals(1, liste.sayfa());
        assertEquals(10, liste.sayfaBoyutu());
        verify(db).query(endsWith("order by r.bildirim_zamani desc nulls last, r.id desc limit ? offset ?"),
                any(RowMapper.class), eq(73L), eq(10), eq(0L));
    }

    @Test
    void buyukSayfadaOfsetTasmaz() {
        when(db.queryForObject(anyString(), eq(Long.class), eq(73L))).thenReturn(0L);
        servis.liste(admin, sorgu(Integer.MAX_VALUE, 50, "sure", "DESC"));
        verify(db).query(endsWith("order by ilk_mudahale_saniye desc nulls last, r.id desc limit ? offset ?"),
                any(RowMapper.class), eq(73L), eq(50), eq(107374182300L));
    }

    // JDBC sınırında oluşturulan SQL ve bağlanan parametreler, PostgreSQL çalıştırılmaz.
    private record Cagri(String sql, Object[] parametreler) {}

    private List<Cagri> cagrilar() {
        return mockingDetails(db).getInvocations().stream().map(i -> {
            var p = i.getRawArguments();
            return new Cagri(p[0].toString().replaceAll("\\s+", " "), (Object[]) p[2]);
        }).toList();
    }

    @Test
    void aktarimFiltreleriVeSirayiKorurSayfaSiniriniKaldirir() {
        when(db.queryForObject(anyString(), eq(Long.class), any(Object[].class))).thenReturn(0L);
        String ara = "O'Neil%_";
        var q = new Sorgu(" " + ara + " ", 3L, ArizaTuru.DIGER, ArizaOnceligi.KRITIK,
                ArizaDurumu.MUDAHALE_BEKLIYOR, true, 4L, "Telefon", GUN, GUN,
                true, false, "kod", "ASC", 3, 25);
        servis.liste(admin, q);
        assertEquals(HttpStatus.NO_CONTENT, api.aktar(admin, q, "xlsx").getStatusCode());
        var c = cagrilar();
        assertEquals(4, c.size());
        var p = List.of(73L, ara, ara, ara, ara, ara, 3L, "DIGER", "KRITIK", "MUDAHALE_BEKLIYOR",
                4L, "Telefon", OffsetDateTime.parse("2024-02-29T00:00+03:00"),
                OffsetDateTime.parse("2024-03-01T00:00+03:00"));
        for (int i : List.of(0, 2, 3)) assertArrayEquals(p.toArray(), c.get(i).parametreler());
        assertArrayEquals(Stream.concat(p.stream(), Stream.of(25, 50L)).toArray(), c.get(1).parametreler());
        String sql = c.get(3).sql();
        assertEquals(sql + " limit ? offset ?", c.get(1).sql());
        assertEquals(c.get(0).sql(), c.get(2).sql());
        assertTrue(sql.contains(c.get(0).sql().substring("select count(*) ".length())));
        assertFalse(sql.contains(ara));
        for (String alan : List.of("r.ariza_numarasi", "a.kod", "a.bina", "r.baslik", "r.aciklama"))
            assertTrue(sql.contains("strpos(lower(" + alan + "),lower(?))>0"));
        assertTrue(sql.contains("where r.sirket_id=?"));
        assertTrue(sql.contains("a.sirket_id=r.sirket_id"));
        assertTrue(sql.contains("k.sirket_id=r.sirket_id"));
        assertTrue(sql.contains("r.asansor_id=? and r.ariza_turu=? and r.oncelik=? and r.durum=? and r.sorumlu_personel_id=? and r.bildirim_kaynagi=?"));
        assertTrue(sql.contains("r.durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR') and r.oncelik='KRITIK'"));
        assertTrue(sql.endsWith("r.bildirim_zamani>=? and r.bildirim_zamani<? order by a.kod asc nulls last, r.id asc"));
        assertTrue(sql.contains("extract(epoch from r.mudahale_baslangici-r.bildirim_zamani) ilk_mudahale_saniye"));
    }

    @Test
    void atanmamisFiltresiPersonelBaglantisiOlmayanlariKapsar() {
        when(db.queryForObject(anyString(), eq(Long.class), eq(73L))).thenReturn(0L);
        var q = new Sorgu(null, null, null, null, null, false, null, null, null, null,
                false, true, null, null, null, null);
        servis.liste(admin, q);
        var sql = cagrilar().get(1).sql();
        assertTrue(sql.contains("left join kullanicilar"));
        assertTrue(sql.contains("where r.sirket_id=? and r.sorumlu_personel_id is null order by"));
    }

    @Test
    void seceneklerVeTurDagilimiOturumSirketiyleSinirli() {
        var diger = oturum(84L, "SIRKET_ADMIN");
        servis.filtreler(diger);
        servis.dagilim(diger);
        var c = cagrilar();
        assertEquals(4, c.size());
        for (var istek : c) {
            assertTrue(istek.sql().matches(".*where (r\\.)?sirket_id=\\?.*"));
            assertArrayEquals(new Object[]{84L}, istek.parametreler());
        }
        assertTrue(c.get(3).sql().contains("ariza_turu tur, count(*) sayi"));
        assertTrue(c.get(3).sql().contains("group by ariza_turu order by sayi desc, ariza_turu"));
    }

    @ParameterizedTest
    @CsvSource({"3,2025-11-01", "6,2025-08-01", "12,2025-02-01"})
    void istanbulYilBasindaBildirimVeCozumAyriSayilir(int ay, LocalDate ilk) {
        servis.aylik(admin, ay);
        var c = cagrilar().get(0);
        assertArrayEquals(new Object[]{ilk, ay, "Europe/Istanbul", "Europe/Istanbul", 73L, 73L}, c.parametreler());
        for (String alan : List.of("bildirim_zamani", "cozum_zamani"))
            assertTrue(c.sql().contains("count(*) from arizalar where sirket_id=? and " + alan + " >= bas and " + alan + " < son"));
        assertTrue(c.sql().contains("generate_series(0, ? - 1)"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4, 13})
    void gecersizGrafikDonemi(int ay) {
        reddedilir(HttpStatus.BAD_REQUEST, () -> servis.aylik(admin, ay));
        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"0,0,0,0,0,0,,", "1,1,1,0,0,1,,", "10,7,3,4,3,2,0.25,62.75"})
    void acikSayisiSurelerVeEksikPolitikalar(long toplam, long acik, long bekleyen, long devam,
            long cozulen, long kritik, BigDecimal ilk, BigDecimal cozum) throws Exception {
        var rs = mock(ResultSet.class);
        when(rs.getLong("toplam")).thenReturn(toplam);
        when(rs.getLong("bekleyen")).thenReturn(bekleyen);
        when(rs.getLong("mudahalede")).thenReturn(devam);
        when(rs.getLong("cozulen")).thenReturn(cozulen);
        when(rs.getLong("kritik")).thenReturn(kritik);
        when(rs.getBigDecimal("ilk")).thenReturn(ilk);
        when(rs.getBigDecimal("cozum")).thenReturn(cozum);
        when(db.queryForObject(anyString(), any(RowMapper.class), eq(73L))).thenAnswer(i ->
                i.<RowMapper<Istatistikler>>getArgument(1).mapRow(rs, 0));
        var sonuc = servis.istatistikler(admin);
        assertEquals(new Sayilar(toplam, acik, bekleyen, devam, cozulen, kritik), sonuc.sayilar());
        assertEquals(new Performans(ilk, cozum, null, null, List.of("MUDAHALE_HEDEFI", "TEKRARLAYAN_ARIZA")),
                sonuc.performans());
        String sql = cagrilar().get(0).sql();
        assertTrue(sql.contains("from arizalar where sirket_id=?"));
        assertTrue(sql.contains("filter (where durum='MUDAHALE_BEKLIYOR') bekleyen"));
        assertTrue(sql.contains("filter (where durum='MUDAHALE_EDILIYOR') mudahalede"));
        assertTrue(sql.contains("filter (where durum='COZUMLENDI') cozulen"));
        assertTrue(sql.contains("filter (where oncelik='KRITIK' and durum in ('MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR')) kritik"));
        assertTrue(sql.contains("avg(extract(epoch from mudahale_baslangici-bildirim_zamani)) ilk"));
        assertTrue(sql.contains("avg(extract(epoch from cozum_zamani-bildirim_zamani)) cozum"));
    }
}
