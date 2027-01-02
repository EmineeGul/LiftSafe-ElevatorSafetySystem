package com.liftsafe.integration;

import com.fasterxml.jackson.databind.*;
import java.time.*;
import java.util.*;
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
    @Autowired com.liftsafe.repository.KullaniciRepository kullanicilar;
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

    @BeforeEach void testVerisiHazirla() throws Exception {
        assertEquals("pdd044_test", value("select current_database()"));
        if (!org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()) return;
        // A ve B şirketleri birbirinin kayıtlarını görmemeli.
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

    @Test
    void belgeKotaVeAbonelikAyniSirketeBaglanir() throws Exception {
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

    @Test
    void izlemeRolVeGizlilik() throws Exception {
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

    private static final String AYAR="/api/super-admin/sistem-ayarlari";

    private com.fasterxml.jackson.databind.node.ObjectNode taslak065(String token) throws Exception {
        var kayit=mapper.readTree(call(get(AYAR),token,null,200)).required("kayit");
        var q=mapper.createObjectNode().put("surum",kayit.required("surum").longValue())
            .put("gerekce","Uyumluluk").put("onay",true).put("parola",PASS);
        q.set("ayar",kayit.required("ayar"));
        return q;
    }

    @Test
    void ayarYetkisiVeZorunluKurallar() throws Exception {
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

    @Test
    void ilkParolaVeJwtSuresi() throws Exception {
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

    @Test
    void hesapKilidiSuresiVeSirketIzolasyonu() throws Exception {
        db.update("update platform_ayarlari set deneme=3,kilit=10");
        for(int i=0;i<3;i++) login("a","invalid",401);
        login("a",PASS,401);
        login("b",PASS,200);
        assertEquals(1,db.update("update platform_giris_sayaci set bitis=now()-interval '1 second' where kullanici_id=1 and kapsam='GIRIS' and bitis>now()"));
        login("a",PASS,200);
        assertEquals("0",value("select count(*) from platform_giris_sayaci where kullanici_id=1"));
    }

    String platformToken() throws Exception {
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='SUPER_ADMIN') where kullanici_id=1");
        entityManager.clear();
        return login("a",PASS,200);
    }

    @Test
    void platformRolSiniri() throws Exception {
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

    String degisim(String eski,String yeni,String surum) throws Exception {
        return mapper.writeValueAsString(Map.of("eski",eski,"yeni",yeni,"surum",Long.parseLong(surum),
                "onay",true,"gerekce","  Talep  "));
    }

    @Test
    void durumGecmisiVeOturumIzolasyonu() throws Exception {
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

    @Test
    void kritikArizaVeKendiSirketiEngeli() throws Exception {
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

    // Her istekte beklenen HTTP durumunu da doğrula.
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

    @Test
    void sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz() throws Exception {
        for (var yol : List.of("detay","rapor","belgeler/1"))
            call(get(PLATFORM+"/1/"+yol),admin,null,403);
        islem061(admin,1,"NOT",0,Map.of("metin","Gizli"),403);
        assertEquals("0",value("select count(*) from sirket_yonetim_audit"));
    }

    @Test
    void sonYoneticiVeYabanciHesapKorunur() throws Exception {
        var jwt=platformToken();
        islem061(jwt,2,"KAPAT",0,Map.of("hedef",2),409);
        islem061(jwt,2,"SIFIRLA",0,Map.of("hedef",3,"gecici",GECICI),404);
        assertEquals("0",value("select count(*) from sirket_yonetim_audit"));
        assertEquals("true",value("select aktif::text from kullanicilar where id=2"));
    }

    @Test
    void parolaSifirlamaOturumuGecersizKilar() throws Exception {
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

    @Test
    void belgeIndirmeIzolasyonVeIcerikKoruma() throws Exception {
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

    @Test
    void abonelikUclariSirketYoneticisineKapali() throws Exception {
        for(String yol:List.of(PK,PK+"/1",AB,AB+"/panel",AB+"/ABN-1"))
            call(get(yol),admin,null,403);
        for(String yol:List.of(PK+"/1/islem",AB+"/ABN-1/islem"))
            call(post(yol),admin,"{}",403);
    }

    @Test
    void kullanimAltinaDusurmeKayitSilmez() throws Exception {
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

    @Test
    void yabanciTalepVeReddedilenTalepUygulanamaz() throws Exception {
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

    @Test
    void finansYetkiVeBelgeIzolasyonu() throws Exception {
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

    private static final String MERKEZ="/api/super-admin/kullanicilar";

    private MockHttpServletRequestBuilder kayit068(String yol,Object veri) throws Exception {
        return multipart(MERKEZ+yol).file(new org.springframework.mock.web.MockMultipartFile(
            "kayit","kayit.json","application/json",mapper.writeValueAsBytes(veri)));
    }

    private Map<String,Object> onay068(int id,String islem) {
        return Map.of("islem",islem,"surum",Long.parseLong(value("select yonetim_surumu from kullanicilar where id="+id)),
                "gerekce","Görev değişikliği","dogrulama",PASS);
    }

    @Test
    void merkeziYonetimYetkiIster() throws Exception {
        call(get(MERKEZ+"/2/duzenle"),admin,null,403);
        call(post(MERKEZ+"/2/islem"),admin,mapper.writeValueAsString(onay068(2,"PASIFLESTIR")),403);
        call(get(MERKEZ+"/istatistik"),login("t",PASS,200),null,403);
        assertTrue(db.queryForObject("select aktif from kullanicilar where id=2",Boolean.class));
    }

    private MockHttpServletRequestBuilder rol068(int id,String rol) throws Exception {
        return kayit068("/"+id+"/guncelle",Map.of("onay",onay068(id,"DUZENLE"),"eposta","deniz@example.org",
            "bilgiler",Map.of("ad","Deniz","soyad","Test","roller",List.of(rol)),
            "bildirim",Map.of("sistem",true),"belgeler",List.of()));
    }

    @Test
    void rolDegisinceEskiOturumKapanir() throws Exception {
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

    @Test
    void yetkiYukseltmeEngellenir() throws Exception {
        String jwt=platformToken();
        call(rol068(4,"SUPER_ADMIN"),jwt,null,409);
        assertEquals("TEKNISYEN",value("select ad from roller join kullanici_rolleri on id=rol_id where kullanici_id=4"));
    }

    @Test
    void eskiSurumleKayitDegismez() throws Exception {
        String jwt=platformToken();
        var veri=mapper.readTree(call(get(MERKEZ+"/4/duzenle"),jwt,null,200));
        var q=new HashMap<>(onay068(4,"PASIFLESTIR"));
        q.put("surum",veri.at("/veri/surum").asLong());
        db.update("update kullanicilar set unvan='Yeni' where id=4");
        assertTrue(call(post(MERKEZ+"/4/islem"),jwt,mapper.writeValueAsString(q),409).contains("değişti"));
    }

    @Test
    void ilkGiristeParolaDegismeli() throws Exception {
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

    @Test
    void tekrarGonderimdeTekKullaniciOlusur() throws Exception {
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

    @Test
    void yetkisizKayit() throws Exception {
        call(post(USERS),login("t",PASS,200),yeni(UUID.randomUUID(),"SIRKET_ADMIN"),403);
        assertEquals("4",value("select count(*) from kullanicilar"));
    }

    @Test
    void platformRoluAtanamaz() throws Exception {
        call(post(USERS),admin,yeni(UUID.randomUUID(),"SUPER_ADMIN"),400);
        assertEquals("4",value("select count(*) from kullanicilar"));
    }

    @Test
    void sirketVeAdresIstekteDegistirilemez() throws Exception {
        var istek = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(yeni(UUID.randomUUID(),"DENETCI"));
        istek.put("sirketId",2).put("eposta","b@example.org");
        var id = mapper.readTree(call(post(USERS),admin,istek.toString(),201)).required("kullaniciNo").asLong();
        assertEquals("1:is.a@gmail.com",value("select sirket_id||':'||eposta from kullanicilar where id="+id));
        assertFalse(call(get(USERS),login("b",PASS,200),null,200).contains("is.a@gmail.com"));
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
    @Test
    void pasifHesapGirisYapamaz() throws Exception {
        db.update("update kullanicilar set aktif=false where id=3");
        login("t",PASS,401);
    }
    @Test
    void oturumsuzProfilOkunamaz() throws Exception {
        call(get("/api/profil"),null,null,401);
    }
    @Test
    void bozukImzaReddedilir() throws Exception {
        int i=admin.lastIndexOf('.')+1;
        call(get("/api/profil"),admin.substring(0,i)+(admin.charAt(i)=='A'?"B":"A")+admin.substring(i+1),null,401);
    }
    @Test
    void teknisyenKullaniciYonetemez() throws Exception {
        call(get(USERS),login("t",PASS,200),null,403);
    }
    @Test
    void listeSadeceKendiSirketiniGosterir() throws Exception {
        String liste = call(get(USERS), admin, null, 200);

        assertTrue(liste.contains("t@example.org"));
        assertFalse(liste.contains("b@example.org"));
    }
    void disable(int id,int status) throws Exception {
        call(patch(USERS+"/"+id+"/hesap"),admin,"{\"hesap\":\"PASIF\"}",status);
        boolean aktif = db.queryForObject("select aktif from kullanicilar where id=?", Boolean.class, id);
        assertEquals(status != 204, aktif);
    }
    @Test
    void yoneticiKendiniPasifYapamaz() throws Exception {
        disable(1,403);
    }
    @Test
    void yabanciHesapBulunamaz() throws Exception {
        disable(2,404);
    }
    @Test
    void aktifGorevPasiflestirmeyiEngeller() throws Exception {
        disable(3,409);
    }
    @Test
    void gorevsizHesapPasifYapilir() throws Exception {
        disable(4,204);
    }
    @Test
    void profilAdiGuncellenir() throws Exception {
        call(put("/api/profil"), admin, PROFILE, 200);

        // Güncel değeri veritabanından yeniden oku.
        entityManager.clear();
        var kullanici = kullanicilar.findById(1L).orElseThrow();
        assertEquals("Deniz", kullanici.getAd());
    }
    @Test
    void gecersizEpostaReddedilir() throws Exception {
        String hataliProfil = PROFILE.replace("@", "");

        call(put("/api/profil"), admin, hataliProfil, 400);

        assertEquals("a@example.org", value("select eposta from kullanicilar where id=1"));
    }

    @Test
    void profilFotografiSilinir() throws Exception {
        // İki şirketin de fotoğrafı olsun.
        db.update("update kullanicilar set profil_fotografi=?, profil_mime='image/png' where id in (1,2)",
                new byte[]{1, 2, 3});

        call(delete("/api/profil/fotograf"), admin, null, 200);

        assertNull(value("select profil_mime from kullanicilar where id=1"));
        assertNull(value("select profil_fotografi from kullanicilar where id=1"));
        assertEquals("image/png", value("select profil_mime from kullanicilar where id=2"));
    }
    @Test
    void yabanciAsansorBulunamaz() throws Exception {
        call(get("/api/asansorler/2"),admin,null,404);
    }

    @Test
    void teknisyenBakimiBaslatir() throws Exception {
        call(post("/api/bakimlar/1/baslat"),login("t",PASS,200),null,200);
        assertEquals("DEVAM_EDIYOR",value("select bakim_durumu from bakimlar"));
    }
    @Test
    void atanmayanTeknisyenBakimiBaslatamaz() throws Exception {
        call(post("/api/bakimlar/1/baslat"),login("u",PASS,200),null,404);
    }

    @Test
    void yabanciArizaBulunamaz() throws Exception {
        call(get("/api/arizalar/2"),admin,null,404);
    }

    @Test
    void eskiSurumleMudahaleYapilamaz() throws Exception {
        call(post(ACTION),admin,"{\"surum\":7}",409);
    }
    @Test
    void mudahaleTaslakKaydedilir() throws Exception {
        call(post(ACTION),admin,"""
            {"surum":0,"islem":{"islemZamani":"%s","aciklama":"Kontrol","sonucNotu":"Test"}}
            """.formatted(OffsetDateTime.now().minusMinutes(1)),200);
        assertEquals("TASLAK",value("select sonuc from ariza_mudahaleleri"));
        assertTrue(read("arizalar/1/mudahale").contains("Kontrol"));
    }

    void plan(int version,String codes,int status) throws Exception {
        String body="""
            {"asansor":1,"tur":"Genel","baslik":"Kontrol","oncelik":"NORMAL","tarih":"%s",
            "baslangic":"10:00","bitis":"11:00","personel":3,"sablonId":1,"sablonSurumu":%d,"kategoriKodlari":%s}
            """.formatted(LocalDate.now().plusDays(3),version,codes);
        call(post("/api/denetimler"),admin,body,status);
        assertEquals(status==201?"1":"0",value("select count(*) from guvenlik_denetimleri"));
    }
    @Test
    void denetimSablonuKopyalanir() throws Exception {
        plan(1,"[\"K\"]",201);
        assertTrue(value("select sablon_kopyasi from guvenlik_denetimleri").contains("Kapi"));
    }

    @Test
    void detaySirketVeRolSiniri() throws Exception {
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

    @Test
    void belgeIcerigiVeSahipligi() throws Exception {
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

    private static final String LOG="/api/super-admin/islem-gecmisi";
    private static final String FILTER="""
        {"sirket":1,"kategori":"Finans","onem":"Yüksek","kaynak":"YNT","ara":"Fatura"}
        """;

    @Test
    void denetimKayitlariYetkiIster() throws Exception {
        call(get(LOG),admin,null,403);
        call(get(LOG+"/YNT-1"),admin,null,403);
        for (String b:List.of("xlsx","csv","pdf"))
            call(post(LOG+"/rapor/"+b).param("istek",UUID.randomUUID().toString()),admin,FILTER,403);
        assertEquals("0",value("select count(*) from denetim_raporu"));
    }

    @Test
    void denetimKaydiDegistirilemez() {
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
    @Test
    void geriAlmadaRetKaydiKorunur() {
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

    private void asansorEkle(String token, String kod, UUID id, int durum) throws Exception {
        var veri = Map.of("istekId", id, "kod", kod, "ad", "Kabin", "marka", "M",
                "model", "X", "bina", "Konut", "adres", "Merkez");
        call(post("/api/asansorler"), token, mapper.writeValueAsString(veri), durum);
    }

    private String abonelikDurumu() {
        return value("select abonelik_durumu from platform_sirket_profili where sirket_id=3");
    }

    @Test
    void yanlisParolaOturumAcmaz() throws Exception {
        login("a", PASS + "x", 401);
    }

    @Test
    void kayitsizAdresOturumAcmaz() throws Exception {
        login("yok", PASS, 401);
    }

    @Test
    void profilParolaDondurmez() throws Exception {
        var profil = mapper.readTree(read("profil"));
        assertEquals("a@example.org", profil.required("eposta").asText());
        assertNull(profil.get("parola"));
    }

    @Test
    void guvenlikOzetiOturumIster() throws Exception {
        call(get("/api/profil/guvenlik"), null, null, 401);
    }

    @Test
    void profilBosAdlaDegismez() throws Exception {
        call(put("/api/profil"), admin, PROFILE.replace("Deniz", "  "), 400);
        assertEquals("a", value("select ad from kullanicilar where id=1"));
    }

    @Test
    void profilMetinleriKirpilir() throws Exception {
        call(put("/api/profil"), admin, PROFILE.replace("Deniz", "  Deniz  "), 200);
        assertEquals("Deniz", value("select ad from kullanicilar where id=1"));
    }

    @Test
    void sahteResimSaklanmaz() throws Exception {
        var dosya = multipart("/api/profil/fotograf").file("dosya", new byte[]{1, 2});
        call(dosya, admin, null, 415);
        assertNull(value("select profil_fotografi from kullanicilar where id=1"));
    }

    @Test
    void pasifHesabinEskiOturumunaProfilDonmez() throws Exception {
        String token = login("u", PASS, 200);
        disable(4, 204);
        call(get("/api/profil"), token, null, 404);
    }

    @Test
    void hesapYenidenEtkinlesir() throws Exception {
        disable(4, 204);
        call(patch(USERS + "/4/hesap"), admin, "{\"hesap\":\"AKTIF\"}", 204);
        assertNotNull(login("u", PASS, 200));
    }

    @Test
    void aktifHesapTekrarAcilamaz() throws Exception {
        call(patch(USERS + "/4/hesap"), admin, "{\"hesap\":\"AKTIF\"}", 409);
    }

    @Test
    void teknisyenHesapKapatamaz() throws Exception {
        call(patch(USERS + "/4/hesap"), login("t", PASS, 200), "{\"hesap\":\"PASIF\"}", 403);
        assertTrue(db.queryForObject("select aktif from kullanicilar where id=4", Boolean.class));
    }

    @Test
    void rolsuzKullaniciOlusmaz() throws Exception {
        String veri = yeni(UUID.randomUUID(), "DENETCI").replace("[\"DENETCI\"]", "[]");
        call(post(USERS), admin, veri, 400);
        assertEquals("4", value("select count(*) from kullanicilar"));
    }

    @Test
    void uyusmayanParolaKaydiEngeller() throws Exception {
        var veri = mapper.readTree(yeni(UUID.randomUUID(), "TEKNISYEN"));
        ((com.fasterxml.jackson.databind.node.ObjectNode) veri).put("parolaTekrari", "");
        call(post(USERS), admin, veri.toString(), 400);
        assertEquals("4", value("select count(*) from kullanicilar"));
    }

    @Test
    void yeniParolaOzetlenerekSaklanir() throws Exception {
        String veri = yeni(UUID.randomUUID(), "TEKNISYEN");
        call(post(USERS), admin, veri, 201);
        String ozet = value("select parola from kullanicilar where id>4");
        assertTrue(encoder.matches(PASS, ozet));
    }

    @Test
    void ayniSirketinAsansorKoduTekrarlanamaz() throws Exception {
        asansorEkle(admin, "A", UUID.randomUUID(), 409);
        assertEquals("2", value("select count(*) from asansorler"));
    }

    @Test
    void farkliSirketlerdeAyniKodKullanilir() throws Exception {
        asansorEkle(admin, "B", UUID.randomUUID(), 201);
        assertEquals("2", value("select count(*) from asansorler where kod='B'"));
    }

    @Test
    void asansorIstegiTekrarindaTekKayitOlusur() throws Exception {
        var id = UUID.randomUUID();
        asansorEkle(admin, "C", id, 201);
        asansorEkle(admin, "C", id, 201);
        assertEquals("1", value("select count(*) from asansorler where kod='C'"));
    }

    @Test
    void teknisyenAsansorEkleyemez() throws Exception {
        asansorEkle(login("t", PASS, 200), "C", UUID.randomUUID(), 403);
    }

    @Test
    void bosKodlaAsansorEklenmez() throws Exception {
        asansorEkle(admin, "  ", UUID.randomUUID(), 400);
    }

    @Test
    void asansorBelgeleriSirketleSinirli() throws Exception {
        call(get("/api/asansorler/2/belgeler"), admin, null, 404);
    }

    @Test
    void arsivDisindakiAsansorSilinemez() throws Exception {
        var karar = mapper.readTree(read("asansorler/1/silme-uygunlugu"));
        assertFalse(karar.required("uygun").asBoolean());
    }

    @Test
    void baskaSirketBakimiBaslatamaz() throws Exception {
        call(post("/api/bakimlar/1/baslat"), login("b", PASS, 200), null, 403);
        assertEquals("PLANLANDI", value("select bakim_durumu from bakimlar"));
    }

    @Test
    void denetimdeEskiSablonReddedilir() throws Exception {
        plan(2, "[\"K\"]", 400);
    }

    @Test
    void denetimdeCiftKategoriReddedilir() throws Exception {
        plan(1, "[\"K\",\"K\"]", 400);
    }

    @Test
    void denetimdeBilinmeyenKategoriReddedilir() throws Exception {
        plan(1, "[\"X\"]", 400);
    }

    @Test
    void denetimdeKapsamBosOlamaz() throws Exception {
        plan(1, "[]", 400);
    }

    @Test
    void pasifSablonlaPlanYapilamaz() throws Exception {
        db.update("update denetim_sablonlari set aktif=false where id=1");
        plan(1, "[\"K\"]", 400);
    }

    @Test
    void yabanciArizayaMudahaleEdilemez() throws Exception {
        call(post(ACTION), login("b", PASS, 200), "{\"surum\":0}", 404);
        assertEquals("0", value("select count(*) from ariza_mudahaleleri"));
    }

    @Test
    void mudahaleSurumuNegatifOlamaz() throws Exception {
        call(post(ACTION), admin, "{\"surum\":-1}", 400);
    }

    @Test
    void gelecektekiMudahaleKaydedilmez() throws Exception {
        String veri = mapper.writeValueAsString(Map.of("surum", 0, "islem", Map.of(
                "islemZamani", OffsetDateTime.now().plusDays(1), "aciklama", "Kapı", "sonucNotu", "Açıldı")));
        call(post(ACTION), admin, veri, 400);
        assertEquals("0", value("select count(*) from ariza_mudahaleleri"));
    }

    @Test
    void olmayanPaketBulunamaz() throws Exception {
        call(get(PK + "/999999"), platformToken(), null, 404);
    }

    @Test
    void olmayanAbonelikBulunamaz() throws Exception {
        call(get(AB + "/ABN-999999"), platformToken(), null, 404);
    }

    @Test
    void altiAyiAsanAbonelikRaporuReddedilir() throws Exception {
        call(get(AB + "/panel?baslangic=2025-01-31&bitis=2025-07-01"), platformToken(), null, 400);
    }

    @Test
    void abonelikAskiyaAlinir() throws Exception {
        String jwt = kur062();
        yaz062(jwt, sozlesme(jwt), "ASKI", Map.of(), 200);
        assertEquals("ASKIDA", abonelikDurumu());
    }

    @Test
    void askidakiAbonelikAciliyor() throws Exception {
        String jwt = kur062();
        yaz062(jwt, sozlesme(jwt), "ASKI", Map.of(), 200);
        yaz062(jwt, sozlesme(jwt), "AC", Map.of(), 200);
        assertEquals("AKTIF", abonelikDurumu());
    }

    @Test
    void iptaldeYenilemeKapanir() throws Exception {
        String jwt = kur062();
        yaz062(jwt, sozlesme(jwt), "IPTAL", Map.of(), 200);
        assertEquals("IPTAL", abonelikDurumu());
        assertEquals("false", value("select ayarlar->>'yenile' from sirket_yapilandirma where sirket_id=3"));
    }

    @Test
    void eskiAbonelikSurumuyleIptalEdilemez() throws Exception {
        String jwt = kur062();
        yaz062(jwt, sozlesme(jwt), "ASKI", Map.of(), 200);
        // Tek transaction içinde xmin değişmediği için eski istemci sürümünü açıkça ver.
        var eski = (com.fasterxml.jackson.databind.node.ObjectNode) sozlesme(jwt);
        eski.put("rev", "1-1");
        yaz062(jwt, eski, "IPTAL", Map.of(), 409);
        assertEquals("ASKIDA", abonelikDurumu());
    }
}
