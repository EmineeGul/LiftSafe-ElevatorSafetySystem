export function Kart({ ad, alanlar, children }) {
  return <section className="panel-kutu">
    <h2>{ad}</h2>
    {alanlar && <dl>{Object.entries(alanlar).map(([etiket, deger]) =>
      <div key={etiket}><dt>{etiket}</dt><dd>{deger || '—'}</dd></div>)}</dl>}
    {children}
  </section>
}

export function Farklar({ liste }) {
  if (!liste.length) return <p>Henüz değişiklik yapılmadı.</p>
  return <ul className="plan-farklari">{liste.map(([ad,eski,yeni],i) =>
    <li key={i}><strong>{ad}</strong><div><del>{eski || '—'}</del> → <ins>{yeni || '—'}</ins></div></li>)}</ul>
}

