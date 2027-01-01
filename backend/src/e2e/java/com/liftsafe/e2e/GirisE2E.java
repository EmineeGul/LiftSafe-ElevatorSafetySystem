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
    @Test void oturumSuresiDolar() throws Exception {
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

    @Test void teknisyenAsansorYonetemez() throws Exception {
        prepareCompany();
        db.update("update kullanicilar set parola=? where eposta=?",passwordHash,tech);
        page.open("#/asansorler/"+tower()+"/duzenle");
        page.login(tech,password);
        page.text("Atanmış açık bakım bulunmuyor.");
        assertTrue(browser.findElements(By.cssSelector("[data-testid=asansor-duzenleme-formu],[data-testid=menu-asansorler]")).isEmpty());
    }

    @Test void pasifHesapReddedilir() throws Exception {
        assertEquals(1,db.update("update kullanicilar set aktif=false where id=?",id));
        page.open("");
        page.login(email,password);
        assertEquals("E-posta veya şifre hatalı.",page.visible("giris-istek-hatasi").getText());
        page.noSession();
    }

    @Test void yabanciSirketKaydiGizlenir() throws Exception {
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

    @Test void geciciParolaTekrarKullanilamaz() throws Exception {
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

    @Test void asansorOlusturulur() throws Exception {
        admin("");
        page.newElevator("YENI",name);
        page.testId("asansor-kaydet-button").click();
        page.css("[data-testid=asansor-satir-YENI] a.asansor-kod").click();
        page.elevatorTitle(name);
    }

    @Test void asansorGuncellenir() throws Exception {
        admin("");
        page.elevators();
        page.testId("detay-"+tower()).click();
        page.testId("asansor-duzenle").click();
        page.set(page.visible("asansor-adi"),name);
        page.clickReady("duzenleme-kaydet");
        page.testId("guncelleme-basarili");
        page.elevatorTitle(name);
        assertEquals(name,db.queryForObject("select ad from asansorler where id=?",String.class,tower()));
    }

    @Test void mukerrerKodReddedilir() throws Exception {
        admin("");
        page.newElevator("KULE",name);
        page.testId("asansor-kaydet-button").click();
        page.text("Bu asansör kodu şirketinizde zaten kayıtlı.");
        assertEquals(List.of("KULE"),db.queryForList("select ad from asansorler where sirket_id=? and kod='KULE'",String.class,company));
    }

    @Test void asansorArsivlenir() throws Exception {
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

    @Test void belgeYuklenir(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        admin("");
        page.newElevator("BELGE",name);
        var file = dir.resolve("tescil.png").toFile();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(32,32,1),"png",file);
        page.firstOption("#belge-turu");
        browser.findElement(By.id("belge-yukleme-input")).sendKeys(file.getAbsolutePath());
        page.text(file.getName());
        page.testId("asansor-kaydet-button").click();
        page.css("[data-testid=asansor-satir-BELGE] a.asansor-kod").click();
        page.testId("sekme-dosya").click();
        page.text(file.getName());
    }

    @Test void asansorFiltreleme() throws Exception {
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

    @Test void bakimPlanlama() throws Exception {
        admin("#/bakimlar/yeni");
        page.css("[data-testid=bakim-asansor-secimi] button").click();
        new Select(page.testId("bakim-turu-select")).selectByValue("PERIYODIK");
        page.testId("bakim-basligi-input").sendKeys(name);
        page.firstOption("[data-testid=bakim-kontrol-listesi-secimi]");
        page.set(page.testId("bakim-planlanan-tarih"),java.time.LocalDate.now().plusDays(2).toString());
        page.set(page.testId("bakim-baslangic-saati"),"10:00");
        page.set(page.testId("bakim-bitis-saati"),"11:00");
        page.css("[data-testid=bakim-personel-secimi] button").click();
        page.css("[data-testid=bakim-musaitlik-durumu] .yp-ok");
        page.testId("bakim-planla-button").click();
        page.wait.until(ExpectedConditions.urlMatches(".*/#/bakimlar/[0-9]+$"));
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[text()='"+name+"']")));
        assertEquals(name,db.queryForObject("select bakim_basligi from bakimlar where sirket_id=? and bakim_durumu='PLANLANDI'",String.class,company));
    }

    @Test void arizaOlusturma() throws Exception {
        admin("#/arizalar/yeni");
        page.firstOption("[name=asansor]");
        page.firstOption("[name=tur]");
        page.css("[name=baslik]").sendKeys(name);
        page.set(page.css("[name=tespitGun]"),java.time.LocalDate.now().minusDays(1).toString());
        page.set(page.css("[name=tespitSaat]"),"12:00");
        page.css("[name=aciklama]").sendKeys("Kabin kapısı kapanmıyor");
        page.css("[name=kaynak]").sendKeys("Telefon");
        page.css("[name=oncelik][value=Normal]").click();
        page.css("form button[type=submit]").click();
        page.text("Arıza detayına git");
        assertEquals(name,db.queryForObject("select baslik from arizalar where sirket_id=?",String.class,company));
    }

    @Test void kullaniciOlusturma() throws Exception {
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

    @Test void kullaniciDetayi() throws Exception {
        admin("");
        page.testId("menu-kullanicilar").click();
        page.wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//tr[contains(.,'"+tech+"')]//summary"))).click();
        page.wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//details[@open and @class='ky-satir']//button[text()='Detay']"))).click();
        page.css(".kd-ust");
        page.text(tech);
        page.text("Teknik Personel");
    }

    @Test void basariliGiris() throws Exception {
        page.open("");
        page.login(email,password);
        assertEquals(name+" "+name,page.visible("oturum-kullanici").getText());
    }

    @Test void hataliGiris() throws Exception {
        page.open("");
        page.login(email,UUID.randomUUID().toString());
        assertEquals("E-posta veya şifre hatalı.",page.visible("giris-istek-hatasi").getText());
        page.noSession();
    }

    @Test void cikis() throws Exception {
        page.open("");
        page.login(email,password);
        page.logout();
        page.noSession();
    }

    @Test void yetkisizErisim() throws Exception {
        page.open("#/arizalar");
        page.noSession();
        assertEquals(401L,browser.executeAsyncScript("const done=arguments[0]; fetch('/api/arizalar').then(r=>done(r.status))"));
    }

    @Test void zorunluParola() throws Exception {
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
        submit();
    }

    void change(String next) throws Exception {
        visible("yeniParola").sendKeys(next);
        visible("tekrar").sendKeys(next);
        submit();
    }

    private void submit() throws Exception {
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
