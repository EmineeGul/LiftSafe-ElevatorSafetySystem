package com.liftsafe.e2e;

import java.util.*;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.DEFINED_PORT, properties={
        "server.port=8085","server.address=127.0.0.1","liftsafe.test-admin.etkin=false","liftsafe.jwt.sure=15s"})
@org.junit.jupiter.api.extension.ExtendWith(E2EDestek.Suite.class)
@org.junit.jupiter.api.parallel.Isolated
abstract class E2EDestek {
    // Share only the local servers inside this isolated Surefire invocation.
    static final class Suite implements org.junit.jupiter.api.extension.BeforeAllCallback {
        public void beforeAll(org.junit.jupiter.api.extension.ExtensionContext context) {
            context.getRoot().getStore(org.junit.jupiter.api.extension.ExtensionContext.Namespace.create(Suite.class))
                    .getOrComputeIfAbsent(Suite.class, key ->
                            (org.junit.jupiter.api.extension.ExtensionContext.Store.CloseableResource) E2EDestek::shutdown);
        }
    }
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry r) {
        r.add("server.address", () -> HOST);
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

    @org.springframework.boot.test.web.server.LocalServerPort int port;
    static Process vite;
    static final String HOST = "B".equals(System.getenv("PDD_E2E_GROUP")) ? "127.0.0.2" : "127.0.0.1";
    static final String BASE = "http://" + HOST + ":5175";

    void frontend() throws Exception {
        if (vite != null && vite.isAlive()) return;
        var log = new java.io.File("target/e2e-vite.log").getAbsoluteFile();
        vite = new ProcessBuilder("node","e2e.mjs",String.valueOf(port))
                .directory(new java.io.File(System.getenv().getOrDefault("PDD_FRONTEND", "../frontend"))).redirectErrorStream(true).redirectOutput(log).start();
        for (var proc = vite.toHandle(); proc.parent().isPresent(); proc=proc.parent().orElseThrow()) {
            System.out.println("E2E pid="+proc.pid()+" parent="+proc.parent().orElseThrow().pid()
                    +" start="+proc.info().startInstant()+" command="+proc.info().command());
            if (proc.info().command().orElse("").endsWith("powershell.exe")) break;
        }
        new FluentWait<>(vite).withTimeout(Duration.ofSeconds(30)).pollingEvery(Duration.ofMillis(100)).until(proc -> {
            if (!proc.isAlive()) throw new IllegalStateException("See target/e2e-vite.log");
            try { return java.nio.file.Files.readString(log.toPath()).contains("VITE_READY"); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
        });
    }

    static void shutdown() throws Exception {
        if (vite != null && vite.isAlive()) {
            vite.getOutputStream().close();
            if (!vite.waitFor(12,java.util.concurrent.TimeUnit.SECONDS)) {
                vite.destroyForcibly().waitFor();
                fail("Vite shutdown timeout");
            }
        }
    }
    @Autowired JdbcTemplate db;
    @Autowired PasswordEncoder encoder;
    ChromeDriver browser;
    private ChromeDriverService service;
    GirisPage page;
    final String name = UUID.randomUUID().toString();
    final String email = name + "@example.org";
    final String password = UUID.randomUUID().toString();
    String passwordHash;

    @BeforeEach void start() throws Exception {
        frontend();
        assertEquals("pdd044_test", db.queryForObject("select current_database()", String.class));
        var hash = java.util.concurrent.CompletableFuture.supplyAsync(() -> encoder.encode(password));
        var profile = java.nio.file.Files.createTempDirectory(
                java.nio.file.Path.of(Objects.requireNonNull(System.getenv("PDD_IZOLE_TEMP"))), "chrome-");
        var options = new ChromeOptions().setBinary(Objects.requireNonNull(System.getenv("LIFTSAFE_CHROME")))
                .addArguments("--headless=new","--window-size=1440,960","--user-data-dir="+profile,
                        "--no-first-run","--no-default-browser-check","--remote-debugging-pipe",
                        "--disable-extensions","--disable-default-apps","--disable-sync");
        service = new ChromeDriverService.Builder()
                .usingDriverExecutable(new java.io.File(Objects.requireNonNull(System.getenv("LIFTSAFE_CHROMEDRIVER"))))
                .usingAnyFreePort().build();
        browser = new ChromeDriver(service, options);
        passwordHash = hash.join();
        id = db.queryForObject("""
            insert into kullanicilar(ad,soyad,eposta,parola,parola_degistirilmeli)
            values (?,?,?,?,false) returning id
            """, Long.class, name, name, email, passwordHash);
        assertEquals(1, db.update("insert into kullanici_rolleri select ?,id from roller where ad='SUPER_ADMIN'", id));
        ProcessHandle.current().descendants().forEach(p -> System.out.println("E2E child="+p.pid()
                +" start="+p.info().startInstant()+" parent="+p.parent().map(ProcessHandle::pid)+" command="+p.info().command()));
        page = new GirisPage(browser);
    }

    @AfterEach void stop() {
        try {
            if (browser != null) browser.quit();
        } finally {
            if (service != null) service.stop();
        }
    }

    Long id, company;
    final String tech = UUID.randomUUID()+"@example.org";

    void admin(String hash) throws Exception {
        prepareCompany();
        page.open(hash);
        page.login(email,password);
        page.css("#panel-sidebar");
    }

    void prepareCompany() {
        company = db.queryForObject("insert into sirketler(ad,vergi_no) values (?,?) returning id",
                Long.class,"Lift "+id,id.toString());
        db.update("update kullanicilar set sirket_id=? where id=?",company,id);
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='SIRKET_ADMIN') where kullanici_id=?",id);
        Long worker = db.queryForObject("""
            insert into kullanicilar(sirket_id,ad,soyad,eposta,parola,parola_degistirilmeli)
            values (?,'Teknik','Personel',?,?,false) returning id
            """,Long.class,company,tech,encoder.encode(UUID.randomUUID().toString()));
        db.update("insert into kullanici_rolleri select ?,id from roller where ad='TEKNISYEN'",worker);
        for (String code : List.of("KULE","BLOK"))
            db.update("""
                insert into asansorler(sirket_id,olusturan_id,istek_id,kod,ad,marka,model,bina,adres)
                values (?,?,gen_random_uuid(),?,?,?,?,?,?)
                """,company,id,code,code,code,code,code,code);
    }

    Long tower() {
        return db.queryForObject("select id from asansorler where sirket_id=? and kod='KULE'",Long.class,company);
    }
}
 
class GirisE2E extends E2EDestek {

    @Test
    void gecersizEpostaDuzeltilinceUyariKalkar() {
        page.open("");
        WebDriver surucu = browser;
        var alan = surucu.findElement(By.name("eposta"));
        alan.sendKeys("eksik@");
        surucu.findElement(By.name("parola")).sendKeys(password);
        page.visible("giris-gonder").click();

        assertEquals("Geçerli bir e-posta adresi girin.", page.visible("giris-eposta-hata").getText());
        alan.clear();
        alan.sendKeys(email);
        assertTrue(surucu.findElements(By.id("giris-eposta-hata")).isEmpty());
    }

    @Test
    void sifreGosterilipTekrarGizlenir() {
        page.open("");
        var alan = browser.findElement(By.name("parola"));
        alan.sendKeys("Ornek");

        browser.findElement(By.xpath("//button[@aria-label='Şifreyi göster']")).click();
        assertEquals("text", alan.getDomProperty("type"));
        browser.findElement(By.xpath("//button[@aria-label='Şifreyi gizle']")).click();

        assertEquals("password", alan.getDomProperty("type"));
        assertEquals("Ornek", alan.getDomProperty("value"));
    }

    @Test
    void profilUnvaniKaydedilir() throws Exception {
        admin("");
        page.testId("menu-ayarlar").click();
        var unvan = page.css("form.ayarlar input[name=unvan]");
        unvan.sendKeys("Saha yöneticisi");
        page.button("Değişiklikleri Kaydet");

        page.text("Değişiklikler kaydedildi.");
        assertEquals("Saha yöneticisi", db.queryForObject(
                "select unvan from kullanicilar where id=?", String.class, id));
    }

    @Test
    void profilDegisikligindenVazgecilir() throws Exception {
        admin("");
        page.testId("menu-ayarlar").click();
        var ad = page.css("form.ayarlar input[name=ad]");
        ad.clear();
        ad.sendKeys("Geçici");
        page.button("Vazgeç");

        assertEquals(name, ad.getDomProperty("value"));
        assertFalse(page.css("form.ayarlar button[type=submit]").isEnabled());
    }

    @Test
    void kullaniciAramasiYalnizEslesenPersoneliGosterir() throws Exception {
        admin("");
        page.testId("menu-kullanicilar").click();
        var satir = By.cssSelector("details.ky-satir");
        page.wait.until(ExpectedConditions.numberOfElementsToBe(satir, 2));

        page.css("input[aria-label='Kullanıcı ara']").sendKeys(tech);

        var sonuc = page.wait.until(ExpectedConditions.numberOfElementsToBe(satir, 1));
        assertEquals(1, sonuc.size());
        page.text("Teknik Personel");
    }

    @Test
    void bosAsansorFormuKaydedilmez() throws Exception {
        admin("");
        page.elevators();
        page.testId("yeni-asansor-ekle").click();
        page.testId("asansor-kaydet-button").click();

        page.text("Asansör Kodu zorunludur.");
        assertEquals("true", page.visible("asansor-kodu").getDomAttribute("aria-invalid"));
        assertEquals(2, db.queryForObject("select count(*) from asansorler where sirket_id=?", Integer.class, company));
    }

    @Test
    void sonucVermeyenAsansorAramasiListeyiBosaltir() throws Exception {
        admin("");
        page.elevators();
        page.testId("asansor-arama").sendKeys("olmayan-kod");

        page.text("Arama ve filtrelere uyan asansör bulunamadı.");
        assertTrue(browser.findElements(By.cssSelector(".asansor-kod")).isEmpty());
    }

    @Test
    void belgeYeniAsansoreBaglanir(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dizin) throws Exception {
        var dosya = dizin.resolve("tescil.png").toFile();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(4, 4, 1), "png", dosya);
        admin("");
        page.newElevator("BELGE", name);
        new Select(page.testId("belge-turu-select")).selectByVisibleText("Asansör Tescil Belgesi");
        browser.findElement(By.id("belge-yukleme-input")).sendKeys(dosya.getAbsolutePath());
        page.text("tescil.png");
        page.testId("asansor-kaydet-button").click();

        page.testId("asansor-satir-BELGE");
        assertEquals(1, db.queryForObject("""
                select count(*) from asansor_belgeleri b join asansorler a on a.id=b.asansor_id
                where a.sirket_id=? and a.kod='BELGE'
                """, Integer.class, company));
    }

    @Test
    void sirketYoneticisiPlatformYonetimineGiremez() throws Exception {
        admin("#/super-admin/sirketler");

        assertTrue(page.testId("menu-asansorler").isDisplayed());
        assertTrue(browser.findElements(By.cssSelector("input[aria-label='Şirket ara']")).isEmpty());
    }

    @Test
    void denetciOturumOzeti() throws Exception {
        prepareCompany();
        db.update("update kullanici_rolleri set rol_id=(select id from roller where ad='DENETCI') where kullanici_id=?",id);
        page.open("");
        page.login(email,password);
        assertEquals("DENETCI",page.visible("oturum-roller").getText());
        assertEquals("Lift "+id,page.visible("oturum-sirket").getText());
    }

    @Test
    void panelAyarlarVeKullaniciDetayi() throws Exception {
        admin("");
        page.testId("dashboard-sayfasi");
        page.text("2 aktif · 0 arşivde");
        page.testId("menu-ayarlar").click();
        page.css("form.ayarlar");
        page.testId("menu-kullanicilar").click();
        page.css("details.ky-satir summary").click();
        page.button("Detay");
        page.css(".kd-ust");
        page.text("Personel #");
        browser.get(BASE + "/#/bakimlar");
        page.testId("bakim-geciken-sekmesi");
    }

    @Test
    void uygunlukYoneticiOnayi() throws Exception {
        prepareCompany();
        long key = tower();
        db.update("""
                insert into guvenlik_denetimleri(sirket_id,asansor_id,numara,tur,gerceklesen,durum,teknik_sonuc)
                values (?,?,'D-92','Periyodik',current_date,'TAMAMLANDI','UYGUN_DEGIL')
                """,company,key);
        page.open("#/asansorler/"+key);
        page.login(email,password);
        page.button("Uygunluk Değerlendirmesi");
        page.text("D-92");
        page.text("Kullanıma Uygun Değil");
        String sql = "select uygunluk from asansorler where sirket_id=? and id=?";
        assertEquals("DEGERLENDIRILMEDI", db.queryForObject(sql,String.class,company,key));
        page.button("Kararı onayla");
        page.text("Uygunluk kararı kaydedildi.");
        page.text("DEGERLENDIRILMEDI → UYGUNSUZ");
        assertEquals("UYGUNSUZ", db.queryForObject(sql,String.class,company,key));
    }

    @Test
    void oturumSuresiDolar() throws Exception {
        admin("");
        page.elevators();
        long key = tower();
        new WebDriverWait(browser,Duration.ofSeconds(30)).pollingEvery(Duration.ofSeconds(1)).until(d -> {
            if (page.response("/api/asansorler",401)) return true;
            var links = d.findElements(By.cssSelector("[data-testid=detay-geri], [data-testid='detay-"+key+"']"));
            if (!links.isEmpty()) links.get(0).click();
            return false;
        });
        page.noSession();
    }

    @Test
    void teknisyenAsansorYonetemez() throws Exception {
        prepareCompany();
        db.update("update kullanicilar set parola=? where eposta=?",passwordHash,tech);
        page.open("#/asansorler/"+tower()+"/duzenle");
        page.login(tech,password);
        page.text("Atanmış açık bakım bulunmuyor.");
        assertTrue(browser.findElements(By.cssSelector("[data-testid=asansor-duzenleme-formu],[data-testid=menu-asansorler]")).isEmpty());
    }

    @Test
    void pasifHesapReddedilir() throws Exception {
        assertEquals(1,db.update("update kullanicilar set aktif=false where id=?",id));
        page.open("");
        page.login(email,password);
        assertEquals("E-posta veya şifre hatalı.",page.visible("giris-istek-hatasi").getText());
        page.noSession();
    }

    @Test
    void yabanciSirketKaydiGizlenir() throws Exception {
        prepareCompany();
        long foreign = tower();
        db.update("update asansorler set ad='Gizli Kule' where id=?",foreign);
        Long other = db.queryForObject("insert into sirketler(ad,vergi_no) values (?,?) returning id",
                Long.class,"Other "+id,"900000"+id);
        db.update("update kullanicilar set sirket_id=? where id=?",other,id);
        page.open("#/asansorler/"+foreign);
        page.login(email,password);
        page.text("İstenen kayıt bulunamadı.");
        assertTrue(page.response("/api/asansorler/"+foreign,404));
        assertFalse(page.css("body").getText().contains("Gizli Kule"));
    }

    @Test
    void geciciParolaTekrarKullanilamaz() throws Exception {
        db.update("update kullanicilar set parola_degistirilmeli=true where id=?",id);
        page.open("");
        page.login(email,password);
        page.change(password);
        page.text("geçici şifreden farklı olmalıdır");
        page.visible("yeniParola").clear();
        page.visible("tekrar").clear();
        page.change(UUID.randomUUID().toString());
        assertEquals(name+" "+name,page.visible("oturum-kullanici").getText());
    }

    @Test
    void asansorOlusturulur() throws Exception {
        admin("");
        page.newElevator("YENI",name);
        page.testId("asansor-kaydet-button").click();
        page.css("[data-testid=asansor-satir-YENI] a.asansor-kod").click();
        page.elevatorTitle(name);
    }

    @Test
    void asansorGuncellenir() throws Exception {
        admin("");
        page.elevators();
        page.testId("detay-"+tower()).click();
        page.testId("asansor-duzenle").click();
        var ad = page.visible("asansor-adi");
        ad.clear();
        ad.sendKeys(name);
        page.clickReady("duzenleme-kaydet");
        page.testId("guncelleme-basarili");
        page.elevatorTitle(name);
        assertEquals(name,db.queryForObject("select ad from asansorler where id=?",String.class,tower()));
    }

    @Test
    void mukerrerKodReddedilir() throws Exception {
        admin("");
        page.newElevator("KULE",name);
        page.testId("asansor-kaydet-button").click();
        page.text("Bu asansör kodu şirketinizde zaten kayıtlı.");
        assertEquals(List.of("KULE"),db.queryForList("select ad from asansorler where sirket_id=? and kod='KULE'",String.class,company));
    }

    @Test
    void asansorArsivlenir() throws Exception {
        admin("");
        page.elevators();
        long key = tower();
        page.css("[data-testid=asansor-satir-KULE] summary").click();
        page.testId("arsivle-"+key).click();
        new Select(page.testId("arsiv-neden")).selectByValue("DEVIR");
        page.clickReady("arsiv-onay");
        page.testId("asansor-islem-mesaji");
        page.testId("arsiv-ac").click();
        assertTrue(page.testId("arsiv-"+key).getText().contains("KULE"));
    }

    @Test
    void bosGirisAlanlariUyariVerir() {
        page.open("");
        var gonder = browser.findElement(By.id("giris-gonder"));
        assertTrue(gonder.isEnabled());

        gonder.click();

        // Her uyarı kendi alanının altında görünmeli.
        var eposta = page.visible("giris-eposta-hata");
        var parola = page.visible("giris-parola-hata");
        assertTrue(eposta.isDisplayed());
        assertEquals("E-posta adresinizi girin.", eposta.getText());
        assertEquals("Şifrenizi girin.", parola.getText());
    }

    @Test
    void asansorFiltreleme() throws Exception {
        admin("");
        page.testId("menu-asansorler").click();
        page.testId("asansor-satir-BLOK");
        page.testId("asansor-satir-KULE");

        page.testId("asansor-arama").sendKeys("KULE");
        page.wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".asansor-kod"),1));

        assertEquals("KULE",page.css(".asansor-kod").getText());
        page.testId("asansor-filtreleri-temizle").click();
        page.testId("asansor-satir-BLOK");
    }

    @Test
    void kullaniciOlusturma() throws Exception {
        admin("");
        page.testId("menu-kullanicilar").click();
        page.button("Yeni Kullanıcı Ekle");
        var fields = page.wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector("input[required][maxlength='100']")));
        fields.get(0).sendKeys("Deniz");
        fields.get(1).sendKeys("Yalın");
        page.css(".yk-rol").click();
        page.button("Güvenli parola üret");
        page.wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("form button[type=submit]"))).click();
        page.text("oluşturuldu ·");
        assertEquals(1,db.queryForObject("select count(*) from kullanicilar where sirket_id=? and ad='Deniz' and soyad='Yalın'",Integer.class,company));
    }

    @Test
    void basariliGiris() {
        page.open("");

        browser.findElement(By.id("giris-eposta")).sendKeys(email);
        browser.findElement(By.id("giris-parola")).sendKeys(password);
        browser.findElement(By.id("giris-gonder")).click();

        assertEquals(name + " " + name, page.visible("oturum-kullanici").getText());
    }

    @Test
    void hataliGiris() throws Exception {
        page.open("");
        page.login(email,UUID.randomUUID().toString());
        assertEquals("E-posta veya şifre hatalı.",page.visible("giris-istek-hatasi").getText());
        page.noSession();
    }

    @Test
    void cikis() throws Exception {
        page.open("");
        page.login(email,password);
        page.logout();
        page.noSession();
    }

    @Test
    void yetkisizErisim() {
        // Korunan adrese oturumsuz gidilince giriş formu açılır.
        browser.get(BASE + "/#/arizalar");

        assertTrue(page.visible("giris-formu").isDisplayed());
        // Tarayıcıda oturum yokken API de erişimi reddetmeli.
        assertEquals(401L, browser.executeAsyncScript(
                "const done=arguments[0]; fetch('/api/arizalar').then(r=>done(r.status))"));
        page.noSession();
    }

    @Test
    void zorunluParola() throws Exception {
        db.update("update kullanicilar set parola_degistirilmeli=true where eposta=?",email);
        page.open("");
        page.login(email,password);
        String next = UUID.randomUUID().toString();
        page.change(next);
        page.logout();
        page.login(email,password);
        page.visible("giris-istek-hatasi");
        page.open("");
        page.login(email,next);
        assertEquals(name+" "+name,page.visible("oturum-kullanici").getText());
    }
}

class GirisPage {
    void field(String key,String value) {
        css("[name="+key+"]").sendKeys(value);
    }

    void centeredClick(By locator) {
        WebElement element=wait.until(ExpectedConditions.elementToBeClickable(locator));
        driver.executeScript("arguments[0].scrollIntoView({block:'center',behavior:'instant'})",element);
        element.click();
    }

    void elevatorTitle(String name) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".asansor-detay h2:has(.detay-kod)"),name));
    }

    boolean response(String path,int status) {
        return Boolean.TRUE.equals(driver.executeScript("""
            return performance.getEntriesByType('resource').some(e =>
              new URL(e.name).pathname.startsWith(arguments[0]) && e.responseStatus === arguments[1])
            """,path,status));
    }

    void clickReady(String key) {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-testid='"+key+"']"))).click();
    }

    void elevators() {
        testId("menu-asansorler").click();
        testId("asansor-satir-KULE");
    }

    void newElevator(String code,String name) {
        elevators();
        testId("yeni-asansor-ekle").click();
        visible("asansor-kodu").sendKeys(code);
        visible("asansor-adi").sendKeys(name);
        for (String field : List.of("marka","model","bina-adi","acik-adres")) visible(field).sendKeys("Merkez");
    }
    private final ChromeDriver driver;
    final WebDriverWait wait;

    WebElement css(String selector) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selector)));
    }

    WebElement testId(String key) { return css("[data-testid='"+key+"']"); }

    void text(String value) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"),value));
    }

    void button(String label) {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'"+label+"')]"))).click();
    }

    void firstOption(String selector) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector+" option:nth-child(2)")));
        new Select(css(selector)).selectByIndex(1);
    }

    void set(WebElement input,String value) {
        driver.executeScript("""
            const field=arguments[0];
            Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(field,arguments[1]);
            field.dispatchEvent(new Event('input',{bubbles:true}));
            field.dispatchEvent(new Event('change',{bubbles:true}));
            """,input,value);
    }

    GirisPage(ChromeDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(12), Duration.ofMillis(100));
    }

    void open(String hash) {
        driver.get(GirisE2E.BASE+"/"+hash);
        visible("giris-formu");
    }

    WebElement visible(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    void login(String email,String password) throws Exception {
        visible("giris-eposta").sendKeys(email);
        visible("giris-parola").sendKeys(password);
        visible("giris-gonder").click();
    }

    void change(String next) throws Exception {
        visible("yeniParola").sendKeys(next);
        visible("tekrar").sendKeys(next);
        visible("giris-gonder").click();
    }

    void logout() {
        visible("oturum-cikis").click();
        visible("giris-formu");
    }

    void noSession() {
        visible("giris-formu");
        assertTrue(driver.findElements(By.cssSelector("#oturum-kullanici,[data-testid=panel-profil]")).isEmpty());
    }
}
