export function Buyume({ aylar, sonAy }) {
  const bugun = sonAy ? new Date(sonAy + '-01T12:00:00') : new Date()
  const seriler = ['Yeni şirketler','Bugün aktif','Bugün pasif']
  const tavan = Math.max(1, ...(aylar ?? []).flat())
  return <section className="sy-buyume"><h2>Aylık Şirket Büyümesi</h2>
    <div className="sa-lejant">{seriler.map(ad => <span key={ad}>{ad}</span>)}</div>
    <div className="sa-grafik">{aylar?.length ? aylar.map((grup,i) => <div key={i}>
      {grup.map((n,j) => <i key={j} title={seriler[j] + ': ' + n.toLocaleString('tr-TR')} style={{height:n*100/tavan+'%'}} />)}
    </div>) : <span>Aylık veriler mevcut değil</span>}</div>
    <div className="sa-aylar">{Array.from({length:6}, (_,i) => <span key={i}>
      {new Date(bugun.getFullYear(),bugun.getMonth()-5+i,1).toLocaleDateString('tr-TR',{month:'short'})}
    </span>)}</div>
  </section>
}

export function Dagilim({ sirketler }) {
  const aktif = sirketler?.filter(s => s.durum === 'Aktif')
  const paketler = new Map()
  aktif?.forEach(s => {
    const ad = s.paket || 'Belirtilmedi'
    paketler.set(ad, (paketler.get(ad) ?? 0) + 1)
  })
  let pay = 0
  const dilimler = [...paketler].map(([ad,n],i) => {
    const ilk = pay
    pay += n * 100 / aktif.length
    return { ad,n,stil: 'hsl(' + (172+i*55)%360 + ' 68% 54%)', ilk, pay }
  })
  const fon = aktif?.some(s => s.paket) && dilimler.map(d => d.stil+' '+d.ilk+'% '+d.pay+'%').join(',')
  return <section><h2>Abonelik Paketlerine Göre Şirket Dağılımı</h2>
    <div className="sy-dagilim">
      <div style={{background:fon ? 'conic-gradient('+fon+')' : undefined}}>
        <strong>{aktif?.length?.toLocaleString('tr-TR') ?? '—'}<small>Aktif şirket</small></strong>
      </div>
      <ul>{dilimler.map(d => <li key={d.ad} style={{borderColor:d.stil}}>{d.ad} · {d.n}</li>)}
        {!dilimler.length && <li>Paket verisi yok</li>}</ul>
    </div>
  </section>
}

