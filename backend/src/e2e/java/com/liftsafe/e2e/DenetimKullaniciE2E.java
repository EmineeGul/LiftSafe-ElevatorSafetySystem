package com.liftsafe.e2e;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import static org.junit.jupiter.api.Assertions.*;

class DenetimKullaniciE2E extends E2EDestek {
    final LocalDate day = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(3);
    final String users = "#/super-admin/kullanicilar";
    Long worker, manager;

    void count(int expected,String query,Object... args) {
        assertEquals(expected, db.queryForObject("select count(*) from "+query,Integer.class,args));
    }

    void login(String hash,String account) throws Exception {
        page.open(hash);
        page.login(account,password);
    }

    void inspection() {
        prepareCompany();
        worker=db.queryForObject("select id from kullanicilar where eposta=?",Long.class,tech);
        db.update("""
            insert into denetim_sablonlari(sirket_id,ad,surum,denetim_turu,aktif,kategoriler)
            values(?,'Saha',1,'Genel',true,'[{"kod":"K","ad":"Kabin","zorunlu":true,"maddeler":["Kapı"]},
            {"kod":"F","ad":"Fren","zorunlu":false,"maddeler":["Duruş"]}]')
            """,company);
    }

    void plan() throws Exception {
        login("#/denetimler/yeni",email);
        page.centeredClick(By.xpath("//*[@data-testid='bakim-asansor-secimi']//button[contains(.,'KULE')]"));
        page.css("input[list=denetim-turleri]").sendKeys("Genel");
        page.css("input[placeholder='Denetim başlığını yazın']").sendKeys(name);
        page.centeredClick(By.xpath("//button[contains(.,'Normal')]"));
        page.set(page.css("input[type=date]"),day.toString());
        page.set(page.css("input[type=time]"),"10:00");
        page.set(page.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@type='time'])[2]"))),"11:00");
        page.centeredClick(By.cssSelector("[data-testid=bakim-personel-secimi] button"));
        page.firstOption("select[required]");
    }

    void save() {
        page.button("Denetimi Planla");
        page.wait.until(ExpectedConditions.urlMatches(".*/#/denetimler$"));
        String number=db.queryForObject("""
            select numara from guvenlik_denetimleri where sirket_id=? and asansor_id=? and baslik=?
            and durum='PLANLANDI' and planlanan=? and personel_id=? and planlayan_id=?
            """,String.class,company,tower(),name,day,worker,id);
        page.text(number);
    }

    @Test void guvenlikPlani() throws Exception {
        inspection();
        plan();
        save();
        count(1,"guvenlik_denetimleri where sirket_id=? and oncelik='NORMAL' and jsonb_array_length(sablon_kopyasi->'kategoriler')=1",company);
    }

    @Test void denetciUygunlugu() throws Exception {
        inspection();
        db.update("""
            insert into guvenlik_denetimleri(sirket_id,asansor_id,numara,tur,personel_id,planlanan,
                planlanan_baslangic,planlanan_bitis,durum)
            select ?,id,'DN-1','Genel',?,?,'10:00','11:00','PLANLANDI' from asansorler
            where sirket_id=? and kod='BLOK'
            """,company,worker,day,company);
        plan();
        page.text("Çakışma var");
        assertFalse(page.css(".yp-alt button[type=submit]").isEnabled());
        page.set(page.css("input[type=time][value='11:00']"),"12:00");
        page.set(page.css("input[type=time][value='10:00']"),"11:00");
        save();
        count(1,"guvenlik_denetimleri where sirket_id=? and personel_id=? and planlanan_baslangic='11:00'",company,worker);
    }

    long completed(String number,String result) {
        return db.queryForObject("""
            insert into guvenlik_denetimleri(sirket_id,asansor_id,numara,tur,planlanan,gerceklesen,durum,teknik_sonuc)
            values(?,?,?,'Genel',current_date-1,current_date-1,'TAMAMLANDI',?) returning id
            """,Long.class,company,tower(),number,result);
    }

    void finding(long key) {
        db.update("""
            insert into denetim_bulgulari(sirket_id,denetim_id,aciklama,kritik,kapanis_tarihi)
            values(?,?,'Fren sapması',true,null),(?,?,'Giderilmiş sorun',true,current_date)
            """,company,key,company,key);
    }

    @Test void bulguVeKontrolListesi() throws Exception {
        inspection();
        finding(completed("DN-2","Uygunsuz"));
        plan();
        page.text("Fren sapması");
        assertFalse(page.css(".yd-bulgular").getText().contains("Giderilmiş sorun"));
        WebElement required=page.css("input[aria-label=Kabin]");
        assertTrue(required.isSelected() && !required.isEnabled());
        page.centeredClick(By.cssSelector("input[aria-label=Fren]"));
        page.text("2 kategori · 2 madde");
        save();
        count(1,"guvenlik_denetimleri where sirket_id=? and sablon_kopyasi->'kategoriler'->1->>'kod'='F'",company);
    }

    @Test void kritikUyari() throws Exception {
        inspection();
        finding(completed("DN-3","Uygunsuz"));
        completed("DN-4","Uygun");
        login("#/denetimler",email);
        page.button("Tüm uyarıları göster");
        page.wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("table tbody"),"1 açık kritik"));
        page.wait.until(d -> d.findElements(By.cssSelector("table tbody tr")).size()==1);
        assertTrue(page.css("table tbody").getText().contains("DN-3"));
        count(1,"denetim_bulgulari where sirket_id=? and kritik and kapanis_tarihi is null",company);
    }

    @Test void tamamlananSonuc() throws Exception {
        inspection();
        completed("DN-5","Uygun");
        completed("DN-6","Uygunsuz");
        login("#/denetimler",email);
        page.button("Tamamlanan (");
        new Select(page.css("select[aria-label='Teknik sonuç']")).selectByVisibleText("Uygun");
        page.wait.until(d -> d.findElements(By.cssSelector("table tbody tr")).size()==1 &&
                d.findElement(By.cssSelector("table tbody")).getText().contains("DN-5"));
        assertTrue(page.css("table tbody").getText().contains("Uygun"));
        count(1,"guvenlik_denetimleri where sirket_id=? and durum='TAMAMLANDI' and teknik_sonuc='Uygun' and gerceklesen is not null",company);
    }

    @Test void sirketHesapDurumu() throws Exception {
        admin("");
        page.testId("menu-kullanicilar").click();
        page.centeredClick(By.xpath("//tr[contains(.,'"+tech+"')]//summary"));
        page.centeredClick(By.xpath("//details[@open]//button[text()='Pasifleştir']"));
        page.wait.until(ExpectedConditions.alertIsPresent()).accept();
        page.text("pasifleştirildi.");
        count(1,"kullanicilar where eposta=? and not aktif",tech);
    }

    void platform(String suffix) throws Exception {
        platform(suffix, false);
    }

    void platform(String suffix, boolean workerLogin) throws Exception {
        prepareCompany();
        worker=db.queryForObject("select id from kullanicilar where eposta=?",Long.class,tech);
        // V44 increments the account version on every update. Finish setup before opening the form.
        if (workerLogin) db.update("update kullanicilar set parola=? where id=?",encoder.encode(password),worker);
        db.update("insert into platform_sirket_profili(sirket_id,kullanici_limiti,abonelik_durumu) values(?,3,'AKTIF')",company);
        String account=UUID.randomUUID()+"@example.org";
        manager=db.queryForObject("""
            insert into kullanicilar(ad,soyad,eposta,parola,parola_degistirilmeli)
            values ('Platform','Test',?,?,false) returning id
            """,Long.class,account,encoder.encode(password));
        db.update("insert into kullanici_rolleri select ?,id from roller where ad='SUPER_ADMIN'",manager);
        login(users+suffix.replace("WORKER",worker.toString()).replace("COMPANY","LS-"+company),account);
    }

    @Test void merkeziFiltre() throws Exception {
        platform("?sirket=COMPANY");
        page.css("input[placeholder^='Ad, soyad']").sendKeys("#"+worker);
        By rows=By.cssSelector("tr:has(th[scope=row] .pk-profil)");
        page.wait.until(d -> d.findElements(rows).size()==1 && d.findElement(rows).getText().contains("#"+worker));
        assertTrue(browser.findElement(rows).getText().contains("Teknik Personel"));
        count(1,"kullanicilar where sirket_id=? and eposta=? and id=?",company,tech,worker);
    }

    @Test void kotaSiniri() throws Exception {
        platform("/yeni?sirket=COMPANY");
        page.text("Kalan kapasite · 1");
        page.css(".pk-alanlar input[type=text]").sendKeys("Deniz");
        page.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@type='text'])[2]"))).sendKeys("Can");
        page.centeredClick(By.xpath("//button[strong[contains(.,'Denetçi')]]"));
        page.centeredClick(By.xpath("//button[text()='Güçlü parola oluştur']"));
        page.button("Kullanıcı Oluştur");
        page.text("Kullanıcı oluşturuldu");
        count(1,"kullanicilar where sirket_id=? and ad='Deniz' and soyad='Can' and parola_degistirilmeli",company);
        page.css("section[role=status] a:last-child").click();
        page.css("a[href*='/kullanicilar/yeni']").click();
        page.text("Kullanıcı kotası dolu.");
        assertFalse(page.css(".pk-alt button").isEnabled());
        count(3,"kullanicilar where sirket_id=?",company);
    }

    @Test void rolVeYetki() throws Exception {
        platform("/WORKER/duzenle", true);
        page.centeredClick(By.xpath("//button[strong[contains(.,'Şirket Yöneticisi')]]"));
        By old=By.xpath("//button[strong[contains(.,'Teknisyen')] and @aria-pressed='true']");
        if (!browser.findElements(old).isEmpty()) page.centeredClick(old);
        reason();
        browser.executeScript("performance.clearResourceTimings()");
        page.button("İncele ve Kaydet");
        page.wait.until(ExpectedConditions.alertIsPresent()).accept();
        page.text("Kullanıcı Detayı");
        // The next login loads a new document and discards this resource timeline.
        String endpoint = "/api/super-admin/kullanicilar/" + worker + "/guncelle";
        Object status = page.wait.until(driver -> browser.executeScript(
                "return performance.getEntriesByName(location.origin + arguments[0]).at(-1)?.responseStatus ?? null",
                endpoint));
        assertEquals(200L, status);
        count(1,"kullanici_rolleri k join roller r on r.id=k.rol_id where k.kullanici_id=? and r.ad='SIRKET_ADMIN'",worker);
        page.logout();
        login("",tech);
        page.testId("menu-kullanicilar").click();
        page.text(email);
    }

    void reason() {
        var select=page.wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//select[option[text()='Gerekçe seçin']]")));
        new Select(select).selectByVisibleText("Görev değişikliği");
        page.css("input[autocomplete=current-password]").sendKeys(password);
    }

    @Test void sonYoneticiAudit() throws Exception {
        platform("/"+id);
        page.button("Hesabı pasifleştir");
        reason();
        page.button("İşlemi onayla");
        page.wait.until(ExpectedConditions.alertIsPresent()).accept();
        page.text("Son şirket yöneticisi korunur.");
        count(1,"kullanicilar where id=? and aktif",id);
        count(1,"platform_hesap_audit where hedef=? and kullanici=? and sonuc='Engellendi' and islem='Hesap pasifleştirme'",id,manager);
    }
}
