package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import static org.springframework.http.HttpStatus.*;

@Service
public class FinansRaporServisi {
    private final FinansServisi finans;
    private final ArizaAktarimi aktarim;

    public FinansRaporServisi(FinansServisi finans,ArizaAktarimi aktarim) {
        this.finans=finans;
        this.aktarim=aktarim;
    }

    private record Rapor(String ad,String baslik,String alan) {}
    private static final Rapor FATURA=new Rapor("Faturalar",
        "Şirket|Ad|Belge|Fatura|Dönem|Tarih|Vade|Vergi (TRY)|Tutar (TRY)|Tahsilat|Kalan|Durum|Vade durumu|Yeni kayıt",
        "kod ad belge numara donem tarih vade vergi tutar alinan kalan durum vadeDurumu yerine");
    private static final Map<String,Rapor> RAPOR=Map.of(
        "fatura",FATURA,
        "odeme",new Rapor("Ödeme geçmişi","Şirket|Ad|İşlem|Fatura|Tarih|Yöntem|Tutar (TRY)|Durum",
            "kod ad belge numara tarih yontem tutar durum"),
        "geciken",new Rapor("Gecikmiş alacaklar",FATURA.baslik(),FATURA.alan()),
        "yas",new Rapor("Alacak yaşlandırma","Gecikme|Fatura sayısı|Kalan (TRY)","aralik adet kalan"),
        "yaklasan",new Rapor("Yaklaşan ödemeler",FATURA.baslik(),FATURA.alan()),
        "mrr",new Rapor("Abonelik gelirleri","Ay|MRR (TRY)|ARR (TRY)","ay mrr arr"),
        "paket",new Rapor("Paket gelirleri","Paket|Dönem sonu MRR (TRY)","ad mrr"),
        "nakit",new Rapor("Nakit akışı","Ay|Doğrulanmış (TRY)|İade (TRY)|Net (TRY)","ay tahsilat iade net"));
    private static final Map<String,String> DURUM=Map.of("DOGRULANDI","Doğrulandı","BEKLIYOR","Bekliyor",
        "BASARISIZ","Başarısız","REDDEDILDI","Reddedildi","IPTAL","İptal","IADE","İade");

    private static String deger(Map<String,Object> x,String alan) {
        Object v=x.get(alan);
        if (v==null) return "—";
        if (v instanceof BigDecimal n) return n.toPlainString().replace('.',',');
        if (alan.equals("yerine")) return "FTR-"+v;
        if (alan.equals("durum")) return DURUM.getOrDefault(v.toString(),v.toString());
        return v.toString();
    }

    @SuppressWarnings("unchecked")
    public byte[] aktar(OturumBilgisi o,Long id,LocalDate ilk,LocalDate son,int ay,int gun,String tur,String bicim) {
        PlatformSirketServisi.yetki(o);
        ArizaAktarimi.tur(bicim);
        var r=RAPOR.get(tur);
        if (r==null || !Set.of(7,15,30).contains(gun)) throw new AsansorApiException(BAD_REQUEST,"Rapor seçimi geçersiz.");
        var veri=(Map<String,Object>)finans.oku(o,id,ilk,son,ay,"ozet");
        var bas=(LocalDate)veri.get("baslangic");
        var bit=(LocalDate)veri.get("bitis");
        String kaynak=switch(tur) {
            case "odeme" -> "odemeler";
            case "mrr" -> "abonelikAylar";
            case "paket" -> "paketler";
            case "nakit" -> "aylar";
            default -> "faturalar";
        };
        var liste=(List<Map<String,Object>>)veri.getOrDefault(kaynak,List.of());
        if ("faturalar".equals(kaynak)) liste=FinansListeServisi.alacaklar(liste,tur,bas,bit,gun);
        if (liste.isEmpty()) throw new AsansorApiException(NOT_FOUND,"Bu dönem için kayıt yok.");
        String[] alan=r.alan().split(" ");
        String ad=r.ad()+(tur.equals("yaklasan")?" "+gun+" gün":"")+" · "+bas+" / "+bit;
        return aktarim.tablo(bicim,ad,r.ad(),r.baslik().split("[|]"),liste,
            x->Arrays.stream(alan).map(k->deger(x,k)).toArray(String[]::new));
    }
}
