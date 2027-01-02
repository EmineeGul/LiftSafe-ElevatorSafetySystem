package com.liftsafe.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FinansIT {
    private final String schema="fin_"+UUID.randomUUID().toString().replace("-","");
    private final OturumBilgisi admin=new OturumBilgisi(1L,"A","B","",List.of("SUPER_ADMIN"),null);
    private final ObjectMapper json=new ObjectMapper().findAndRegisterModules();
    private final LocalDate today=LocalDate.now(ZoneId.of("Europe/Istanbul"));
    private JdbcTemplate db;
    private com.zaxxer.hikari.HikariDataSource pool;
    private TransactionTemplate tx;
    private TahsilatServisi yaz;
    private FinansServisi oku;
    private Flyway flyway;
    private long id,fatura;

    @BeforeAll void hazirla() {
        int port=Integer.parseInt(System.getenv("PDD_IZOLE_PORT"));
        assertTrue(port>=10000 && port<=65535);
        var ds=new DriverManagerDataSource("jdbc:postgresql://127.0.0.1:"+port+"/pdd044_test?currentSchema="+schema,
            "pdd044",Objects.requireNonNull(System.getenv("PDD_IZOLE_PAROLA")));
        pool=new com.zaxxer.hikari.HikariDataSource();
        pool.setDataSource(ds);
        pool.setMaximumPoolSize(4);
        pool.setMinimumIdle(1);
        db=new JdbcTemplate(pool);
        assertEquals("pdd044_test",db.queryForObject("select current_database()",String.class));
        db.execute("create schema "+schema);
        var cfg=Flyway.configure().dataSource(ds).schemas(schema);
        cfg.target("34").load().migrate();
        db.execute("""
            insert into sirketler(ad,vergi_no) values ('Eski','1');
            insert into kullanicilar(ad,soyad,eposta,parola) values ('A','B','finans@example.org','x');
            insert into platform_sirket_profili(sirket_id,abonelik_durumu) values (1,'AKTIF');
            insert into sirket_fatura values (1,'F','IT',current_date-2,current_date,100);
            insert into sirket_tahsilat values (1,'ESKI','F',now(),20.15,'Kart');
            """);
        flyway=cfg.target("37").load();
        assertEquals(3,flyway.migrate().migrationsExecuted);
        tx=new TransactionTemplate(new DataSourceTransactionManager(pool));
        yaz=new TahsilatServisi(db,new FaturaPdf(""));
        oku=new FinansServisi(db,new AbonelikServisi(db,null));
    }

    @AfterAll void kapat() {
        try {
            if (db!=null) db.execute("drop schema if exists "+schema+" cascade");
        } finally {
            if (pool!=null) pool.close();
        }
    }

    @BeforeEach void sirket() {
        id=db.queryForObject("insert into sirketler(ad,vergi_no) values('Finans',nextval(pg_get_serial_sequence('sirketler','id'))::text) returning id",Long.class);
        db.update("insert into platform_sirket_profili(sirket_id,abonelik_durumu) values (?,'AKTIF')",id);
        fatura=db.queryForObject("""
            insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar)
            values(?,'F','IT',?::date-3,?::date-1,100.01) returning fatura_id
            """,Long.class,id,today,today);
    }

    private TahsilatServisi.Istek istek(String tur,Object... args) {
        var q=new HashMap<String,Object>();
        q.put("tur",tur);
        q.put("istek",UUID.randomUUID());
        q.put("gerekce","Kontrol");
        for(int i=0;i<args.length;i+=2) q.put((String)args[i],args[i+1]);
        return json.convertValue(q,TahsilatServisi.Istek.class);
    }
    private void uygula(TahsilatServisi.Istek q) {
        tx.executeWithoutResult(s->yaz.uygula(admin,id,q,null));
    }
    private long no(String tablo,String alan) {
        return db.queryForObject("select max("+alan+") from "+tablo+" where sirket_id=?",Long.class,id);
    }
    private long odeme(String ref,String tutar) {
        uygula(istek("ODEME","fatura",fatura,"tutar",tutar,"referans",ref,"yontem","EFT"));
        return no("sirket_tahsilat","odeme_id");
    }
    private long dogrula() {
        long n=odeme("A","100.01");
        uygula(istek("DOGRULA","odeme",n,"dekontVar",false));
        return n;
    }
    private void tutar(String alan,String beklenen) {
        var veri=(Map<?,?>)oku.oku(admin,id,null,null,6,"ozet");
        assertEquals(0,new BigDecimal(beklenen).compareTo((BigDecimal)veri.get(alan)),alan);
    }
    private long talep(long n,String tutar) {
        uygula(istek("IADE_TALEP","odeme",n,"tutar",tutar));
        return no("finans_iade_talebi","id");
    }
    private long isle(long n,String tutar) {
        long t=talep(n,tutar);
        uygula(istek("IADE_ONAY","odeme",n,"talep",t,"asama","TALEP"));
        uygula(istek("IADE_ISLEM","odeme",n,"talep",t,"asama","ONAY"));
        return t;
    }
    private TahsilatServisi.Istek tamam(long n,long t,String ref,boolean teyit) {
        return istek("IADE_TAMAM","odeme",n,"talep",t,"asama","ISLEM","referans",ref,"teyit",teyit);
    }

    @Test
    void dekontYuklemeRetVeSirketSiniri() throws Exception {
        long n=odeme("A","20.03");
        var out=new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(2,2,1),"png",out);
        var file=new MockMultipartFile("dosya","a.png","image/png",out.toByteArray());
        var q=istek("DEKONT","odeme",n,"dekontVar",false);
        tx.executeWithoutResult(s->yaz.uygula(admin,id,q,file));
        assertArrayEquals(out.toByteArray(),yaz.belge(admin,id,"dekont",n).veri());
        assertThrows(AsansorApiException.class,()->yaz.belge(admin,1,"dekont",n));
        tutar("tahsilat","0");
        assertThrows(AsansorApiException.class,()->uygula(istek("DOGRULA","odeme",n,"dekontVar",false)));
        uygula(istek("REDDET","odeme",n,"dekontVar",true));
        assertThrows(AsansorApiException.class,()->uygula(istek("DOGRULA","odeme",n,"dekontVar",true)));
        tutar("geciken","100.01");
        long ikinci=odeme("B","100.01");
        tx.executeWithoutResult(s->yaz.uygula(admin,id,istek("DEKONT","odeme",ikinci,"dekontVar",false),file));
        tutar("tahsilat","0");
        uygula(istek("DOGRULA","odeme",ikinci,"dekontVar",true));
        tutar("tahsilat","100.01");
    }

    @Test
    void kismiOdemeLimitVeAudit() {
        long n=odeme("A","35.79");
        assertThrows(AsansorApiException.class,()->odeme("B","64.23"));
        assertThrows(DataIntegrityViolationException.class,()->odeme("A","0.01"));
        uygula(istek("DOGRULA","odeme",n,"dekontVar",false));
        tutar("tahsilat","35.79");
        tutar("geciken","64.22");
        assertThrows(AsansorApiException.class,()->uygula(istek("IPTAL","fatura",fatura)));
        assertEquals(1,db.queryForObject("""
            select count(*) from sirket_yonetim_audit where sirket_id=? and islem_sahibi=1 and zaman is not null
            and gerekce='Kontrol' and onceki->>'durum'='BEKLIYOR' and sonraki->>'durum'='DOGRULANDI'
            and (sonraki->>'tutar')::numeric=35.79
            """,Integer.class,id));
    }

    @Test
    void kismiVeTamIadeMukkerrerReferans() {
        long n=dogrula();
        var ilk=tamam(n,isle(n,"35.79"),"X",true);
        uygula(ilk);
        tutar("iade","35.79");
        tutar("net","64.22");
        assertThrows(AsansorApiException.class,()->uygula(ilk));
        assertThrows(AsansorApiException.class,()->talep(n,"64.23"));
        long ikinci=isle(n,"64.22");
        assertThrows(DataIntegrityViolationException.class,()->uygula(tamam(n,ikinci,"X",true)));
        uygula(tamam(n,ikinci,"Y",true));
        tutar("net","0");
        tutar("iade","100.01");
        tutar("tahsilat","100.01");
        assertThrows(AsansorApiException.class,()->talep(n,"0.01"));
    }

    @Test
    void duzeltmeVeIptalGecmisiKorur() {
        uygula(istek("DUZELT","fatura",fatura,"numara","D","donem","IT","tarih",today.toString(),
            "vade",today.toString(),"tutar","89.99"));
        tutar("fatura","89.99");
        tutar("bekleyen","89.99");
        assertThrows(AsansorApiException.class,()->odeme("X","1"));
        long yeni=no("sirket_fatura","fatura_id");
        uygula(istek("IPTAL","fatura",yeni));
        tutar("fatura","0");
        tutar("geciken","0");
        assertEquals(2,db.queryForObject("select count(*) from finans_fatura_gecmisi where sirket_id=? and iptal is not null",Integer.class,id));
        assertEquals(yeni,db.queryForObject("select yerine from finans_fatura_iptal where fatura_id=?",Long.class,fatura));
    }

    @Test
    void auditTekrariTumYazimiGeriAlir() {
        var q=istek("ODEME","fatura",fatura,"tutar","10","referans","A","yontem","Kart");
        uygula(q);
        long n=no("sirket_tahsilat","odeme_id");
        assertThrows(DataIntegrityViolationException.class,()->uygula(istek("DOGRULA","odeme",n,"dekontVar",false,"istek",q.istek())));
        tutar("tahsilat","0");
        assertEquals("BEKLIYOR",db.queryForObject("select durum from sirket_tahsilat where odeme_id=?",String.class,n));
    }

    @Test
    void eszamanliTahsilattaBakiyeAsilamaz() throws Exception {
        var pool=Executors.newFixedThreadPool(2);
        var basla=new CyclicBarrier(2);
        try {
            List<Future<Integer>> sonuc=new ArrayList<>();
            for (String ref:List.of("A","B")) sonuc.add(pool.submit(()->{
                basla.await(10,TimeUnit.SECONDS);
                try { odeme(ref,"60"); return 200; }
                catch(AsansorApiException e) { return e.getDurum().value(); }
            }));
            assertEquals(Set.of(200,409),Set.of(sonuc.get(0).get(20,TimeUnit.SECONDS),sonuc.get(1).get(20,TimeUnit.SECONDS)));
            assertEquals(1,db.queryForObject("select count(*) from sirket_tahsilat where sirket_id=?",Integer.class,id));
        } finally { pool.shutdownNow(); }
    }

    @Test
    void sifirTutarliOdemeAlinmaz() {
        assertThrows(DataIntegrityViolationException.class, () -> odeme("A", "0"));
        tutar("geciken", "100.01");
    }

    @Test
    void kurustanKucukOdemeAlinmaz() {
        assertThrows(DataIntegrityViolationException.class, () -> odeme("A", "0.001"));
        tutar("tahsilat", "0");
    }

    @Test
    void onaysizOdemeIadeEdilemez() {
        long n = odeme("A", "10");
        assertThrows(AsansorApiException.class, () -> talep(n, "5"));
    }

    @Test
    void iadeHariciTeyitBekler() {
        long n = dogrula();
        long t = isle(n, "20");
        assertThrows(AsansorApiException.class, () -> uygula(tamam(n, t, "X", false)));
        tutar("tahsilat", "100.01");
    }

    @Test
    void vadeGunundeBorcGecikmez() {
        db.update("""
            insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar)
            values(?,'G','IT',?,?,100.01)
            """, id, today, today);
        tutar("geciken", "100.01");
        tutar("bekleyen", "100.01");
    }

    @Test
    void onayliOdemeIkinciKezDogrulanmaz() {
        long n = dogrula();
        assertThrows(AsansorApiException.class, () -> uygula(istek("DOGRULA", "odeme", n, "dekontVar", false)));
        tutar("tahsilat", "100.01");
    }
}
