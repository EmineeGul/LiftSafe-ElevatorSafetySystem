import { yaz } from './SirketGostergeleri.jsx'

const renkler = ['#2dd4bf','#60a5fa','#ffb454','#b69aff','#f87171']
const etiket = { SIRKET_ADMIN:'Şirket yöneticisi', TEKNISYEN:'Teknisyen', DENETCI:'Denetçi',
  UYGUN:'Uygun', KOSULLU:'Koşullu uygun', UYGUNSUZ:'Uygun değil', DEGERLENDIRILMEDI:'Değerlendirilmedi' }

export function Dagilim({ ad, veri, birim }) {
  const satir = Object.entries(veri ?? {}).sort(([a],[b]) => a.localeCompare(b))
  const toplam = satir.reduce((n,[,v]) => n+v,0)
  let son = 0
  const dilimler = satir.map(([,n],i) => {
    const ilk = son
    son += n*100/toplam
    return renkler[i%renkler.length]+' '+ilk+'% '+son+'%'
  })
  return <div className="sd-grafik"><h3>{ad}</h3>
    {toplam ? <>
      <div className="sd-daire" aria-hidden="true" style={{background:'conic-gradient('+dilimler.join(',')+')'}}>
        <strong>{yaz(toplam)}<small>{birim}</small></strong>
      </div>
      {satir.map(([kod,n],i) => <div className="sd-rol" key={kod}>
        <i style={{background:renkler[i%renkler.length]}}/>{etiket[kod] ?? kod}<b>{yaz(n)}</b></div>)}
    </> : <p>Dağılım verisi yok.</p>}
  </div>
}

export function ZamanGrafigi({ aylar, operasyon = false, finans = false }) {
  const seriler = finans ? [['fatura','Fatura'],['tahsilat','Tahsilat'],['bekleyen','Bekleyen'],['geciken','Gecikmiş']]
    : operasyon ? [['bakim','Bakım'],['ariza','Çözülen arıza'],['denetim','Denetim']]
    : [['kullanici','Yeni kullanıcı'],['asansor','Yeni asansör']]
  const veri = (aylar ?? []).filter(ay => seriler.some(([k]) => Number.isFinite(ay[k])))
  const tavan = Math.max(0,...veri.flatMap(ay => seriler.map(([k]) => ay[k])))
  const x = i => 30+(i+0.5)*310/veri.length
  const y = n => 145-125*n/tavan
  const genislik = Math.min(13,250/seriler.length/veri.length)
  const sutun = operasyon || finans
  return <div className="sd-grafik">
    <h3>{finans ? 'Finansal Performans (₺)' : operasyon ? 'Operasyonel Performans' : 'Şirket Kullanım Büyümesi'}</h3>
    {!veri.length ? <p>Bu dönem için geçmiş veri yok.</p> : !tavan ? <p>Bu dönemde 0 {finans ? '₺' : operasyon ? 'tamamlanan işlem' : 'yeni kayıt'}.</p> : <>
      <div className="sd-seri">{seriler.map(([k,ad],i) => <span key={k}><i style={{background:renkler[i]}}/>{ad}</span>)}</div>
      <svg className="sd-cizim" viewBox="0 0 350 174" aria-hidden="true">
        {[...new Set([0,finans ? tavan/2 : Math.round(tavan/2),tavan])].map(n => <g key={n}>
          <path d={'M30 '+y(n)+'H340'} stroke="#263a53"/><text x="26" y={y(n)+3} textAnchor="end">{n.toLocaleString('tr-TR',{notation:'compact'})}</text></g>)}
        {seriler.map(([k],j) => <g key={k} stroke={renkler[j]} fill={renkler[j]}>
          {!sutun && <polyline fill="none" points={veri.map((ay,i) => x(i)+','+y(ay[k])).join(' ')}/>}
          {veri.map((ay,i) => sutun
            ? <rect key={ay.ay} stroke="none" x={x(i)+(j-seriler.length/2)*genislik} y={y(ay[k])} width={genislik-1} height={145-y(ay[k])}/>
            : <circle key={ay.ay} cx={x(i)} cy={y(ay[k])} r="3"/>)}
        </g>)}
        {veri.map((a,i) => <text key={a.ay} x={x(i)} y="163" textAnchor="middle">
          {new Date(a.ay+'-01T12:00:00').toLocaleDateString('tr-TR',{month:'short'})}</text>)}
      </svg>
      <details><summary>Aylık değerler</summary>
        <div className="sd-tablo"><table><thead><tr><th>Ay</th>{seriler.map(([k,ad]) => <th key={k}>{ad}</th>)}</tr></thead>
          <tbody>{veri.map(a => <tr key={a.ay}><th>{a.ay}</th>{seriler.map(([k]) => <td key={k}>{yaz(a[k])}</td>)}</tr>)}</tbody>
        </table></div>
      </details>
    </>}
  </div>
}

export function Donem({ s, sec, bekle }) {
  const bugun = new Date().toLocaleDateString('sv-SE',{timeZone:'Europe/Istanbul'})
  return <form className="sd-filtre" key={s.ilk+s.son} onSubmit={e => {
    e.preventDefault()
    sec('?' + new URLSearchParams(new FormData(e.currentTarget)))
  }}>
    <label>Başlangıç<input name="baslangic" type="date" required max={bugun} defaultValue={s.ilk}/></label>
    <label>Bitiş<input name="bitis" type="date" required max={bugun} defaultValue={s.son}/></label>
    <button disabled={bekle} className="sa-vurgu">Uygula</button>
    <button disabled={bekle} type="button" onClick={e => { e.currentTarget.form.reset(); sec('') }}>Son 6 ay</button>
    <small>Tarih aralığı büyüme ve operasyon grafiklerini filtreler. Dağılımlar günceldir.</small>
  </form>
}
