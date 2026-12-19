import { useBakimListeleme, useBakimOzeti } from '../hooks/useBakimListeleme.js'
import BakimFiltreleri, { durumlar } from '../components/bakim/BakimFiltreleri.jsx'
import BakimTablosu, { tarih } from '../components/bakim/BakimTablosu.jsx'
import BakimPerformansGrafigi from '../components/bakim/BakimPerformansGrafigi.jsx'
import '../styles/bakim-yonetimi.css'

const pasif = 'Henüz kullanıma açık değil.'
const kartlar = [['','Toplam Bakım'], ...Object.entries(durumlar)]
const aciklama = ['Tüm bakım kayıtları','Planlı bakım görevi','Sahada aktif işlem','Kapatılan kayıtlar','Tarihi geçen bakım','İptal edilmiş plan']

function YaklasanBakimlar({ kayitlar }) {
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Yaklaşan Bakımlar</h2><button className="bm-sag" disabled title={pasif}>Takvimi Görüntüle</button></div>
    <div className="bm-yakin">
      {!kayitlar.length && <p>Önümüzdeki yedi gün için planlanmış bakım yok.</p>}
      {kayitlar.map(r => <div key={r.id}><div><b>{r.kod} · {r.bina}</b><small>{r.personel || 'Atanmadı'} · {tarih(r.tarih)}</small></div>
        <span className={'bm-rozet '+(r.gun ? 'PLANLANDI':'YUKSEK')}>{r.gun ? r.gun+' gün':'Bugün'}</span></div>)}
    </div>
  </section>
}

export default function BakimYonetimiSayfasi({ api, sirket, numara }) {
  const { ozet, aylar, yaklasan, secenekler, hata, tekrar } = useBakimOzeti(api,true)
  const model = useBakimListeleme(api, !!ozet, numara)
  // Kartlar, sekmeler ve seçim kutusu tek bir durum filtresini yönetir.
  const sec = durum => model.degistir({ durum })
  const aktif = model.q.durum || ''
  return <div className="bm" data-testid="bakim-yonetimi-sayfasi">
    {numara && <div className="panel-kutu" role="status">Bakım planı başarıyla oluşturuldu. <b>{numara}</b></div>}
    <div className="bm-baslik">
      <div><h1>Bakım Yönetimi</h1><p>Asansörlerin bakım planlarını, teknik personel görevlerini, tamamlanan bakım kayıtlarını ve geciken bakım işlemlerini tek bir ekrandan yönetin.</p></div>
      <button disabled title={pasif}>⇩　Dışa Aktar</button><button disabled title={pasif}>▣　Takvimi Görüntüle</button>
      <button onClick={() => { window.location.hash = '/bakimlar/yeni' }} data-testid="bakim-yeni-planla-button">＋　Yeni Bakım Planla</button>
    </div>
    {hata ? <p role="alert">{hata} <button onClick={tekrar}>Yeniden Dene</button></p> : !ozet ? <p role="status">Bakımlar yükleniyor…</p> : <>
      <div className="bm-kartlar">{kartlar.map(([k,ad],i) => <button key={k} className="panel-kutu" onClick={() => sec(k)} aria-pressed={aktif===k}>
        <span className={'bm-rozet '+k}>{['⚒','▣','◷','✓','⚠','⊘'][i]}</span>{ad}
        <b>{ozet.sayilar[k || 'toplam']}</b><small className={k}>{aciklama[i]}</small>
      </button>)}</div>
      <div className="bm-paneller">
        <section className="panel-kutu"><div className="bm-satir"><div><h2>Aylık Bakım Performansı</h2><small>Son 6 ayın planlanan, tamamlanan ve geciken bakım dağılımı</small></div></div>
          <BakimPerformansGrafigi aylar={aylar} /></section>
        <YaklasanBakimlar kayitlar={yaklasan} />
      </div>
      {ozet.gecikenAsansor > 0 && <div className="bm-satir bm-uyari">ⓘ　{ozet.gecikenAsansor} asansörün planlanan bakım tarihi geçmiştir.
        <button className="bm-sag" onClick={() => sec('GECIKTI')}>Geciken Bakımları Görüntüle</button></div>}
      <div className="bm-sekmeler">{kartlar.map(([k,ad]) => <button key={k} aria-pressed={aktif===k}
        data-testid={k==='GECIKTI' ? 'bakim-geciken-sekmesi' : undefined} onClick={() => sec(k)}>
        {k ? ad : 'Tüm Bakımlar'}　({ozet.sayilar[k || 'toplam']})</button>)}</div>
      <BakimFiltreleri model={model} secenekler={secenekler} />
      <BakimTablosu model={model} toplam={ozet.sayilar.toplam} sirket={sirket} />
    </>}
  </div>
}
