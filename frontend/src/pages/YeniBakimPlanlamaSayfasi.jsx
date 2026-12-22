import useBakimPlanlama from '../hooks/useBakimPlanlama.js'
import { turler, oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import { AsansorSecimi, PersonelSecimi, KontrolListesi, Hata } from '../components/bakim/PlanSecimleri.jsx'
import PlanOzetleri from '../components/bakim/PlanOzetleri.jsx'
import PlanBelgeleri from '../components/bakim/PlanBelgeleri.jsx'
import '../styles/yeni-bakim-planlama.css'

function alan(m,ad,test) {
  return { value:m.p[ad], onChange:e=>m.degistir(ad,e.target.value), 'aria-invalid':!!m.hatalar[ad], 'data-testid':'bakim-'+test }
}

export function Genel({ m, numara }) {
  return <section className="panel-kutu">
    <h2>Bakım Genel Bilgileri{!numara && <small>Planlama bilgilerini girin</small>}</h2>
    <div className="yp-iki">
      <label>Bakım Numarası<input disabled value={numara ?? 'Kayıt sırasında oluşturulacak'} /></label>
      <label>Bakım Türü <em>*</em><select disabled={m.kapsamKilitli} required {...alan(m,'tur','turu-select')}>
        <option value="">Tür seçin</option>{Object.entries(turler).map(([k,v])=><option key={k} value={k}>{v}</option>)}
      </select><Hata metin={m.hatalar.tur} /></label>
    </div>
    <label>Bakım Başlığı <em>*</em><input required maxLength={160} placeholder="Bakım başlığını yazın" {...alan(m,'baslik','basligi-input')} />
      <Hata metin={m.hatalar.baslik} /></label>
    <div>Öncelik Seviyesi <em>*</em></div>
    <div className="yp-dort" data-testid="bakim-oncelik-select">{Object.entries(oncelikler).map(([k,v],i)=>
      <button key={k} type="button" aria-pressed={m.p.oncelik===k} onClick={()=>m.degistir('oncelik',k)}>
        <span style={{color:['#64748b','#008c83','#d97706','#dc2626'][i]}}>● </span>{v}</button>)}</div>
    <div className="yp-iki">{['İlişkili Arıza Kaydı','İlişkili Güvenlik Bulgusu'].map(ad=>
      <label key={ad}>{ad} <small>(İsteğe bağlı)</small><select disabled><option>İlgili modül henüz kullanılamıyor</option></select></label>)}</div>
  </section>
}

export function TarihSaat({ m }) {
  return <section className="panel-kutu">
    <h2>Bakım Tarihi ve Saat Planlaması<button type="button" disabled title="Takvim henüz kullanılamıyor">Takvimi Görüntüle</button></h2>
    <div className="yp-dort">
      {[['tarih','Planlanan Tarih','planlanan-tarih'],['baslangic','Başlangıç Saati','baslangic-saati'],['bitis','Tahmini Bitiş Saati','bitis-saati']].map(([ad,baslik,test])=>
        <label key={ad}>{baslik} <em>*</em><input required type={ad==='tarih'?'date':'time'} min={ad==='tarih'?m.bugun:undefined} {...alan(m,ad,test)} />
          <Hata metin={m.hatalar[ad]} /></label>)}
      <label>Tahmini Süre<input disabled value={m.sure || '—'} /></label>
    </div>
    {m.gecerli && m.a && !m.veri && !m.kontrol.hata && <small role="status">Müsaitlik kontrol ediliyor…</small>}
    <Hata metin={m.kontrol.hata?.message} />
    {m.kontrol.hata && <button type="button" onClick={m.kontrol.tekrar}>Tekrar kontrol et</button>}
  </section>
}

export default function YeniBakimPlanlamaSayfasi(props) {
  const m = useBakimPlanlama(props)
  return <form className="yp" data-testid="yeni-bakim-planlama-sayfasi" noValidate onSubmit={m.kaydet}>
    <div className="yp-bas">
      <div><h1>Yeni Bakım Planla</h1><p>Asansör seçimi yaparak bakım kapsamını, planlanan tarih ve saati, sorumlu teknik personeli ve bakım gereksinimlerini belirleyin.</p></div>
      <button type="button" onClick={props.geri}>←　Bakım Listesine Dön</button>
    </div>
    {m.kaynak.hata ? <p role="alert">{m.kaynak.hata} <button type="button" onClick={m.kaynak.tekrar}>Yeniden Dene</button></p>
      : !m.kaynak.veri && <p role="status">Planlama seçenekleri yükleniyor…</p>}
    <div className="yp-icerik">
      <fieldset disabled={m.kayit}>
        <AsansorSecimi m={m} />
        <Genel m={m} />
        <TarihSaat m={m} />
        <PersonelSecimi m={m} />
        <KontrolListesi m={m} />
        <section className="panel-kutu"><h2>Özel Bakım Talimatları<small>{m.p.talimat.length} / 1000</small></h2>
          <textarea aria-label="Özel Bakım Talimatları" {...alan(m,'talimat','ozel-talimatlar')} maxLength={1000} rows={4}
            placeholder="Teknik personelin bakım sırasında özellikle dikkat etmesi gereken hususları ve özel görev talimatlarını yazınız..." />
          <Hata metin={m.hatalar.talimat} /></section>
        <PlanBelgeleri m={m} />
      </fieldset>
      <PlanOzetleri m={m} api={props.asansorApi} />
    </div>
    <div className="yp-alt panel-kutu">
      <div><em>*</em> ile işaretlenen alanların doldurulması zorunludur.<Hata metin={m.hata?.message} /></div>
      <button type="button" disabled={m.kayit} data-testid="bakim-vazgec-button" onClick={props.geri}>Vazgeç</button>
      <button type="submit" disabled={m.kayit} data-testid="bakim-planla-button">{m.kayit?'Planlanıyor…':'Bakımı Planla'}</button>
    </div>
  </form>
}
