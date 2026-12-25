const varsayilan = { planlanan: 'Planlanan', tamamlanan: 'Tamamlanan', geciken: 'Geciken' }

export default function BakimPerformansGrafigi({ aylar, seriler = varsayilan }) {
  const alanlar = Object.keys(seriler)
  const en = Math.max(1,...aylar.flatMap(a => alanlar.map(k => a[k])))
  return <div className="bm-grafik">
    <div className="bm-aciklama">{alanlar.map(k => <span key={k}><i className={k} />{seriler[k]}</span>)}</div>
    <div className="bm-aylar">
      {aylar.map(a => <div key={a.ay}>
        <div className="bm-cubuklar">{alanlar.map(k => <div key={k} className={k}
          title={seriler[k]+' · '+a[k]} style={{ height: (a[k]/en*100)+'%' }}><span>{a[k]}</span></div>)}</div>
        {new Date(a.ay).toLocaleDateString('tr-TR',{month:'short',timeZone:'UTC'})}
      </div>)}
    </div>
  </div>
}
