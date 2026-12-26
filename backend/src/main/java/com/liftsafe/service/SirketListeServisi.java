package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.PlatformSirketServisi.Kayit;
import com.liftsafe.service.PlatformSirketServisi.Kota;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

import static com.liftsafe.config.GelistirmeVerisiYukleyicisi.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class SirketListeServisi {
    public record Sorgu(String ara, String durum, String sehir, String paket, String abonelik,
                        String kota, String alan, int yon, int sayfa, int boyut, List<String> sutunlar) {}
    public record Sayfa(List<Kayit> kayitlar, long toplam, int sayfa, List<String> sutunlar) {}
    private record Sutun(String sql, String baslik, Function<Kayit,String> oku) {}
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static String tarih(LocalDate d) { return d == null ? "" : TARIH.format(d); }
    private static String kota(Kota k) {
        return k.limit() == null ? k.kullanim()+" / —" : k.kullanim()+" / "+k.limit()+" (%"+(100L*k.kullanim()/k.limit())+")";
    }
    private static final Map<String,Sutun> ALAN = Map.ofEntries(
        Map.entry("ad",new Sutun("ad","Şirket adı",Kayit::ad)),
        Map.entry("kod",new Sutun("id","Şirket kodu",Kayit::kod)),
        Map.entry("sehir",new Sutun("il","İl",Kayit::sehir)),
        Map.entry("kayit",new Sutun("kayit","Kayıt tarihi",s -> tarih(s.kayit()))),
        Map.entry("yonetici",new Sutun("yonetim","Şirket yöneticisi",Kayit::yonetici)),
        Map.entry("paket",new Sutun("paket","Abonelik paketi",Kayit::paket)),
        Map.entry("kullanici",new Sutun("kisi","Kullanıcı kotası",s -> kota(s.kullanici()))),
        Map.entry("asansor",new Sutun("adet","Asansör kotası",s -> kota(s.asansor()))),
        Map.entry("bitis",new Sutun("abonelik_bitisi","Abonelik bitişi",s -> tarih(s.bitis()))),
        Map.entry("abonelik",new Sutun("abonelik","Abonelik durumu",Kayit::abonelik)),
        Map.entry("odeme",new Sutun(null,"Ödeme durumu",s -> "")),
        Map.entry("durum",new Sutun("durum","Şirket durumu",Kayit::durum))
    );

    private final JdbcTemplate db;
    private final PlatformSirketServisi platform;
    private final ArizaAktarimi aktarim;

    public SirketListeServisi(JdbcTemplate db, PlatformSirketServisi platform, ArizaAktarimi aktarim) {
        this.db = db;
        this.platform = platform;
        this.aktarim = aktarim;
    }

    private static AsansorApiException gecersiz() {
        return new AsansorApiException(BAD_REQUEST,"Liste seçeneklerini kontrol edin.");
    }

    private static void sutunKontrol(List<String> sutunlar) {
        if (sutunlar == null || !sutunlar.contains("ad") || sutunlar.size()>ALAN.size()
                || sutunlar.stream().anyMatch(k -> k==null || !ALAN.containsKey(k))
                || new HashSet<>(sutunlar).size()!=sutunlar.size()) throw gecersiz();
    }

    @Transactional
    public void tercih(OturumBilgisi oturum, List<String> sutunlar) {
        PlatformSirketServisi.yetki(oturum);
        sutunKontrol(sutunlar);
        if (!PlatformSirketServisi.tercihVar(db)) {
            throw new AsansorApiException(SERVICE_UNAVAILABLE,"Sütun tercihi kaydedilemiyor.");
        }
        db.update("""
            insert into sirket_liste_tercihi(kullanici_id,sutunlar) values (?,?)
            on conflict (kullanici_id) do update set sutunlar=excluded.sutunlar
            """,oturum.kullaniciId(),String.join(",",sutunlar));
    }

    private static void esles(StringBuilder sql, List<Object> args, String kolon, String deger) {
        if (deger == null || deger.isBlank()) return;
        sql.append(" and ").append(kolon).append("=?");
        args.add(deger);
    }

    // Aynı filtre ve sütun sırası hem ekran hem de dosya için kullanılır.
    private Sayfa oku(OturumBilgisi oturum, Sorgu q, boolean dosya) {
        PlatformSirketServisi.yetki(oturum);
        if (q.alan()==null || !ALAN.containsKey(q.alan()) || ALAN.get(q.alan()).sql()==null
                || (q.yon()!=1 && q.yon()!=-1) || q.sayfa()<1 || !List.of(10,25,50,100).contains(q.boyut())) throw gecersiz();
        sutunKontrol(q.sutunlar());
        var args = new ArrayList<Object>(List.of(TEST_SIRKETI,TEST_VERGI_NO));
        var sql = new StringBuilder(" from (").append(platform.sorgu(platform.profilVar())).append(") t where true");
        if (q.ara()!=null && !q.ara().isBlank()) {
            if (q.ara().length()>255) throw gecersiz();
            sql.append(" and ").append("""
                strpos(lower(translate(concat_ws(' ',ad,'LS-'||id,yonetim,il),'Iİ','ıi')),
                            lower(translate(?,'Iİ','ıi'))) > 0
                """);
            args.add(q.ara().strip());
        }
        esles(sql,args,"durum",q.durum());
        esles(sql,args,"il",q.sehir());
        esles(sql,args,"paket",q.paket());
        esles(sql,args,"abonelik",q.abonelik());
        if (q.kota()!=null && !q.kota().isBlank()) {
            String aralik = switch(q.kota()) {
                case "yesil" -> "< 80";
                case "sari" -> "between 80 and 89";
                case "turuncu" -> "between 90 and 99";
                case "kirmizi" -> ">= 100";
                default -> throw gecersiz();
            };
            sql.append(" and (100*kisi/kullanici_limiti ").append(aralik)
                    .append(" or 100*adet/asansor_limiti ").append(aralik).append(")");
        }
        long toplam = db.queryForObject("select count(*)"+sql,Long.class,args.toArray());
        int sayfa = (int)Math.min(q.sayfa(),Math.max(1,(toplam+q.boyut()-1)/q.boyut()));
        sql.append(" order by ").append(ALAN.get(q.alan()).sql())
                .append(q.yon()==1 ? " asc" : " desc").append(" nulls last, id");
        if (!dosya) {
            sql.append(" limit ? offset ?");
            args.add(q.boyut());
            args.add((sayfa-1L)*q.boyut());
        }
        var rows = db.query("select *"+sql,PlatformSirketServisi.SATIR,args.toArray());
        return new Sayfa(rows,toplam,sayfa,q.sutunlar());
    }

    public Sayfa liste(OturumBilgisi oturum,Sorgu q) { return oku(oturum,q,false); }

    public byte[] aktar(OturumBilgisi oturum,Sorgu q,String bicim) {
        Sayfa veri = oku(oturum,q,true);
        if (veri.kayitlar().isEmpty()) throw new AsansorApiException(CONFLICT,"Aktarılacak kayıt yok.");
        var alanlar = veri.sutunlar().stream().map(ALAN::get).toList();
        return aktarim.tablo(bicim,"Şirket","Şirketler",alanlar.stream().map(Sutun::baslik).toArray(String[]::new),
                veri.kayitlar(), s -> alanlar.stream().map(a -> Objects.toString(a.oku().apply(s),"")).toArray(String[]::new));
    }
}
