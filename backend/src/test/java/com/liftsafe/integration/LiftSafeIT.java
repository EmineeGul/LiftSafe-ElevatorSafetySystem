package com.liftsafe.integration;

import com.fasterxml.jackson.databind.*;
import java.time.*;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties={"liftsafe.test-admin.etkin=false","liftsafe.izleme.external=false"})
@AutoConfigureMockMvc(printOnlyOnFailure=false, print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@org.springframework.transaction.annotation.Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LiftSafeIT {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry r) {
        int port = Integer.parseInt(System.getenv("PDD_IZOLE_PORT"));
        if (port < 10000) throw new IllegalArgumentException();
        String url = "jdbc:postgresql://127.0.0.1:" + port + "/pdd044_test";
        String password = Objects.requireNonNull(System.getenv("PDD_IZOLE_PAROLA"));
        for (String key : List.of("spring.datasource.", "spring.flyway.")) {
            r.add(key+"url", () -> url);
            r.add(key+"password", () -> password);
            r.add(key+"username", () -> "pdd044");
        }
        r.add("spring.flyway.user", () -> "pdd044");
        r.add("spring.datasource.hikari.jdbc-url", () -> url);
        String secret = Base64.getEncoder().encodeToString(new java.security.SecureRandom().generateSeed(32));
        r.add("LIFTSAFE_JWT_SECRET", () -> secret);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate db;
    @Autowired PasswordEncoder encoder;
    @Autowired Flyway flyway;
    @Autowired jakarta.persistence.EntityManager entityManager;
    static final String PASS = UUID.randomUUID().toString();
    private static String fixtureHash;

    // Only the immutable credential follows the suite-scoped random password.
    private static synchronized String fixtureHash(PasswordEncoder encoder) {
        if (fixtureHash == null) fixtureHash = encoder.encode(PASS);
        return fixtureHash;
    }
    static final String USERS = "/api/sirket-admin/kullanicilar";
    static final String ACTION = "/api/arizalar/1/mudahale";
    static final String PROFILE = """
        {"ad":"Deniz","soyad":"Test","eposta":"a@example.org"}
        """;
    String admin;

    @BeforeEach void seed() throws Exception {
        assertEquals("pdd044_test", value("select current_database()"));
        if (!org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()) return;
        db.execute("""
            select setval(pg_get_serial_sequence('sirketler','id'),1,false);
            select setval(pg_get_serial_sequence('kullanicilar','id'),1,false);
            select setval(pg_get_serial_sequence('asansorler','id'),1,false);
            select setval(pg_get_serial_sequence('arizalar','id'),1,false);
            select setval(pg_get_serial_sequence('bakimlar','id'),1,false);
            select setval(pg_get_serial_sequence('denetim_sablonlari','id'),1,false);
            insert into sirketler(ad,vergi_no) values ('A','1'),('B','2');
            insert into kullanicilar(sirket_id,ad,soyad,eposta,parola,parola_degistirilmeli)
            select s,n,'Test',n||'@example.org',?,false from
            (values (1,'a'),(2,'b'),(1,'t'),(1,'u')) v(s,n) order by n;
            insert into kullanici_rolleri select k.id,r.id from kullanicilar k join roller r
            on r.ad=case when k.id<3 then 'SIRKET_ADMIN' else 'TEKNISYEN' end;
            insert into asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
            select id,id,gen_random_uuid(),ad,ad,ad,ad,ad,ad from sirketler order by id;
            insert into arizalar(sirket_id,asansor_id,ariza_numarasi,baslik,aciklama,ariza_turu,
                bildirim_kaynagi,oncelik,olusturan_kullanici_id,bildirim_zamani)
            select id,id,'AR-'||ad,ad,ad,'DIGER','Test','NORMAL',id,now()-interval '1 hour' from sirketler order by id;
            insert into bakimlar(sirket_id,asansor_id,bakim_numarasi,bakim_turu,bakim_durumu,oncelik,
                planlanan_tarih,sorumlu_personel_id,olusturan_kullanici_id,istek_id,bakim_basligi,
                planlanan_baslangic_saati,tahmini_bitis_saati,tahmini_sure_dakika,sablon_id,sablon_kopyasi)
            select 1,1,'BK-1',tur,'PLANLANDI','NORMAL',current_date,3,1,gen_random_uuid(),'Bakim',
                '10:00','11:00',60,id,to_jsonb(s) from bakim_sablonlari s where id=1;
            insert into denetim_sablonlari(sirket_id,ad,surum,denetim_turu,aktif,kategoriler)
            values(1,'Test',1,'Genel',true,'[{"kod":"K","ad":"Kabin","zorunlu":true,"maddeler":["Kapi"]}]');
            """, (org.springframework.jdbc.core.PreparedStatementCallback<Boolean>) statement -> {
                statement.setString(1, fixtureHash(encoder));
                return statement.execute();
            });
        admin = login("a", PASS, 200);
    }

    String value(String sql) { return db.queryForObject(sql,String.class); }

    static final String PLATFORM = "/api/super-admin/sirketler";
    private static final String YENI = PLATFORM+"/yeni";
    private static final String FIRMA = """
        {"unvan":"Yazılım AŞ","kisa":"Yazılım","tur":"Anonim","vergi":"1234567890","daire":"Merkez",
        "il":"İzmir","ilce":"Konak","adres":"Sokak","mail":"firma@example.org","tel":"05555555555",
        "sektor":"Montaj","ad":"Emine","soyad":"Gül","rol":"SIRKET_ADMIN"}
        """;
    private static final String GECICI = "Aa!" + UUID.randomUUID() + "1";

    private String ayarlar060() {
        String paket = value("""
            insert into platform_paket(ad,aktif,aylik,kdv,kullanici,asansor,depolama_gb,deneme_gun)
            values('IT',true,100.05,20,5,10,2,7) returning id
            """);
        return """
            {"paket":%s,"donem":"Aylık","basla":"2026-12-01","deneme":7,"indirim":10,"ozel":true,
            "kullanici":6,"asansor":10,"depolama":2,"gerekce":"Ek ekip","moduller":["GUVENLIK","AUDIT"],
            "roller":["SIRKET_ADMIN"],"listeler":[],"fatura":"Test","no":"1234567890","fadres":"İzmir",
            "fm":"f@example.org","ft":"E-Fatura","yontem":"Kredi kartı","kontrol":true}
            """.formatted(paket);
    }

    private MockHttpServletRequestBuilder kayit060(String id,String ayar) {
        return multipart(YENI)
            .file("parola",GECICI.getBytes())
            .file(new org.springframework.mock.web.MockMultipartFile("sirket","s.json","application/json",FIRMA.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .file(new org.springframework.mock.web.MockMultipartFile("ayar","a.json","application/json",ayar.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .param("istekId",id);
    }

    @Test void belgeKotaVeAbonelikAyniSirketeBaglanir() throws Exception {
        var req = (org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder)
                kayit060(UUID.randomUUID().toString(),ayarlar060());
        var out = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(4,4,1),"png",out);
        req.file(new org.springframework.mock.web.MockMultipartFile("belge","ek.png","image/png",out.toByteArray()));
        call(req,platformToken(),null,201);
        assertArrayEquals(out.toByteArray(),db.queryForObject("""
            select d.icerik from sirket_kayit_dosyasi d
            join platform_sirket_profili p using(sirket_id)
            join sirket_yapilandirma y using(sirket_id)
            join sirket_olusturma_audit a using(sirket_id)
            where d.sira=1 and p.kullanici_limiti=6 and p.asansor_limiti=10
            and p.abonelik_bitisi=y.bitis and y.bitis=date '2027-01-07'
            """,byte[].class));
    }

    @Test void yeniSirketRolVePaketSiniri() throws Exception {
        String ayar = ayarlar060();
        call(kayit060(UUID.randomUUID().toString(),ayar),admin,null,403);
        String token = platformToken();
        var hatalar = mapper.readTree(call(post(YENI+"/ayarlar"),token,ayar.replace("Ek ekip"," ").replace("AUDIT","STOK"),200)).path("hatalar");
        assertTrue(hatalar.has("kota") && hatalar.has("modul"));
        assertTrue(mapper.readTree(call(post(YENI+"/onizleme"),token,FIRMA.replace("SIRKET_ADMIN","SUPER_ADMIN"),200))
                .path("hatalar").has("rol"));
    }

    @Test void donemFinansVeDogrulanmamisOdeme() throws Exception {
        var ozet = mapper.readTree(call(post(YENI+"/ayarlar"),platformToken(),ayarlar060(),200));
        assertEquals("2027-01-07",ozet.path("bitis").asText());
        assertEquals(6,ozet.path("kullanici").asInt());
        assertEquals("Doğrulanmadı",ozet.at("/hesap/odeme").asText());
        assertEquals(108.05,ozet.at("/hesap/toplam").asDouble(),0.0001);
    }

    @Test void yeniSirketTekrarKodParolaVeDenetim() throws Exception {
        var token = platformToken();
        var ayar = ayarlar060();
        var id = UUID.randomUUID().toString();
        db.update("update kullanicilar set eposta='EG.YAZILIM@gmail.com' where id=4");
        var ilk = call(kayit060(id,ayar),token,null,201);
        assertEquals(ilk,call(kayit060(id,ayar),token,null,201));
        var sonuc = mapper.readTree(ilk);
        assertEquals("eg.yazilim2@gmail.com",sonuc.path("eposta").asText());
        assertEquals("LS-"+value("select sirket_id from sirket_olusturma_audit"),sonuc.path("kod").asText());
        var hash = value("""
            select k.parola from kullanicilar k join sirket_olusturma_audit a on a.yonetici_id=k.id
            join kullanici_rolleri kr on kr.kullanici_id=k.id join roller r on r.id=kr.rol_id
            join sirket_yapilandirma y on y.sirket_id=k.sirket_id
            where a.islem_sahibi=1 and r.ad='SIRKET_ADMIN' and k.parola_degistirilmeli and y.depolama_gb=2
            """);
        assertTrue(hash.startsWith("$2") && encoder.matches(GECICI,hash));
        call(kayit060(UUID.randomUUID().toString(),ayar),token,null,409);
    }

    @Test
    @org.springframework.transaction.annotation.Transactional(propagation=org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    @Order(2000000000)
    void gecersizBelgeGercekTransactionGeriAlir() throws Exception {
        String ayar = ayarlar060();
        long id = db.queryForObject("""
            insert into kullanicilar(ad,soyad,eposta,parola,parola_degistirilmeli)
            values('IT','Test','rollback@example.org',?,false) returning id
            """,Long.class,encoder.encode(PASS));
        try {
            db.update("insert into kullanici_rolleri select ?,id from roller where ad='SUPER_ADMIN'",id);
            var req = (org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder)
                    kayit060(UUID.randomUUID().toString(),ayar);
            req.file(new org.springframework.mock.web.MockMultipartFile("belge","fake.pdf","application/pdf",new byte[]{1}));
            call(req,login("rollback",PASS,200),null,415);
            assertEquals("0",value("select count(*) from sirketler where vergi_no='1234567890'"));
            assertEquals("0",value("select count(*) from kullanicilar where kaydeden_id="+id));
            assertEquals("0",value("select count(*) from sirket_olusturma_audit where islem_sahibi="+id));
            assertEquals("0",value("select count(*) from sirket_kayit_dosyasi"));
        } finally {
            // Kalıcı geçmişe bağlı fikstürler izole küme ile birlikte kaldırılır.
            // V32 fiyat geçmişi silinemez. Yalnız izole kümede kalan fikstürü katalogdan çıkar.
            db.update("update platform_paket set aktif=false,ad='rollback-'||id where ad='IT'");
        }
    }

    static final String DURUM = PLATFORM + "/LS-2/durum";
    static final String LISTE = """
        {"ara":"İZMİR","durum":"Aktif","alan":"ad","yon":-1,"sayfa":2,"boyut":10,"sutunlar":["ad"]}
        """;

    private static final String IZLEME="/api/super-admin/sistem-izleme";

    @Test void izlemeRolVeGizlilik() throws Exception {
        for (String suffix : List.of("","/operasyon","/loglar","/detay")) {
            call(get(IZLEME+suffix),null,null,401);
            call(get(IZLEME+suffix),admin,null,403);
        }
        String token=platformToken();
        call(get("/actuator/health"),token,null,403);
        call(get(IZLEME+"?dakika=17"),token,null,400);
        call(get(IZLEME+"?ortam=uzak"),token,null,400);
        String body=call(get(IZLEME+"/operasyon"),token,null,200);
        assertTrue(mapper.readTree(body).path("companies").isArray());
        assertFalse(body.contains(token) || body.contains("@example.org") || body.contains(PASS));
    }

    @Test void izlemePostgresFlyway() throws Exception {
        String token=platformToken();
        var data=mapper.readTree(call(get(IZLEME+"/detay"),token,null,200));
        assertTrue(data.at("/db/size").asDouble()>0);
        assertEquals(db.queryForObject("select current_setting('max_connections')::int",Integer.class),
            data.at("/db/capacity").asInt());
        assertEquals(flyway.info().current().getVersion().toString(),data.at("/flyway/version").asText());
        assertTrue(data.at("/flyway/valid").asBoolean());
        assertEquals(0,data.at("/flyway/pending").asInt(-1));
        assertEquals(0,data.at("/flyway/failed").asInt(-1));
        assertTrue(data.at("/flyway/passed").asInt()>=37);
        assertFalse(data.hasNonNull("ci") || data.hasNonNull("github"));
    }

    @Test void izlemeSaglikVeJvm() throws Exception {
        String token=platformToken();
        String body=call(get(IZLEME),token,null,200);
        var data=mapper.readTree(body);
        assertEquals("UP",data.at("/servisler/PostgreSQL").asText());
        assertTrue(data.at("/son/heap").asDouble()>0);
        assertTrue(data.at("/son/nonHeap").asDouble()>0);
        assertTrue(data.at("/son/thread").asInt()>0);
        assertTrue(data.at("/son/uptime").asDouble()>0);
        assertTrue(data.path("seri").size()>0);
    }
    private static final String AYAR="/api/super-admin/sistem-ayarlari";

    private com.fasterxml.jackson.databind.node.ObjectNode taslak065(String token) throws Exception {
        var kayit=mapper.readTree(call(get(AYAR),token,null,200)).required("kayit");
        var q=mapper.createObjectNode().put("surum",kayit.required("surum").longValue())
            .put("gerekce","Uyumluluk").put("onay",true).put("parola",PASS);
        q.set("ayar",kayit.required("ayar"));
        return q;
    }

    private void politika065(Map<String,?> fields) throws Exception {
        assertEquals(1,db.update("update platform_ayarlari set ek=ek || ?::jsonb",mapper.writeValueAsString(fields)));
    }

    @Test void ayarYetkisiVeZorunluKurallar() throws Exception {
        call(get(AYAR),null,null,401);
        call(get(AYAR),admin,null,403);
        call(put(AYAR),login("t",PASS,200),"{}",403);
        var token=platformToken();
        var q=taslak065(token);
        var a=(com.fasterxml.jackson.databind.node.ObjectNode)q.required("ayar");
        for (String key:List.of("audit","sirketIzolasyonu","kritikAriza","kritikBulgu")) {
            a.put(key,false);
            call(post(AYAR+"/dogrula"),token,q.toString(),400);
            a.remove(key);
        }
        a.put("minimum",11);
        call(put(AYAR),token,q.toString(),400);
        assertEquals("1",value("select surum from platform_ayarlari"));
    }

    @Test void v38V39KalicilikSurumVeVarsayilanlar() throws Exception {
        flyway.validate();
        assertTrue(Arrays.stream(flyway.info().applied()).map(m->m.getVersion().toString()).toList().containsAll(List.of("38","39")));
        assertEquals("10",value("select count(*) from pg_trigger where tgname='platform_dosya_siniri'"));
        var token=platformToken();
        var q=taslak065(token);
        ((com.fasterxml.jackson.databind.node.ObjectNode)q.at("/ayar/ek")).put("cpu",82).put("metrikSn",15);
        call(post(AYAR+"/dogrula"),token,q.toString(),200);
        assertEquals("1",value("select surum from platform_ayarlari"));
        call(put(AYAR),token,q.toString(),200);
        call(put(AYAR),token,q.toString(),409);
        var panel=mapper.readTree(call(get(AYAR),token,null,200));
        assertEquals(82,panel.at("/kayit/ayar/ek/cpu").intValue());
        assertEquals(82,mapper.readTree(call(get(IZLEME+"/operasyon"),token,null,200)).at("/limits/cpu").intValue());
        assertEquals(1,panel.required("gecmis").size());
        assertEquals(1,panel.at("/gecmis/0/yonetici").longValue());
        assertEquals("Uyumluluk",panel.at("/gecmis/0/gerekce").textValue());
        assertEquals(30,panel.at("/gecmis/0/eski/metrikSn").intValue());
        assertEquals(15,panel.at("/gecmis/0/yeni/metrikSn").intValue());
        assertEquals(2,panel.at("/gecmis/0/yeni").size());
        assertFalse(panel.toString().contains(PASS) || panel.toString().contains(token));
        q.put("surum",2).set("ayar",panel.required("varsayilan"));
        call(put(AYAR),token,q.toString(),200);
        assertEquals(panel.required("varsayilan"),taslak065(token).required("ayar"));
        assertEquals("2",value("select count(*) from platform_ayar_audit"));
    }

    @Test void acikOnayVeYenidenDogrulama() throws Exception {
        var token=platformToken();
        var q=taslak065(token);
        ((com.fasterxml.jackson.databind.node.ObjectNode)q.required("ayar")).put("minimum",16);
        call(put(AYAR),token,q.put("onay",false).toString(),400);
        q.put("onay",true).put("parola",UUID.randomUUID().toString());
        for(int i=0;i<5;i++) call(put(AYAR),token,q.toString(),403);
        call(put(AYAR),token,q.put("parola",PASS).toString(),403);
        assertEquals("12",value("select minimum from platform_ayarlari"));
        assertEquals("0",value("select count(*) from platform_ayar_audit"));
        assertEquals("1",value("select count(*) from platform_giris_sayaci where kapsam='AYAR' and bitis>now()"));
        login("a",PASS,200);
    }

    @Autowired com.liftsafe.service.PlatformAyarServisi platformAyar;

    @Test
    @org.springframework.transaction.annotation.Transactional(propagation=org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    @Order(2000000001)
    void auditCakismasiGercekKaydiGeriAlir() {
        long id=db.queryForObject("insert into kullanicilar(ad,soyad,eposta,parola,parola_degistirilmeli) values('IT','A','audit@example.org',?,false) returning id",Long.class,encoder.encode(PASS));
        db.update("insert into kullanici_rolleri select ?,id from roller where ad='SUPER_ADMIN'",id);
        var o=new com.liftsafe.dto.OturumBilgisi(id,"IT","A","",List.of("SUPER_ADMIN"),null);
        var once=platformAyar.panel(o).kayit();
        com.fasterxml.jackson.databind.node.ObjectNode a=mapper.valueToTree(once.ayar());
        a.put("minimum",17);
        db.update("insert into platform_ayar_audit values(?,?,now(),'Uyumluluk','{}','{}')",once.surum()+1,id);
        assertThrows(org.springframework.dao.DuplicateKeyException.class,
            () -> platformAyar.kaydet(o,once.surum(),a,"Uyumluluk",PASS));
        assertEquals(once,platformAyar.panel(o).kayit());
    }

    @Test void ilkParolaVeJwtSuresi() throws Exception {
        db.update("update platform_ayarlari set minimum=18,jwt=7");
        db.update("update kullanicilar set parola_degistirilmeli=true where id=3");
        entityManager.clear();
        String next=UUID.randomUUID().toString();
        for (int n:List.of(17,18)) {
            String p=next.substring(0,n);
            String body=mapper.writeValueAsString(Map.of("eposta","t@example.org","parola",PASS,"yeniParola",p,"tekrar",p));
            var res=mapper.readTree(call(post("/api/auth/giris"),null,body,n==17?409:200));
            if(n==17) assertFalse(res.has("token"));
            else {
                var claims=mapper.readTree(Base64.getUrlDecoder().decode(res.required("token").asText().split("[.]")[1]));
                assertEquals(420,claims.required("exp").asLong()-claims.required("iat").asLong());
            }
        }
    }

    @Test void hesapKilidiSuresiVeSirketIzolasyonu() throws Exception {
        db.update("update platform_ayarlari set deneme=3,kilit=10");
        for(int i=0;i<3;i++) login("a","invalid",401);
        login("a",PASS,401);
        login("b",PASS,200);
        assertEquals(1,db.update("update platform_giris_sayaci set bitis=now()-interval '1 second' where kullanici_id=1 and kapsam='GIRIS' and bitis>now()"));
        login("a",PASS,200);
        assertEquals("0",value("select count(*) from platform_giris_sayaci where kullanici_id=1"));
    }

    @Test void fiyatDegisimiPolitikasi() throws Exception {
        var jwt=kur062();
        var url=PK+"/"+sozlesme(jwt).required("paketId").asLong();
        var paket=oku062(jwt,url);
        politika065(Map.of("fiyatDegisimi",false));
        yaz062(jwt,paket,"FIYAT",Map.of("aylik",250),400);
        assertEquals(paket.required("fiyatGecmisi"),oku062(jwt,url).required("fiyatGecmisi"));
        politika065(Map.of("fiyatDegisimi",true));
        yaz062(jwt,paket,"FIYAT",Map.of("aylik",250),200);
    }

    @Test void faturaPolitikasi() throws Exception {
        var jwt=kur062();
        politika065(Map.of("vade",2,"kdv",20,"onEk","LS-"));
        for (int i=0;i<4;i++) {
            var veri=mapper.writeValueAsBytes(Map.of("tur","FATURA","istek",UUID.randomUUID(),"gerekce","Kesim",
                "numara",i==1?"XX-1":"LS-1","donem","Aralık","tarih",bugun062.toString(),
                "vade",bugun062.plusDays(i==0?3:2).toString(),"tutar","120","oran",i==2?"10":"20"));
            call(multipart(FIN+"/3/islem").file(new org.springframework.mock.web.MockMultipartFile(
                "veri","veri.json","application/json",veri)),jwt,null,i==3?200:400);
        }
        assertEquals("20.00",value("select vergi from sirket_fatura where sirket_id=3"));
    }

    @Test void denetimPlanlamaSiniri() throws Exception {
        politika065(Map.of("denetimGun",1));
        plan(1,"[\"K\"]",400);
        politika065(Map.of("denetimGun",5));
        plan(1,"[\"K\"]",201);
    }

    @Test void bildirimVeDosyaPolitikasi() throws Exception {
        db.update("update kullanicilar set yeni_ariza=true,kritik_ariza=true,kritik_bulgu=true where id=1");
        politika065(Map.of("yeniAriza",false,"dosyaMb",1,"uzantilar","PDF"));
        var t=mapper.readTree(read("profil")).required("tercihler");
        assertFalse(t.required("yeniAriza").asBoolean());
        assertTrue(t.required("kritikAriza").asBoolean() && t.required("kritikBulgu").asBoolean());
        for(int n:List.of(100,1048577)) {
            String error=call(multipart("/api/profil/fotograf").file(new org.springframework.mock.web.MockMultipartFile(
                "dosya","a.png","image/png",new byte[n])),admin,null,n==100?400:413);
            assertTrue(error.contains(n==100?"uzantısı":"boyutu"),error);
        }
        assertNull(value("select profil_fotografi from kullanicilar where id=1"));
    }

    @Test void bakimModundaKritikKayitlarKorunur() throws Exception {
        politika065(Map.of("bakimModu",true,"duyuru","BAKIM"));
        assertTrue(mapper.readTree(read("platform-duyuru")).required("bakim").asBoolean());
        call(delete("/api/profil/fotograf"),admin,null,503);
        assertTrue(read("arizalar/1").contains("AR-A"));
        assertTrue(read("asansorler/1").contains("\"kod\":\"A\""));
        call(get("/api/arizalar/2"),admin,null,404);
        call(post("/api/bakimlar/1/baslat"),login("t",PASS,200),null,200);
    }

    String platformToken() throws Exception {
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='SUPER_ADMIN') where kullanici_id=1");
        entityManager.clear();
        return login("a",PASS,200);
    }

    @Test void platformRolSiniri() throws Exception {
        String teknisyen = login("t",PASS,200);
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='DENETCI') where kullanici_id=4");
        for (String token : List.of(admin,teknisyen,login("u",PASS,200))) {
            call(get(PLATFORM),token,null,403);
            call(post(PLATFORM+"/liste"),token,LISTE,403);
            call(post(PLATFORM+"/aktar/csv"),token,LISTE,403);
            call(post(PLATFORM+"/sutunlar"),token,"[\"ad\"]",403);
            call(patch(DURUM),token,degisim("Aktif","Pasif","0"),403);
        }
    }

    @Test void platformKotaVeAylikDagilim() throws Exception {
        String token = platformToken();
        db.execute("""
            insert into platform_sirket_profili(sirket_id,kullanici_limiti,asansor_limiti) values(1,2,5);
            update sirketler set aktif=false where id=2;
            insert into sirketler(ad,vergi_no,olusturma_tarihi) values('Eski','3',now()-interval '7 months');
            """);
        var ozet = mapper.readTree(call(get(PLATFORM),token,null,200));
        assertEquals("[2,1,1]",ozet.at("/aylar/5").toString());
        assertEquals(3,ozet.get("sirketler").size());
        for (var row : ozet.get("sirketler")) {
            if ("LS-1".equals(row.get("kod").asText())) {
                assertEquals(2,row.get("teknisyen").asInt());
                assertEquals(2,row.at("/kullanici/kullanim").asInt());
                assertEquals(2,row.at("/kullanici/limit").asInt());
                assertEquals(1,row.at("/asansor/kullanim").asInt());
                assertEquals(5,row.at("/asansor/limit").asInt());
                return;
            }
        }
        fail("LS-1");
    }

    @Test void ikinciSayfaVeTamFiltreliCsv() throws Exception {
        String token = platformToken();
        db.execute("""
            insert into sirketler(ad,vergi_no,aktif)
            select 'izmir-'||n,n::text,n<>22 from generate_series(10,22) n;
            insert into platform_sirket_profili(sirket_id,teknik_kayit)
            select id,true from sirketler where ad='izmir-21';
            """);
        var sonuc = mapper.readTree(call(post(PLATFORM+"/liste"),token,LISTE,200));
        assertEquals(11,sonuc.get("toplam").asInt());
        assertEquals(1,sonuc.get("kayitlar").size());
        assertEquals("izmir-10",sonuc.at("/kayitlar/0/ad").asText());
        String csv = call(post(PLATFORM+"/aktar/csv"),token,LISTE,200);
        assertEquals(11,csv.lines().filter(l -> l.contains("izmir-")).count());
        assertTrue(csv.contains("izmir-10") && csv.contains("izmir-20"));
        assertFalse(csv.contains("izmir-21") || csv.contains("izmir-22"));
    }

    String degisim(String eski,String yeni,String surum) throws Exception {
        return mapper.writeValueAsString(Map.of("eski",eski,"yeni",yeni,"surum",Long.parseLong(surum),
                "onay",true,"gerekce","  Talep  "));
    }

    @Test void durumGecmisiVeOturumIzolasyonu() throws Exception {
        String token = platformToken();
        String eskiToken = login("b",PASS,200);
        String once = value("select oturum_surumu from kullanicilar where id=3");
        String eski = "Aktif";
        for (String yeni : List.of("Pasif","Aktif","Askıya alındı","Aktif")) {
            String surum = value("select coalesce(max(id),0) from sirket_durum_audit where sirket_id=2");
            call(patch(DURUM),token,degisim(eski,yeni,surum),204);
            assertEquals(eski+"/"+yeni+"/Talep/1",value("""
                select concat_ws('/',eski_durum,yeni_durum,gerekce,islem_sahibi)
                from sirket_durum_audit where sirket_id=2 order by id desc limit 1
                """));
            assertEquals(yeni.equals("Aktif"),db.queryForObject("select aktif from sirketler where id=2",Boolean.class));
            eski = yeni;
        }
        call(patch(DURUM),token,degisim("Aktif","Pasif","0"),409);
        assertEquals("4",value("select count(*) from sirket_durum_audit where sirket_id=2"));
        assertEquals(once,value("select oturum_surumu from kullanicilar where id=3"));
        entityManager.clear();
        call(get("/api/profil"),eskiToken,null,401);
    }

    @Test void kotaEsikleriVeLimitsizSirket() throws Exception {
        String token = platformToken();
        db.update("insert into platform_sirket_profili(sirket_id,asansor_limiti) values(1,10)");
        for (int adet : List.of(7,8,9,10)) {
            db.update("""
                insert into asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
                select 1,1,gen_random_uuid(),'K'||n,'A','A','A','A','A'
                from generate_series((select count(*) from asansorler where sirket_id=1)+1,?::bigint) n
                """,adet);
            String renk = List.of("yesil","sari","turuncu","kirmizi").get(adet-7);
            String body = mapper.writeValueAsString(Map.of("kota",renk,"alan","ad","yon",1,
                    "sayfa",1,"boyut",10,"sutunlar",List.of("ad")));
            var sayfa = mapper.readTree(call(post(PLATFORM+"/liste"),token,body,200));
            assertEquals(1,sayfa.get("toplam").asInt());
            assertEquals(adet,sayfa.at("/kayitlar/0/asansor/kullanim").asInt());
        }
    }

    @Test void kritikArizaVeKendiSirketiEngeli() throws Exception {
        String token = platformToken();
        String istek = degisim("Aktif","Pasif","0");
        call(patch(PLATFORM+"/LS-1/durum"),token,istek,409);
        db.update("""
            insert into arizalar(sirket_id,asansor_id,ariza_numarasi,baslik,aciklama,ariza_turu,
                bildirim_kaynagi,oncelik,olusturan_kullanici_id,bildirim_zamani)
            values(2,2,'AR-K','Risk','Risk','DIGER','Test','KRITIK',2,now())
            """);
        call(patch(DURUM),token,istek,409);
        assertEquals("2",value("select count(*) from sirketler where aktif"));
        assertEquals("0",value("select count(*) from sirket_durum_audit"));
    }

    @Test void teknikSirketKorunur() throws Exception {
        String token = platformToken();
        db.update("insert into platform_sirket_profili(sirket_id,teknik_kayit) values(2,true)");
        assertFalse(call(get(PLATFORM),token,null,200).contains("LS-2"));
        call(patch(DURUM),token,degisim("Aktif","Pasif","0"),404);
        assertEquals("0",value("select count(*) from sirket_durum_audit"));
    }

    String call(MockHttpServletRequestBuilder req, String jwt, String body, int expected) throws Exception {
        if (jwt != null) req.header("Authorization","Bearer "+jwt);
        if (body != null) req.contentType("application/json").content(body);
        var res = mvc.perform(req).andReturn().getResponse();
        assertEquals(expected,res.getStatus(), res.getStatus() >= 400 ? res.getContentAsString() : "Unexpected success");
        return res.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    }

    String login(String name,String password,int status) throws Exception {
        String json = mapper.writeValueAsString(Map.of("eposta",name+"@example.org","parola",password));
        String result = call(post("/api/auth/giris"),null,json,status);
        return status==200 ? mapper.readTree(result).required("token").asText() : result;
    }

    String read(String path) throws Exception { return call(get("/api/"+path),admin,null,200); }

    private JsonNode detay061(String jwt,int id) throws Exception {
        return mapper.readTree(call(get(PLATFORM+"/"+id+"/detay"),jwt,null,200));
    }

    private void islem061(String jwt,int id,String tur,long surum,Map<String,?> alanlar,int durum) throws Exception {
        var veri = new HashMap<String,Object>();
        veri.put("tur",tur);
        veri.put("surum",surum);
        veri.put("istek",UUID.randomUUID());
        veri.put("gerekce","Entegrasyon kontrolü");
        veri.putAll(alanlar);
        call(post(PLATFORM+"/"+id+"/islem"),jwt,mapper.writeValueAsString(veri),durum);
    }

    @Test void sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz() throws Exception {
        for (var yol : List.of("detay","rapor","belgeler/1"))
            call(get(PLATFORM+"/1/"+yol),admin,null,403);
        islem061(admin,1,"NOT",0,Map.of("metin","Gizli"),403);
        assertEquals("0",value("select count(*) from sirket_yonetim_audit"));
    }

    @Test void detaySirketKapsamiVeKritikSayaclar() throws Exception {
        var jwt=platformToken();
        db.update("update arizalar set oncelik='KRITIK',guncelleyen_kullanici_id=olusturan_kullanici_id,guncelleme_tarihi=now()");
        db.update("update bakimlar set planlanan_tarih=current_date-2");
        var a=detay061(jwt,1);
        assertEquals(2,a.at("/kullanici/kullanim").intValue());
        assertEquals(2,a.at("/roller/TEKNISYEN").intValue());
        assertEquals(1,a.at("/uygunluk/DEGERLENDIRILMEDI").intValue());
        assertEquals(1,a.required("kritikAriza").intValue());
        assertEquals(1,a.required("geciken").intValue());
        assertEquals(0,detay061(jwt,2).required("geciken").intValue());
        db.update("insert into platform_sirket_profili(sirket_id,teknik_kayit) values(2,true)");
        call(get(PLATFORM+"/2/detay"),jwt,null,404);
    }

    @Test void tamOnIkiAyVeIstanbulGunSiniri() throws Exception {
        var jwt=platformToken();
        db.update("update sirketler set olusturma_tarihi='2023-12-01' where id=2");
        db.update("update kullanicilar set olusturma_tarihi='2024-01-31 21:00:00+00' where sirket_id=2");
        db.update("update asansorler set olusturma_tarihi='2024-01-31 20:59:59+00' where sirket_id=2");
        var a=mapper.readTree(call(get(PLATFORM+"/2/detay?baslangic=2024-01-01&bitis=2024-12-31"),jwt,null,200)).required("aylar");
        assertEquals(12,a.size());
        assertEquals(1,a.at("/0/asansor").intValue());
        assertEquals(1,a.at("/1/kullanici").intValue());
        assertTrue(a.at("/0/bakim").isNull());
        assertTrue(a.at("/0/kullanici").isNumber());
        assertEquals(0,a.at("/0/kullanici").intValue());
    }

    @Test void dahiliNotVeSurumCakismasi() throws Exception {
        var jwt=platformToken();
        var not=Map.of("metin","Dahili kayıt");
        islem061(jwt,2,"NOT",0,not,200);
        islem061(jwt,2,"NOT",0,not,409);
        var s=detay061(jwt,2);
        assertEquals("Dahili kayıt",s.at("/notlar/0/metin").asText());
        assertEquals("Dahili not eklendi",s.at("/hareketler/0/islem").asText());
        assertFalse(detay061(jwt,1).toString().contains("Dahili kayıt"));
        assertEquals("0",value("select count(*) from hesap_hareketleri where islem like '%Dahili kayıt%'"));
    }

    @Test void sonYoneticiVeYabanciHesapKorunur() throws Exception {
        var jwt=platformToken();
        islem061(jwt,2,"KAPAT",0,Map.of("hedef",2),409);
        islem061(jwt,2,"SIFIRLA",0,Map.of("hedef",3,"gecici",GECICI),404);
        assertEquals("0",value("select count(*) from sirket_yonetim_audit"));
        assertEquals("true",value("select aktif::text from kullanicilar where id=2"));
    }

    @Test void yoneticiEklePasiflestirVeEtkinlestir() throws Exception {
        var jwt=platformToken();
        islem061(jwt,2,"EKLE",0,Map.of("ad","Ada","soyad","Test","gecici",GECICI),200);
        var s=detay061(jwt,2);
        assertEquals(2,s.required("yoneticiler").size());
        assertEquals("Bekliyor",s.at("/yoneticiler/1/aktivasyon").asText());
        islem061(jwt,2,"KAPAT",s.required("yonetimSurumu").asLong(),Map.of("hedef",2),200);
        var pasif=detay061(jwt,2);
        assertFalse(pasif.at("/yoneticiler/0/aktif").asBoolean());
        islem061(jwt,2,"AC",pasif.required("yonetimSurumu").asLong(),Map.of("hedef",2),200);
        assertTrue(detay061(jwt,2).at("/yoneticiler/0/aktif").asBoolean());
    }

    @Test void parolaSifirlamaOturumuGecersizKilar() throws Exception {
        var jwt=platformToken();
        String eski=login("b",PASS,200);
        islem061(jwt,2,"SIFIRLA",0,Map.of("hedef",2,"gecici","zayif"),400);
        islem061(jwt,2,"SIFIRLA",0,Map.of("hedef",2,"gecici",GECICI),200);
        assertEquals("1",value("select oturum_surumu from kullanicilar where id=2"));
        // JDBC değişikliğini yeni HTTP isteğindeki gibi JPA önbelleği dışında oku.
        entityManager.clear();
        call(get("/api/auth/oturum"),eski,null,401);
        login("b",GECICI,409);
        var detay=detay061(jwt,2).toString();
        assertFalse(detay.contains(GECICI) || detay.contains(value("select parola from kullanicilar where id=2")));
    }

    @Test void abonelikKotaVeOdemeAyrimi() throws Exception {
        var jwt=platformToken();
        call(kayit060(UUID.randomUUID().toString(),ayarlar060()),jwt,null,201);
        var s=detay061(jwt,3);
        islem061(jwt,3,"KOTA",0,Map.of("ozel",true,"kullanici",0,"asansor",3,"depolama",1),400);
        islem061(jwt,3,"KOTA",0,Map.of("ozel",true,"kullanici",1,"asansor",3,"depolama",1),200);
        var k=detay061(jwt,3);
        assertEquals(1,k.at("/kullanici/limit").intValue());
        long v=k.required("yonetimSurumu").asLong();
        islem061(jwt,3,"EKLE",v,Map.of("ad","A","soyad","T","gecici",GECICI),409);
        islem061(jwt,3,"ABONELIK",v,Map.of("paket",s.required("paketId").asLong(),"donem","Aylık",
            "basla","2027-01-01","bitis","2027-03-01","deneme",0,"yenile",true),200);
        var sonuc=detay061(jwt,3);
        assertEquals("2027-03-01",sonuc.required("bitis").asText());
        assertEquals("Doğrulanmadı",sonuc.required("odeme").asText());
        assertEquals("2",value("select count(*) from sirket_yonetim_audit where onceki<>sonraki"));
    }

    @Test void kismiTahsilatVadeSiniriVeFinansIzolasyonu() throws Exception {
        var jwt=platformToken();
        db.execute("""
            insert into sirket_fatura select i,n,'IT',d-3,d+f,t from
              (values (1,'X',0,999),(2,'X',0,100),(2,'Y',-1,200)) v(i,n,f,t)
              cross join (select (now() at time zone 'Europe/Istanbul')::date d) g;
            insert into sirket_tahsilat(sirket_id,referans,fatura_no,zaman,tutar,yontem,durum,dogrulama)
            values(2,'a','Y',now(),45.25,'Kart','DOGRULANDI',now()),(2,'b','Y',now(),10,'Kart','DOGRULANDI',now());
            """);
        var f=detay061(jwt,2).required("finans");
        assertEquals(144.75,f.required("geciken").doubleValue(),0.001);
        assertEquals(100,f.required("bekleyen").intValue());
        assertEquals(2,f.required("faturalar").size());
        assertEquals(55.25,f.at("/aylar/0/tahsilat").doubleValue(),0.001);
    }

    @Test void belgeIndirmeIzolasyonVeIcerikKoruma() throws Exception {
        var jwt=platformToken();
        var req=(org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder)
            kayit060(UUID.randomUUID().toString(),ayarlar060());
        var out=new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(5,5,1),"png",out);
        req.file(new org.springframework.mock.web.MockMultipartFile("belge","belge.png","image/png",out.toByteArray()));
        call(req,jwt,null,201);
        call(get(PLATFORM+"/2/belgeler/1"),jwt,null,404);
        var yanit=mvc.perform(get(PLATFORM+"/3/belgeler/1?indir=true").header("Authorization","Bearer "+jwt)).andReturn().getResponse();
        assertArrayEquals(out.toByteArray(),yanit.getContentAsByteArray());
        assertTrue(yanit.getHeader("Content-Disposition").startsWith("attachment"));
        assertEquals("nosniff",yanit.getHeader("X-Content-Type-Options"));
        db.update("update sirket_kayit_dosyasi set mime='application/pdf' where sirket_id=3");
        call(get(PLATFORM+"/3/belgeler/1"),jwt,null,415);
    }

    @Test void xlsxYalnizSeciliSirketOzeti() throws Exception {
        var jwt=platformToken();
        islem061(jwt,2,"NOT",0,Map.of("metin","OZEL-NOT"),200);
        var yanit=mvc.perform(get(PLATFORM+"/2/rapor").header("Authorization","Bearer "+jwt)).andReturn().getResponse();
        assertEquals(200,yanit.getStatus());
        try(var kitap=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(yanit.getContentAsByteArray()))) {
            var metin=kitap.getSheetAt(0).getCTWorksheet().xmlText();
            var satirlar=new ArrayList<String>();
            kitap.getSheetAt(0).forEach(r -> r.forEach(c -> satirlar.add(c.toString())));
            assertTrue(satirlar.contains("LS-2"));
            assertFalse(satirlar.contains("LS-1") || metin.contains("OZEL-NOT") || satirlar.contains("OZEL-NOT"));
        }
    }

    private static final String AB=PLATFORM+"/abonelikler", PK=PLATFORM+"/paketler";
    private final LocalDate bugun062=LocalDate.now(ZoneId.of("Europe/Istanbul"));

    private JsonNode oku062(String jwt,String yol) throws Exception {
        return mapper.readTree(call(get(yol),jwt,null,200));
    }

    private String kur062() throws Exception {
        String jwt=platformToken();
        String ayar=ayarlar060().replace("2026-12-01",bugun062.minusDays(10).toString());
        call(kayit060(UUID.randomUUID().toString(),ayar),jwt,null,201);
        return jwt;
    }

    private JsonNode sozlesme(String jwt) throws Exception {
        return oku062(jwt,AB+"/ABN-"+value("select abonelik_no from sirket_yapilandirma where sirket_id=3"));
    }

    private void yaz062(String jwt,JsonNode s,String tur,Map<String,?> alan,int kod) throws Exception {
        var veri=new HashMap<String,Object>(alan);
        veri.put("tur",tur);
        veri.put("rev",s.required("rev").asText());
        veri.put("istek",UUID.randomUUID());
        veri.put("gerekce","Tarife kontrolü");
        String url=s.has("abonelikNo")?AB+"/"+s.get("abonelikNo").asText():PK+"/"+s.required("id").asLong();
        call(post(url+"/islem"),jwt,mapper.writeValueAsString(veri),kod);
    }

    private JsonNode hedef062(String jwt,int aylik,int yillik,int limit) throws Exception {
        Long id=db.queryForObject("""
            insert into platform_paket(ad,aktif,aylik,yillik,kdv,kullanici,asansor,depolama_gb,deneme_gun)
            values('Hedef',true,?,?,20,?,10,2,7) returning id
            """,Long.class,aylik,yillik,limit);
        return oku062(jwt,PK+"/"+id);
    }

    private void kopya062(int id,int deneme) {
        db.update("insert into platform_sirket_profili(sirket_id,abonelik_durumu) values (?,'AKTIF')",id);
        db.update("""
            insert into sirket_yapilandirma(sirket_id,paket_id,baslangic,bitis,depolama_gb,ayarlar,hesap)
            select ?,paket_id,?::date,?::date,1,ayarlar||jsonb_build_object('donem','Yıllık','deneme',?::int),
            '{"fiyat":1500,"matrah":1200}' from sirket_yapilandirma where sirket_id=3
            """,id,bugun062,bugun062.plusYears(1),deneme);
    }

    @Test void abonelikUclariSirketYoneticisineKapali() throws Exception {
        for(String yol:List.of(PK,PK+"/1",AB,AB+"/panel",AB+"/ABN-1"))
            call(get(yol),admin,null,403);
        for(String yol:List.of(PK+"/1/islem",AB+"/ABN-1/islem"))
            call(post(yol),admin,"{}",403);
    }

    @Test void aylikYillikMatrahVeDenemeAyrimi() throws Exception {
        var jwt=kur062();
        kopya062(2,0);
        kopya062(1,7);
        var p=oku062(jwt,AB+"/panel");
        assertEquals(2,p.required("ucretli").intValue());
        assertEquals(1,p.required("denemeSayisi").intValue());
        assertEquals(190.04,p.required("mrr").doubleValue(),0.001);
        assertEquals(2280.48,p.required("arr").doubleValue(),0.001);
        assertEquals(95.02,p.required("ortalama").doubleValue(),0.001);
        assertTrue(p.required("abonelikAylar").isEmpty());
        assertEquals(3,p.required("sirketler").size());
        assertEquals("3",value("select count(distinct abonelik_no) from sirket_yapilandirma"));
    }

    @Test void kendiSirketiVeTeknikKayitKorunur() throws Exception {
        var jwt=kur062();
        kopya062(1,0);
        kopya062(2,0);
        db.update("update platform_sirket_profili set teknik_kayit=true where sirket_id=2");
        String no=value("select abonelik_no from sirket_yapilandirma where sirket_id=2");
        call(get(AB+"/ABN-"+no),jwt,null,404);
        var s=oku062(jwt,AB+"/ABN-"+value("select abonelik_no from sirket_yapilandirma where sirket_id=1"));
        yaz062(jwt,s,"IPTAL",Map.of(),403);
        assertEquals(2,oku062(jwt,AB).size());
        assertEquals("0",value("select count(*) from sirket_yonetim_audit"));
    }

    @Test void katalogSurumuSozlesmeyiDegistirmez() throws Exception {
        var jwt=kur062();
        var s=sozlesme(jwt);
        String url=PK+"/"+s.get("paketId").asLong();
        yaz062(jwt,oku062(jwt,url),"FIYAT",Map.of("aylik",250),200);
        var p=oku062(jwt,url);
        assertEquals(2,p.required("surum").asInt());
        assertEquals(2,p.required("fiyatGecmisi").size());
        yaz062(jwt,p,"PASIFLESTIR",Map.of(),200);
        assertFalse(oku062(jwt,url).get("aktif").asBoolean());
        yaz062(jwt,oku062(jwt,url),"AKTIFLESTIR",Map.of(),200);
        var g=sozlesme(jwt);
        assertEquals(1,g.required("paketSurumu").asInt());
        assertEquals(s.get("bedel"),g.get("bedel"));
        assertEquals(3,oku062(jwt,AB+"/panel").get("hareketler").size());
    }

    @Test void aylikDusurmeyiYillikFiyatTersineCeviremez() throws Exception {
        var jwt=kur062();
        var p=hedef062(jwt,80,2000,4);
        var hedef=Map.of("hedef",p.get("id"),"hedefRev",p.get("rev"));
        var s=sozlesme(jwt);
        yaz062(jwt,s,"YUKSELTME",hedef,400);
        yaz062(jwt,s,"DUSURME",hedef,200);
        var yeni=sozlesme(jwt);
        assertEquals(72,yeni.get("bedel").asInt());
        assertEquals("Aylık",yeni.get("donem").asText());
        assertEquals("true",value("select (ayarlar->'moduller' @> '[\"AUDIT\",\"GUVENLIK\"]')::text from sirket_yapilandirma"));
    }

    @Test void yillikYukseltmeAylikFiyataBakmaz() throws Exception {
        var jwt=kur062();
        var p=hedef062(jwt,50,1800,5);
        kopya062(2,0);
        var s=oku062(jwt,AB+"/ABN-"+value("select abonelik_no from sirket_yapilandirma where sirket_id=2"));
        var hedef=Map.of("hedef",p.get("id"),"hedefRev",p.get("rev"));
        yaz062(jwt,s,"DUSURME",hedef,400);
        db.update("update platform_paket set yillik=null where ad='Hedef'");
        yaz062(jwt,s,"YUKSELTME",hedef,400);
        db.update("update platform_paket set yillik=1800 where ad='Hedef'");
        yaz062(jwt,s,"YUKSELTME",hedef,200);
        assertEquals("1620.00",value("select (hesap->>'matrah')::numeric(14,2) from sirket_yapilandirma where sirket_id=2"));
        assertEquals("IT",sozlesme(jwt).get("paket").asText());
    }

    @Test void kullanimAltinaDusurmeKayitSilmez() throws Exception {
        var jwt=kur062();
        var p=hedef062(jwt,80,900,1);
        db.update("update kullanicilar set sirket_id=3 where id=4");
        var s=sozlesme(jwt);
        assertEquals(2,s.at("/kullanici/kullanim").asInt());
        yaz062(jwt,s,"DUSURME",Map.of("hedef",p.get("id"),"hedefRev",p.get("rev")),400);
        yaz062(jwt,s,"KOTA",Map.of("kullanici",1,"asansor",1,"depolama",1),400);
        yaz062(jwt,s,"KOTA",Map.of("kullanici",2,"asansor",1,"depolama",1),200);
        var g=sozlesme(jwt);
        assertEquals(2,g.at("/kullanici/limit").asInt());
        assertEquals(2,g.at("/kullanici/kullanim").asInt());
        assertEquals(s.get("paketId"),g.get("paketId"));
        assertEquals("1",value("select count(*) from sirket_yonetim_audit"));
    }

    @Test void askiAcmaVeIptalSirketIleOdemeyiDegistirmez() throws Exception {
        var jwt=kur062();
        var s=sozlesme(jwt);
        yaz062(jwt,s,"OTOMATIK",Map.of("yenile",true),200);
        yaz062(jwt,sozlesme(jwt),"ASKI",Map.of(),200);
        var a=sozlesme(jwt);
        assertEquals("Askıya alındı",a.get("abonelik").asText());
        assertEquals(0,oku062(jwt,AB+"/panel").get("ucretli").asInt());
        yaz062(jwt,a,"AC",Map.of(),200);
        assertEquals("Aktif",sozlesme(jwt).get("abonelik").asText());
        yaz062(jwt,sozlesme(jwt),"IPTAL",Map.of(),200);
        var g=sozlesme(jwt);
        assertFalse(g.get("yenile").asBoolean());
        assertEquals("İptal",g.get("abonelik").asText());
        assertEquals(s.get("durum"),g.get("durum"));
        assertEquals(s.get("odeme"),g.get("odeme"));
        yaz062(jwt,g,"AC",Map.of(),400);
        assertEquals("4",value("select count(*) from sirket_yonetim_audit where onceki<>sonraki and islem_sahibi=1 and zaman is not null and gerekce='Tarife kontrolü'"));
    }

    @Test void yenilemeVeUzatmaFiyatiKorur() throws Exception {
        var jwt=kur062();
        var s=sozlesme(jwt);
        var son=LocalDate.parse(s.get("bitis").asText());
        yaz062(jwt,s,"UZATMA",Map.of("bitis",son.toString()),400);
        yaz062(jwt,s,"UZATMA",Map.of("bitis",son.plusDays(3).toString()),200);
        yaz062(jwt,sozlesme(jwt),"YENILE",Map.of(),200);
        var g=sozlesme(jwt);
        assertEquals(son.plusDays(4).plusMonths(1).minusDays(1).toString(),g.get("bitis").asText());
        assertEquals(s.get("bedel"),g.get("bedel"));
        assertEquals("1",value("select count(*) from abonelik_gecmisi where olay='YENILEME'"));
    }

    @Test void talepOnayiUygulamadanAyridir() throws Exception {
        var jwt=kur062();
        var s=sozlesme(jwt);
        var p=hedef062(jwt,180,2000,4);
        yaz062(jwt,s,"YUKSELTME",Map.of("hedef",p.get("id"),"hedefRev",p.get("rev"),"talepOlustur",true),200);
        var t=oku062(jwt,AB+"/panel").at("/talepler/0");
        var alan=Map.of("talep",t.required("id"),"talepRev",t.required("rev"),"hedefRev",p.get("rev"));
        yaz062(jwt,s,"UYGULA",alan,400);
        yaz062(jwt,s,"ONAY",alan,200);
        assertEquals(s.get("paketId"),sozlesme(jwt).get("paketId"));
        var onay=oku062(jwt,AB+"/panel").at("/talepler/0");
        assertEquals("Onaylandı",onay.get("durum").asText());
        yaz062(jwt,s,"UYGULA",Map.of("talep",t.get("id"),"talepRev",onay.get("rev"),"hedefRev",p.get("rev")),200);
        assertEquals(p.get("id"),sozlesme(jwt).get("paketId"));
        assertEquals("Uygulandı",oku062(jwt,AB+"/panel").at("/talepler/0/durum").asText());
    }

    @Test void yabanciTalepVeReddedilenTalepUygulanamaz() throws Exception {
        var jwt=kur062();
        kopya062(2,0);
        var s=sozlesme(jwt);
        yaz062(jwt,s,"KOTA",Map.of("kullanici",4,"asansor",6,"depolama",2,"talepOlustur",true),200);
        var t=oku062(jwt,AB+"/panel").at("/talepler/0");
        var alan=Map.of("talep",t.required("id"),"talepRev",t.required("rev"));
        var b=oku062(jwt,AB+"/ABN-"+value("select abonelik_no from sirket_yapilandirma where sirket_id=2"));
        yaz062(jwt,b,"ONAY",alan,404);
        yaz062(jwt,s,"RET",alan,200);
        var ret=oku062(jwt,AB+"/panel").at("/talepler/0");
        assertEquals("Reddedildi",ret.get("durum").asText());
        yaz062(jwt,s,"UYGULA",Map.of("talep",t.get("id"),"talepRev",ret.get("rev")),400);
        assertEquals(s.at("/kullanici/limit"),sozlesme(jwt).at("/kullanici/limit"));
    }

    private static final String FIN=PLATFORM+"/finans";

    @Test void finansYetkiVeBelgeIzolasyonu() throws Exception {
        for(String yol:List.of("/ozet","/faturalar","/odemeler","/liste","/3/belgeler/fatura/1","/belgeler/rapor/nakit/pdf"))
            call(get(FIN+yol),admin,null,403);
        call(multipart(FIN+"/3/islem"),admin,null,403);
        var jwt=kur062();
        kopya062(2,0);
        var no=value("insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar) values(3,'GIZLI','IT',current_date-2,current_date,99) returning fatura_id");
        call(get(FIN+"/2/belgeler/fatura/"+no),jwt,null,404);
        assertTrue(oku062(jwt,FIN+"/faturalar?sirketId=2").isEmpty());
        call(get(FIN+"/ozet?sirketId=999999"),jwt,null,404);
        call(get(FIN+"/ozet?ay=7"),jwt,null,400);
    }

    private String finansVerisi() throws Exception {
        String jwt=kur062();
        db.update("update abonelik_izleme set baslangic=now()-interval '7 months'");
        db.update("""
            insert into sirket_fatura(sirket_id,numara,donem,tarih,vade,tutar)
            values(3,'F-1','IT',?::date-40,?::date-31,120.01),(3,'F-2','IT',?::date,?::date+7,50)
            """,bugun062,bugun062,bugun062,bugun062);
        db.execute("""
            insert into sirket_tahsilat(sirket_id,referans,fatura_no,zaman,tutar,yontem,durum,dogrulama)
            values(3,'MASKELENECEK','F-1',now(),20.02,'EFT','DOGRULANDI',now()),
                  (3,'BEKLEYEN','F-2',now(),25,'Kart','BEKLIYOR',null)
            """);
        return jwt;
    }

    @Test void mrrFaturaVeTahsilatAyriKalir() throws Exception {
        var jwt=finansVerisi();
        var f=oku062(jwt,FIN+"/ozet?sirketId=3");
        for(var e:Map.of("mrr","90.04","arr","1080.48","fatura","170.01","tahsilat","20.02",
                "geciken","99.99","bekleyen","50","net","20.02").entrySet())
            assertEquals(0,new java.math.BigDecimal(e.getValue()).compareTo(f.required(e.getKey()).decimalValue()),e.getKey());
        assertEquals(6,f.required("aylar").size());
        assertFalse(f.toString().contains("MASKELENECEK"));
        var liste=oku062(jwt,FIN+"/liste?sirketId=3&ay=6&bolum=yas&gun=7&alan=gecikme&yon=1&sayfa=1&boyut=10");
        assertEquals("31–60 gün",liste.at("/kayitlar/0/aralik").asText());
        assertEquals(1,liste.required("toplam").asInt());
    }

    private byte[] finansDosya(String jwt,String yol) throws Exception {
        var r=mvc.perform(get(FIN+yol).header("Authorization","Bearer "+jwt)).andReturn().getResponse();
        assertEquals(200,r.getStatus(),yol);
        assertTrue(r.getHeader("Cache-Control").contains("no-store"));
        return r.getContentAsByteArray();
    }

    private String pdfMetin(byte[] veri) throws Exception {
        try(var d=org.apache.pdfbox.Loader.loadPDF(veri)) {
            assertTrue(d.getNumberOfPages()>0);
            return new org.apache.pdfbox.text.PDFTextStripper().getText(d);
        }
    }

    @Test void faturaMultipartVergiVePdf() throws Exception {
        String jwt=kur062();
        var veri=mapper.writeValueAsBytes(Map.of("tur","FATURA","istek",UUID.randomUUID(),"gerekce","Kesim",
            "numara","IT-063","donem","Aralık","tarih",bugun062.toString(),"vade",bugun062.plusDays(2).toString(),
            "tutar","120.05","oran","20"));
        call(multipart(FIN+"/3/islem").file(new org.springframework.mock.web.MockMultipartFile(
            "veri","veri.json","application/json",veri)),jwt,null,200);
        String no=value("select fatura_id from sirket_fatura where sirket_id=3");
        assertEquals("20.01",value("select vergi from sirket_fatura where sirket_id=3"));
        var metin=pdfMetin(finansDosya(jwt,"/3/belgeler/fatura/"+no));
        for (String s:List.of("IT-063","120,05 TRY","20,01 TRY","resmî e-Fatura","Aralık"))
            assertTrue(metin.contains(s),s);
    }

    @Test void sekizRaporUcBicimdeOkunur() throws Exception {
        var jwt=finansVerisi();
        for(var e:Map.of("fatura","F-1","odeme","F-1","geciken","99,99","yas","31–60 gün",
                "yaklasan","F-2","mrr","90,04","paket","90,04","nakit","20,02").entrySet()) {
            var yol="/belgeler/rapor/"+e.getKey()+"/";
            var filtre="?sirketId=3&gun=7";
            String csv=new String(finansDosya(jwt,yol+"csv"+filtre),java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(csv.startsWith("\uFEFF") && csv.contains(e.getValue()),e.getKey());
            assertFalse(csv.contains("MASKELENECEK"));
            assertTrue(pdfMetin(finansDosya(jwt,yol+"pdf"+filtre)).contains(e.getValue()),e.getKey());
            try (var kitap=new org.apache.poi.xssf.usermodel.XSSFWorkbook(
                    new java.io.ByteArrayInputStream(finansDosya(jwt,yol+"xlsx"+filtre)))) {
                var hucreler=new ArrayList<String>();
                kitap.getSheetAt(0).forEach(r->r.forEach(c->hucreler.add(c.toString())));
                assertTrue(hucreler.contains(e.getValue()),e.getKey());
            }
        }
    }

    private static final String MERKEZ="/api/super-admin/kullanicilar";

    private MockHttpServletRequestBuilder kayit068(String yol,Object veri) throws Exception {
        return multipart(MERKEZ+yol).file(new org.springframework.mock.web.MockMultipartFile(
            "kayit","kayit.json","application/json",mapper.writeValueAsBytes(veri)));
    }

    private Map<String,Object> onay068(int id,String islem) {
        return Map.of("islem",islem,"surum",Long.parseLong(value("select yonetim_surumu from kullanicilar where id="+id)),
                "gerekce","Görev değişikliği","dogrulama",PASS);
    }

    private Map<String,Object> yeni068(int kota,String parola) {
        db.update("insert into platform_sirket_profili(sirket_id,kullanici_limiti,abonelik_durumu) values(2,?,'AKTIF')",kota);
        return Map.of("tur","SIRKET","sirket",2,"hesap",Map.of("istekId",UUID.randomUUID(),
                "bilgiler",Map.of("ad","Deniz","soyad","Test","roller",List.of("DENETCI")),
                "parola",parola,"parolaTekrari",parola));
    }

    @Test void merkeziYetki068() throws Exception {
        call(get(MERKEZ+"/2/duzenle"),admin,null,403);
        call(post(MERKEZ+"/2/islem"),admin,mapper.writeValueAsString(onay068(2,"PASIFLESTIR")),403);
        call(get(MERKEZ+"/istatistik"),login("t",PASS,200),null,403);
        assertTrue(db.queryForObject("select aktif from kullanicilar where id=2",Boolean.class));
    }

    @Test void tekilSirketKaydi068() throws Exception {
        String jwt=platformToken(),gecici="Aa9!"+UUID.randomUUID();
        var q=yeni068(2,gecici);
        String cevap=call(kayit068("",q),jwt,null,201);
        assertFalse(cevap.contains(gecici));
        long id=mapper.readTree(cevap).required("kullaniciNo").asLong();
        assertEquals(id,mapper.readTree(call(kayit068("",q),jwt,null,201)).required("kullaniciNo").asLong());
        assertTrue(encoder.matches(gecici,value("select parola from kullanicilar where id="+id)));
        assertEquals("1",value("""
            select count(*) from platform_kullanici_kaydi p join kullanicilar k on p.hedef=k.id
            where k.sirket_id=2 and k.parola_degistirilmeli and p.yapan=1
            """));
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='SIRKET_ADMIN') where kullanici_id=4");
        entityManager.clear();
        call(get(USERS+"/"+id),login("u",PASS,200),null,404);
    }

    @Test void tekPlatformYoneticisi068() throws Exception {
        int id=db.queryForObject("""
            insert into kullanicilar(ad,soyad,eposta,parola,parola_degistirilmeli)
            values('Platform','Test','platform@example.org',?,false) returning id
            """,Integer.class,encoder.encode(PASS));
        db.update("insert into kullanici_rolleri select ?,id from roller where ad='SUPER_ADMIN'",id);
        String jwt=login("platform",PASS,200);
        assertTrue(call(post(MERKEZ+"/"+id+"/islem"),jwt,mapper.writeValueAsString(onay068(id,"PASIFLESTIR")),409)
                .contains("Kendi hesabınızda"));
        call(get("/api/auth/oturum"),jwt,null,200);
    }

    @Test void doluKota068() throws Exception {
        var q=yeni068(1,"Aa9!"+UUID.randomUUID());
        assertTrue(call(kayit068("",q),platformToken(),null,409).contains("kota"));
        assertEquals("0",value("select count(*) from platform_kullanici_kaydi"));
    }

    private MockHttpServletRequestBuilder rol068(int id,String rol) throws Exception {
        return kayit068("/"+id+"/guncelle",Map.of("onay",onay068(id,"DUZENLE"),"eposta","deniz@example.org",
            "bilgiler",Map.of("ad","Deniz","soyad","Test","roller",List.of(rol)),
            "bildirim",Map.of("sistem",true),"belgeler",List.of()));
    }

    @Test void rolOturumVeMuhur068() throws Exception {
        String jwt=platformToken(),eski=login("u",PASS,200);
        call(rol068(4,"DENETCI"),jwt,null,200);
        entityManager.clear();
        call(get("/api/auth/oturum"),eski,null,401);
        db.execute("set constraints all immediate");
        assertEquals("1",value("""
            select count(*) from merkezi_denetim d join denetim_kontrol c using(no)
            where d.kaynak='KUL' and d.kullanici=1 and d.sirket=1 and d.referans='Hesap 4'
              and d.eski->>'rol'='TEKNISYEN' and d.yeni->>'rol'='DENETCI'
              and d.sonuc='Başarılı' and d.gerekce='Görev değişikliği' and not c.hata
            """));
    }

    @Test void sonYonetici068() throws Exception {
        String jwt=platformToken();
        assertTrue(call(post(MERKEZ+"/2/islem"),jwt,mapper.writeValueAsString(onay068(2,"PASIFLESTIR")),409)
                .contains("Son şirket yöneticisi"));
        assertTrue(db.queryForObject("select aktif from kullanicilar where id=2",Boolean.class));
    }

    @Test void yetkiYukseltme068() throws Exception {
        String jwt=platformToken();
        call(rol068(4,"SUPER_ADMIN"),jwt,null,409);
        assertEquals("TEKNISYEN",value("select ad from roller join kullanici_rolleri on id=rol_id where kullanici_id=4"));
    }

    @Test void aktifGorev068() throws Exception {
        String jwt=platformToken();
        assertTrue(call(rol068(3,"DENETCI"),jwt,null,409).contains("açık görev"));
        assertEquals("3",value("select sorumlu_personel_id from bakimlar where id=1"));
    }

    @Test void eskiSurum068() throws Exception {
        String jwt=platformToken();
        var veri=mapper.readTree(call(get(MERKEZ+"/4/duzenle"),jwt,null,200));
        var q=new HashMap<>(onay068(4,"PASIFLESTIR"));
        q.put("surum",veri.at("/veri/surum").asLong());
        db.update("update kullanicilar set unvan='Yeni' where id=4");
        assertTrue(call(post(MERKEZ+"/4/islem"),jwt,mapper.writeValueAsString(q),409).contains("değişti"));
    }

    @Test void yenidenDogrulama068() throws Exception {
        String jwt=platformToken();
        var q=new HashMap<>(onay068(4,"OTURUM"));
        String yanlis=UUID.randomUUID().toString();
        q.put("dogrulama",yanlis);
        call(post(MERKEZ+"/4/islem"),jwt,mapper.writeValueAsString(q),403);
        String iz=value("select to_jsonb(a)::text from platform_hesap_audit a where hedef=4 and sonuc='Engellendi' and eski=yeni");
        assertFalse(iz.contains(yanlis) || iz.contains(jwt));
    }

    @Test void migrations() {
        flyway.validate();
        var versions = Arrays.stream(flyway.info().applied())
                .map(m -> m.getVersion().toString()).toList();
        assertTrue(versions.containsAll(List.of("22", "23", "24", "25","26","27","28","29","30","31")));
        assertTrue(versions.containsAll(List.of("32","33","34")));
        assertTrue(versions.containsAll(List.of("35","36","37")));
        assertEquals("44",flyway.info().current().getVersion().toString());
        assertEquals(0,flyway.info().pending().length);
    }
    @Test void session() throws Exception { assertTrue(read("auth/oturum").contains("a@example.org")); }
    @Test void wrongPassword() throws Exception { login("a","invalid",401); }
    @Test void firstLoginRequiresNewPassword() throws Exception {
        db.update("update kullanicilar set parola_degistirilmeli=true where id=3");
        assertFalse(login("t",PASS,409).contains("token"));
        String next = UUID.randomUUID().toString();
        String body = mapper.writeValueAsString(Map.of("eposta","t@example.org","parola",PASS,
                "yeniParola",next,"tekrar",next));
        assertTrue(mapper.readTree(call(post("/api/auth/giris"),null,body,200)).hasNonNull("token"));
        assertEquals("f",value("select parola_degistirilmeli from kullanicilar where id=3"));
        login("t",PASS,401);
        login("t",next,200);
    }

    @Test void repeatedCreationReturnsSameUser() throws Exception {
        var request = Map.of("istekId",UUID.randomUUID(),"parola",PASS,"parolaTekrari",PASS,
                "bilgiler",Map.of("ad","Emine","soyad","Gül","roller",List.of("TEKNISYEN")));
        String body = mapper.writeValueAsString(request);
        var first = mapper.readTree(call(post(USERS),admin,body,201));
        assertEquals("eg.a@gmail.com",first.required("eposta").asText());
        assertEquals(first,mapper.readTree(call(post(USERS),admin,body,201)));
        assertEquals("1",value("select count(*) from kullanicilar where kayit_istegi is not null"));
        String hash = value("select parola from kullanicilar where kayit_istegi is not null");
        assertTrue(hash.startsWith("$2") && encoder.matches(PASS,hash));
        assertEquals("TEKNISYEN",value("select r.ad from roller r join kullanici_rolleri kr on r.id=kr.rol_id join kullanicilar k on kr.kullanici_id=k.id where kayit_istegi is not null"));
        assertEquals("2",value("select count(*) from hesap_hareketleri where kullanici_id="+first.get("kullaniciNo").asLong()));
    }

    String yeni(UUID id, String rol) throws Exception {
        return mapper.writeValueAsString(Map.of("istekId",id,"parola",PASS,"parolaTekrari",PASS,
                "bilgiler",Map.of("ad","İpek","soyad","Şen","roller",List.of(rol))));
    }

    @Test void yetkisizKayit() throws Exception {
        call(post(USERS),login("t",PASS,200),yeni(UUID.randomUUID(),"SIRKET_ADMIN"),403);
        assertEquals("4",value("select count(*) from kullanicilar"));
    }

    @Test void platformRoluAtanamaz() throws Exception {
        call(post(USERS),admin,yeni(UUID.randomUUID(),"SUPER_ADMIN"),400);
        assertEquals("4",value("select count(*) from kullanicilar"));
    }

    @Test void sirketVeAdresIstekteDegistirilemez() throws Exception {
        var istek = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(yeni(UUID.randomUUID(),"DENETCI"));
        istek.put("sirketId",2).put("eposta","b@example.org");
        var id = mapper.readTree(call(post(USERS),admin,istek.toString(),201)).required("kullaniciNo").asLong();
        assertEquals("1:is.a@gmail.com",value("select sirket_id||':'||eposta from kullanicilar where id="+id));
        assertFalse(call(get(USERS),login("b",PASS,200),null,200).contains("is.a@gmail.com"));
    }

    @Test void sahteFotografReddedilir() throws Exception {
        var kayit = yeni(UUID.randomUUID(),"TEKNISYEN");
        call(multipart(USERS).file(new org.springframework.mock.web.MockMultipartFile("fotograf","fake.png","image/png",new byte[]{1,2,3}))
                .file(new org.springframework.mock.web.MockMultipartFile("kayit","kayit.json","application/json",
                    kayit.getBytes(java.nio.charset.StandardCharsets.UTF_8))),admin,null,415);
        assertEquals("4",value("select count(*) from kullanicilar"));
    }

    MockHttpServletRequestBuilder belgeIstegi(int adet) throws Exception {
        var json = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(yeni(UUID.randomUUID(),"TEKNISYEN"));
        json.withObject("/bilgiler/teknik").putArray("uzmanliklar").add("Elektrik");
        var belgeler = json.putArray("belgeler");
        var req = multipart(USERS);
        try (var pdf = new org.apache.pdfbox.pdmodel.PDDocument();
             var bytes = new java.io.ByteArrayOutputStream()) {
            pdf.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            pdf.save(bytes);
            for (int i=0;i<adet;i++) {
                belgeler.addObject().put("tur","SERTIFIKA").put("gecerlilik","2030-01-01");
                req.file(new org.springframework.mock.web.MockMultipartFile("belgeler","../belge"+i+".pdf",
                        "application/pdf",bytes.toByteArray()));
            }
        }
        return req.file(new org.springframework.mock.web.MockMultipartFile("kayit","kayit.json",
                "application/json",mapper.writeValueAsBytes(json)));
    }

    @Test void belgeYoluTemizlenirVeTeknikPersonelleEslesir() throws Exception {
        long id = mapper.readTree(call(belgeIstegi(1),admin,null,201)).required("kullaniciNo").asLong();
        assertEquals("1:belge0.pdf:SERTIFIKA:2030-01-01:Elektrik",db.queryForObject("""
            select concat_ws(':',sirket_id,ad,tur,gecerlilik,uzmanliklar[1])
            from teknik_yeterlilik_belgeleri join teknik_personel_bilgileri using(sirket_id,kullanici_id)
            where kullanici_id=? and mime='application/pdf' and octet_length(icerik)>0
            """,String.class,id));
    }

    @Test void farkliAdlaAyniBelgeKaydiEngeller() throws Exception {
        call(belgeIstegi(2),admin,null,400);
        assertEquals("0",value("select count(*) from kullanicilar where kayit_istegi is not null"));
        assertEquals("0",value("select count(*) from teknik_yeterlilik_belgeleri"));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional(propagation=org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    @Order(2000000002)
    void eszamanliKayitlar() throws Exception {
        // Ayrı HTTP işlemleri aynı geçici şirketi görebilmeli.
        long s = db.queryForObject("insert into sirketler(ad,vergi_no) values ('Yazılım A.Ş.','555') returning id",Long.class);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(4);
        try {
            long k = db.queryForObject("""
                insert into kullanicilar(sirket_id,ad,soyad,eposta,parola,parola_degistirilmeli)
                values (?,'Y','Z','race@example.org',?,false) returning id
                """,Long.class,s,encoder.encode(PASS));
            db.update("insert into kullanici_rolleri select ?,id from roller where ad='SIRKET_ADMIN'",k);
            String token = login("race",PASS,200);
            var start = new java.util.concurrent.CyclicBarrier(4);
            var futures = new ArrayList<java.util.concurrent.Future<String>>();
            var ortak = UUID.randomUUID();
            for (int i=0;i<4;i++) {
                String body = yeni(i<2 ? ortak : UUID.randomUUID(),"TEKNISYEN");
                futures.add(pool.submit(() -> {
                    start.await(10,java.util.concurrent.TimeUnit.SECONDS);
                    return call(post(USERS),token,body,201);
                }));
            }
            var adresler = new HashSet<String>();
            for (var f : futures) adresler.add(mapper.readTree(f.get(30,java.util.concurrent.TimeUnit.SECONDS)).required("eposta").asText());
            assertEquals(futures.get(0).get(),futures.get(1).get());
            assertEquals(Set.of("is.yazilimas@gmail.com","is.yazilimas2@gmail.com","is.yazilimas3@gmail.com"),adresler);
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(10,java.util.concurrent.TimeUnit.SECONDS);
        }
    }
    @Test void disabled() throws Exception {
        db.update("update kullanicilar set aktif=false where id=3");
        login("t",PASS,401);
    }
    @Test void anonymous() throws Exception { call(get("/api/profil"),null,null,401); }
    @Test void corruptSignature() throws Exception {
        int i=admin.lastIndexOf('.')+1;
        call(get("/api/profil"),admin.substring(0,i)+(admin.charAt(i)=='A'?"B":"A")+admin.substring(i+1),null,401);
    }
    @Test void technicianCannotManageUsers() throws Exception { call(get(USERS),login("t",PASS,200),null,403); }
    @Test void companyUsers() throws Exception {
        String list=call(get(USERS),admin,null,200);
        assertTrue(list.contains("t@example.org"));
        assertFalse(list.contains("b@example.org"));
    }
    void disable(int id,int status) throws Exception {
        call(patch(USERS+"/"+id+"/hesap"),admin,"{\"hesap\":\"PASIF\"}",status);
        assertEquals(status==204?"f":"t",value("select aktif from kullanicilar where id="+id));
    }
    @Test void selfProtection() throws Exception { disable(1,403); }
    @Test void foreignAccount() throws Exception { disable(2,404); }
    @Test void activeTask() throws Exception { disable(3,409); }
    @Test void disableIdleUser() throws Exception { disable(4,204); }
    @Test void profile() throws Exception {
        call(put("/api/profil"),admin,PROFILE,200);
        assertEquals("Deniz",value("select ad from kullanicilar where id=1"));
    }
    @Test void invalidEmail() throws Exception { call(put("/api/profil"),admin,PROFILE.replace("@",""),400); }
    void settings(boolean critical,int status) throws Exception {
        var profile=mapper.readTree(read("profil"));
        var prefs=(com.fasterxml.jackson.databind.node.ObjectNode)profile.required("tercihler");
        prefs.put("kritikAriza",critical).put("boyut",20);
        var request=(com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(PROFILE);
        request.set("tercihler",prefs);
        call(put("/api/profil"),admin,request.toString(),status);
        assertEquals(critical?"20":"10",value("select boyut from kullanicilar where id=1"));
    }
    @Test void pageSize() throws Exception { settings(true,200); }
    @Test void mandatoryNotification() throws Exception { settings(false,400); }
    @Test void lift() throws Exception { assertTrue(read("asansorler/1").contains("\"kod\":\"A\"")); }
    @Test void foreignLift() throws Exception { call(get("/api/asansorler/2"),admin,null,404); }
    @Test void assignedWork() throws Exception {
        assertTrue(call(get("/api/bakimlar/gorevlerim"),login("t",PASS,200),null,200).contains("BK-1"));
    }
    @Test void startWork() throws Exception {
        call(post("/api/bakimlar/1/baslat"),login("t",PASS,200),null,200);
        assertEquals("DEVAM_EDIYOR",value("select bakim_durumu from bakimlar"));
    }
    @Test void unassigned() throws Exception { call(post("/api/bakimlar/1/baslat"),login("u",PASS,200),null,404); }
    @Test void fault() throws Exception { assertTrue(read("arizalar/1").contains("AR-A")); }
    @Test void foreignFault() throws Exception { call(get("/api/arizalar/2"),admin,null,404); }
    @Test void emptyAction() throws Exception { call(post(ACTION),admin,"{\"surum\":0}",400); }
    @Test void staleAction() throws Exception { call(post(ACTION),admin,"{\"surum\":7}",409); }
    @Test void draft() throws Exception {
        call(post(ACTION),admin,"""
            {"surum":0,"islem":{"islemZamani":"%s","aciklama":"Kontrol","sonucNotu":"Test"}}
            """.formatted(OffsetDateTime.now().minusMinutes(1)),200);
        assertEquals("TASLAK",value("select sonuc from ariza_mudahaleleri"));
        assertTrue(read("arizalar/1/mudahale").contains("Kontrol"));
    }
    String templates() throws Exception { return read("denetimler/planlama/kontrol-listeleri?asansor=1&tur=Genel"); }
    @Test void checklist() throws Exception { assertTrue(templates().contains("Kapi")); }
    @Test void inactiveChecklist() throws Exception {
        db.update("update denetim_sablonlari set aktif=false");
        assertEquals("[]",templates());
    }
    void plan(int version,String codes,int status) throws Exception {
        String body="""
            {"asansor":1,"tur":"Genel","baslik":"Kontrol","oncelik":"NORMAL","tarih":"%s",
            "baslangic":"10:00","bitis":"11:00","personel":3,"sablonId":1,"sablonSurumu":%d,"kategoriKodlari":%s}
            """.formatted(LocalDate.now().plusDays(3),version,codes);
        call(post("/api/denetimler"),admin,body,status);
        assertEquals(status==201?"1":"0",value("select count(*) from guvenlik_denetimleri"));
    }
    @Test void snapshot() throws Exception {
        plan(1,"[\"K\"]",201);
        assertTrue(value("select sablon_kopyasi from guvenlik_denetimleri").contains("Kapi"));
    }
    @Test void obsoleteVersion() throws Exception { plan(2,"[\"K\"]",400); }
    @Test void duplicateCategory() throws Exception { plan(1,"[\"K\",\"K\"]",400); }

    @Test void detaySirketVeRolSiniri() throws Exception {
        String t=login("t",PASS,200);
        for (String path:List.of("/3","/3/belgeler/1")) {
            call(get(USERS+path),t,null,403);
            call(get(USERS+path),null,null,401);
        }
        call(get(USERS+"/2"),admin,null,404);
        call(post(USERS+"/2/notlar"),admin,"{\"metin\":\"test\"}",404);
        call(post(USERS+"/3/notlar"),t,"{\"metin\":\"test\"}",403);
        call(post(USERS+"/2/degisim-zorla"),admin,null,404);
        call(post(USERS+"/3/degisim-zorla"),t,null,403);
        call(post(USERS+"/1/degisim-zorla"),admin,null,403);
    }

    @Test @Order(1999999999)
    void notYazariVeGecmis() throws Exception {
        // REQUIRES_NEW ile kaydedilen başarısız giriş, yalnızca commit edilmiş kullanıcıyı görür.
        org.springframework.test.context.transaction.TestTransaction.flagForCommit();
        org.springframework.test.context.transaction.TestTransaction.end();
        org.springframework.test.context.transaction.TestTransaction.start();
        call(post(USERS+"/4/notlar"),admin,"{\"metin\":\"  \"}",400);
        call(post(USERS+"/4/notlar"),admin,"{\"metin\":\"  Deneme  \"}",201);
        login("u","invalid",401);
        String json=call(get(USERS+"/4"),admin,null,200);
        var d=mapper.readTree(json);
        assertEquals("Deneme",d.at("/notlar/0/metin").asText());
        assertEquals("a Test",d.at("/notlar/0/yazar").asText());
        assertTrue(d.get("guvenlik").hasNonNull("sonHata"));
        assertEquals("Başarısız giriş",d.at("/hareketler/0/islem").asText());
        assertFalse(json.contains("\"parola\"") || json.contains("\"token\"") || json.contains("$2a$"));
        assertEquals(0,mapper.readTree(call(get(USERS+"/3"),admin,null,200)).get("notlar").size());
    }

    @Test void belgeIcerigiVeSahipligi() throws Exception {
        long id=mapper.readTree(call(belgeIstegi(1),admin,null,201)).get("kullaniciNo").asLong();
        var b=mapper.readTree(call(get(USERS+"/"+id),admin,null,200)).at("/belgeler/0");
        assertFalse(b.hasNonNull("dogrulamaZamani"));
        String yol="/belgeler/"+b.required("id").asLong();
        call(get(USERS+"/3"+yol),admin,null,404);
        call(get(USERS+"/"+id+yol),login("b",PASS,200),null,404);
        for(boolean indir:List.of(true,false)) {
            var r=mvc.perform(get(USERS+"/"+id+yol+"?indir="+indir).header("Authorization","Bearer "+admin))
                    .andReturn().getResponse();
            assertEquals(200,r.getStatus());
            assertEquals(indir?"application/pdf":"image/png",r.getContentType());
            assertTrue(r.getHeader("Content-Disposition").startsWith(indir?"attachment":"inline"));
            assertTrue(r.getHeader("Cache-Control").contains("no-store"));
        }
    }

    @Test void istatistikKaynaklariTekilVeGecikmeAyrik() throws Exception {
        db.execute("""
            insert into kullanici_rolleri select 3,id from roller where ad='DENETCI';
            update arizalar set sorumlu_personel_id=3,guncelleyen_kullanici_id=1,guncelleme_tarihi=now() where sirket_id=1;
            insert into guvenlik_denetimleri(sirket_id,asansor_id,numara,tur,personel_id,planlanan,gerceklesen,durum)
            values(1,1,'D1','Test',3,current_date-2,null,'DEVAM_EDIYOR'),
                  (1,1,'D2','Test',3,current_date-1,current_date,'TAMAMLANDI'),
                  (1,1,'D3','Test',3,current_date,current_date,'TAMAMLANDI'),
                  (1,1,'D4','Test',3,current_date,null,'IPTAL_EDILDI')
            """);
        var isler=mapper.readTree(call(get(USERS+"/3"),admin,null,200)).required("gorevler");
        assertEquals(5,isler.size());
        int olculen=0,zamaninda=0,gec=0;
        for(var g:isler) {
            if(g.hasNonNull("zamaninda")) { olculen++; if(g.get("zamaninda").asBoolean()) zamaninda++; }
            if(g.get("durum").asText().equals("Geciken") && g.get("devam").asBoolean()) gec++;
        }
        assertEquals(2,olculen);
        assertEquals(1,zamaninda);
        assertEquals(1,gec);
    }

    @Test void zorunluDegisimVeSifirlama() throws Exception {
        call(post(USERS+"/4/degisim-zorla"),admin,null,204);
        assertEquals("t",value("select parola_degistirilmeli from kullanicilar where id=4"));
        String yeni=UUID.randomUUID().toString();
        String body=mapper.writeValueAsString(Map.of("gecici",yeni));
        call(post(USERS+"/2/parola-sifirla"),admin,body,404);
        call(post(USERS+"/4/parola-sifirla"),admin,body,204);
        assertTrue(encoder.matches(yeni,value("select parola from kullanicilar where id=4")));
        assertEquals("2",value("select oturum_surumu from kullanicilar where id=4"));
        String json=call(get(USERS+"/4"),admin,null,200);
        assertTrue(json.contains("Geçici parola tanımlandı"));
        assertFalse(json.contains(yeni));
    }

    private static final String LOG="/api/super-admin/islem-gecmisi";
    private static final String FILTER="""
        {"sirket":1,"kategori":"Finans","onem":"Yüksek","kaynak":"YNT","ara":"Fatura"}
        """;
    private String hareket066() {
        db.execute("""
            insert into sirket_yonetim_audit(sirket_id,islem_sahibi,istek,islem,gerekce,onceki,sonraki,zaman)
            select s,1,gen_random_uuid(),olay,'gizli066',
            '{"aktif":false,"parola":"gizli066","jwt":"gizli066","tutar":9876543}',
            '{"aktif":true,"anahtar":"gizli066","mail":"gizli066@example.org"}',now()-yas
            from (values (1,'Fatura oluşturuldu',interval '0'),
              (2,'Fatura düzeltildi',interval '0'),(1,'Fatura düzeltildi',interval '30 days'),
              (1,'İade reddedildi',interval '0')) v(s,olay,yas)
            """);
        return value("select no from merkezi_denetim where sirket=1 and islem='Fatura oluşturuldu'");
    }

    @Test void auditHttpYetki() throws Exception {
        call(get(LOG),admin,null,403);
        call(get(LOG+"/YNT-1"),admin,null,403);
        for (String b:List.of("xlsx","csv","pdf"))
            call(post(LOG+"/rapor/"+b).param("istek",UUID.randomUUID().toString()),admin,FILTER,403);
        assertEquals("0",value("select count(*) from denetim_raporu"));
    }

    @Test void auditFiltreKpi() throws Exception {
        String no=hareket066();
        var veri=mapper.readTree(call(get(LOG).param("sirket","1").param("kategori","Finans")
            .param("onem","Yüksek").param("ara","Fatura").param("kaynak","YNT"),platformToken(),null,200));
        assertEquals(1,veri.required("satirlar").size());
        assertEquals(no,veri.at("/satirlar/0/no").asText());
        assertEquals(1,veri.at("/sirketler/0/sirket").asInt());
        assertEquals(1,veri.at("/ozet/0/adet").asInt());
        assertEquals(1,veri.at("/aktif/0/adet").asInt());
        assertEquals(1,veri.at("/sekmeler/0/adet").asInt());
    }

    @Test void auditDetayMaske() throws Exception {
        var metin=call(get(LOG+"/"+hareket066()),platformToken(),null,200);
        var d=mapper.readTree(metin);
        assertEquals("false",d.at("/eski/aktif").asText());
        assertEquals("true",d.at("/yeni/aktif").asText());
        assertFalse(metin.contains("gizli066")||metin.contains("9876543"));
        assertEquals("Serbest metin gizlendi",d.required("gerekce").asText());
        var no=value("""
            insert into denetim_olayi(kaynak,sirket,olay,yeni) values('KRR',1,'Teknik karar','gizli066')
            returning 'KRR-'||id
            """);
        assertEquals("***",mapper.readTree(call(get(LOG+"/"+no),platformToken(),null,200)).at("/yeni/durum").asText());
    }

    @Test void auditSaltOkunur() {
        db.execute("""
            do $$ begin
              begin update hesap_hareketleri set islem='x' where kullanici_id=1;
                raise exception using errcode='XX000';
              exception when raise_exception then null; end;
              begin delete from denetim_olayi;
                raise exception using errcode='XX000';
              exception when raise_exception then null; end;
              begin truncate denetim_muhru;
                raise exception using errcode='XX000';
              exception when raise_exception then null; end;
            end $$
            """);
    }

    @Autowired com.liftsafe.service.ErisimDenetimi erisim066;
    @Test void auditRollback() {
        var kim=new com.liftsafe.dto.OturumBilgisi(991066L,"","","",List.of("SUPER_ADMIN"),null);
        db.update("update sirketler set ad='Rollback066' where id=1");
        erisim066.ret(kim,500,"/api/super-admin/sirketler/finans/islem");
        org.springframework.test.context.transaction.TestTransaction.flagForRollback();
        org.springframework.test.context.transaction.TestTransaction.end();
        assertEquals("0",value("select count(*) from sirketler where ad='Rollback066'"));
        assertEquals("1",value("""
            select count(*) from merkezi_denetim where kaynak='GUV' and kullanici=991066
            and kategori='Finans' and islem='İşlem başarısız' and sonuc='Başarısız'
            """));
    }

    @Test void auditV40V42Muhru() throws Exception {
        assertTrue(Arrays.stream(flyway.info().applied()).map(m->m.getVersion().toString()).toList()
            .containsAll(List.of("40","41","42")));
        String no=hareket066(), jwt=platformToken();
        db.execute("set constraints all immediate");
        assertEquals("32",value("select octet_length(iz) from denetim_muhru where no='"+no+"'"));
        var durum=mapper.readTree(call(get(LOG).param("sirket","1"),jwt,null,200)).required("durum");
        assertEquals(0,durum.required("sorun").asInt());
        assertTrue(durum.required("toplam").asInt()>0);
        assertTrue(durum.hasNonNull("kontrol")&&durum.hasNonNull("ilk")&&durum.hasNonNull("son"));
    }

    @Test void auditDegismisKayit() {
        String no=value("insert into denetim_raporu(istek,kullanici,bicim,adet) values(gen_random_uuid(),1,'csv',1) returning 'RPR-'||id");
        db.execute("set constraints all immediate");
        // Yalnızca test işlemi içinde, ayrıcalıklı müdahale benzetimi.
        db.execute("""
            alter table denetim_raporu disable trigger denetim_sabit;
            update denetim_raporu set adet=2 where adet=1;
            alter table denetim_raporu enable trigger denetim_sabit
            """);
        assertEquals(Boolean.TRUE,db.queryForObject("select hata from denetim_kontrol where no=?",Boolean.class,no));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings={"csv","xlsx","pdf"})
    void auditRapor(String bicim) throws Exception {
        String no=hareket066(),jwt=platformToken(),istek=UUID.randomUUID().toString();
        var res=mvc.perform(post(LOG+"/rapor/"+bicim).param("istek",istek).header("Authorization","Bearer "+jwt)
            .contentType("application/json").content(FILTER)).andReturn().getResponse();
        assertEquals(200,res.getStatus());
        byte[] bytes=res.getContentAsByteArray();
        String metin;
        if (bicim.equals("xlsx")) {
            try (var kitap=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(bytes))) {
                var sayfa=kitap.getSheetAt(0);
                assertEquals(2,sayfa.getPhysicalNumberOfRows());
                metin=sayfa.getRow(1).getCell(0).getStringCellValue()+sayfa.getRow(1).getCell(3).getStringCellValue();
                for(int j=4;j<15;j++) metin+=sayfa.getRow(1).getCell(j).getStringCellValue();
            }
        } else if (bicim.equals("pdf")) {
            try (var pdf=org.apache.pdfbox.Loader.loadPDF(bytes)) {
                metin=new org.apache.pdfbox.text.PDFTextStripper().getText(pdf);
            }
        } else metin=new String(bytes,java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(metin.contains(no)&&metin.contains("RPR-")&&metin.contains("ara=***"));
        for(String yasak:List.of("gizli066","9876543","LS-2","düzeltildi","reddedildi"))
            assertFalse(metin.contains(yasak));
        assertEquals(1,db.queryForObject("""
            select count(*) from merkezi_denetim where kaynak='RPR' and korelasyon=? and kullanici=1
            and sirket=1 and yeni->>'adet'='1'
            """,Integer.class,UUID.fromString(istek)));
        call(post(LOG+"/rapor/"+bicim).param("istek",istek),jwt,FILTER,409);
        assertEquals("1",value("select count(*) from denetim_raporu"));
    }

    @Test void auditBinSiniri() throws Exception {
        String jwt=platformToken();
        String ekle="insert into denetim_olayi(kaynak,sirket,olay) select 'KRR',1,'Teknik karar' from generate_series(1,?)";
        String f="{\"sirket\":1,\"kaynak\":\"KRR\"}";
        db.update(ekle,1000);
        call(post(LOG+"/rapor/csv").param("istek",UUID.randomUUID().toString()),jwt,f,200);
        assertEquals("1000",value("select adet from denetim_raporu"));
        db.update(ekle,1);
        call(post(LOG+"/rapor/csv").param("istek",UUID.randomUUID().toString()),jwt,f,413);
        assertEquals("1",value("select count(*) from denetim_raporu"));
    }
}
