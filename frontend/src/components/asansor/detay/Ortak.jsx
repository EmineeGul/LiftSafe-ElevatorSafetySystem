export function VeriAlani({ kaynak, children }) {
  if (kaynak.hata) return <p role="alert">{kaynak.hata} <button onClick={kaynak.yenile}>Tekrar dene</button></p>
  if (!kaynak.veri) return <p role="status">Yükleniyor…</p>
  return children
}

export function Tablo({ basliklar, bos, children }) {
  return <div className="detay-tablo"><table>
    <thead><tr>{basliklar.map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
    <tbody>{children?.length ? children : <tr><td colSpan={basliklar.length} className="detay-bos">{bos}</td></tr>}</tbody>
  </table></div>
}

export function tarih(deger) {
  return new Date(deger).toLocaleString('tr-TR', { timeZone: 'Europe/Istanbul', dateStyle: 'short', timeStyle: 'short' })
}
