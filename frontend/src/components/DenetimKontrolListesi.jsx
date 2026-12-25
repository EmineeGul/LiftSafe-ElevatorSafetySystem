import { Hata } from './bakim/PlanSecimleri.jsx'
import { Bekleme } from './ArizaOrtak.jsx'

export default function DenetimKontrolListesi({ hazir, kaynak, sablon, secilen, ozet, degistir }) {
  const listeler = kaynak.veri?.[0] || []
  function sablonSec(id) {
    const yeni = listeler.find(s=>s.id===Number(id))
    degistir({sablonId:yeni?.id, sablonSurumu:yeni?.surum,
      kategoriKodlari:yeni?.kategoriler.filter(k=>k.zorunlu).map(k=>k.kod) || []})
  }

  function kategoriSec(kod, ekle) {
    // Şablon sırasını ve zorunlu kategorileri her seçimde koru.
    const kodlar = sablon.kategoriler.filter(k=>k.zorunlu || (k.kod===kod ? ekle : secilen.includes(k)))
    degistir({kategoriKodlari:kodlar.map(k=>k.kod)})
  }

  return <section className="panel-kutu">
    <h2>6. Denetim Kapsamı ve Kontrol Listesi <em>*</em><small>{ozet}</small></h2>
    <p>Denetimde incelenecek kategorileri seçin. Maddeleri görmek için kategori adını açın.</p>
    <label>Kontrol listesi şablonu
      <select required disabled={!hazir || !listeler.length} value={sablon?.id || ''} onChange={e=>sablonSec(e.target.value)}>
        <option value="">{!hazir?'Önce asansör ve denetim türünü seçin':kaynak.veri && !listeler.length
          ?'Uygun aktif şablon bulunamadı':'Şablon seçin'}</option>
        {listeler.map(s=><option key={s.id} value={s.id}>{s.ad} · v{s.surum}</option>)}
      </select>
    </label>
    {hazir && !kaynak.veri && <Bekleme sonuc={kaynak} />}
    {sablon && <>
      <div className="yd-sayac" role="status">Seçilen kapsam · {ozet}</div>
      <Hata metin={!secilen.length && 'En az bir kategori seçin.'} />
      {sablon.kategoriler.map(k=><div className="yd-kategori" key={sablon.id+'-'+k.kod}>
        <input type="checkbox" aria-label={k.ad} disabled={k.zorunlu} checked={secilen.includes(k)}
          onChange={e=>kategoriSec(k.kod,e.target.checked)} />
        <details>
          <summary>{k.ad} <small>{k.zorunlu && <b>Zorunlu · </b>}{k.maddeler.length} madde</small></summary>
          <ul>{k.maddeler.map((ad,i)=><li key={i}>{ad}</li>)}</ul>
        </details>
      </div>)}
    </>}
  </section>
}