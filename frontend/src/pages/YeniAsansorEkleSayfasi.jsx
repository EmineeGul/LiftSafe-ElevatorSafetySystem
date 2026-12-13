import { useEffect } from 'react'
import AsansorFormBolumu, { AsansorFormKarti } from '../components/asansor/ekleme/AsansorFormBolumu.jsx'
import AsansorDosyaYukleme from '../components/asansor/ekleme/AsansorDosyaYukleme.jsx'
import AsansorKayitBilgileri from '../components/asansor/ekleme/AsansorKayitBilgileri.jsx'
import useAsansorFormu from '../hooks/useAsansorFormu.js'
import useAsansorKaydet from '../hooks/useAsansorKaydet.js'
import { asansorBolumleri, notSiniri } from '../utils/asansorFormAlanlari.js'
import '../styles/asansor-ekleme.css'

export default function YeniAsansorEkleSayfasi({ api, kayitOlustu, tamamlandi, listeyeDon, degisiklik, islemSuruyor }) {
  const {
    form, hatalar, dogrula, degisiklikVar, alanDegistir, dosyalariAyarla, anaFotografAyarla, notlariAyarla, sunucuHatalariniAyarla,
  } = useAsansorFormu()
  const { formuGonder, kayit, mesaj, sonucBelirsiz, yukleniyor, yuklemeler } = useAsansorKaydet({
    api, form, dogrula, sunucuHatalariniAyarla, islemSuruyor, kayitOlustu, tamamlandi,
  })
  const alanlarKilitli = yukleniyor || Boolean(kayit) || sonucBelirsiz
  const cik = () => listeyeDon(kayit?.kod)

  useEffect(() => {
    if (!degisiklikVar && !yukleniyor) return
    function ayrilmayiOnayla(olay) {
      olay.preventDefault()
      olay.returnValue = ''
    }
    window.addEventListener('beforeunload', ayrilmayiOnayla)
    return () => window.removeEventListener('beforeunload', ayrilmayiOnayla)
  }, [degisiklikVar, yukleniyor])

  // Panel menüsü, breadcrumb ve çıkış eylemleri aynı ayrılma onayını kullanır.
  useEffect(() => {
    degisiklik.current = degisiklikVar ? (kayit ? 'dosyalar' : 'form') : null
    return () => { degisiklik.current = null }
  }, [degisiklik, degisiklikVar, kayit])

  return (
    <div className="asansor-ekleme">
      <section className="dashboard-ust">
        <div>
          <h1>Yeni Asansör Ekle</h1>
          <p>Sisteme yeni bir asansör kaydı oluşturmak için genel, teknik ve konum bilgilerini doldurun.</p>
        </div>
        <button type="button" className="asansor-ikincil-dugme" data-testid="asansor-listeye-don" disabled={yukleniyor} onClick={cik}>← Asansör Listesine Dön</button>
      </section>
      <form noValidate onSubmit={formuGonder} data-testid="yeni-asansor-formu" aria-busy={yukleniyor}>
        <div className="ekleme-yerlesim">
          <div className="ekleme-sutun">
            <fieldset className="ekleme-alan-grubu" disabled={alanlarKilitli} aria-label="Asansör bilgileri">
              {asansorBolumleri.map((bolum) => (
                <AsansorFormBolumu key={bolum.id} bolum={bolum} degerler={form[bolum.id]} hatalar={hatalar} alanDegistir={alanDegistir} />
              ))}
            </fieldset>
            <AsansorDosyaYukleme grup="belgeler" dosyalar={form.belgeler} dosyalariAyarla={dosyalariAyarla} hata={hatalar.belgeler}
              kilitli={yukleniyor} yuklemeler={yuklemeler} />
            <AsansorFormKarti id="teknik-notlar-baslik" baslik="Ek Bilgiler ve Teknik Notlar" ek={`${form.teknikNotlar.length} / ${notSiniri}`}>
              <div className="ekleme-alan">
                <textarea id="teknik-notlar" aria-labelledby="teknik-notlar-baslik" rows={4} maxLength={notSiniri} disabled={alanlarKilitli}
                  aria-invalid={Boolean(hatalar['teknik-notlar'])} aria-describedby={hatalar['teknik-notlar'] ? 'teknik-notlar-hata' : undefined}
                  placeholder="Teknik açıklamalar, bina erişim bilgileri veya bakım ve denetim notları"
                  data-testid="teknik-notlar-input" value={form.teknikNotlar} onChange={({ target }) => notlariAyarla(target.value)} />
                {hatalar['teknik-notlar'] && <small id="teknik-notlar-hata" className="ekleme-hata">{hatalar['teknik-notlar']}</small>}
              </div>
            </AsansorFormKarti>
          </div>
          <div className="ekleme-sutun">
            <AsansorDosyaYukleme grup="fotograflar" dosyalar={form.fotograflar} dosyalariAyarla={dosyalariAyarla}
              anaFotograf={form.anaFotograf} anaFotografAyarla={anaFotografAyarla} hata={hatalar.fotograflar}
              kilitli={yukleniyor} yuklemeler={yuklemeler} />
            <AsansorKayitBilgileri form={form} />
          </div>
        </div>
        {mesaj && <p className="ekleme-sunucu-hatasi" role="alert" data-testid="asansor-kayit-hatasi">{mesaj}</p>}
        <footer className="panel-kutu ekleme-islemler">
          <small role="status">{yukleniyor ? 'Asansör ve ekleri kaydediliyor…' : kayit ? `${kayit.kod} asansör kaydı oluşturuldu.` : 'Kayıt şirketinizin asansör listesine eklenir.'}</small>
          <div>
            <button type="button" className="asansor-ikincil-dugme" data-testid="asansor-vazgec-button" disabled={yukleniyor} onClick={cik}>{kayit ? 'Listeye Dön' : 'Vazgeç'}</button>
            <button type="submit" className="panel-ana-dugme" data-testid="asansor-kaydet-button" disabled={yukleniyor}>
              {yukleniyor ? 'Kaydediliyor…' : kayit ? 'Dosyaları Yeniden Dene' : sonucBelirsiz ? 'Kaydı Yeniden Dene' : 'Asansörü Kaydet'}
            </button>
          </div>
        </footer>
      </form>
    </div>
  )
}
