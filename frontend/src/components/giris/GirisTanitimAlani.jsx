const ozellikler = [
  { ad: 'Güvenlik Denetimleri', simge: 'M12 22s7-3.5 7-10V5l-7-3-7 3v7c0 6.5 7 10 7 10z M9 12l2 2 4-4' },
  { ad: 'Bakım ve Arıza Takibi', simge: 'M9 14a5 5 0 0 0 6-6l-3 3-3-3 3-3a5 5 0 0 0-6 6l-4 4a2 2 0 0 0 3 3z M16 16l4 4' },
  { ad: 'Uygunluk Değerlendirmesi', simge: 'M4 4h16v16H4z M8 12l3 3 5-6' },
]

export default function GirisTanitimAlani() {
  return (
    <section className="giris-tanitim" aria-labelledby="tanitim-baslik">
      <p className="tanitim-etiketi">ASANSÖR GÜVENLİĞİ &amp; TEKNİK DENETİM PLATFORMU</p>
      <div className="tanitim-metni">
        <h2 id="tanitim-baslik">Güvenli Yükseliş,<br />Güvenilir Gelecek.</h2>
        <p>Asansör güvenliğini, bakım süreçlerini ve teknik denetimleri tek bir platform üzerinden yönetin.</p>
      </div>
      <ul className="tanitim-ozellikleri">
        {ozellikler.map(({ ad, simge }) => (
          <li key={ad}>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d={simge} />
            </svg>
            {ad}
          </li>
        ))}
      </ul>
    </section>
  )
}
