// Örnek sistem kayıtlarını kaynak ve zaman bilgileriyle listeler.
export default function SonSistemHareketleri({ hareketler }) {
  return (
    <section className="panel-kutu son-hareketler" data-testid="son-sistem-hareketleri">
      <div className="panel-bolum-baslik"><h2>Son Sistem Hareketleri</h2><small>Bugün</small></div>
      <ul>{hareketler.map(({ renk, simge, metin, kisi, zaman }) => (
        <li key={metin}><span className={`panel-simge renk-${renk}`} aria-hidden="true">{simge}</span>
          <div>{metin}<small>{kisi} · {zaman}</small></div></li>
      ))}</ul>
    </section>
  )
}
